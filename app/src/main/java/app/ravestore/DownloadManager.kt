package app.ravestore

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private const val PREFS = "rave_store"
private const val KEY_HISTORY = "download_history_json"

enum class DownloadStatus { QUEUED, DOWNLOADING, DONE, FAILED }

data class DownloadTask(
    val app: CatalogApp,
    val release: ReleaseInfo,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    /** 0f..1f; -1f when the size is unknown. */
    val progress: Float = -1f,
    val filePath: String? = null,
    val error: String? = null,
    /** Unique per attempt, so a cancelled download cannot touch a newer one. */
    val attempt: Long = System.nanoTime()
) {
    val id: String get() = app.id
    val isActive: Boolean
        get() = status == DownloadStatus.QUEUED || status == DownloadStatus.DOWNLOADING
}

/** A finished/failed download kept for the Downloads history. */
data class DownloadRecord(
    val app: CatalogApp,
    val release: ReleaseInfo,
    val status: DownloadStatus,
    val filePath: String?,
    val error: String?,
    val finishedAt: Long
) {
    val id: String get() = app.id
}

/**
 * The single app-wide download manager.
 *
 * Downloads run one at a time in an application scope, independent of
 * any screen: going back from the detail screen or switching tabs does
 * not stop them. A foreground service and notification show progress;
 * when a download finishes, an in-app popup (and a notification, if
 * allowed) reports it.
 */
object DownloadManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Any()
    private val _tasks = MutableStateFlow<List<DownloadTask>>(emptyList())
    val tasks: StateFlow<List<DownloadTask>> = _tasks.asStateFlow()

    private val _history = MutableStateFlow<List<DownloadRecord>>(emptyList())
    val history: StateFlow<List<DownloadRecord>> = _history.asStateFlow()
    private var historyLoaded = false

    private var appContext: Context? = null
    private var processorJob: Job? = null

    /** Loads persisted history once; safe to call from any screen. */
    fun init(context: Context) {
        synchronized(lock) {
            appContext = context.applicationContext
            if (!historyLoaded) {
                historyLoaded = true
                _history.value = loadHistory(context)
            }
        }
    }

    fun enqueue(context: Context, app: CatalogApp, release: ReleaseInfo) {
        init(context)
        synchronized(lock) {
            val existing = _tasks.value.firstOrNull { it.id == app.id }
            if (existing != null && (existing.isActive ||
                    (existing.status == DownloadStatus.DONE &&
                        existing.release.downloadUrl == release.downloadUrl))) {
                return
            }
            _tasks.value = _tasks.value.filterNot { it.id == app.id } +
                DownloadTask(app = app, release = release)
        }
        startProcessor()
    }

    fun retry(context: Context, taskId: String) {
        val task = _tasks.value.firstOrNull { it.id == taskId } ?: return
        synchronized(lock) {
            _tasks.value = _tasks.value.filterNot { it.id == taskId }
        }
        enqueue(context, task.app, task.release)
    }

    /** Cancels an active/queued download, or dismisses a finished/failed one. */
    fun cancelOrDismiss(taskId: String) {
        synchronized(lock) {
            _tasks.value = _tasks.value.filterNot { it.id == taskId }
        }
        if (_tasks.value.none { it.isActive }) {
            appContext?.let { stopService(it) }
        }
    }

    fun dismiss(taskId: String) = cancelOrDismiss(taskId)

    fun clearHistory(context: Context) {
        synchronized(lock) { _history.value = emptyList() }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY_HISTORY).apply()
    }

    private fun recordHistory(context: Context, record: DownloadRecord) {
        synchronized(lock) {
            _history.value = (listOf(record) +
                _history.value.filterNot { it.id == record.id }).take(50)
        }
        saveHistory(context)
    }

    private fun saveHistory(context: Context) {
        try {
            val array = JSONArray()
            _history.value.forEach { r ->
                array.put(
                    JSONObject()
                        .put("name", r.app.name).put("owner", r.app.owner)
                        .put("repo", r.app.repo).put("category", r.app.category)
                        .put("description", r.app.description)
                        .put("descriptionEn", r.app.descriptionEn)
                        .put("packageName", r.app.packageName)
                        .put("iconUrl", r.app.iconUrl)
                        .put("tag", r.release.tag).put("releaseName", r.release.name)
                        .put("publishedAt", r.release.publishedAt)
                        .put("apkName", r.release.apkName)
                        .put("apkSizeBytes", r.release.apkSizeBytes)
                        .put("downloadUrl", r.release.downloadUrl)
                        .put("status", r.status.name)
                        .put("filePath", r.filePath ?: "")
                        .put("error", r.error ?: "")
                        .put("finishedAt", r.finishedAt)
                )
            }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_HISTORY, array.toString()).apply()
        } catch (e: Exception) {
            // History is best-effort.
        }
    }

    private fun loadHistory(context: Context): List<DownloadRecord> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                DownloadRecord(
                    app = CatalogApp(
                        name = o.optString("name"), owner = o.optString("owner"),
                        repo = o.optString("repo"),
                        category = o.optString("category", "Diğer"),
                        description = o.optString("description"),
                        descriptionEn = o.optString("descriptionEn"),
                        packageName = o.optString("packageName"),
                        iconUrl = o.optString("iconUrl")
                    ),
                    release = ReleaseInfo(
                        tag = o.optString("tag"), name = o.optString("releaseName"),
                        publishedAt = o.optString("publishedAt"), notes = "",
                        apkName = o.optString("apkName"),
                        apkSizeBytes = o.optLong("apkSizeBytes"),
                        downloadUrl = o.optString("downloadUrl")
                    ),
                    status = try {
                        DownloadStatus.valueOf(o.optString("status"))
                    } catch (e: Exception) {
                        DownloadStatus.FAILED
                    },
                    filePath = o.optString("filePath").ifBlank { null },
                    error = o.optString("error").ifBlank { null },
                    finishedAt = o.optLong("finishedAt")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }


    private fun update(attempt: Long, transform: (DownloadTask) -> DownloadTask) {
        synchronized(lock) {
            _tasks.value = _tasks.value.map { if (it.attempt == attempt) transform(it) else it }
        }
    }

    private fun startProcessor() {
        synchronized(lock) {
            if (processorJob?.isActive == true) return
            processorJob = scope.launch { processQueue() }
        }
    }

    private suspend fun processQueue() {
        while (true) {
            val next = synchronized(lock) {
                val queued = _tasks.value.firstOrNull { it.status == DownloadStatus.QUEUED }
                if (queued == null) {
                    // Queue empty: release the processor inside the lock
                    // so a download added meanwhile can start a new one.
                    processorJob = null
                }
                queued
            } ?: break
            val context = appContext ?: break

            update(next.attempt) {
                it.copy(status = DownloadStatus.DOWNLOADING, progress = -1f, error = null)
            }
            startService(context)
            DownloadNotifications.showProgress(context, next.app.name, -1f)

            var lastPercent = -2
            try {
                val file: File = Installer.downloadApk(
                    context = context,
                    downloadUrl = next.release.downloadUrl,
                    fileName = uniqueName(next),
                    isCancelled = {
                        isCancelled(next)
                    },
                    onProgress = { p ->
                        val percent = if (p >= 0f) (p * 100).toInt() else -1
                        if (percent != lastPercent) {
                            lastPercent = percent
                            update(next.attempt) { it.copy(progress = p) }
                            DownloadNotifications.showProgress(context, next.app.name, p)
                        }
                    }
                )
                if (isCancelled(next)) {
                    file.delete()
                    continue
                }
                verify(context, file, next.app)
                update(next.attempt) {
                    it.copy(
                        status = DownloadStatus.DONE,
                        progress = 1f,
                        filePath = file.absolutePath
                    )
                }
                recordHistory(
                    context,
                    DownloadRecord(
                        next.app, next.release, DownloadStatus.DONE,
                        file.absolutePath, null, System.currentTimeMillis()
                    )
                )
                DownloadNotifications.showDone(context, next.app.name)
            } catch (e: CancellationException) {
                // Cancelled: the entry was already removed from the list.
                continue
            } catch (e: Exception) {
                if (isCancelled(next)) continue
                val message = e.localizedMessage(context)
                update(next.attempt) {
                    it.copy(status = DownloadStatus.FAILED, error = message)
                }
                recordHistory(
                    context,
                    DownloadRecord(
                        next.app, next.release, DownloadStatus.FAILED,
                        null, message, System.currentTimeMillis()
                    )
                )
                DownloadNotifications.showFailed(context, next.app.name, message)
            }
        }
        appContext?.let { stopService(it) }
    }

    private fun isCancelled(task: DownloadTask) =
        _tasks.value.none { it.attempt == task.attempt }

    private fun uniqueName(task: DownloadTask): String {
        val key = "${task.app.id}|${task.release.downloadUrl}"
        val hash = java.security.MessageDigest.getInstance("SHA-256")
            .digest(key.toByteArray())
            .joinToString("") { "%02x".format(it) }
        return "$hash.apk"
    }

    /** Rejects broken files and APKs for a different package than the catalog's. */
    private fun verify(context: Context, file: File, app: CatalogApp) {
        val found = context.packageManager
            .getPackageArchiveInfo(file.absolutePath, 0)?.packageName
        if (found == null || (app.packageName.isNotBlank() && found != app.packageName)) {
            file.delete()
            throw LocalizedException(R.string.error_wrong_apk)
        }
    }

    private fun startService(context: Context) {
        DownloadService.pending = true
        try {
            ContextCompat.startForegroundService(
                context,
                Intent(context, DownloadService::class.java)
            )
        } catch (e: Exception) {
            DownloadService.pending = false
            // Background-start restriction etc.: the download continues in-app.
        }
    }

    private fun stopService(context: Context) {
        // A pending service stops itself once it is in the foreground.
        if (DownloadService.pending) return
        try {
            context.stopService(Intent(context, DownloadService::class.java))
        } catch (e: Exception) {
            // Ignore
        }
        DownloadNotifications.cancelProgress(context)
    }
}
