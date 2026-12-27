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
import java.io.File

enum class DownloadStatus { QUEUED, DOWNLOADING, DONE, FAILED }

data class DownloadTask(
    val app: CatalogApp,
    val release: ReleaseInfo,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    /** 0f..1f; -1f when the size is unknown. */
    val progress: Float = -1f,
    val filePath: String? = null,
    val error: String? = null
) {
    val id: String get() = app.id
    val isActive: Boolean
        get() = status == DownloadStatus.QUEUED || status == DownloadStatus.DOWNLOADING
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

    private var appContext: Context? = null
    private var processorJob: Job? = null
    private val cancelledIds = mutableSetOf<String>()

    fun enqueue(context: Context, app: CatalogApp, release: ReleaseInfo) {
        synchronized(lock) {
            appContext = context.applicationContext
            val existing = _tasks.value.firstOrNull { it.id == app.id }
            if (existing != null && (existing.isActive || existing.status == DownloadStatus.DONE)) {
                return
            }
            cancelledIds.remove(app.id)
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
            cancelledIds.add(taskId)
            _tasks.value = _tasks.value.filterNot { it.id == taskId }
        }
        if (_tasks.value.none { it.isActive }) {
            appContext?.let { stopService(it) }
        }
    }

    fun dismiss(taskId: String) = cancelOrDismiss(taskId)

    private fun update(taskId: String, transform: (DownloadTask) -> DownloadTask) {
        synchronized(lock) {
            _tasks.value = _tasks.value.map { if (it.id == taskId) transform(it) else it }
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

            update(next.id) {
                it.copy(status = DownloadStatus.DOWNLOADING, progress = -1f, error = null)
            }
            startService(context)
            DownloadNotifications.showProgress(context, next.app.name, -1f)

            var lastPercent = -2
            try {
                val file: File = Installer.downloadApk(
                    context = context,
                    downloadUrl = next.release.downloadUrl,
                    fileName = next.release.apkName,
                    isCancelled = {
                        synchronized(lock) { next.id in cancelledIds }
                    },
                    onProgress = { p ->
                        val percent = if (p >= 0f) (p * 100).toInt() else -1
                        if (percent != lastPercent) {
                            lastPercent = percent
                            update(next.id) { it.copy(progress = p) }
                            DownloadNotifications.showProgress(context, next.app.name, p)
                        }
                    }
                )
                if (synchronized(lock) { next.id in cancelledIds }) {
                    file.delete()
                    continue
                }
                update(next.id) {
                    it.copy(
                        status = DownloadStatus.DONE,
                        progress = 1f,
                        filePath = file.absolutePath
                    )
                }
                DownloadNotifications.showDone(context, next.app.name)
            } catch (e: CancellationException) {
                // Cancelled: the entry was already removed from the list.
                continue
            } catch (e: Exception) {
                if (synchronized(lock) { next.id in cancelledIds }) continue
                val message = e.localizedMessage(context)
                update(next.id) {
                    it.copy(status = DownloadStatus.FAILED, error = message)
                }
                DownloadNotifications.showFailed(context, next.app.name, message)
            }
        }
        appContext?.let { stopService(it) }
    }

    private fun startService(context: Context) {
        try {
            ContextCompat.startForegroundService(
                context,
                Intent(context, DownloadService::class.java)
            )
        } catch (e: Exception) {
            // Background-start restriction etc.: the download continues in-app.
        }
    }

    private fun stopService(context: Context) {
        try {
            context.stopService(Intent(context, DownloadService::class.java))
        } catch (e: Exception) {
            // Ignore
        }
        DownloadNotifications.cancelProgress(context)
    }
}
