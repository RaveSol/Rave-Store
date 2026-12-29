package app.ravestore

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.StorageStatsManager
import android.os.Process
import android.os.storage.StorageManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/* ------------------------------------------------------------------ */
/* "Other" tab: Rave Store's own tools                                 */
/* ------------------------------------------------------------------ */

private enum class OtherTool { EXTRACTOR, QR, WIFI_QR, DEVICE, UNINSTALLER }

/**
 * The "Other" tab. Not a shortcut hub: tools built into the app
 * (APK extractor, QR share, Wi-Fi QR scanner, device info, app
 * batch uninstaller with sorting), each
 * opening as a sub-screen with the same back behavior as Settings.
 */
@Composable
internal fun OtherScreen(apps: List<CatalogApp>) {
    var toolName by rememberSaveable { mutableStateOf<String?>(null) }
    val tool = OtherTool.entries.firstOrNull { it.name == toolName }
    // QR selection is hoisted so Back first returns to the picker.
    var qrName by rememberSaveable { mutableStateOf<String?>(null) }
    var qrUrl by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler(enabled = tool != null) {
        if (tool == OtherTool.QR && qrUrl != null) {
            qrUrl = null
            qrName = null
        } else {
            toolName = null
        }
    }

    AnimatedContent(
        targetState = tool,
        contentKey = { it?.name ?: "list" },
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally(tween(220)) { it / 6 } + fadeIn(tween(220)))
                    .togetherWith(fadeOut(tween(120)))
            } else {
                fadeIn(tween(180)).togetherWith(
                    slideOutHorizontally(tween(200)) { it / 6 } + fadeOut(tween(140))
                )
            }
        },
        label = "otherTool"
    ) { current ->
        when (current) {
            null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 20.dp, bottom = 104.dp)
            ) {
                Text(
                    text = stringResource(R.string.other_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = stringResource(R.string.other_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
                GroupCard(titleRes = R.string.other_group_tools) {
                    ToolRow(
                        icon = Icons.Filled.FileDownload,
                        title = stringResource(R.string.tool_extractor),
                        subtitle = stringResource(R.string.tool_extractor_desc)
                    ) { toolName = OtherTool.EXTRACTOR.name }
                    ToolRow(
                        icon = Icons.Filled.QrCode2,
                        title = stringResource(R.string.tool_qr),
                        subtitle = stringResource(R.string.tool_qr_desc)
                    ) { toolName = OtherTool.QR.name }
                    ToolRow(
                        icon = Icons.Filled.QrCodeScanner,
                        title = stringResource(R.string.tool_wifi_qr),
                        subtitle = stringResource(R.string.tool_wifi_qr_desc)
                    ) { toolName = OtherTool.WIFI_QR.name }
                    ToolRow(
                        icon = Icons.Filled.PhoneAndroid,
                        title = stringResource(R.string.tool_device),
                        subtitle = stringResource(R.string.tool_device_desc)
                    ) { toolName = OtherTool.DEVICE.name }
                    ToolRow(
                        icon = Icons.Filled.DeleteSweep,
                        title = stringResource(R.string.tool_uninstaller),
                        subtitle = stringResource(R.string.tool_uninstaller_desc)
                    ) { toolName = OtherTool.UNINSTALLER.name }
                }
            }
            OtherTool.EXTRACTOR -> ApkExtractorScreen(onBack = { toolName = null })
            OtherTool.QR -> QrShareScreen(
                apps = apps,
                selectedName = qrName,
                selectedUrl = qrUrl,
                onSelect = { name, url ->
                    qrName = name
                    qrUrl = url
                },
                onBack = {
                    if (qrUrl != null) {
                        qrUrl = null
                        qrName = null
                    } else {
                        toolName = null
                    }
                }
            )
            OtherTool.WIFI_QR -> WifiQrScannerScreen(onBack = { toolName = null })
            OtherTool.DEVICE -> DeviceInfoScreen(onBack = { toolName = null })
            OtherTool.UNINSTALLER -> BatchUninstallerScreen(
                onBack = { toolName = null }
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/* Shared installed-app model                                          */
/* ------------------------------------------------------------------ */

private data class DeviceApp(
    val packageName: String,
    val label: String,
    val versionName: String,
    val isSystem: Boolean,
    val sourceDir: String,
    val splitDirs: List<String>,
    val sizeBytes: Long,
    val firstInstallTime: Long,
    val lastUpdateTime: Long,
    /** Real total (app + data + cache); null without usage access. */
    val totalSizeBytes: Long? = null
) {
    val isSplit: Boolean get() = splitDirs.isNotEmpty()
    val displaySizeBytes: Long get() = totalSizeBytes ?: sizeBytes
}

/** True when the user granted usage access in system settings. */
private fun hasUsageAccess(context: Context): Boolean = try {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE)
        as AppOpsManager
    val mode = if (Build.VERSION.SDK_INT >= 29) {
        appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
    } else {
        @Suppress("DEPRECATION")
        appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
    }
    mode == AppOpsManager.MODE_ALLOWED
} catch (e: Exception) {
    false
}

/** All installed packages with label/size, sorted by label. IO only. */
private fun loadDeviceApps(context: Context): List<DeviceApp> {
    val pm = context.packageManager
    // Real total sizes need user-granted usage access; without it
    // totalSizeBytes stays null and the UI shows APK size + a banner.
    val statsManager = if (hasUsageAccess(context)) {
        try {
            context.getSystemService(Context.STORAGE_STATS_SERVICE)
                as StorageStatsManager
        } catch (e: Exception) {
            null
        }
    } else {
        null
    }
    val statsCache = mutableMapOf<Int, Long?>()
    fun totalSize(uid: Int): Long? {
        val manager = statsManager ?: return null
        return statsCache.getOrPut(uid) {
            try {
                val stats = manager.queryStatsForUid(
                    StorageManager.UUID_DEFAULT, uid
                )
                stats.appBytes + stats.dataBytes + stats.cacheBytes
            } catch (e: Exception) {
                null
            }
        }
    }
    return pm.getInstalledPackages(0).mapNotNull { info ->
        val appInfo = info.applicationInfo ?: return@mapNotNull null
        val sourceDir = appInfo.sourceDir ?: return@mapNotNull null
        val splits = appInfo.splitSourceDirs?.toList() ?: emptyList()
        val size = (listOf(sourceDir) + splits).sumOf { path ->
            try {
                File(path).length()
            } catch (e: Exception) {
                0L
            }
        }
        DeviceApp(
            packageName = info.packageName,
            label = pm.getApplicationLabel(appInfo).toString(),
            versionName = info.versionName ?: "",
            isSystem = appInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0,
            sourceDir = sourceDir,
            splitDirs = splits,
            sizeBytes = size,
            firstInstallTime = info.firstInstallTime,
            lastUpdateTime = info.lastUpdateTime,
            totalSizeBytes = totalSize(appInfo.uid)
        )
    }.sortedBy { it.label.lowercase(Locale.getDefault()) }
}

@Composable
private fun rememberDeviceApps(refreshKey: Int = 0): List<DeviceApp>? {
    val context = LocalContext.current
    val state = produceState<List<DeviceApp>?>(null, refreshKey) {
        value = withContext(Dispatchers.IO) {
            try {
                loadDeviceApps(context)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
    return state.value
}

@Composable
private fun DeviceAppIcon(packageName: String) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(null, packageName) {
        value = withContext(Dispatchers.IO) {
            try {
                val drawable = context.packageManager
                    .getApplicationIcon(packageName)
                val size = 96
                val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val canvas = AndroidCanvas(bmp)
                drawable.setBounds(0, 0, size, size)
                drawable.draw(canvas)
                bmp
            } catch (e: Exception) {
                null
            }
        }
    }
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.size(38.dp)
            )
        }
    }
}

@Composable
private fun ToolSearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = null)
        },
        placeholder = { Text(stringResource(R.string.tools_search_apps)) },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ToolLoadingOrEmpty(loading: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.tools_loading_apps),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Text(
                text = stringResource(R.string.tools_no_apps),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE)
        as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun safeFileName(name: String): String =
    name.replace(Regex("[^A-Za-z0-9._-]+"), "_").trim('_').ifBlank { "app" }

/* ------------------------------------------------------------------ */
/* 1. APK Extractor                                                    */
/* ------------------------------------------------------------------ */

/**
 * Copies an installed app's APK into cacheDir/shared and opens the
 * share sheet. Split apps are packed into one ZIP (base.apk + every
 * split) so nothing is silently missing. Returns the file to share.
 */
private fun extractApk(context: Context, app: DeviceApp): File {
    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
    val baseName = safeFileName(app.label) +
        if (app.versionName.isNotBlank()) "-" + safeFileName(app.versionName) else ""
    return if (!app.isSplit) {
        val out = File(dir, "$baseName.apk")
        File(app.sourceDir).inputStream().use { input ->
            out.outputStream().use { output -> input.copyTo(output) }
        }
        out
    } else {
        val out = File(dir, "$baseName.zip")
        ZipOutputStream(out.outputStream().buffered()).use { zip ->
            val parts = listOf(app.sourceDir) + app.splitDirs
            val usedNames = mutableSetOf<String>()
            for (path in parts) {
                var entryName = File(path).name.ifBlank { "base.apk" }
                if (!usedNames.add(entryName)) {
                    entryName = "${usedNames.size}_$entryName"
                    usedNames.add(entryName)
                }
                zip.putNextEntry(ZipEntry(entryName))
                File(path).inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
        out
    }
}

@Composable
private fun ApkExtractorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allApps = rememberDeviceApps()
    var query by rememberSaveable { mutableStateOf("") }
    var showSystem by rememberSaveable { mutableStateOf(false) }
    var extracting by remember { mutableStateOf<String?>(null) }

    val visible = remember(allApps, query, showSystem) {
        allApps?.filter { app ->
            (showSystem || !app.isSystem) &&
                (query.isBlank() ||
                    app.label.contains(query, ignoreCase = true) ||
                    app.packageName.contains(query, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            top = 16.dp, bottom = 104.dp
        )
    ) {
        item {
            ScreenTopBar(stringResource(R.string.tool_extractor), onBack)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.extractor_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            ToolSearchField(query) { query = it }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.extractor_show_system),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = showSystem, onCheckedChange = { showSystem = it })
            }
        }
        if (visible == null) {
            item { ToolLoadingOrEmpty(loading = true) }
        } else if (visible.isEmpty()) {
            item { ToolLoadingOrEmpty(loading = false) }
        } else {
            items(visible, key = { it.packageName }, contentType = { "installedApp" }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = extracting == null) {
                            extracting = app.packageName
                            AppMessages.show(
                                context.getString(
                                    R.string.extractor_preparing, app.label
                                )
                            )
                            scope.launch {
                                try {
                                    val file = withContext(Dispatchers.IO) {
                                        extractApk(context, app)
                                    }
                                    shareFile(
                                        context,
                                        file,
                                        if (app.isSplit) {
                                            "application/zip"
                                        } else {
                                            "application/vnd.android.package-archive"
                                        },
                                        context.getString(R.string.extractor_share_title)
                                    )
                                } catch (e: Exception) {
                                    AppMessages.show(
                                        context.getString(R.string.extractor_failed)
                                    )
                                } finally {
                                    extracting = null
                                }
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DeviceAppIcon(app.packageName)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(app.packageName)
                                if (app.versionName.isNotBlank()) {
                                    append(" · v").append(app.versionName)
                                }
                                append(" · ")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "APK " + formatSize(app.sizeBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (app.isSplit) {
                                MiniBadge(
                                    stringResource(R.string.extractor_split_badge),
                                    MaterialTheme.colorScheme.primary
                                )
                            }
                            if (app.isSystem) {
                                MiniBadge(
                                    stringResource(R.string.extractor_system_badge),
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (extracting == app.packageName) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = stringResource(
                                R.string.extractor_share_title
                            ),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* 2. QR Share                                                         */
/* ------------------------------------------------------------------ */

/** Parses "owner/repo" or a github.com URL into (name, repo URL). */
private fun parseRepoLink(input: String): Pair<String, String>? {
    val trimmed = input.trim().trimEnd('/')
    val path = when {
        trimmed.startsWith("https://github.com/") ->
            trimmed.removePrefix("https://github.com/")
        trimmed.startsWith("http://github.com/") ->
            trimmed.removePrefix("http://github.com/")
        trimmed.startsWith("github.com/") ->
            trimmed.removePrefix("github.com/")
        else -> trimmed
    }
    val parts = path.split('/').filter { it.isNotBlank() }
    if (parts.size < 2) return null
    val owner = parts[0]
    val repo = parts[1].removeSuffix(".git")
    val valid = Regex("[A-Za-z0-9_.-]+")
    if (!valid.matches(owner) || !valid.matches(repo)) return null
    return repo to "https://github.com/$owner/$repo"
}

@Composable
private fun QrShareScreen(
    apps: List<CatalogApp>,
    selectedName: String?,
    selectedUrl: String?,
    onSelect: (String?, String?) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    if (selectedUrl != null && selectedName != null) {
        QrResultScreen(
            name = selectedName,
            url = selectedUrl,
            onBack = onBack
        )
        return
    }

    var query by rememberSaveable { mutableStateOf("") }
    var manualLink by rememberSaveable { mutableStateOf("") }
    val visible = remember(apps, query) {
        if (query.isBlank()) {
            apps
        } else {
            apps.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.id.contains(query, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            top = 16.dp, bottom = 104.dp
        )
    ) {
        item {
            ScreenTopBar(stringResource(R.string.tool_qr), onBack)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.qr_pick_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = manualLink,
                onValueChange = { manualLink = it },
                singleLine = true,
                label = { Text(stringResource(R.string.qr_manual_label)) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    val parsed = parseRepoLink(manualLink)
                    if (parsed == null) {
                        AppMessages.show(
                            context.getString(R.string.qr_invalid_link)
                        )
                    } else {
                        onSelect(parsed.first, parsed.second)
                    }
                },
                enabled = manualLink.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.QrCode2, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.qr_create))
            }
            Spacer(modifier = Modifier.height(18.dp))
            ToolSearchField(query) { query = it }
            Spacer(modifier = Modifier.height(8.dp))
        }
        if (visible.isEmpty()) {
            item { ToolLoadingOrEmpty(loading = false) }
        } else {
            items(visible, key = { it.id }, contentType = { "appRow" }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            onSelect(app.name, app.repoUrl)
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIcon(app, 44.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = app.id,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        Icons.Filled.QrCode2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QrResultScreen(name: String, url: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val matrix = remember(url) { QrCode.encode(url) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            ScreenTopBar(stringResource(R.string.tool_qr), onBack)
        }
        Spacer(modifier = Modifier.height(20.dp))
        if (matrix == null) {
            Text(
                text = stringResource(R.string.qr_too_long),
                color = MaterialTheme.colorScheme.error
            )
            return@Column
        }
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(0.86f)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    // 4-module quiet zone around the symbol.
                    val total = matrix.size + 8
                    val module = size.width / total
                    drawRect(Color.White, size = size)
                    for (y in 0 until matrix.size) {
                        for (x in 0 until matrix.size) {
                            if (matrix[x, y]) {
                                drawRect(
                                    color = Color.Black,
                                    topLeft = Offset(
                                        (x + 4) * module,
                                        (y + 4) * module
                                    ),
                                    size = Size(module + 0.5f, module + 0.5f)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = stringResource(R.string.qr_scan_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = url,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = {
                scope.launch {
                    try {
                        val file = withContext(Dispatchers.IO) {
                            renderQrPng(context, name, matrix)
                        }
                        shareFile(
                            context, file, "image/png",
                            context.getString(R.string.qr_share_image)
                        )
                    } catch (e: Exception) {
                        AppMessages.show(
                            context.getString(R.string.extractor_failed)
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.qr_share_image))
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = {
                copyToClipboard(context, name, url)
                AppMessages.show(context.getString(R.string.link_copied))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.ContentCopy, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.qr_copy_link))
        }
    }
}

/** Renders the QR symbol (with quiet zone) to a PNG in cacheDir/shared. */
private fun renderQrPng(
    context: Context,
    name: String,
    matrix: QrCode.Matrix
): File {
    val total = matrix.size + 8
    val scale = 1024 / total
    val px = total * scale
    val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)
    val paint = Paint().apply { color = android.graphics.Color.BLACK }
    for (y in 0 until matrix.size) {
        for (x in 0 until matrix.size) {
            if (matrix[x, y]) {
                canvas.drawRect(
                    (x + 4) * scale.toFloat(),
                    (y + 4) * scale.toFloat(),
                    (x + 5) * scale.toFloat(),
                    (y + 5) * scale.toFloat(),
                    paint
                )
            }
        }
    }
    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
    val file = File(dir, "qr-${safeFileName(name)}.png")
    file.outputStream().use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    return file
}

/* ------------------------------------------------------------------ */
/* 3. Device Info                                                      */
/* ------------------------------------------------------------------ */

private fun formatBytesLong(bytes: Long): String {
    if (bytes <= 0) return "—"
    val gb = bytes / 1024.0 / 1024.0 / 1024.0
    return if (gb >= 1.0) {
        String.format(Locale.US, "%.1f GB", gb)
    } else {
        String.format(Locale.US, "%.0f MB", bytes / 1024.0 / 1024.0)
    }
}

@Composable
private fun DeviceInfoRow(labelRes: Int, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DeviceInfoScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    // Snapshot of device facts; recomputed when the screen opens.
    val info = remember {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE)
            as ActivityManager
        val memory = ActivityManager.MemoryInfo().also {
            activityManager.getMemoryInfo(it)
        }
        val statFs = StatFs(Environment.getDataDirectory().path)
        val metrics = context.resources.displayMetrics
        val batteryIntent = context.registerReceiver(
            null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val batteryLevel = batteryIntent?.let { intent ->
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) level * 100 / scale else -1
        } ?: -1
        val batteryStatus = batteryIntent?.getIntExtra(
            BatteryManager.EXTRA_STATUS, -1
        ) ?: -1
        val charging = batteryStatus == BatteryManager.BATTERY_STATUS_CHARGING ||
            batteryStatus == BatteryManager.BATTERY_STATUS_FULL
        val appVersion = try {
            context.packageManager
                .getPackageInfo(context.packageName, 0).versionName ?: "—"
        } catch (e: Exception) {
            "—"
        }
        DeviceFacts(
            model = listOf(Build.MANUFACTURER, Build.MODEL)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { Build.DEVICE },
            manufacturer = Build.MANUFACTURER ?: "—",
            androidVersion = Build.VERSION.RELEASE ?: "—",
            apiLevel = Build.VERSION.SDK_INT,
            kernel = System.getProperty("os.version") ?: "—",
            cpuAbis = Build.SUPPORTED_ABIS.joinToString(", "),
            cores = Runtime.getRuntime().availableProcessors(),
            screen = "${metrics.widthPixels} × ${metrics.heightPixels} · " +
                "${metrics.densityDpi} dpi",
            ramTotal = memory.totalMem,
            ramAvailable = memory.availMem,
            storageTotal = statFs.totalBytes,
            storageFree = statFs.availableBytes,
            batteryLevel = batteryLevel,
            batteryCharging = charging,
            appVersion = appVersion
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 104.dp)
    ) {
        ScreenTopBar(stringResource(R.string.tool_device), onBack)
        Spacer(modifier = Modifier.height(18.dp))

        GroupCard(titleRes = R.string.device_group_device) {
            DeviceInfoRow(R.string.device_model, info.model)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(R.string.device_manufacturer, info.manufacturer)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(R.string.device_screen, info.screen)
        }
        GroupCard(titleRes = R.string.device_group_system) {
            DeviceInfoRow(R.string.device_android, info.androidVersion)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(R.string.device_api, info.apiLevel.toString())
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(R.string.device_kernel, info.kernel)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(R.string.device_cpu, info.cpuAbis)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(R.string.device_cores, info.cores.toString())
        }
        GroupCard(titleRes = R.string.device_group_memory) {
            DeviceInfoRow(R.string.device_ram_total, formatBytesLong(info.ramTotal))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(
                R.string.device_ram_free, formatBytesLong(info.ramAvailable)
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(
                R.string.device_storage_total,
                formatBytesLong(info.storageTotal)
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(
                R.string.device_storage_free,
                formatBytesLong(info.storageFree)
            )
        }
        GroupCard(titleRes = R.string.device_group_battery) {
            DeviceInfoRow(
                R.string.device_battery_level,
                if (info.batteryLevel >= 0) "%${info.batteryLevel}" else "—"
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            DeviceInfoRow(
                R.string.device_battery_state,
                stringResource(
                    if (info.batteryCharging) {
                        R.string.device_battery_charging
                    } else {
                        R.string.device_battery_not_charging
                    }
                )
            )
        }
        GroupCard(titleRes = R.string.device_group_app) {
            DeviceInfoRow(R.string.device_app_version, "v${info.appVersion}")
        }

        Button(
            onClick = {
                val text = buildString {
                    appendLine("Device: ${info.model}")
                    appendLine("Android: ${info.androidVersion} (API ${info.apiLevel})")
                    appendLine("Kernel: ${info.kernel}")
                    appendLine("CPU: ${info.cpuAbis} · ${info.cores} cores")
                    appendLine("Screen: ${info.screen}")
                    appendLine(
                        "RAM: ${formatBytesLong(info.ramAvailable)} free / " +
                            formatBytesLong(info.ramTotal)
                    )
                    appendLine(
                        "Storage: ${formatBytesLong(info.storageFree)} free / " +
                            formatBytesLong(info.storageTotal)
                    )
                    if (info.batteryLevel >= 0) {
                        appendLine("Battery: %${info.batteryLevel}")
                    }
                    append("Rave Store: v${info.appVersion}")
                }
                copyToClipboard(context, "Device info", text)
                AppMessages.show(context.getString(R.string.device_copied))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.ContentCopy, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.device_copy_all))
        }
    }
}

private data class DeviceFacts(
    val model: String,
    val manufacturer: String,
    val androidVersion: String,
    val apiLevel: Int,
    val kernel: String,
    val cpuAbis: String,
    val cores: Int,
    val screen: String,
    val ramTotal: Long,
    val ramAvailable: Long,
    val storageTotal: Long,
    val storageFree: Long,
    val batteryLevel: Int,
    val batteryCharging: Boolean,
    val appVersion: String
)

/* ------------------------------------------------------------------ */
/* 4. App Sorter                                                       */
/* ------------------------------------------------------------------ */

private enum class SortMode { LARGEST, SMALLEST, NAME, RECENT, OLDEST }

/** GB-aware size text for the sorter (formatSize stops at MB). */
private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
        else -> String.format(Locale.US, "%.0f KB", kb)
    }
}

private fun formatDate(millis: Long): String =
    if (millis <= 0) "—" else DateFormat.getDateInstance(DateFormat.MEDIUM)
        .format(Date(millis))

/* ------------------------------------------------------------------ */
/* 5. Batch Uninstaller (with sorting)                                                */
/* ------------------------------------------------------------------ */

@Composable
private fun BatchUninstallerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var refreshKey by remember { mutableStateOf(0) }
    val allApps = rememberDeviceApps(refreshKey)
    var query by rememberSaveable { mutableStateOf("") }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var sortName by rememberSaveable { mutableStateOf(SortMode.LARGEST.name) }
    var usageAccess by remember { mutableStateOf(hasUsageAccess(context)) }
    // Returning from the usage-access settings screen: re-check and
    // reload so real total sizes appear without reopening the tool.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = hasUsageAccess(context)
                if (granted != usageAccess) {
                    usageAccess = granted
                    refreshKey++
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val sort = SortMode.entries.firstOrNull { it.name == sortName }
        ?: SortMode.LARGEST

    // Uninstall queue: Android confirms each removal separately, so
    // launch one uninstall dialog, wait for the return, then the next.
    // Needs REQUEST_DELETE_PACKAGES in the manifest, otherwise the
    // system uninstaller closes instantly without showing anything
    // and every app would count as skipped.
    var queue by remember { mutableStateOf<List<DeviceApp>>(emptyList()) }
    var current by remember { mutableStateOf<DeviceApp?>(null) }
    var total by remember { mutableStateOf(0) }
    var removed by remember { mutableStateOf(0) }
    var skipped by remember { mutableStateOf(0) }
    val running = current != null
    val scope = rememberCoroutineScope()

    fun finishQueue() {
        current = null
        queue = emptyList()
        selected = emptySet()
        refreshKey++
        AppMessages.show(
            context.getString(R.string.uninstaller_done, removed, skipped)
        )
    }

    var launchNext by remember { mutableStateOf<(List<DeviceApp>) -> Unit>({}) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val finished = current
        val rest = queue.drop(1)
        if (finished == null) {
            if (rest.isEmpty()) finishQueue() else launchNext(rest)
        } else {
            // The package can take a moment to actually disappear
            // after the user confirms (especially on MIUI), so poll
            // briefly before deciding removed vs skipped. A cancel
            // result with the package still present is a skip.
            scope.launch {
                var stillInstalled = true
                var attempts = 0
                while (stillInstalled && attempts < 6) {
                    stillInstalled = try {
                        context.packageManager
                            .getPackageInfo(finished.packageName, 0)
                        true
                    } catch (e: Exception) {
                        false
                    }
                    if (stillInstalled) {
                        attempts++
                        // Only keep waiting if the user confirmed;
                        // a plain cancel is an immediate skip.
                        if (result.resultCode ==
                            android.app.Activity.RESULT_OK
                        ) {
                            delay(400)
                        } else {
                            break
                        }
                    }
                }
                if (stillInstalled) skipped++ else removed++
                if (rest.isEmpty()) finishQueue() else launchNext(rest)
            }
        }
    }
    launchNext = { apps ->
        val next = apps.firstOrNull()
        if (next == null) {
            finishQueue()
        } else {
            queue = apps
            current = next
            try {
                launcher.launch(
                    Intent(
                        Intent.ACTION_UNINSTALL_PACKAGE,
                        Uri.parse("package:${next.packageName}")
                    ).putExtra(Intent.EXTRA_RETURN_RESULT, true)
                )
            } catch (e: Exception) {
                // No uninstaller activity: count as skipped, move on.
                skipped++
                val rest = apps.drop(1)
                if (rest.isEmpty()) finishQueue() else launchNext(rest)
            }
        }
    }

    // Selection is by package name, so it survives re-sorting.
    val visible = remember(allApps, query, sort) {
        val filtered = allApps?.filter { app ->
            !app.isSystem &&
                app.packageName != context.packageName &&
                (query.isBlank() ||
                    app.label.contains(query, ignoreCase = true) ||
                    app.packageName.contains(query, ignoreCase = true))
        } ?: return@remember null
        when (sort) {
            SortMode.LARGEST -> filtered.sortedByDescending { it.displaySizeBytes }
            SortMode.SMALLEST -> filtered.sortedBy { it.displaySizeBytes }
            SortMode.NAME -> filtered.sortedBy {
                it.label.lowercase(Locale.getDefault())
            }
            SortMode.RECENT -> filtered.sortedByDescending { it.lastUpdateTime }
            SortMode.OLDEST -> filtered.sortedBy { it.firstInstallTime }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 96.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = 16.dp, bottom = 16.dp
            )
        ) {
            item {
                ScreenTopBar(stringResource(R.string.tool_uninstaller), onBack)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.uninstaller_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                ToolSearchField(query) { query = it }
                if (!usageAccess) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = stringResource(
                                    R.string.uninstaller_usage_hint
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = {
                                try {
                                    context.startActivity(
                                        Intent(
                                            Settings
                                                .ACTION_USAGE_ACCESS_SETTINGS
                                        )
                                    )
                                } catch (e: Exception) {
                                    AppMessages.show(
                                        context.getString(
                                            R.string.uninstaller_usage_failed
                                        )
                                    )
                                }
                            }) {
                                Text(
                                    stringResource(
                                        R.string.uninstaller_usage_button
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SortMode.entries.toList(), key = { it.name }) { mode ->
                        FilterChip(
                            selected = sort == mode,
                            onClick = {
                                sortName = mode.name
                            },
                            label = {
                                Text(
                                    stringResource(
                                        when (mode) {
                                            SortMode.LARGEST ->
                                                R.string.sorter_largest
                                            SortMode.SMALLEST ->
                                                R.string.sorter_smallest
                                            SortMode.NAME -> R.string.sort_name
                                            SortMode.RECENT ->
                                                R.string.sorter_recent
                                            SortMode.OLDEST ->
                                                R.string.sorter_oldest
                                        }
                                    )
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (visible == null) {
                item { ToolLoadingOrEmpty(loading = true) }
            } else if (visible.isEmpty()) {
                item { ToolLoadingOrEmpty(loading = false) }
            } else {
                items(visible, key = { it.packageName }, contentType = { "installedApp" }) { app ->
                    val checked = app.packageName in selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !running) {
                                selected = if (checked) {
                                    selected - app.packageName
                                } else {
                                    selected + app.packageName
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DeviceAppIcon(app.packageName)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = when (sort) {
                                    SortMode.RECENT ->
                                        formatDate(app.lastUpdateTime)
                                    SortMode.OLDEST ->
                                        formatDate(app.firstInstallTime)
                                    else -> formatBytes(app.displaySizeBytes)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            if (sort == SortMode.RECENT ||
                                sort == SortMode.OLDEST
                            ) {
                                Text(
                                    text = formatBytes(app.displaySizeBytes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme
                                        .onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                if (!running) {
                                    selected = if (isChecked) {
                                        selected + app.packageName
                                    } else {
                                        selected - app.packageName
                                    }
                                }
                            },
                            enabled = !running
                        )
                    }
                }
            }
        }

        // Bottom action area: progress while running, start button else.
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (running) {
                    val doneCount = total - queue.size
                    Text(
                        text = stringResource(
                            R.string.uninstaller_progress,
                            doneCount + 1,
                            total,
                            current?.label ?: ""
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (total == 0) 0f else doneCount.toFloat() / total
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            // Stop after the current system dialog:
                            // drop everything still queued behind it.
                            queue = queue.take(1)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.uninstaller_stop))
                    }
                } else {
                    Text(
                        text = stringResource(
                            R.string.uninstaller_selected, selected.size
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val chosen = allApps.orEmpty()
                                .filter { it.packageName in selected }
                            if (chosen.isEmpty()) {
                                AppMessages.show(
                                    context.getString(R.string.uninstaller_none)
                                )
                            } else {
                                total = chosen.size
                                removed = 0
                                skipped = 0
                                launchNext(chosen)
                            }
                        },
                        enabled = selected.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.uninstaller_start))
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* 5. Wi-Fi QR Scanner                                                 */
/* ------------------------------------------------------------------ */

/** Parsed Wi-Fi QR payload (WIFI:T:WPA;S:ssid;P:password;H:true;;). */
private data class WifiQr(
    val ssid: String,
    val security: String,
    val password: String,
    val hidden: Boolean
) {
    val isOpen: Boolean
        get() = security.equals("nopass", ignoreCase = true) ||
            security.isBlank() || password.isEmpty()
}

/**
 * Parses the standard Wi-Fi QR format. Fields are `key:value` pairs
 * separated by semicolons; `; , : " \` inside values are escaped with
 * a backslash. Returns null when the text is not a Wi-Fi payload.
 */
private fun parseWifiQr(text: String): WifiQr? {
    val trimmed = text.trim()
    if (!trimmed.startsWith("WIFI:", ignoreCase = true)) return null
    val body = trimmed.substring(5)

    // Split into fields on unescaped semicolons, keeping escapes for
    // the value unescaping below.
    val fields = mutableListOf<String>()
    val current = StringBuilder()
    var i = 0
    while (i < body.length) {
        val c = body[i]
        if (c == '\\' && i + 1 < body.length) {
            current.append(c).append(body[i + 1])
            i += 2
        } else if (c == ';') {
            fields.add(current.toString())
            current.clear()
            i++
        } else {
            current.append(c)
            i++
        }
    }
    if (current.isNotEmpty()) fields.add(current.toString())

    fun unescape(value: String): String {
        val out = StringBuilder()
        var j = 0
        while (j < value.length) {
            if (value[j] == '\\' && j + 1 < value.length) {
                out.append(value[j + 1])
                j += 2
            } else {
                out.append(value[j])
                j++
            }
        }
        return out.toString()
    }

    var ssid = ""
    var security = ""
    var password = ""
    var hidden = false
    for (field in fields) {
        if (field.isEmpty()) continue
        // Key is up to the first unescaped colon.
        var colon = -1
        var k = 0
        while (k < field.length) {
            if (field[k] == '\\') {
                k += 2
                continue
            }
            if (field[k] == ':') {
                colon = k
                break
            }
            k++
        }
        if (colon <= 0) continue
        val key = field.substring(0, colon).uppercase(Locale.ROOT)
        val value = unescape(field.substring(colon + 1))
        when (key) {
            "S" -> ssid = value
            "T" -> security = value
            "P" -> password = value
            "H" -> hidden = value.equals("true", ignoreCase = true)
        }
    }
    if (ssid.isEmpty()) return null
    return WifiQr(ssid, security, password, hidden)
}

/** Loads a bitmap from [uri], downscaled and EXIF-rotated. */
private fun loadBitmapForScan(context: Context, uri: Uri): Bitmap? {
    // Read the bytes once and decode everything from memory.
    // Opening the content stream repeatedly (bounds, bitmap, EXIF)
    // is fragile with some gallery providers (MIUI included): a
    // later open can return a different/empty stream and the whole
    // scan silently becomes "not found".
    val bytes = try {
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
    } catch (e: Exception) {
        Log.w("WifiQr", "openInputStream failed: ${e.javaClass.simpleName}")
        null
    } ?: return null
    if (bytes.isEmpty()) return null

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        Log.w("WifiQr", "bounds decode failed")
        return null
    }

    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1280) {
        sample *= 2
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    var bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        ?: return null

    // getPixels() throws on HARDWARE bitmaps; force a software copy.
    if (bitmap.config != Bitmap.Config.ARGB_8888) {
        bitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false) ?: return null
    }

    // Camera/gallery photos often store rotation only in EXIF.
    val rotation = try {
        when (ExifInterface(bytes.inputStream()).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    } catch (e: Exception) {
        0f
    }
    if (rotation != 0f) {
        val matrix = Matrix().apply { postRotate(rotation) }
        bitmap = Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
        )
        if (bitmap.config != Bitmap.Config.ARGB_8888) {
            bitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false) ?: return null
        }
    }
    return bitmap
}

/**
 * Decodes a QR code from [bitmap] with ZXing; null when none found.
 *
 * One attempt is not enough in the real world: a photo of a screen
 * (moiré/glare), a screenshot, and a gallery image all behave
 * differently, and ZXing is sensitive to scale and binarization.
 * So try a bounded set of variants before giving up: the bitmap
 * as-is, downscaled copies, center crops (the QR is usually in
 * the middle), both binarizers, and inverted luminance. A fresh
 * reader is used per attempt (a reused MultiFormatReader carries
 * state between decodes), and QRCodeReader is tried directly too.
 */
private fun decodeQr(bitmap: Bitmap): String? {
    val hints: Map<DecodeHintType, Any> = mapOf(
        DecodeHintType.TRY_HARDER to true,
        DecodeHintType.ALSO_INVERTED to true,
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE)
    )

    fun attempt(bmp: Bitmap): String? {
        val pixels = IntArray(bmp.width * bmp.height)
        try {
            bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
        } catch (e: Exception) {
            Log.w("WifiQr", "getPixels failed: ${e.javaClass.simpleName}")
            return null
        }
        val source = RGBLuminanceSource(bmp.width, bmp.height, pixels)
        val binaries = listOf(
            BinaryBitmap(HybridBinarizer(source)),
            BinaryBitmap(GlobalHistogramBinarizer(source)),
            BinaryBitmap(HybridBinarizer(source.invert()))
        )
        for (binary in binaries) {
            try {
                return QRCodeReader().decode(binary, hints).text
            } catch (e: Exception) {
                // Try the next reader/binarization.
            }
            try {
                return MultiFormatReader().decode(binary, hints).text
            } catch (e: Exception) {
                // Try the next binarization.
            }
        }
        return null
    }

    fun scaled(bmp: Bitmap, factor: Float): Bitmap? {
        val w = (bmp.width * factor).toInt()
        val h = (bmp.height * factor).toInt()
        if (w < 200 || h < 200) return null
        return Bitmap.createScaledBitmap(bmp, w, h, true)
    }

    fun centerCrop(bmp: Bitmap, fraction: Float): Bitmap? {
        val side = (minOf(bmp.width, bmp.height) * fraction).toInt()
        if (side < 200) return null
        val x = (bmp.width - side) / 2
        val y = (bmp.height - side) / 2
        return Bitmap.createBitmap(bmp, x, y, side, side)
    }

    val variants = mutableListOf<Bitmap>()
    variants += bitmap
    scaled(bitmap, 0.5f)?.let { variants += it }
    centerCrop(bitmap, 0.7f)?.let { crop ->
        variants += crop
        scaled(crop, 0.5f)?.let { variants += it }
    }
    scaled(bitmap, 0.25f)?.let { variants += it }
    centerCrop(bitmap, 0.5f)?.let { variants += it }

    for (variant in variants) {
        attempt(variant)?.let { return it }
    }
    // Last resort: sideways photos. ZXing is mostly
    // rotation-tolerant, but a rotated retry is cheap.
    val base = scaled(bitmap, 0.5f) ?: bitmap
    var rotated = base
    repeat(3) {
        val matrix = Matrix().apply { postRotate(90f) }
        rotated = Bitmap.createBitmap(
            rotated, 0, 0, rotated.width, rotated.height, matrix, true
        )
        attempt(rotated)?.let { return it }
    }
    Log.w("WifiQr", "no QR found in ${bitmap.width}x${bitmap.height} image")
    return null
}

@Composable
private fun WifiQrScannerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var decoding by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    var notFound by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }

    fun decode(uri: Uri) {
        decoding = true
        notFound = false
        result = null
        showPassword = false
        scope.launch {
            val text = withContext(Dispatchers.Default) {
                try {
                    loadBitmapForScan(context, uri)?.let { decodeQr(it) }
                } catch (e: Exception) {
                    null
                }
            }
            decoding = false
            if (text.isNullOrBlank()) {
                notFound = true
            } else {
                UiSounds.done()
                result = text
            }
        }
    }

    // Full-resolution photo via the system camera app, so no CAMERA
    // permission is needed and the QR stays sharp enough to decode.
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = cameraUri
        if (success && uri != null) decode(uri)
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) decode(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 104.dp)
    ) {
        ScreenTopBar(stringResource(R.string.tool_wifi_qr), onBack)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.wifi_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(18.dp))

        if (decoding) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.wifi_decoding),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        if (notFound) {
            Text(
                text = stringResource(R.string.wifi_not_found),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        val scanned = result
        if (scanned != null) {
            val wifi = remember(scanned) { parseWifiQr(scanned) }
            if (wifi != null) {
                GroupCard(titleRes = R.string.tool_wifi_qr) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        WifiInfoRow(
                            icon = Icons.Filled.Wifi,
                            label = stringResource(R.string.wifi_network),
                            value = wifi.ssid
                        )
                        WifiInfoRow(
                            icon = Icons.Filled.QrCodeScanner,
                            label = stringResource(R.string.wifi_security),
                            value = if (wifi.isOpen) {
                                stringResource(R.string.wifi_open_network)
                            } else {
                                wifi.security.uppercase(Locale.ROOT)
                            }
                        )
                        if (!wifi.isOpen) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.wifi_password),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (showPassword) {
                                            wifi.password
                                        } else {
                                            "•".repeat(
                                                wifi.password.length.coerceIn(4, 24)
                                            )
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) {
                                            Icons.Filled.VisibilityOff
                                        } else {
                                            Icons.Filled.Visibility
                                        },
                                        contentDescription = stringResource(
                                            if (showPassword) {
                                                R.string.wifi_hide_password
                                            } else {
                                                R.string.wifi_show_password
                                            }
                                        )
                                    )
                                }
                            }
                        }
                        if (wifi.hidden) {
                            Text(
                                text = stringResource(R.string.wifi_hidden),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (!wifi.isOpen) {
                    Button(
                        onClick = {
                            copyToClipboard(
                                context,
                                context.getString(R.string.wifi_password),
                                wifi.password
                            )
                            AppMessages.show(
                                context.getString(R.string.wifi_password_copied)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.wifi_copy_password))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
                OutlinedButton(
                    onClick = {
                        val all = buildString {
                            append(context.getString(R.string.wifi_network))
                            append(": ").append(wifi.ssid)
                            append('\n')
                            append(context.getString(R.string.wifi_security))
                            append(": ")
                            append(
                                if (wifi.isOpen) {
                                    context.getString(R.string.wifi_open_network)
                                } else {
                                    wifi.security.uppercase(Locale.ROOT)
                                }
                            )
                            if (!wifi.isOpen) {
                                append('\n')
                                append(context.getString(R.string.wifi_password))
                                append(": ").append(wifi.password)
                            }
                        }
                        copyToClipboard(context, wifi.ssid, all)
                        AppMessages.show(context.getString(R.string.wifi_copied))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.wifi_copy_all))
                }
            } else {
                Text(
                    text = stringResource(R.string.wifi_not_wifi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = scanned,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        copyToClipboard(context, "QR", scanned)
                        AppMessages.show(context.getString(R.string.wifi_copied))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.wifi_copy_text))
                }
                if (scanned.startsWith("http://", ignoreCase = true) ||
                    scanned.startsWith("https://", ignoreCase = true)
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(scanned))
                                )
                            } catch (e: Exception) {
                                AppMessages.show(scanned)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.wifi_open_link))
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    result = null
                    notFound = false
                    showPassword = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.wifi_scan_again))
            }
        } else {
            Button(
                onClick = {
                    try {
                        val dir = File(context.cacheDir, "shared")
                            .apply { mkdirs() }
                        val photo = File(dir, "wifi-scan.jpg")
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            photo
                        )
                        cameraUri = uri
                        cameraLauncher.launch(uri)
                    } catch (e: Exception) {
                        AppMessages.show(
                            context.getString(R.string.wifi_camera_unavailable)
                        )
                    }
                },
                enabled = !decoding,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.wifi_scan_camera))
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                },
                enabled = !decoding,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.wifi_scan_gallery))
            }
        }
    }
}

@Composable
private fun WifiInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
