package app.ravestore

import android.Manifest
import kotlin.random.Random
import kotlin.math.sin
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.runtime.snapshotFlow
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Snackbar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.History
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/*
 * Rave identity: AMOLED pure black with very dark grey surfaces,
 * thin borders and tone differences instead of shadows; selectable
 * accent color (neutral grey by default).
 */
private val RaveBadgeGreen = Color(0xFF9BE15D)

private fun raveColorScheme(settings: UserSettings): ColorScheme {
    val accent = settings.accent
    if (settings.themePreset == ThemePreset.LIGHT) {
        return lightColorScheme(
            primary = accent.color, onPrimary = accent.onColor,
            secondary = accent.color, onSecondary = accent.onColor,
            tertiary = Color(0xFF3E7C1F), onTertiary = Color.White,
            background = Color(0xFFF1F2F4), onBackground = Color(0xFF14161A),
            surface = Color.White, onSurface = Color(0xFF14161A),
            surfaceVariant = Color(0xFFE4E6EA), onSurfaceVariant = Color(0xFF4C5158),
            outline = Color(0xFFC6CAD1)
        )
    }
    // background, surface, surfaceVariant, outline, onSurfaceVariant
    val palette = when (settings.themePreset) {
        ThemePreset.AMOLED -> listOf(
            Color.Black, Color(0xFF0D0E10), Color(0xFF17191D),
            Color(0xFF26292F), Color(0xFFB0B5BF)
        )
        ThemePreset.GRAPHITE -> listOf(
            Color(0xFF141518), Color(0xFF1D1F23), Color(0xFF282B31),
            Color(0xFF3A3E46), Color(0xFFB8BDC7)
        )
        ThemePreset.MIDNIGHT -> listOf(
            Color(0xFF050A18), Color(0xFF0B1428), Color(0xFF14213E),
            Color(0xFF24365C), Color(0xFFA9BCDD)
        )
        ThemePreset.DEEP_PURPLE -> listOf(
            Color(0xFF12061F), Color(0xFF1D0B33), Color(0xFF2A1450),
            Color(0xFF42256E), Color(0xFFC4AEE8)
        )
        ThemePreset.FOREST -> listOf(
            Color(0xFF04140C), Color(0xFF0A2115), Color(0xFF123322),
            Color(0xFF1F4D36), Color(0xFFA8D8BC)
        )
        ThemePreset.LIGHT -> error("handled above")
    }
    return darkColorScheme(
        primary = accent.color, onPrimary = accent.onColor,
        secondary = accent.color, onSecondary = accent.onColor,
        tertiary = RaveBadgeGreen, onTertiary = Color(0xFF1E3305),
        background = palette[0], onBackground = Color(0xFFF2F3F5),
        surface = palette[1], onSurface = Color(0xFFF2F3F5),
        surfaceVariant = palette[2], onSurfaceVariant = palette[4],
        outline = palette[3]
    )
}

// Muted palette for letter avatars (not for painting cards)
private val AvatarPalette = listOf(
    Color(0xFF14555A), Color(0xFF5E2B33), Color(0xFF2E3A67), Color(0xFF4A2E5E),
    Color(0xFF1F4D3A), Color(0xFF5E4520), Color(0xFF274156), Color(0xFF55284F)
)

private fun colorFor(key: String): Color {
    val index = (key.hashCode() and 0x7fffffff) % AvatarPalette.size
    return AvatarPalette[index]
}

/** Slight shrink effect when pressed. */
@Composable
private fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = tween(90),
        label = "pressScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Halftone dot-grid background on pure black, like the reference
 * video: a dense grid of tiny white dots with soft dark/light
 * waves sweeping through them. Brightness comes from three moving
 * sine waves whose speeds are multiples of one base phase, so the
 * animation loops seamlessly every ~18 seconds. Dots are batched
 * into a few alpha buckets and drawn with drawPoints at ~25 fps.
 */
@Composable
private fun DotFieldBackground(accent: Color) {
    var phase by remember { mutableStateOf(0f) }
    // Frame-clock loop: aligned to vsync and automatically paused
    // while the app is backgrounded (no frames are produced then),
    // unlike a delay() loop which kept ticking off-screen.
    LaunchedEffect(Unit) {
        var lastFrame = withFrameMillis { it }
        var lastStep = lastFrame
        while (true) {
            withFrameMillis { frame ->
                // ~25 fps is plenty for the slow waves.
                if (frame - lastStep >= 40L) {
                    phase = (phase + (frame - lastFrame) / 1000f * 0.35f) %
                        6.2831855f
                    lastStep = frame
                }
                lastFrame = frame
            }
        }
    }
    // Grid geometry + wave coefficients, computed once per size
    // instead of re-deriving them for every dot on every frame.
    val grid = remember { DotGrid() }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = phase
        grid.ensure(size.width, size.height)
        val buckets = grid.buckets
        for (bucket in buckets) bucket.clear()
        val xs = grid.xs
        val ys = grid.ys
        val waveA = grid.waveA
        val waveB = grid.waveB
        val waveC = grid.waveC
        for (i in xs.indices) {
            val wave = sin(waveA[i] - 2f * p) +
                sin(waveB[i] - 3f * p) +
                sin(waveC[i] + p)
            // wave in -3..3 -> soft brightness 0..1
            val b = (wave / 3f) * 0.5f + 0.5f
            val bright = b * b * (3f - 2f * b)
            if (bright > 0.06f) {
                val bucket = (bright * 6.99f).toInt().coerceIn(0, 6)
                buckets[bucket].add(Offset(xs[i], ys[i]))
            }
        }
        buckets.forEachIndexed { i, points ->
            if (points.isNotEmpty()) {
                drawPoints(
                    points = points,
                    pointMode = PointMode.Points,
                    color = Color.White.copy(alpha = 0.05f + i * 0.075f),
                    strokeWidth = 4.2f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/** Cached dot-grid geometry for [DotFieldBackground]. */
private class DotGrid {
    var xs = FloatArray(0)
        private set
    var ys = FloatArray(0)
        private set
    var waveA = FloatArray(0)
        private set
    var waveB = FloatArray(0)
        private set
    var waveC = FloatArray(0)
        private set
    // Reused every frame; cleared before refilling.
    val buckets: Array<ArrayList<Offset>> = Array(7) { ArrayList() }
    private var cachedWidth = -1f
    private var cachedHeight = -1f

    fun ensure(width: Float, height: Float) {
        if (width == cachedWidth && height == cachedHeight) return
        cachedWidth = width
        cachedHeight = height
        val spacing = 26f
        val cols = (width / spacing).toInt() + 1
        val rows = (height / spacing).toInt() + 1
        val count = cols * rows
        xs = FloatArray(count)
        ys = FloatArray(count)
        waveA = FloatArray(count)
        waveB = FloatArray(count)
        waveC = FloatArray(count)
        var i = 0
        var y = spacing / 2f
        while (y < height) {
            var x = spacing / 2f
            while (x < width) {
                xs[i] = x
                ys[i] = y
                waveA[i] = x * 0.006f + y * 0.004f
                waveB[i] = y * 0.009f
                waveC[i] = (x - y) * 0.005f
                i++
                x += spacing
            }
            y += spacing
        }
        if (i < count) {
            xs = xs.copyOf(i)
            ys = ys.copyOf(i)
            waveA = waveA.copyOf(i)
            waveB = waveB.copyOf(i)
            waveC = waveC.copyOf(i)
        }
    }
}


class MainActivity : ComponentActivity() {

    // Apply the chosen UI language to every resource lookup.
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Content (and the dot background) runs behind the system
        // bars and the floating tab pill: no opaque strips.
        enableEdgeToEdge()
        UiSounds.init(applicationContext)
        setContent {
            val context = LocalContext.current
            var settings by remember { mutableStateOf(SettingsStore.load(context)) }
            LaunchedEffect(settings.soundEnabled) {
                UiSounds.enabled = settings.soundEnabled
            }
            fun updateSettings(new: UserSettings) {
                settings = new
                SettingsStore.save(context, new)
            }
            fun changeLanguage(tag: String) {
                // Save first, then recreate so attachBaseContext picks
                // the new language up. Navigation state is saveable,
                // so the user stays where they were.
                updateSettings(settings.copy(language = tag))
                recreate()
            }
            MaterialTheme(colorScheme = raveColorScheme(settings)) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                  Box(modifier = Modifier.fillMaxSize()) {
                    if (settings.themePreset.isDark && settings.animatedBackground) {
                        DotFieldBackground(accent = settings.accent.color)
                    }
                    AnimatedContent(
                        targetState = settings.onboardingDone,
                        transitionSpec = {
                            (fadeIn(tween(320)) + scaleIn(tween(320), initialScale = 0.98f))
                                .togetherWith(fadeOut(tween(220)))
                        },
                        label = "onboarding"
                    ) { done ->
                        if (done) {
                            RaveStoreApp(
                                settings = settings,
                                onSettingsChange = ::updateSettings,
                                onLanguageChange = ::changeLanguage
                            )
                        } else {
                            OnboardingScreen(
                                initial = settings,
                                onLanguageChange = ::changeLanguage,
                                onPreview = { preview ->
                                    // Preview theme choices instantly, but
                                    // do not set the done flag until setup
                                    // is finished.
                                    settings = preview.copy(onboardingDone = false)
                                },
                                onFinish = { finished ->
                                    // Fresh install: mark this version's
                                    // What's New notes as seen, so the
                                    // dialog only appears after a real
                                    // update (RaveStoreApp first composes
                                    // right after onboarding finishes).
                                    try {
                                        @Suppress("DEPRECATION")
                                        val currentCode = context.packageManager
                                            .getPackageInfo(context.packageName, 0)
                                            .versionCode
                                        SettingsStore.saveLastSeenVersionCode(
                                            context, currentCode
                                        )
                                    } catch (e: Exception) {
                                        // Never block setup over release notes.
                                    }
                                    updateSettings(finished.copy(onboardingDone = true))
                                }
                            )
                        }
                    }
                  }
                }
            }
        }
    }
}

private enum class Tab(val labelRes: Int, val icon: ImageVector) {
    DISCOVER(R.string.tab_discover, Icons.Filled.Explore),
    SEARCH(R.string.tab_search, Icons.Filled.Search),
    MY_APPS(R.string.tab_my_apps, Icons.Filled.Apps),
    OTHER(R.string.tab_other, Icons.Filled.MoreHoriz)
}

private sealed interface Route {
    data class TabRoute(val tab: Tab) : Route
    data class Detail(val app: CatalogApp) : Route
    data object AddRepo : Route
    data object Settings : Route
    data object Downloads : Route
    data object Favorites : Route
    data class CollectionRoute(val collection: Collection) : Route
}

/** Curated collections built from catalog categories. */
private enum class Collection(
    val titleRes: Int,
    val descRes: Int,
    val icon: ImageVector,
    val categories: Set<String>
) {
    PRIVACY(
        R.string.collection_privacy, R.string.collection_privacy_desc,
        Icons.Filled.Shield, setOf("Güvenlik", "İletişim")
    ),
    MEDIA(
        R.string.collection_media, R.string.collection_media_desc,
        Icons.Filled.Movie, setOf("Medya", "Haber", "Oyun")
    ),
    PRODUCTIVITY(
        R.string.collection_productivity, R.string.collection_productivity_desc,
        Icons.Filled.WorkspacePremium,
        setOf("Araçlar", "Dosya", "Klavye", "Eğitim")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RaveStoreApp(
    settings: UserSettings,
    onSettingsChange: (UserSettings) -> Unit,
    onLanguageChange: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Saveable so a language change (activity recreate) keeps the
    // user on the same screen.
    var tabName by rememberSaveable { mutableStateOf(Tab.DISCOVER.name) }
    val tab = Tab.valueOf(tabName)
    var detailAppId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddRepo by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showDownloads by rememberSaveable { mutableStateOf(false) }
    var showFavorites by rememberSaveable { mutableStateOf(false) }
    var searchFocusSignal by remember { mutableStateOf(0) }
    var collectionName by rememberSaveable { mutableStateOf<String?>(null) }
    val collection = Collection.entries.firstOrNull { it.name == collectionName }

    LaunchedEffect(Unit) { DownloadManager.init(context) }

    // Self-update: check our own repo's latest release once per
    // launch (web path, no API quota) and offer the download.
    var selfUpdate by remember { mutableStateOf<ReleaseInfo?>(null) }
    LaunchedEffect(Unit) {
        try {
            val current = context.packageManager
                .getPackageInfo(context.packageName, 0).versionName ?: ""
            val latest = withContext(Dispatchers.IO) {
                GitHubApi.fetchLatestRelease("RaveSol", "Rave-Store")
            }
            if (Versions.isNewer(current, latest.tag)) {
                selfUpdate = latest
            }
        } catch (e: Exception) {
            // No release yet or offline: stay quiet.
        }
    }
    selfUpdate?.let { update ->
        AlertDialog(
            onDismissRequest = { selfUpdate = null },
            title = { Text(stringResource(R.string.self_update_title)) },
            text = {
                Text(stringResource(R.string.self_update_text, update.tag))
            },
            confirmButton = {
                TextButton(onClick = {
                    DownloadManager.enqueue(
                        context,
                        CatalogApp(
                            name = "Rave Store",
                            owner = "RaveSol",
                            repo = "Rave-Store",
                            category = "Araçlar",
                            description = "",
                            packageName = context.packageName
                        ),
                        update
                    )
                    selfUpdate = null
                }) { Text(stringResource(R.string.self_update_now)) }
            },
            dismissButton = {
                TextButton(onClick = { selfUpdate = null }) {
                    Text(stringResource(R.string.self_update_later))
                }
            }
        )
    }
    // What's New: after an update, show the notes for every version
    // since the one the user last saw. Fresh installs skip it.
    var whatsNew by remember { mutableStateOf<List<ReleaseNotes>>(emptyList()) }
    var whatsNewVersionCode by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            @Suppress("DEPRECATION")
            val currentCode = info.versionCode
            val lastSeen = SettingsStore.loadLastSeenVersionCode(context)
            if (currentCode > lastSeen) {
                if (settings.onboardingDone) {
                    val notes = WhatsNew.forUpdate(lastSeen, currentCode)
                    if (notes.isEmpty()) {
                        // No notes written for this version: record it
                        // as seen instead of re-checking every launch.
                        SettingsStore.saveLastSeenVersionCode(context, currentCode)
                    } else {
                        whatsNew = notes
                        whatsNewVersionCode = currentCode
                    }
                } else {
                    SettingsStore.saveLastSeenVersionCode(context, currentCode)
                }
            }
        } catch (e: Exception) {
            // Never block startup over release notes.
        }
    }
    if (whatsNew.isNotEmpty()) {
        val dismissWhatsNew = {
            SettingsStore.saveLastSeenVersionCode(context, whatsNewVersionCode)
            whatsNew = emptyList()
        }
        AlertDialog(
            onDismissRequest = dismissWhatsNew,
            title = { Text(stringResource(R.string.whats_new_title)) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    whatsNew.forEach { notes ->
                        Text(
                            text = "v" + notes.versionName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (notes.newItems.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.whats_new_new),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            notes.newItems.forEach { item ->
                                Text(text = "•  " + item, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (notes.fixItems.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.whats_new_fixes),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            notes.fixItems.forEach { item ->
                                Text(text = "•  " + item, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = dismissWhatsNew) {
                    Text(stringResource(R.string.whats_new_ok))
                }
            }
        )
    }
    InstallGateHost()
    var searchCategory by rememberSaveable { mutableStateOf("Tümü") }
    var catalogVersion by remember { mutableStateOf(0) }

    // Catalog: parsed once per process (CatalogStore caches it) and
    // loaded off the main thread; the cached copy is used instantly
    // on activity recreate.
    var apps by remember {
        mutableStateOf(CatalogStore.cachedAll() ?: emptyList())
    }
    LaunchedEffect(catalogVersion) {
        apps = withContext(Dispatchers.IO) {
            try {
                CatalogStore.loadAll(context)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    // A GitHub search result that is not in the catalog yet; the
    // detail page works for it exactly like a catalog app.
    var detailOverride by remember { mutableStateOf<CatalogApp?>(null) }
    val detailApp = apps.firstOrNull { it.id == detailAppId }
        ?: detailOverride?.takeIf { it.id == detailAppId }
    fun openDetail(app: CatalogApp?) {
        detailOverride = if (app != null && apps.none { it.id == app.id }) {
            app
        } else {
            null
        }
        detailAppId = app?.id
    }

    /** Adds the open search result to the tracked (added) repos. */
    fun trackDetail() {
        val app = detailApp ?: return
        CatalogStore.addCustom(context, app.copy(category = "Eklediklerim"))
        catalogVersion++
        UiSounds.tap()
        AppMessages.show(context.getString(R.string.track_done_msg, app.name))
    }

    fun toggleFavorite(app: CatalogApp) {
        // Favoriting a search result also tracks it, so it shows up
        // in the favorites list like any catalog app.
        if (app.id !in settings.favorites && apps.none { it.id == app.id }) {
            CatalogStore.addCustom(context, app.copy(category = "Eklediklerim"))
            catalogVersion++
        }
        val favorites = settings.favorites
        val adding = app.id !in favorites
        onSettingsChange(
            settings.copy(
                favorites = if (adding) {
                    favorites + app.id
                } else {
                    favorites - app.id
                }
            )
        )
        if (adding) UiSounds.favorite() else UiSounds.tap()
        AppMessages.show(
            context.getString(
                if (adding) {
                    R.string.favorite_added_msg
                } else {
                    R.string.favorite_removed_msg
                },
                app.name
            )
        )
    }

    // Installed versions: queried once per catalog change on IO.
    // (This used to run 38 PackageManager IPC calls on the main
    // thread on every tab switch, because `tab` was a remember key.)
    var installedRefresh by remember { mutableStateOf(0) }
    var installedApps by remember {
        mutableStateOf<List<Pair<CatalogApp, String>>>(emptyList())
    }
    LaunchedEffect(apps, installedRefresh) {
        if (apps.isEmpty()) return@LaunchedEffect
        installedApps = withContext(Dispatchers.IO) {
            apps.mapNotNull { app ->
                Installer.installedVersion(context, app.packageName)
                    ?.let { app to it }
            }
        }
    }
    val installedIds = remember(installedApps) {
        installedApps.map { it.first.id }.toSet()
    }

    fun closeDetail() {
        openDetail(null)
        // An install may have happened on the detail page.
        installedRefresh++
    }

    val updateResults = remember { mutableStateMapOf<String, ReleaseInfo>() }
    var checkingUpdates by remember { mutableStateOf(false) }
    var checkError by remember { mutableStateOf<String?>(null) }

    // Update checks only ever target installed apps (which includes
    // tracked/favorited ones that are installed) — never the whole
    // catalog. Cached releases make repeat checks free; a manual
    // check revalidates with ETags instead of burning the budget.
    fun checkUpdates(
        targets: List<Pair<CatalogApp, String>>,
        forceRefresh: Boolean = false
    ) {
        if (checkingUpdates || targets.isEmpty()) return
        checkingUpdates = true
        checkError = null
        scope.launch {
            // Parallel (max 4 at a time) on IO, results published in
            // one batch at the end so the UI recomposes once, not
            // once per app. Nothing here blocks tab switching.
            val semaphore = Semaphore(4)
            val fetched = targets.map { (app, _) ->
                async(Dispatchers.IO) {
                    semaphore.withPermit {
                        try {
                            (app.id to GitHubApi.fetchLatestRelease(
                                app.owner, app.repo,
                                forceRefresh = forceRefresh
                            )) to null
                        } catch (e: Exception) {
                            null to e
                        }
                    }
                }
            }.awaitAll()
            val results = fetched.mapNotNull { it.first }.toMap()
            val errors = fetched.mapNotNull { it.second }
            updateResults.putAll(results)
            if (errors.isNotEmpty()) {
                // Only blame the GitHub limit for failures that
                // actually are rate-limit failures. Anything else
                // (network, no suitable APK in the latest release,
                // ...) gets the generic note, even when a future
                // reset time happens to be known.
                val rateLimitFailures = errors.count {
                    GitHubApi.isRateLimitFailure(it)
                }
                val otherFailures = errors.size - rateLimitFailures
                val notes = mutableListOf<String>()
                if (rateLimitFailures > 0) {
                    val resetText = GitHubApi.rateResetTimeText()
                    notes += if (resetText != null) {
                        context.resources.getQuantityString(
                            R.plurals.check_waiting_count,
                            rateLimitFailures, rateLimitFailures, resetText
                        )
                    } else {
                        context.resources.getQuantityString(
                            R.plurals.check_failed_count,
                            rateLimitFailures, rateLimitFailures
                        )
                    }
                }
                if (otherFailures > 0) {
                    notes += context.resources.getQuantityString(
                        R.plurals.check_failed_count,
                        otherFailures, otherFailures
                    )
                }
                checkError = notes.joinToString("\n")
            }
            checkingUpdates = false
            // Persist only the timestamp; a full settings save here
            // used to recompose the entire app.
            SettingsStore.saveLastUpdateCheck(
                context, System.currentTimeMillis()
            )
        }
    }

    // Automatic update check, per the frequency preference:
    // every startup, once a day, or never (manual only). Delayed a
    // moment so the first frames and tab switches stay smooth.
    var autoChecked by remember { mutableStateOf(false) }
    LaunchedEffect(installedApps.isNotEmpty(), settings.updateFrequency) {
        val due = when (settings.updateFrequency) {
            UpdateFrequency.STARTUP -> true
            UpdateFrequency.DAILY ->
                System.currentTimeMillis() - settings.lastUpdateCheckAt >
                    24L * 60 * 60 * 1000
            UpdateFrequency.OFF -> false
        }
        if (due && installedApps.isNotEmpty() && !autoChecked) {
            autoChecked = true
            delay(1200)
            checkUpdates(installedApps)
        }
    }

    // derivedStateOf: recomputed only when installed apps or the
    // results map actually change, not on every recomposition.
    val updateIds by remember {
        derivedStateOf {
            installedApps.filter { (app, version) ->
                val r = updateResults[app.id]
                r != null && Installer.hasUpdate(version, r.tag)
            }.map { it.first.id }.toSet()
        }
    }
    val updateCount = updateIds.size

    val route: Route = when {
        detailApp != null -> Route.Detail(detailApp)
        showAddRepo -> Route.AddRepo
        showDownloads -> Route.Downloads
        showFavorites -> Route.Favorites
        collection != null -> Route.CollectionRoute(collection)
        showSettings -> Route.Settings
        else -> Route.TabRoute(tab)
    }

    fun closeSubScreens() {
        openDetail(null)
        showAddRepo = false
        showSettings = false
        showDownloads = false
        showFavorites = false
        collectionName = null
    }

    // Tabs stay composed once visited (see the content below), so
    // switching back is instant and scroll positions survive.
    var visitedTabs by rememberSaveable { mutableStateOf(listOf(tabName)) }

    // Tab transition: the outgoing tab hides immediately and only
    // the incoming tab animates (short fade + small directional
    // slide). Crossfading both screens looked glitchy: two
    // transparent screens over the dot background meant text over
    // text, and two full-screen alpha layers cost real frames.
    // Progress lives in an Animatable read inside graphicsLayer,
    // so frames never recompose the screens; rapid taps retarget.
    var previousTabName by remember { mutableStateOf<String?>(null) }
    var tabDirection by remember { mutableStateOf(1) }
    // A fresh Animatable per tab, starting at 0 synchronously on the
    // first frame of the new tab. (Reusing one Animatable and
    // snapTo(0) in LaunchedEffect flashed the new tab fully visible
    // for a frame, then invisible, then fading in: the glitch.)
    val tabTransition = remember(tabName) {
        Animatable(if (previousTabName == null) 1f else 0f)
    }
    LaunchedEffect(tabTransition) {
        if (tabTransition.value < 1f) {
            tabTransition.animateTo(
                1f,
                tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
            previousTabName = null
        }
    }

    fun goTab(t: Tab) {
        if (t.name !in visitedTabs) visitedTabs = visitedTabs + t.name
        if (t.name != tabName) {
            tabDirection =
                if (t.ordinal > Tab.valueOf(tabName).ordinal) 1 else -1
            previousTabName = tabName
            tabName = t.name
        }
    }

    BackHandler(enabled = route !is Route.TabRoute) {
        // From a detail page opened inside a collection/downloads/
        // favorites, back returns there instead of jumping to a tab.
        if (detailApp != null &&
            (collection != null || showDownloads || showFavorites)
        ) {
            closeDetail()
        } else {
            closeSubScreens()
        }
    }

    // Feedback popup ("Link copied", "Added to favorites"…) above
    // the bottom bar.
    val snackbarHostState = remember { SnackbarHostState() }
    val appMessage by AppMessages.messages.collectAsState()
    LaunchedEffect(appMessage) {
        val message = appMessage ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(message.text)
        AppMessages.clear(message.id)
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(data.visuals.message)
                }
            }
        },
        bottomBar = {
            Column(modifier = Modifier.navigationBarsPadding()) {
                // Download mini bar + finished popup, above the tab bar
                DownloadOverlay()
                FloatingGlassTabBar(
                    selectedTab = if (route is Route.TabRoute) tab else null,
                    updateCount = updateCount,
                    onTab = { t ->
                        UiSounds.tab()
                        closeSubScreens()
                        goTab(t)
                    }
                )
            }
        }
    ) { padding ->
        val onTabRouteContent = route is Route.TabRoute
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = padding.calculateTopPadding(),
                    // Tab content scrolls behind the floating pill
                    // (lists carry extra bottom padding); sub-screens
                    // keep the inset so their bottom buttons stay clear.
                    bottom = if (onTabRouteContent) {
                        0.dp
                    } else {
                        padding.calculateBottomPadding()
                    }
                )
        ) {
            // Keep-alive tabs: each tab is composed the first time it
            // is opened and then kept in the composition (hidden
            // ones are transparent, below the selected one, and out
            // of the semantics tree). Switching tabs therefore never
            // recomposes a screen from scratch.
            val onTabRoute = route is Route.TabRoute
            Tab.entries.filter { it.name in visitedTabs }.forEach { t ->
                val selected = tab == t
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(if (selected) 1f else 0f)
                        // Only the incoming tab animates: a short
                        // fade with a small directional slide, all
                        // in the layer phase (no layout, no
                        // recomposition per frame, scroll state
                        // untouched). The outgoing tab is already
                        // hidden, so there is never text over text.
                        // Hidden while a sub-screen is open so the
                        // animated background shows through it.
                        .graphicsLayer {
                            if (selected && onTabRoute) {
                                // Slide only, no alpha: fading text
                                // over the dot background shimmers.
                                val progress = tabTransition.value
                                alpha = 1f
                                translationX = tabDirection *
                                    (1f - progress) * 32.dp.toPx()
                            } else {
                                alpha = 0f
                                translationX = 0f
                            }
                        }
                        .then(
                            if (selected) {
                                Modifier
                            } else {
                                Modifier.clearAndSetSemantics { }
                            }
                        )
                ) {
                    when (t) {
                        Tab.DISCOVER -> DiscoverScreen(
                            apps = apps,
                            settings = settings,
                            updateCount = updateCount,
                            installedIds = installedIds,
                            onOpen = { openDetail(it) },
                            onToggleFavorite = { toggleFavorite(it) },
                            onSearchClick = {
                                searchFocusSignal++
                                goTab(Tab.SEARCH)
                            },
                            onFavorites = { showFavorites = true },
                            onAddRepo = { showAddRepo = true },
                            onSettings = { showSettings = true },
                            onCategory = { category ->
                                searchCategory = category
                                goTab(Tab.SEARCH)
                            },
                            onCollection = { collectionName = it.name },
                            onMyApps = { goTab(Tab.MY_APPS) }
                        )
                        Tab.SEARCH -> SearchScreen(
                            apps = apps,
                            initialCategory = searchCategory,
                            autoFocusSignal = searchFocusSignal,
                            favorites = settings.favorites,
                            installedIds = installedIds,
                            updateIds = updateIds,
                            onOpen = { openDetail(it) },
                            onToggleFavorite = { toggleFavorite(it) },
                            onAddRepo = { showAddRepo = true }
                        )
                        Tab.MY_APPS -> MyAppsScreen(
                            apps = apps,
                            favorites = settings.favorites,
                            installedApps = installedApps,
                            updateResults = updateResults,
                            checking = checkingUpdates,
                            checkError = checkError,
                            onCheck = {
                                checkUpdates(installedApps, forceRefresh = true)
                            },
                            onOpen = { openDetail(it) },
                            onToggleFavorite = { toggleFavorite(it) },
                            onDownloads = { showDownloads = true },
                            onSettings = { showSettings = true }
                        )
                        Tab.OTHER -> OtherScreen(apps = apps)
                    }
                }
            }

            // Sub-screens slide over the (still composed) tabs.
            var lastSubRoute by remember { mutableStateOf<Route?>(null) }
            if (route !is Route.TabRoute) lastSubRoute = route
            AnimatedVisibility(
                visible = route !is Route.TabRoute,
                enter = slideInVertically(tween(200)) { it / 12 } +
                    fadeIn(tween(200)),
                exit = slideOutVertically(tween(180)) { it / 12 } +
                    fadeOut(tween(150)),
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(2f)
            ) {
                when (val current = lastSubRoute) {
                    is Route.Detail -> DetailScreen(
                        app = current.app,
                        isFavorite = current.app.id in settings.favorites,
                        isTracked = apps.any { it.id == current.app.id },
                        onToggleFavorite = { toggleFavorite(current.app) },
                        onTrack = { trackDetail() },
                        onBack = { closeDetail() }
                    )
                    Route.Downloads -> DownloadsScreen(
                        onOpen = { openDetail(it) },
                        onBack = { showDownloads = false }
                    )
                    Route.Favorites -> FavoritesScreen(
                        apps = remember(apps, settings.favorites) {
                            apps.filter { it.id in settings.favorites }
                        },
                        installedIds = installedIds,
                        onOpen = { openDetail(it) },
                        onToggleFavorite = { toggleFavorite(it) },
                        onDiscover = {
                            showFavorites = false
                            goTab(Tab.DISCOVER)
                        },
                        onBack = { showFavorites = false }
                    )
                    is Route.CollectionRoute -> CollectionScreen(
                        collection = current.collection,
                        apps = remember(apps, current.collection) {
                            apps.filter {
                                it.category in current.collection.categories
                            }
                        },
                        favorites = settings.favorites,
                        installedIds = installedIds,
                        onOpen = { openDetail(it) },
                        onToggleFavorite = { toggleFavorite(it) },
                        onBack = { collectionName = null }
                    )
                    Route.AddRepo -> AddRepoScreen(
                        onBack = { showAddRepo = false },
                        onAdded = {
                            catalogVersion++
                            showAddRepo = false
                            searchCategory = "Eklediklerim"
                            goTab(Tab.SEARCH)
                        }
                    )
                    Route.Settings -> SettingsScreen(
                        settings = settings,
                        categories = apps.map { it.category }.distinct().sorted(),
                        customCount = apps.count { it.category == "Eklediklerim" },
                        onSettingsChange = onSettingsChange,
                        onLanguageChange = onLanguageChange,
                        onOpenDownloads = {
                            showSettings = false
                            showDownloads = true
                        },
                        onCatalogChanged = { catalogVersion++ },
                        onBack = { showSettings = false }
                    )
                    else -> Box(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}


/**
 * Safety gate for every install: hashes and parses the downloaded
 * file, warns clearly when its signing key differs from the
 * installed copy (the "package conflicts" case), and only then
 * launches the installer. Corrupt downloads get an error message
 * instead of the system installer.
 */
@Composable
private fun InstallGateHost() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val request by InstallFlow.requests.collectAsState()
    var mismatch by remember { mutableStateOf<ApkSafety.Inspection?>(null) }

    fun launch(inspection: ApkSafety.Inspection) {
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    ApkSafety.launchInstall(context, inspection)
                }
            } catch (e: Exception) {
                AppMessages.show(e.localizedMessage(context))
            }
        }
    }

    LaunchedEffect(request?.id) {
        val req = request ?: return@LaunchedEffect
        mismatch = null
        try {
            val inspection = withContext(Dispatchers.IO) {
                ApkSafety.inspect(context, req.file)
            }
            if (inspection.signerMismatch) {
                mismatch = inspection
            } else {
                launch(inspection)
                InstallFlow.clear(req.id)
            }
        } catch (e: Exception) {
            AppMessages.show(e.localizedMessage(context))
            InstallFlow.clear(req.id)
        }
    }

    val inspection = mismatch
    if (inspection != null) {
        AlertDialog(
            onDismissRequest = {
                mismatch = null
                request?.let { InstallFlow.clear(it.id) }
            },
            title = {
                Text(stringResource(R.string.signer_mismatch_title))
            },
            text = {
                Column {
                    Text(
                        stringResource(
                            R.string.signer_mismatch_body,
                            inspection.packageName
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        stringResource(
                            R.string.signer_installed,
                            inspection.installedSignerSha256
                                .joinToString(", ") {
                                    ApkSafety.shortHash(it)
                                }
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        stringResource(
                            R.string.signer_new,
                            inspection.signerSha256
                                .joinToString(", ") {
                                    ApkSafety.shortHash(it)
                                }
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        stringResource(
                            R.string.apk_sha256,
                            ApkSafety.shortHash(inspection.sha256)
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = {
                        try {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_DELETE,
                                    Uri.parse(
                                        "package:" +
                                            inspection.packageName
                                    )
                                )
                            )
                        } catch (e: Exception) {
                            // No uninstaller available; stay in dialog.
                        }
                    }) {
                        Text(stringResource(R.string.uninstall_old))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    mismatch = null
                    request?.let { InstallFlow.clear(it.id) }
                    launch(inspection)
                }) {
                    Text(stringResource(R.string.install_anyway))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    mismatch = null
                    request?.let { InstallFlow.clear(it.id) }
                }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

/**
 * Above the bottom bar: a thin progress bar for the active download,
 * and a popup that slides up for finished/failed downloads.
 */
@Composable
private fun DownloadOverlay() {
    val context = LocalContext.current
    val tasks by DownloadManager.tasks.collectAsState()
    val active = tasks.firstOrNull { it.isActive }
    val finished = tasks.firstOrNull { !it.isActive }

    // Soft chime when a download finishes.
    var lastDoneId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(finished?.id, finished?.status) {
        val task = finished
        if (task != null && task.status == DownloadStatus.DONE &&
            task.id != lastDoneId
        ) {
            lastDoneId = task.id
            UiSounds.done()
        }
    }

    // SHA-256 of the finished file, shown in the popup so the
    // user can verify the download; tapping copies the full hash.
    var finishedSha by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(finished?.filePath, finished?.status) {
        finishedSha = null
        val task = finished
        if (task != null && task.status == DownloadStatus.DONE &&
            task.filePath != null
        ) {
            finishedSha = try {
                withContext(Dispatchers.IO) {
                    ApkSafety.sha256(File(task.filePath))
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = finished != null,
            enter = slideInVertically(tween(320)) { it } + fadeIn(tween(320)),
            exit = slideOutVertically(tween(240)) { it } + fadeOut(tween(200))
        ) {
            val task = finished
            if (task != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(app = task.app, size = 40.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (task.status == DownloadStatus.DONE) {
                                    stringResource(
                                        R.string.download_done_title, task.app.name
                                    )
                                } else {
                                    stringResource(
                                        R.string.download_failed_title, task.app.name
                                    )
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (task.status == DownloadStatus.DONE) {
                                    stringResource(R.string.ready_to_install)
                                } else {
                                    task.error ?: stringResource(R.string.unknown_error)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sha = finishedSha
                            if (task.status == DownloadStatus.DONE &&
                                sha != null
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.apk_sha256,
                                        ApkSafety.shortHash(sha)
                                    ),
                                    style = MaterialTheme.typography
                                        .bodySmall,
                                    color = MaterialTheme.colorScheme
                                        .onSurfaceVariant,
                                    maxLines = 1,
                                    modifier = Modifier.clickable {
                                        val clipboard =
                                            context.getSystemService(
                                                Context.CLIPBOARD_SERVICE
                                            ) as ClipboardManager
                                        clipboard.setPrimaryClip(
                                            ClipData.newPlainText(
                                                "SHA-256", sha
                                            )
                                        )
                                        AppMessages.show(
                                            context.getString(
                                                R.string.sha_copied
                                            )
                                        )
                                    }
                                )
                            }
                        }
                        if (task.status == DownloadStatus.DONE) {
                            Button(
                                shape = RoundedCornerShape(16.dp),
                                onClick = {
                                    if (!Installer.canInstall(context)) {
                                        Installer.openInstallPermissionSettings(context)
                                    } else if (task.filePath != null) {
                                        InstallFlow.request(File(task.filePath))
                                        DownloadManager.dismiss(task.id)
                                    }
                                }
                            ) { Text(stringResource(R.string.action_install)) }
                        } else {
                            Button(
                                shape = RoundedCornerShape(16.dp),
                                onClick = { DownloadManager.retry(context, task.id) }
                            ) { Text(stringResource(R.string.action_retry)) }
                        }
                        IconButton(onClick = { DownloadManager.dismiss(task.id) }) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close))
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = active != null,
            enter = slideInVertically(tween(280)) { it } + fadeIn(tween(280)),
            exit = slideOutVertically(tween(220)) { it } + fadeOut(tween(180))
        ) {
            val task = active
            if (task != null) {
                val queuedCount = tasks.count { it.status == DownloadStatus.QUEUED }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                task.status == DownloadStatus.QUEUED -> stringResource(
                                    R.string.download_queued, task.app.name
                                )
                                task.progress >= 0f -> stringResource(
                                    R.string.download_progress,
                                    task.app.name,
                                    (task.progress * 100).toInt()
                                )
                                else -> stringResource(
                                    R.string.download_downloading, task.app.name
                                )
                            } + if (queuedCount > 0 && task.status == DownloadStatus.DOWNLOADING) {
                                "  " + pluralStringResource(
                                    R.plurals.queued_count, queuedCount, queuedCount
                                )
                            } else {
                                ""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { DownloadManager.cancelOrDismiss(task.id) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cancel_download),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    val animatedProgress by animateFloatAsState(
                        targetValue = if (task.progress >= 0f) task.progress else 0f,
                        animationSpec = tween(300),
                        label = "downloadProgress"
                    )
                    if (task.progress >= 0f) {
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

/**
 * App icon with a fallback chain: the catalog icon, then the repo
 * owner's GitHub avatar, then a colored letter. Coil caches in
 * memory and on disk, and requests are sized to the slot so lists
 * stay fast; the letter behind the image is the placeholder.
 */
@Composable
internal fun AppIcon(app: CatalogApp, size: Dp) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var stage by remember(app.id, app.iconUrl) { mutableStateOf(0) }
    var loaded by remember(app.id, app.iconUrl) { mutableStateOf(false) }
    val shape = RoundedCornerShape(size * 0.24f)
    val avatarUrl = "https://github.com/${app.owner}.png?size=128"
    val url = when (stage) {
        0 -> app.iconUrl.takeIf { it.isNotBlank() } ?: avatarUrl
        1 -> avatarUrl.takeIf { it != app.iconUrl }
        else -> null
    }
    // Always the same square slot with the same corner radius,
    // whatever shape the source image has; Crop fills the square
    // without stretching.
    Box(
        modifier = Modifier
            .size(size)
            .aspectRatio(1f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape),
        contentAlignment = Alignment.Center
    ) {
        // Letter placeholder only until the real icon arrives.
        if (!loaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colorFor(app.id).copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.name.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = if (size >= 72.dp) {
                        MaterialTheme.typography.headlineMedium
                    } else {
                        MaterialTheme.typography.titleMedium
                    }
                )
            }
        }
        if (url != null) {
            // Decode small: list icons never need more than 128px,
            // the big detail icon gets 256px.
            val px = with(density) { size.roundToPx() }
                .coerceIn(48, if (size >= 72.dp) 256 else 128)
            val request = remember(url, px) {
                ImageRequest.Builder(context)
                    .data(url)
                    .size(px)
                    .memoryCacheKey(url)
                    .diskCacheKey(url)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = app.name,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
                contentScale = ContentScale.Crop,
                onSuccess = { loaded = true },
                onError = { stage++ }
            )
        }
    }
}

/** Small pill badge (category / installed / update). */
@Composable
internal fun MiniBadge(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.16f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun SectionHeader(title: String, onArrow: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 26.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Rave signature: thin accent line left of the title
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        if (onArrow != null) {
            IconButton(onClick = onArrow, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = stringResource(R.string.see_all))
            }
        }
    }
}

/** A single app in a horizontal icon row: square icon, name below. */
@Composable
private fun AppTile(app: CatalogApp, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(84.dp)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null) {
                UiSounds.tap()
                onClick()
            }
    ) {
        AppIcon(app = app, size = 72.dp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = app.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = categoryLabel(app.category),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * List row as a layered grey card: icon, name, description,
 * category badge, optional status badge and favorite toggle.
 */
@Composable
private fun AppRow(
    app: CatalogApp,
    subtitle: String,
    trailing: String? = null,
    trailingColor: Color? = null,
    isFavorite: Boolean? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            UiSounds.tap()
            onClick()
        },
        interactionSource = interaction,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .pressScale(interaction)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(app = app, size = 54.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniBadge(
                        categoryLabel(app.category),
                        MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (trailing != null) {
                        MiniBadge(
                            trailing,
                            trailingColor ?: MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            if (isFavorite != null && onToggleFavorite != null) {
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(40.dp)) {
                    Icon(
                        if (isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Filled.FavoriteBorder
                        },
                        contentDescription = stringResource(
                            if (isFavorite) {
                                R.string.favorite_remove
                            } else {
                                R.string.favorite_add
                            }
                        ),
                        tint = if (isFavorite) {
                            Color(0xFFFF8FAB)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

private fun categoryIcon(category: String): ImageVector = when (category) {
    "Medya" -> Icons.Filled.Movie
    "Araçlar" -> Icons.Filled.Work
    "Güvenlik" -> Icons.Filled.Security
    "Dosya" -> Icons.Filled.Folder
    "Klavye" -> Icons.Filled.Keyboard
    "Sosyal" -> Icons.Filled.Forum
    "Haber" -> Icons.Filled.Newspaper
    "İletişim" -> Icons.Filled.Email
    "Harita" -> Icons.Filled.Map
    "Eğitim" -> Icons.Filled.School
    "İnternet" -> Icons.Filled.Explore
    "Hava Durumu" -> Icons.Filled.WbSunny
    "Oyun" -> Icons.Filled.SportsEsports
    "Eklediklerim" -> Icons.Filled.Add
    else -> Icons.Filled.Apps
}

/**
 * Catalog categories are stored under their Turkish names (they are
 * also the keys for interest categories); this maps them to the
 * localized label for display.
 */
@Composable
private fun categoryLabel(category: String): String = stringResource(
    when (category) {
        "Tümü" -> R.string.category_all
        "Eklediklerim" -> R.string.category_added
        "Araçlar" -> R.string.category_tools
        "Medya" -> R.string.category_media
        "Güvenlik" -> R.string.category_security
        "Dosya" -> R.string.category_files
        "Klavye" -> R.string.category_keyboard
        "Sosyal" -> R.string.category_social
        "Haber" -> R.string.category_news
        "İletişim" -> R.string.category_communication
        "Harita" -> R.string.category_maps
        "Eğitim" -> R.string.category_education
        "İnternet" -> R.string.category_internet
        "Hava Durumu" -> R.string.category_weather
        "Oyun" -> R.string.category_games
        else -> R.string.category_other
    }
)

/** Catalog description in the UI language (Turkish, else English). */
@Composable
private fun appDescription(app: CatalogApp): String {
    val language = LocalConfiguration.current.locales[0].language
    val description = app.localizedDescription(language)
    return description.ifBlank { stringResource(R.string.custom_app_description) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiscoverScreen(
    apps: List<CatalogApp>,
    settings: UserSettings,
    updateCount: Int,
    installedIds: Set<String>,
    onOpen: (CatalogApp) -> Unit,
    onToggleFavorite: (CatalogApp) -> Unit,
    onSearchClick: () -> Unit,
    onFavorites: () -> Unit,
    onAddRepo: () -> Unit,
    onSettings: () -> Unit,
    onCategory: (String) -> Unit,
    onCollection: (Collection) -> Unit,
    onMyApps: () -> Unit
) {
    val favoriteApps = remember(apps, settings.favorites) {
        apps.filter { it.id in settings.favorites }
    }
    // Daily rotation: sections reshuffle once a day (seeded by the
    // date, so they stay stable within the day and change tomorrow).
    // Popular is a ranking, so it stays fixed.
    val daySeed = remember {
        java.time.LocalDate.now().toEpochDay()
    }
    val featured = remember(apps, daySeed) {
        apps.filter { it.featured }.shuffled(Random(daySeed))
    }
    val popular = remember(apps) { apps.filter { it.popular } }
    val fresh = remember(apps, daySeed) {
        apps.filter { !it.featured && !it.popular }
            .shuffled(Random(daySeed + 1)).take(14)
            .ifEmpty { apps.shuffled(Random(daySeed + 1)).take(14) }
    }
    val forYou = remember(apps, settings.interestCategories, daySeed) {
        if (settings.interestCategories.isEmpty()) {
            emptyList()
        } else {
            apps.filter { it.category in settings.interestCategories }
                .shuffled(Random(daySeed + 2)).take(14)
        }
    }
    val categories = remember(apps) {
        apps.groupingBy { it.category }.eachCount().entries
            .sortedByDescending { it.value }
    }
    val featuredRows = remember(featured) { featured.chunked(2) }
    // One "popular in <category>" row per category with enough apps.
    // No star counts in the catalog, so popularity = popular flag,
    // then featured, then name. Stable order (not daily-rotated).
    val categoryPopular = remember(apps) {
        apps.groupBy { it.category }
            .filterValues { it.size >= 4 }
            .entries
            .sortedByDescending { it.value.size }
            .map { (category, categoryApps) ->
                category to categoryApps.sortedWith(
                    compareByDescending<CatalogApp> { it.popular }
                        .thenByDescending { it.featured }
                        .thenBy { it.name.lowercase() }
                ).take(12)
            }
    }
    val firstApps = remember(apps) { apps.take(10) }
    val listState = rememberLazyListState()
    var showAllPopular by remember { mutableStateOf(false) }

    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 104.dp)) {
        // Search first, right at the top: tapping it opens Search
        // with the keyboard ready.
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                onClick = {
                    UiSounds.tap()
                    onSearchClick()
                },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            // Brand row with favorites / add / settings shortcuts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RAVE STORE",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                IconButton(onClick = {
                    UiSounds.tap()
                    onFavorites()
                }) {
                    if (favoriteApps.isNotEmpty()) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = Color(0xFFFF8FAB),
                                    contentColor = Color.Black
                                ) { Text(favoriteApps.size.toString()) }
                            }
                        ) {
                            Icon(
                                Icons.Filled.Favorite,
                                contentDescription = stringResource(R.string.favorites),
                                tint = Color(0xFFFF8FAB)
                            )
                        }
                    } else {
                        Icon(
                            Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(R.string.favorites)
                        )
                    }
                }
                IconButton(onClick = onAddRepo) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_repo_title))
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                }
            }
        }

        // Categories as one compact chip row
        if (categories.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(14.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories, key = { "catchip-${it.key}" }) { (category, count) ->
                        Surface(
                            onClick = {
                                UiSounds.tap()
                                onCategory(category)
                            },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp, MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 12.dp, vertical = 8.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    categoryIcon(category),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = categoryLabel(category),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = count.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Update banner: thin, accent-framed on black
        if (updateCount > 0) {
            item {
                Card(
                    onClick = onMyApps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Update,
                            contentDescription = null,
                            tint = RaveBadgeGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = pluralStringResource(
                                R.plurals.updates_available, updateCount, updateCount
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Favorites strip; the arrow opens the full favorites page
        if (favoriteApps.isNotEmpty()) {
            item {
                SectionHeader(
                    stringResource(R.string.section_favorites),
                    onArrow = onFavorites
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(favoriteApps, key = { "fav-${it.id}" }, contentType = { "appCard" }) { app ->
                        AppTile(app = app, onClick = { onOpen(app) })
                    }
                }
            }
        }

        // Featured as a two-column grid of compact cards
        if (featured.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.section_featured)) }
            items(featuredRows, key = { "featrow-${it.first().id}" }, contentType = { "featuredRow" }) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { app ->
                        val interaction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                UiSounds.tap()
                                onOpen(app)
                            },
                            interactionSource = interaction,
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp, MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .pressScale(interaction)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AppIcon(app = app, size = 52.dp)
                                    Spacer(modifier = Modifier.weight(1f))
                                    IconButton(
                                        onClick = { onToggleFavorite(app) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        val fav = app.id in settings.favorites
                                        Icon(
                                            if (fav) {
                                                Icons.Filled.Favorite
                                            } else {
                                                Icons.Filled.FavoriteBorder
                                            },
                                            contentDescription = stringResource(
                                                if (fav) {
                                                    R.string.favorite_remove
                                                } else {
                                                    R.string.favorite_add
                                                }
                                            ),
                                            tint = if (fav) {
                                                Color(0xFFFF8FAB)
                                            } else {
                                                MaterialTheme.colorScheme
                                                    .onSurfaceVariant
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = app.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = appDescription(app),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MiniBadge(
                                        categoryLabel(app.category),
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (app.id in installedIds) {
                                        MiniBadge(
                                            stringResource(R.string.badge_installed),
                                            RaveBadgeGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Collections as slim full-width rows
        item { SectionHeader(stringResource(R.string.section_collections)) }
        items(Collection.entries, key = { "col-${it.name}" }) { collection ->
            val count = apps.count { it.category in collection.categories }
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = {
                    UiSounds.tap()
                    onCollection(collection)
                },
                interactionSource = interaction,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .pressScale(interaction)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            collection.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(collection.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(collection.descRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    MiniBadge(
                        pluralStringResource(R.plurals.app_count, count, count),
                        MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Based on interests (if picked during setup)
        if (forYou.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.section_for_you)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(forYou, key = { "you-${it.id}" }, contentType = { "appCard" }) { app ->
                        AppTile(app = app, onClick = { onOpen(app) })
                    }
                }
            }
        }

        // New and updated
        item { SectionHeader(stringResource(R.string.section_new_updated), onArrow = onSearchClick) }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(fresh, key = { "fresh-${it.id}" }, contentType = { "appCard" }) { app ->
                    AppTile(app = app, onClick = { onOpen(app) })
                }
            }
        }

        // Most popular: numbered ranking list, top 5 with expand
        if (popular.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.section_popular), onArrow = onSearchClick) }
            itemsIndexed(
                if (showAllPopular) popular else popular.take(5),
                key = { _, app -> "pop-${app.id}" }
            ) { index, app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(36.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        AppRow(
                            app = app,
                            subtitle = appDescription(app),
                            trailing = if (app.id in installedIds) {
                                stringResource(R.string.badge_installed)
                            } else {
                                null
                            },
                            trailingColor = RaveBadgeGreen,
                            isFavorite = app.id in settings.favorites,
                            onToggleFavorite = { onToggleFavorite(app) },
                            onClick = { onOpen(app) }
                        )
                    }
                }
            }
            if (popular.size > 5) {
                item {
                    TextButton(
                        onClick = {
                            UiSounds.tap()
                            showAllPopular = !showAllPopular
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            if (showAllPopular) {
                                stringResource(R.string.show_less)
                            } else {
                                stringResource(R.string.see_all)
                            }
                        )
                    }
                }
            }
        }

        // All apps (first 10, the rest under Search)
        // Popular apps per category (Music, Tools, ...)
        items(
            categoryPopular,
            key = { "catpop-${it.first}" },
            contentType = { "categorySection" }
        ) { (category, categoryApps) ->
            Column {
                SectionHeader(
                    stringResource(
                        R.string.section_popular_in_category,
                        categoryLabel(category)
                    ),
                    onArrow = { onCategory(category) }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        categoryApps,
                        key = { "catpop-$category-${it.id}" },
                        contentType = { "appCard" }
                    ) { app ->
                        AppTile(app = app, onClick = { onOpen(app) })
                    }
                }
            }
        }

        item { SectionHeader(stringResource(R.string.section_all_apps), onArrow = onSearchClick) }
        items(firstApps, key = { "all-${it.id}" }, contentType = { "appRow" }) { app ->
            AppRow(
                app = app,
                subtitle = appDescription(app),
                trailing = if (app.id in installedIds) {
                    stringResource(R.string.badge_installed)
                } else {
                    null
                },
                trailingColor = RaveBadgeGreen,
                isFavorite = app.id in settings.favorites,
                onToggleFavorite = { onToggleFavorite(app) },
                onClick = { onOpen(app) }
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchScreen(
    apps: List<CatalogApp>,
    initialCategory: String,
    autoFocusSignal: Int = 0,
    favorites: Set<String>,
    installedIds: Set<String>,
    updateIds: Set<String>,
    onOpen: (CatalogApp) -> Unit,
    onToggleFavorite: (CatalogApp) -> Unit,
    onAddRepo: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var category by remember(initialCategory) { mutableStateOf(initialCategory) }
    var sortByCategory by rememberSaveable { mutableStateOf(false) }
    var installedOnly by rememberSaveable { mutableStateOf(false) }
    var updatesOnly by rememberSaveable { mutableStateOf(false) }
    val categories = remember(apps) {
        listOf("Tümü") + apps.map { it.category }.distinct().sorted()
    }
    val filtered by remember(
        apps, query, category, sortByCategory, installedOnly, updatesOnly,
        installedIds, updateIds
    ) {
        derivedStateOf {
            val base = apps.filter { app ->
                (category == "Tümü" || app.category == category) &&
                    (!installedOnly || app.id in installedIds) &&
                    (!updatesOnly || app.id in updateIds) &&
                    (query.isBlank() ||
                        app.name.contains(query, ignoreCase = true) ||
                        app.description.contains(query, ignoreCase = true) ||
                        app.descriptionEn.contains(query, ignoreCase = true) ||
                        app.id.contains(query, ignoreCase = true))
            }
            if (sortByCategory) {
                base.sortedWith(
                    compareBy<CatalogApp> { it.category }
                        .thenBy { it.name.lowercase() }
                )
            } else {
                base.sortedBy { it.name.lowercase() }
            }
        }
    }

    // Real GitHub search (debounced), shown under the catalog
    // results. The catalog alone is only a few dozen apps; this is
    // how everything else on GitHub is found.
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var githubResults by remember {
        mutableStateOf<List<GitHubRepoResult>>(emptyList())
    }
    var githubPage by remember { mutableStateOf<GitHubSearchPage?>(null) }
    var githubQuery by remember { mutableStateOf("") }
    var githubLoading by remember { mutableStateOf(false) }
    var githubLoadingMore by remember { mutableStateOf(false) }
    var githubError by remember { mutableStateOf<String?>(null) }

    fun withoutCatalogDuplicates(
        results: List<GitHubRepoResult>
    ): List<GitHubRepoResult> = results.filterNot { result ->
        apps.any { it.id.equals(result.id, ignoreCase = true) }
    }

    LaunchedEffect(query) {
        val q = query.trim()
        if (q.length < 2) {
            githubResults = emptyList()
            githubPage = null
            githubError = null
            githubLoading = false
            githubQuery = ""
            return@LaunchedEffect
        }
        delay(400)
        githubLoading = true
        githubError = null
        githubQuery = q
        try {
            val page = withContext(Dispatchers.IO) {
                GitHubApi.searchRepos(q)
            }
            githubPage = page
            githubResults = withoutCatalogDuplicates(page.results)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            githubError = e.localizedMessage(context)
            githubResults = emptyList()
            githubPage = null
        }
        githubLoading = false
    }

    fun loadMoreGithub() {
        val current = githubPage ?: return
        if (githubLoadingMore || !current.hasMore) return
        githubLoadingMore = true
        scope.launch {
            try {
                val next = withContext(Dispatchers.IO) {
                    GitHubApi.searchRepos(
                        githubQuery,
                        page = current.page + 1,
                        effectiveQuery = current.effectiveQuery
                    )
                }
                githubPage = next
                val known = githubResults.map { it.id.lowercase() }.toSet()
                githubResults = githubResults +
                    withoutCatalogDuplicates(next.results)
                        .filterNot { it.id.lowercase() in known }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                githubError = e.localizedMessage(context)
            }
            githubLoadingMore = false
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.tab_search),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        val searchFocus = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        // Opened from the Discover search bar: focus + keyboard.
        LaunchedEffect(autoFocusSignal) {
            if (autoFocusSignal > 0) {
                delay(120)
                try {
                    searchFocus.requestFocus()
                    keyboard?.show()
                } catch (e: Exception) {
                    // Field not attached yet; typing still works.
                }
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.search_hint)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .focusRequester(searchFocus)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { c ->
                FilterChip(
                    selected = category == c,
                    onClick = { category = c },
                    label = { Text(categoryLabel(c)) }
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.sort_by),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FilterChip(
                selected = !sortByCategory,
                onClick = { sortByCategory = false },
                label = { Text(stringResource(R.string.sort_name)) }
            )
            FilterChip(
                selected = sortByCategory,
                onClick = { sortByCategory = true },
                label = { Text(stringResource(R.string.sort_category)) }
            )
            FilterChip(
                selected = installedOnly,
                onClick = { installedOnly = !installedOnly },
                label = { Text(stringResource(R.string.filter_installed)) }
            )
            FilterChip(
                selected = updatesOnly,
                onClick = { updatesOnly = !updatesOnly },
                label = { Text(stringResource(R.string.filter_updates)) }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            onClick = onAddRepo,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.add_repo_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.add_repo_card_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        val resultsState = rememberLazyListState()
        LazyColumn(state = resultsState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 104.dp)) {
            if (filtered.isEmpty() && query.isBlank()) {
                item {
                    Text(
                        text = stringResource(R.string.no_results),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            } else {
                items(filtered, key = { it.id }, contentType = { "appRow" }) { app ->
                    AppRow(
                        app = app,
                        subtitle = appDescription(app),
                        trailing = when {
                            app.id in updateIds ->
                                stringResource(R.string.update_available_label)
                            app.id in installedIds ->
                                stringResource(R.string.badge_installed)
                            else -> null
                        },
                        trailingColor = RaveBadgeGreen,
                        isFavorite = app.id in favorites,
                        onToggleFavorite = { onToggleFavorite(app) },
                        onClick = { onOpen(app) }
                    )
                }
            }

            if (query.trim().length >= 2) {
                item {
                    SectionHeader(stringResource(R.string.section_github_results))
                }
                when {
                    githubLoading -> item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                horizontal = 16.dp, vertical = 12.dp
                            )
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(stringResource(R.string.github_searching))
                        }
                    }
                    githubError != null -> item {
                        Text(
                            text = githubError!!,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(
                                horizontal = 16.dp, vertical = 12.dp
                            )
                        )
                    }
                    githubResults.isEmpty() -> item {
                        Text(
                            text = stringResource(
                                R.string.github_no_results, query.trim()
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(
                                horizontal = 16.dp, vertical = 12.dp
                            )
                        )
                    }
                    else -> {
                        items(githubResults, key = { "gh-${it.id}" }, contentType = { "repoRow" }) { result ->
                            GitHubRepoRow(
                                result = result,
                                onClick = { onOpen(result.toCatalogApp()) }
                            )
                        }
                        if (githubPage?.hasMore == true) {
                            item {
                                OutlinedButton(
                                    onClick = { loadMoreGithub() },
                                    enabled = !githubLoadingMore,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text(stringResource(R.string.load_more))
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

private fun formatStars(stars: Int): String = when {
    stars >= 100_000 -> "${stars / 1000}k"
    stars >= 1_000 -> String.format(Locale.US, "%.1fk", stars / 1000f)
    else -> stars.toString()
}

/** One GitHub search result: avatar, owner/repo, description, stars. */
@Composable
private fun GitHubRepoRow(result: GitHubRepoResult, onClick: () -> Unit) {
    val context = LocalContext.current
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            UiSounds.tap()
            onClick()
        },
        interactionSource = interaction,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .pressScale(interaction)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = remember(result.avatarUrl) {
                    ImageRequest.Builder(context)
                        .data(result.avatarUrl)
                        .size(128)
                        .crossfade(false)
                        .build()
                },
                contentDescription = result.owner,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(54.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.id,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (result.description.isNotBlank()) {
                    Text(
                        text = result.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniBadge(
                        "★ ${formatStars(result.stars)}",
                        MaterialTheme.colorScheme.primary
                    )
                    if (result.language.isNotBlank()) {
                        MiniBadge(
                            result.language,
                            MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MyAppsScreen(
    apps: List<CatalogApp>,
    favorites: Set<String>,
    installedApps: List<Pair<CatalogApp, String>>,
    updateResults: Map<String, ReleaseInfo>,
    checking: Boolean,
    checkError: String?,
    onCheck: () -> Unit,
    onOpen: (CatalogApp) -> Unit,
    onToggleFavorite: (CatalogApp) -> Unit,
    onDownloads: () -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    val tasks by DownloadManager.tasks.collectAsState()
    var updateStatus by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val updates by remember {
        derivedStateOf {
            installedApps.mapNotNull { (app, version) ->
                val r = updateResults[app.id]
                if (r != null && Installer.hasUpdate(version, r.tag)) {
                    Triple(app, version, r)
                } else {
                    null
                }
            }
        }
    }
    val anyDownloading = tasks.any { it.isActive }

    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 104.dp)) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.tab_my_apps),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDownloads) {
                    Icon(
                        Icons.Filled.Download,
                        contentDescription = stringResource(R.string.downloads)
                    )
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.updates),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    enabled = updates.isNotEmpty() && !anyDownloading,
                    shape = RoundedCornerShape(16.dp),
                    onClick = {
                        // Queue them all in the background; downloads
                        // survive screen changes and report via popup.
                        updates.forEach { (app, _, r) ->
                            DownloadManager.enqueue(context, app, r)
                        }
                        updateStatus = context.resources.getQuantityString(
                            R.plurals.updates_queued_message,
                            updates.size,
                            updates.size
                        )
                    }
                ) {
                    Text(
                        stringResource(
                            if (anyDownloading) {
                                R.string.downloading_ellipsis
                            } else {
                                R.string.update_all
                            }
                        )
                    )
                }
            }
            if (updateStatus != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = updateStatus!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                enabled = !checking && installedApps.isNotEmpty(),
                onClick = onCheck,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    stringResource(
                        if (checking) R.string.checking_updates else R.string.check_updates
                    )
                )
            }
            if (checking) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(stringResource(R.string.checking_latest_versions))
                }
            }
            if (checkError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = checkError,
                    // Calm information (saved data / retry later),
                    // not a failure alarm.
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (updates.isEmpty()) {
            item {
                Text(
                    text = stringResource(
                        when {
                            installedApps.isEmpty() -> R.string.no_installed_apps
                            updateResults.isEmpty() -> R.string.no_update_check_yet
                            else -> R.string.all_up_to_date
                        }
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        } else {
            items(updates, key = { "upd-${it.first.id}" }, contentType = { "appRow" }) { (app, version, r) ->
                val task = tasks.firstOrNull { it.id == app.id }
                Box {
                    AppRow(
                        app = app,
                        subtitle = "$version → ${r.tag} • ${formatSize(r.apkSizeBytes)}",
                        trailing = when (task?.status) {
                            DownloadStatus.QUEUED ->
                                stringResource(R.string.status_queued)
                            DownloadStatus.DOWNLOADING ->
                                if (task.progress >= 0f) {
                                    "%${(task.progress * 100).toInt()}"
                                } else {
                                    stringResource(R.string.status_downloading)
                                }
                            DownloadStatus.DONE ->
                                stringResource(R.string.status_downloaded)
                            else -> stringResource(R.string.action_update)
                        },
                        trailingColor = RaveBadgeGreen,
                        onClick = { onOpen(app) }
                    )
                }
            }
        }

        if (installedApps.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.installed_apps)) }
            items(installedApps, key = { "inst-${it.first.id}" }, contentType = { "appRow" }) { (app, version) ->
                val r = updateResults[app.id]
                val hasUpdate = r != null && Installer.hasUpdate(version, r.tag)
                val trailing = when {
                    r == null -> null
                    hasUpdate -> stringResource(R.string.update_available_label)
                    else -> stringResource(R.string.up_to_date_label)
                }
                Box {
                    AppRow(
                        app = app,
                        subtitle = stringResource(R.string.installed_version, version),
                        trailing = trailing,
                        trailingColor = if (hasUpdate) {
                            RaveBadgeGreen
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        onClick = { onOpen(app) }
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

/**
 * Favorites: its own page (not buried in My Apps). Favorites are
 * stored in settings, so they survive updates and restarts.
 */
@Composable
private fun FavoritesScreen(
    apps: List<CatalogApp>,
    installedIds: Set<String>,
    onOpen: (CatalogApp) -> Unit,
    onToggleFavorite: (CatalogApp) -> Unit,
    onDiscover: () -> Unit,
    onBack: () -> Unit
) {
    val listState = rememberLazyListState()
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 104.dp)) {
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                ScreenTopBar(stringResource(R.string.favorites), onBack)
                if (apps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    MiniBadge(
                        pluralStringResource(
                            R.plurals.app_count, apps.size, apps.size
                        ),
                        Color(0xFFFF8FAB)
                    )
                }
            }
        }
        if (apps.isEmpty()) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            tint = Color(0xFFFF8FAB),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = stringResource(R.string.favorites_empty_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.favorites_empty_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            UiSounds.tap()
                            onDiscover()
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Explore, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.tab_discover))
                    }
                }
            }
        } else {
            items(apps, key = { "favpage-${it.id}" }, contentType = { "appRow" }) { app ->
                AppRow(
                    app = app,
                    subtitle = appDescription(app),
                    trailing = if (app.id in installedIds) {
                        stringResource(R.string.badge_installed)
                    } else {
                        null
                    },
                    trailingColor = RaveBadgeGreen,
                    isFavorite = true,
                    onToggleFavorite = { onToggleFavorite(app) },
                    onClick = { onOpen(app) }
                )
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(110.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreen(
    app: CatalogApp,
    isFavorite: Boolean,
    isTracked: Boolean = true,
    onToggleFavorite: () -> Unit,
    onTrack: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var release by remember(app.id) { mutableStateOf<ReleaseInfo?>(null) }
    var repoInfo by remember(app.id) { mutableStateOf<RepoInfo?>(null) }
    var screenshots by remember(app.id) { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember(app.id) { mutableStateOf(true) }
    var error by remember(app.id) { mutableStateOf<String?>(null) }
    var status by remember(app.id) { mutableStateOf<String?>(null) }
    // Version picker state
    var showVersionSheet by remember(app.id) { mutableStateOf(false) }
    var releaseOptions by remember(app.id) {
        mutableStateOf<List<ReleaseOption>?>(null)
    }
    var releasesLoading by remember(app.id) { mutableStateOf(false) }
    var releasesError by remember(app.id) { mutableStateOf<String?>(null) }
    // 0 = all, 1 = stable only, 2 = pre-releases only
    var versionFilter by remember(app.id) { mutableStateOf(0) }
    // Full-screen screenshot index, null = gallery closed
    var fullscreenShot by remember(app.id) { mutableStateOf<Int?>(null) }
    val installed = remember(app.id) { Installer.installedVersion(context, app.packageName) }
    // Download state is app-wide; it survives going back and returning.
    val tasks by DownloadManager.tasks.collectAsState()
    val task = tasks.firstOrNull { it.id == app.id }

    val detailScrollState = rememberScrollState()
    LaunchedEffect(app.id) {
        loading = true
        error = null
        try {
            release = withContext(Dispatchers.IO) {
                GitHubApi.fetchLatestRelease(app.owner, app.repo)
            }
        } catch (e: Exception) {
            // No release / no APK: say so plainly instead of a raw error.
            error = if (e is LocalizedException &&
                e.messageRes in setOf(
                    R.string.error_no_release,
                    R.string.error_no_files,
                    R.string.error_no_apk
                )
            ) {
                context.getString(R.string.no_installable_apk)
            } else {
                e.localizedMessage(context)
            }
        } finally {
            loading = false
        }
        // Repo facts load after the release (the thing the user came
        // for), not in a parallel burst; failure just hides them.
        repoInfo = withContext(Dispatchers.IO) {
            GitHubApi.fetchRepoInfo(app.owner, app.repo)
        }
    }
    // Screenshots sit near the top of the page, so fetch them
    // right away (the listing is cached for a week).
    LaunchedEffect(app.id) {
        screenshots = withContext(Dispatchers.IO) {
            GitHubApi.fetchScreenshots(app.owner, app.repo)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(detailScrollState)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (isFavorite) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Filled.FavoriteBorder
                    },
                    contentDescription = stringResource(
                        if (isFavorite) {
                            R.string.favorite_remove
                        } else {
                            R.string.favorite_add
                        }
                    ),
                    tint = if (isFavorite) {
                        Color(0xFFFF8FAB)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            IconButton(onClick = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, app.repoUrl)
                }
                context.startActivity(
                    Intent.createChooser(send, context.getString(R.string.share))
                )
            }) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = stringResource(R.string.share)
                )
            }
            IconButton(onClick = {
                val clipboard = context.getSystemService(
                    Context.CLIPBOARD_SERVICE
                ) as ClipboardManager
                clipboard.setPrimaryClip(
                    ClipData.newPlainText(app.name, app.repoUrl)
                )
                UiSounds.tap()
                AppMessages.show(context.getString(R.string.link_copied))
            }) {
                Icon(
                    Icons.Filled.Link,
                    contentDescription = stringResource(R.string.copy_link)
                )
            }
            IconButton(onClick = {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(app.repoUrl))
                )
            }) {
                Icon(
                    Icons.Filled.OpenInBrowser,
                    contentDescription = stringResource(R.string.open_repo)
                )
            }
        }
        if (status != null && release == null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(status!!, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(app = app, size = 88.dp)
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = app.id,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = categoryLabel(app.category),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(appDescription(app), style = MaterialTheme.typography.bodyLarge)

        // All screenshots from the repo, tap for full screen.
        // Shown even when the latest release has no APK.
        if (screenshots.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.screenshots),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                MiniBadge(
                    screenshots.size.toString(),
                    MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(screenshots, key = { _, url -> url }) { index, url ->
                    AsyncImage(
                        model = remember(url) {
                            ImageRequest.Builder(context)
                                .data(url)
                                .size(450, 950)
                                .crossfade(false)
                                .build()
                        },
                        contentDescription = app.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(150.dp)
                            .aspectRatio(9f / 19f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                UiSounds.tap()
                                fullscreenShot = index
                            }
                    )
                }
            }
        }
        if (!isTracked) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onTrack,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.track_repo))
            }
        }
        if (installed != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = RaveBadgeGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.installed_version, installed), color = RaveBadgeGreen)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Version picker: install an older (or pre-release) version
        // instead of only the latest.
        if (!loading) {
            OutlinedButton(
                onClick = {
                    UiSounds.tap()
                    showVersionSheet = true
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Filled.History,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.version_select) +
                        (release?.let { "  •  ${it.tag}" } ?: ""),
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        when {
            loading -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.checking_latest_version))
                }
            }
            error != null -> {
                Text(stringResource(R.string.error_prefix, error!!), color = MaterialTheme.colorScheme.error)
            }
            release != null -> {
                val r = release!!
                val update = Installer.hasUpdate(installed, r.tag)
                if (r.stale) {
                    // Saved copy shown because GitHub could not be
                    // re-asked (limit used up or offline): calm note
                    // with the reset time, not an error.
                    val resetText = GitHubApi.rateResetTimeText()
                    Text(
                        text = if (resetText != null) {
                            stringResource(
                                R.string.cached_data_note, resetText
                            )
                        } else {
                            stringResource(R.string.cached_data_note_offline)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Active download progress (animated)
                AnimatedVisibility(
                    visible = task != null && task.isActive,
                    enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { -it / 3 },
                    exit = fadeOut(tween(200))
                ) {
                    Column {
                        val animatedProgress by animateFloatAsState(
                            targetValue = if (task != null && task.progress >= 0f) {
                                task.progress
                            } else {
                                0f
                            },
                            animationSpec = tween(300),
                            label = "detailProgress"
                        )
                        if (task != null && task.progress >= 0f) {
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                stringResource(
                                    R.string.downloading_percent,
                                    (task.progress * 100).toInt()
                                )
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                stringResource(
                                    if (task?.status == DownloadStatus.QUEUED) {
                                        R.string.queued_waiting
                                    } else {
                                        R.string.downloading_ellipsis
                                    }
                                )
                            )
                        }
                        Text(
                            text = stringResource(R.string.background_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                Button(
                    enabled = task == null || !task.isActive,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    onClick = {
                        when {
                            task?.status == DownloadStatus.DONE && task.filePath != null -> {
                                if (!Installer.canInstall(context)) {
                                    status = context.getString(
                                        R.string.install_permission_needed
                                    )
                                    Installer.openInstallPermissionSettings(context)
                                } else {
                                    InstallFlow.request(File(task.filePath))
                                    DownloadManager.dismiss(task.id)
                                }
                            }
                            task?.status == DownloadStatus.FAILED -> {
                                DownloadManager.retry(context, task.id)
                                status = context.getString(R.string.download_restarted)
                            }
                            else -> {
                                UiSounds.tap()
                                DownloadManager.enqueue(context, app, r)
                                status = context.getString(
                                    R.string.download_started_status
                                )
                                AppMessages.show(
                                    context.getString(
                                        R.string.download_downloading, app.name
                                    )
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = stringResource(
                            when {
                                task?.status == DownloadStatus.QUEUED ->
                                    R.string.queued_ellipsis
                                task?.status == DownloadStatus.DOWNLOADING ->
                                    R.string.downloading_ellipsis
                                task?.status == DownloadStatus.DONE ->
                                    R.string.action_install
                                task?.status == DownloadStatus.FAILED ->
                                    R.string.action_retry
                                installed == null -> R.string.action_install
                                update -> R.string.action_update
                                else -> R.string.action_reinstall
                            }
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (update && task == null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(
                            R.string.update_available_detail, installed!!, r.tag
                        ),
                        color = RaveBadgeGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (task?.status == DownloadStatus.FAILED && task.error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.download_failed_detail, task.error),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (status != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(status!!)
                }

                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        InfoRow(Icons.Filled.Info, stringResource(R.string.info_version), r.tag)
                        InfoRow(Icons.Filled.Storage, stringResource(R.string.info_size), formatSize(r.apkSizeBytes))
                        if (r.publishedAt.isNotBlank()) {
                            InfoRow(Icons.Filled.Event, stringResource(R.string.info_release_date), r.publishedAt.take(10))
                        }
                        InfoRow(Icons.Filled.Category, stringResource(R.string.info_category), categoryLabel(app.category))
                        InfoRow(Icons.Filled.Work, stringResource(R.string.info_developer), app.owner)
                        InfoRow(Icons.Filled.Code, stringResource(R.string.info_repo), app.id)
                        InfoRow(Icons.Filled.Terminal, stringResource(R.string.info_file), r.apkName)
                        val abi = abiLabel(r.apkName)
                        if (abi != null) {
                            InfoRow(Icons.Filled.Info, stringResource(R.string.info_abi), abi)
                        }
                        if (ApkSafety.isBundle(r.apkName)) {
                            InfoRow(
                                Icons.Filled.Storage,
                                stringResource(R.string.info_format),
                                stringResource(R.string.format_split_bundle)
                            )
                        }
                    }
                }

                if (r.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        stringResource(R.string.release_notes),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        remember(r.notes) {
                            cleanMarkdown(r.notes).take(4000)
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        if (repoInfo != null) {
            val info = repoInfo!!
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                stringResource(R.string.repo_info),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outline
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 16.dp, vertical = 8.dp
                    )
                ) {
                    InfoRow(
                        Icons.Filled.Star,
                        stringResource(R.string.info_stars),
                        info.stars.toString()
                    )
                    InfoRow(
                        Icons.Filled.Code,
                        stringResource(R.string.info_forks),
                        info.forks.toString()
                    )
                    if (info.license.isNotBlank()) {
                        InfoRow(
                            Icons.Filled.Shield,
                            stringResource(R.string.info_license),
                            info.license
                        )
                    }
                    if (info.createdAt.isNotBlank()) {
                        InfoRow(
                            Icons.Filled.Event,
                            stringResource(R.string.info_created),
                            info.createdAt
                        )
                    }
                    if (info.pushedAt.isNotBlank()) {
                        InfoRow(
                            Icons.Filled.Update,
                            stringResource(R.string.info_last_push),
                            info.pushedAt
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Version picker bottom sheet
    if (showVersionSheet) {
        LaunchedEffect(app.id) {
            if (releaseOptions == null && !releasesLoading) {
                releasesLoading = true
                releasesError = null
                try {
                    releaseOptions = withContext(Dispatchers.IO) {
                        GitHubApi.fetchReleases(app.owner, app.repo)
                    }
                } catch (e: Exception) {
                    releasesError = e.localizedMessage(context)
                }
                releasesLoading = false
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showVersionSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.version_select),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(
                                R.string.version_select_subtitle
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                when {
                    releasesLoading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 20.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(stringResource(R.string.releases_loading))
                        }
                    }
                    releasesError != null -> {
                        Text(
                            text = stringResource(
                                R.string.error_prefix, releasesError!!
                            ),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    }
                    releaseOptions.isNullOrEmpty() -> {
                        Text(
                            text = stringResource(R.string.error_no_release),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    }
                    else -> {
                        Row(
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            FilterChip(
                                selected = versionFilter == 0,
                                onClick = { versionFilter = 0 },
                                label = {
                                    Text(
                                        stringResource(R.string.filter_all)
                                    )
                                }
                            )
                            FilterChip(
                                selected = versionFilter == 1,
                                onClick = { versionFilter = 1 },
                                label = {
                                    Text(
                                        stringResource(
                                            R.string.stable_label
                                        )
                                    )
                                }
                            )
                            FilterChip(
                                selected = versionFilter == 2,
                                onClick = { versionFilter = 2 },
                                label = {
                                    Text(
                                        stringResource(
                                            R.string.prerelease_label
                                        )
                                    )
                                }
                            )
                        }
                        val visibleOptions = releaseOptions!!.filter {
                            when (versionFilter) {
                                1 -> !it.prerelease
                                2 -> it.prerelease
                                else -> true
                            }
                        }
                        if (visibleOptions.isEmpty()) {
                            Text(
                                text = stringResource(
                                    R.string.no_versions_in_filter
                                ),
                                color = MaterialTheme.colorScheme
                                    .onSurfaceVariant,
                                modifier = Modifier.padding(
                                    vertical = 20.dp
                                )
                            )
                        }
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 460.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                visibleOptions,
                                key = { "rel-${it.tag}-${it.publishedAt}" }
                            ) { option ->
                                val selected = release?.tag == option.tag &&
                                    release?.apkName == option.release?.apkName
                                val available = option.release != null
                                Surface(
                                    onClick = {
                                        if (available) {
                                            UiSounds.tap()
                                            release = option.release
                                            error = null
                                            status = null
                                            showVersionSheet = false
                                            AppMessages.show(
                                                context.getString(
                                                    R.string.version_selected_msg,
                                                    option.tag
                                                )
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.background
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .alpha(if (available) 1f else 0.45f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 14.dp, vertical = 12.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    MaterialTheme.colorScheme
                                                        .surfaceVariant
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.Download,
                                                contentDescription = null,
                                                tint = RaveBadgeGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment =
                                                    Alignment.CenterVertically,
                                                horizontalArrangement =
                                                    Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = option.tag,
                                                    style = MaterialTheme
                                                        .typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow =
                                                        TextOverflow.Ellipsis
                                                )
                                                MiniBadge(
                                                    stringResource(
                                                        if (option.prerelease) {
                                                            R.string
                                                                .prerelease_label
                                                        } else {
                                                            R.string.stable_label
                                                        }
                                                    ),
                                                    if (option.prerelease) {
                                                        Color(0xFFFFB26B)
                                                    } else {
                                                        RaveBadgeGreen
                                                    }
                                                )
                                            }
                                            Text(
                                                text = when {
                                                    !available -> stringResource(
                                                        R.string
                                                            .no_apk_in_release
                                                    )
                                                    option.publishedAt
                                                        .isNotBlank() ->
                                                        option.publishedAt
                                                            .take(10) + "  •  " +
                                                            formatSize(
                                                                option.release!!
                                                                    .apkSizeBytes
                                                            )
                                                    else -> formatSize(
                                                        option.release!!
                                                            .apkSizeBytes
                                                    )
                                                },
                                                style = MaterialTheme
                                                    .typography.bodySmall,
                                                color = MaterialTheme
                                                    .colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (selected) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme
                                                    .colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    // Full-screen screenshot viewer with swipe + counter
    val shotIndex = fullscreenShot
    if (shotIndex != null && screenshots.isNotEmpty()) {
        Dialog(
            onDismissRequest = { fullscreenShot = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val pagerState = rememberPagerState(
                initialPage = shotIndex.coerceIn(0, screenshots.lastIndex),
                pageCount = { screenshots.size }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(screenshots[page])
                            .size(900, 1900)
                            .crossfade(false)
                            .build(),
                        contentDescription = app.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniBadge(
                        "${pagerState.currentPage + 1}/${screenshots.size}",
                        Color.White
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = { fullscreenShot = null },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

/** Strips raw markdown markers from release notes. */
private fun cleanMarkdown(raw: String): String {
    var text = raw
    // Images and HTML tags
    text = text.replace(Regex("!\\[[^]]*]\\([^)]*\\)"), "")
    text = text.replace(Regex("<[^>]+>"), "")
    // Links: [text](url) -> text
    text = text.replace(Regex("\\[([^]]+)]\\([^)]*\\)"), "$1")
    val lines = text.lines().map { line ->
        var l = line.trimEnd()
        l = l.replace(Regex("^\\s{0,3}#{1,6}\\s+"), "")       // headings
        l = l.replace(Regex("^\\s*>\\s?"), "")                  // quotes
        l = l.replace(Regex("^\\s*[-*+]\\s+"), "• ")           // lists
        l = l.replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")      // bold
        l = l.replace(Regex("__([^_]+)__"), "$1")
        l = l.replace(Regex("(?<!\\*)\\*([^*]+)\\*(?!\\*)"), "$1") // italic
        l = l.replace("`", "")                                  // code ticks
        if (l.trim().matches(Regex("[-=*_]{3,}"))) "" else l    // horizontal rules
    }
    return lines.joinToString("\n")
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()
}

@Composable
internal fun ScreenTopBar(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Curated collection: header + app list. */
@Composable
private fun CollectionScreen(
    collection: Collection,
    apps: List<CatalogApp>,
    favorites: Set<String>,
    installedIds: Set<String>,
    onOpen: (CatalogApp) -> Unit,
    onToggleFavorite: (CatalogApp) -> Unit,
    onBack: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                ScreenTopBar(stringResource(collection.titleRes), onBack)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(collection.descRes),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                MiniBadge(
                    pluralStringResource(R.plurals.app_count, apps.size, apps.size),
                    MaterialTheme.colorScheme.primary
                )
            }
        }
        items(apps, key = { it.id }) { app ->
            AppRow(
                app = app,
                subtitle = appDescription(app),
                trailing = if (app.id in installedIds) {
                    stringResource(R.string.badge_installed)
                } else {
                    null
                },
                trailingColor = RaveBadgeGreen,
                isFavorite = app.id in favorites,
                onToggleFavorite = { onToggleFavorite(app) },
                onClick = { onOpen(app) }
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

/**
 * Downloads: the live queue (cancel) and persisted history
 * (install again / retry / clear).
 */
@Composable
private fun DownloadsScreen(
    onOpen: (CatalogApp) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { DownloadManager.init(context) }
    val tasks by DownloadManager.tasks.collectAsState()
    val history by DownloadManager.history.collectAsState()
    val active = tasks.filter { it.isActive }
    val finishedNow = tasks.filter { !it.isActive }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                ScreenTopBar(stringResource(R.string.downloads), onBack)
            }
            SectionHeader(stringResource(R.string.downloads_active))
        }
        if (active.isEmpty() && finishedNow.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.downloads_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        items(active + finishedNow, key = { "task-${it.id}" }) { task ->
            Surface(
                onClick = { onOpen(task.app) },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(app = task.app, size = 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.app.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (task.status) {
                                    DownloadStatus.QUEUED ->
                                        stringResource(R.string.status_queued)
                                    DownloadStatus.DOWNLOADING ->
                                        if (task.progress >= 0f) {
                                            stringResource(
                                                R.string.downloading_percent,
                                                (task.progress * 100).toInt()
                                            )
                                        } else {
                                            stringResource(R.string.status_downloading)
                                        }
                                    DownloadStatus.DONE ->
                                        stringResource(R.string.status_downloaded)
                                    DownloadStatus.FAILED -> task.error
                                        ?: stringResource(R.string.unknown_error)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        when (task.status) {
                            DownloadStatus.QUEUED, DownloadStatus.DOWNLOADING ->
                                IconButton(
                                    onClick = {
                                        DownloadManager.cancelOrDismiss(task.id)
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = stringResource(
                                            R.string.cancel_download
                                        )
                                    )
                                }
                            DownloadStatus.DONE -> Button(
                                shape = RoundedCornerShape(14.dp),
                                onClick = {
                                    if (!Installer.canInstall(context)) {
                                        Installer.openInstallPermissionSettings(context)
                                    } else if (task.filePath != null) {
                                        InstallFlow.request(File(task.filePath))
                                        DownloadManager.dismiss(task.id)
                                    }
                                }
                            ) { Text(stringResource(R.string.action_install)) }
                            DownloadStatus.FAILED -> Button(
                                shape = RoundedCornerShape(14.dp),
                                onClick = { DownloadManager.retry(context, task.id) }
                            ) { Text(stringResource(R.string.action_retry)) }
                        }
                    }
                    if (task.status == DownloadStatus.DOWNLOADING) {
                        Spacer(modifier = Modifier.height(10.dp))
                        if (task.progress >= 0f) {
                            LinearProgressIndicator(
                                progress = { task.progress },
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SectionHeader(stringResource(R.string.downloads_history))
                }
                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = { DownloadManager.clearHistory(context) },
                        modifier = Modifier.padding(end = 8.dp)
                    ) { Text(stringResource(R.string.clear_history)) }
                }
            }
        }
        if (history.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.downloads_history_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
        items(history, key = { "hist-${it.id}-${it.finishedAt}" }) { record ->
            val file = record.filePath?.let { File(it) }
            AppRow(
                app = record.app,
                subtitle = "${record.release.tag} • " +
                    formatSize(record.release.apkSizeBytes),
                trailing = if (record.status == DownloadStatus.DONE) {
                    stringResource(R.string.status_downloaded)
                } else {
                    stringResource(R.string.action_retry)
                },
                trailingColor = if (record.status == DownloadStatus.DONE) {
                    RaveBadgeGreen
                } else {
                    MaterialTheme.colorScheme.error
                },
                onClick = {
                    when {
                        record.status == DownloadStatus.DONE &&
                            file != null && file.exists() -> {
                            if (!Installer.canInstall(context)) {
                                Installer.openInstallPermissionSettings(context)
                            } else {
                                InstallFlow.request(file)
                            }
                        }
                        record.release.downloadUrl.isNotBlank() ->
                            DownloadManager.enqueue(
                                context, record.app, record.release
                            )
                        else -> onOpen(record.app)
                    }
                }
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun AddRepoScreen(onBack: () -> Unit, onAdded: () -> Unit) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            stringResource(R.string.add_repo_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            stringResource(R.string.add_repo_desc),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                error = null
            },
            placeholder = { Text(stringResource(R.string.repo_input_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            onClick = {
                val parsed = CatalogStore.parseRepoInput(input)
                if (parsed == null) {
                    error = context.getString(R.string.invalid_repo)
                } else {
                    val (owner, repo) = parsed
                    CatalogStore.addCustom(
                        context,
                        CatalogApp(
                            name = repo,
                            owner = owner,
                            repo = repo,
                            category = "Eklediklerim",
                            description = "",
                            descriptionEn = "",
                            packageName = "",
                            iconUrl = "https://raw.githubusercontent.com/$owner/$repo/HEAD/" +
                                "fastlane/metadata/android/en-US/images/icon.png"
                        )
                    )
                    UiSounds.tap()
                    AppMessages.show(
                        context.getString(R.string.track_done_msg, repo)
                    )
                    onAdded()
                }
            }
        ) {
            Text(stringResource(R.string.add_to_store), fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            onClick = { input = "" }
        ) {
            Text(stringResource(R.string.clear))
        }
    }
}

/**
 * CPU architecture named in an asset file name, or null when the
 * name does not say (most single APKs). Never guessed.
 */
private fun abiLabel(fileName: String): String? {
    val lower = fileName.lowercase()
    return when {
        "arm64" in lower -> "arm64-v8a"
        "armeabi-v7a" in lower || "arm-v7" in lower -> "armeabi-v7a"
        "x86_64" in lower -> "x86_64"
        "x86" in lower -> "x86"
        "universal" in lower -> "Universal"
        else -> null
    }
}

@Composable
internal fun formatSize(bytes: Long): String {
    if (bytes <= 0) return stringResource(R.string.size_unknown)
    val mb = bytes / 1024.0 / 1024.0
    return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f MB", mb)
    } else {
        String.format(Locale.US, "%.0f KB", bytes / 1024.0)
    }
}

/* ------------------------------------------------------------------ */
/* First-run setup + Settings                                          */
/* ------------------------------------------------------------------ */

/** Title + description + switch row used in Settings. */
@Composable
private fun SettingsSwitchRow(
    titleRes: Int,
    descRes: Int,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(descRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** Theme preset cards with a tiny preview of each palette. */
@Composable
private fun ThemePresetPicker(
    preset: ThemePreset,
    accent: AccentOption,
    onChange: (ThemePreset) -> Unit
) {
    // Preview colors mirror raveColorScheme: background + surface.
    val previews = mapOf(
        ThemePreset.AMOLED to (Color.Black to Color(0xFF17191D)),
        ThemePreset.GRAPHITE to (Color(0xFF141518) to Color(0xFF282B31)),
        ThemePreset.MIDNIGHT to (Color(0xFF050A18) to Color(0xFF14213E)),
        ThemePreset.DEEP_PURPLE to (Color(0xFF12061F) to Color(0xFF2A1450)),
        ThemePreset.FOREST to (Color(0xFF04140C) to Color(0xFF123322)),
        ThemePreset.LIGHT to (Color(0xFFF1F2F4) to Color.White)
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ThemePreset.entries.chunked(2).forEach { rowPresets ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowPresets.forEach { option ->
                    val selected = preset == option
                    val (bg, surface) = previews.getValue(option)
                    val interaction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            UiSounds.tap()
                            onChange(option)
                        },
                        interactionSource = interaction,
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .pressScale(interaction)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(8.dp)
                            ) {
                                Row(
                                    horizontalArrangement =
                                        Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(accent.color)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(16.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(surface)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(option.labelRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (selected) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (rowPresets.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AccentPicker(
    accent: AccentOption,
    onChange: (AccentOption) -> Unit
) {
    // Rows of five so ten colors never overflow the screen.
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AccentOption.entries.chunked(5).forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowOptions.forEach { option ->
                    val selected = accent == option
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                UiSounds.tap()
                                onChange(option)
                            }
                            .padding(vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(option.color)
                                .then(
                                    if (selected) {
                                        Modifier.border(
                                            3.dp,
                                            MaterialTheme.colorScheme.onBackground,
                                            CircleShape
                                        )
                                    } else {
                                        Modifier.border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outline,
                                            CircleShape
                                        )
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = stringResource(option.labelRes),
                                    tint = option.onColor
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(option.labelRes),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (selected) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Normal
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                repeat(5 - rowOptions.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CategoryPicker(
    categories: List<String>,
    selected: Set<String>,
    onChange: (Set<String>) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        categories.forEach { category ->
                    FilterChip(
                        selected = category in selected,
                        onClick = {
                            onChange(
                                if (category in selected) {
                                    selected - category
                                } else {
                                    selected + category
                                }
                            )
                        },
                        label = { Text(categoryLabel(category)) },
                        leadingIcon = {
                            Icon(
                                categoryIcon(category),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
        }
    }
}

/**
 * Language list; each language is shown under its own name. Picking one
 * saves it and recreates the activity, so the rest of the setup (or the
 * settings screen) continues in the new language.
 */
@Composable
private fun LanguagePicker(
    selectedTag: String,
    onChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LocaleHelper.supported.forEach { option ->
            val selected = option.tag == selectedTag
            Surface(
                onClick = { if (!selected) onChange(option.tag) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option.nativeName,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f)
                    )
                    if (selected) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationPermissionRow() {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(DownloadNotifications.canNotify(context)) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { result -> granted = result }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !granted) {
        OutlinedButton(
            shape = RoundedCornerShape(16.dp),
            onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        ) {
            Icon(Icons.Filled.Notifications, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.allow_notifications))
        }
        Text(
            text = stringResource(R.string.notifications_off_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else if (granted) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = RaveBadgeGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.notifications_on))
        }
    }
}

/**
 * First-run setup: language -> welcome -> theme/accent -> interest
 * categories -> update preference. Choices preview instantly and are
 * saved at the end; the language applies immediately via recreate.
 */
@Composable
private fun OnboardingScreen(
    initial: UserSettings,
    onLanguageChange: (String) -> Unit,
    onPreview: (UserSettings) -> Unit,
    onFinish: (UserSettings) -> Unit
) {
    val context = LocalContext.current
    var step by rememberSaveable { mutableStateOf(0) }
    var draft by remember { mutableStateOf(initial) }
    val categories = remember {
        try {
            CatalogStore.loadAll(context).map { it.category }.distinct().sorted()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun update(new: UserSettings) {
        draft = new
        onPreview(new)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Progress dots
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(5) { index ->
                val width by animateFloatAsState(
                    targetValue = if (index == step) 28f else 10f,
                    animationSpec = tween(300),
                    label = "onboardingDot"
                )
                Box(
                    modifier = Modifier
                        .width(width.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            if (index <= step) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                val forward = targetState > initialState
                (slideInHorizontally(tween(320)) { if (forward) it / 4 else -it / 4 } +
                    fadeIn(tween(320)))
                    .togetherWith(
                        slideOutHorizontally(tween(260)) { if (forward) -it / 4 else it / 4 } +
                            fadeOut(tween(200))
                    )
            },
            label = "onboardingStep",
            modifier = Modifier.weight(1f)
        ) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                when (currentStep) {
                    0 -> {
                        Text(
                            text = stringResource(R.string.language_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.language_subtitle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        LanguagePicker(
                            selectedTag = LocaleHelper.resolveTag(context),
                            onChange = onLanguageChange
                        )
                    }
                    1 -> {
                        Text(
                            text = "RAVE STORE",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.welcome_text),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = stringResource(R.string.welcome_setup_text),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    2 -> {
                        Text(
                            text = stringResource(R.string.choose_theme),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.theme_applies_instantly),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        ThemePresetPicker(
                            preset = draft.themePreset,
                            accent = draft.accent,
                            onChange = {
                                update(
                                    draft.copy(
                                        themePreset = it,
                                        darkTheme = it.isDark
                                    )
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.accent_color),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        AccentPicker(
                            accent = draft.accent,
                            onChange = { update(draft.copy(accent = it)) }
                        )
                    }
                    3 -> {
                        Text(
                            text = stringResource(R.string.interests_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.interests_subtitle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        CategoryPicker(
                            categories = categories,
                            selected = draft.interestCategories,
                            onChange = { update(draft.copy(interestCategories = it)) }
                        )
                    }
                    else -> {
                        Text(
                            text = stringResource(R.string.updates_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.updates_desc),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.startup_check),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.startup_check_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = draft.updateFrequency !=
                                    UpdateFrequency.OFF,
                                onCheckedChange = {
                                    update(
                                        draft.copy(
                                            updateCheckEnabled = it,
                                            updateFrequency = if (it) {
                                                UpdateFrequency.STARTUP
                                            } else {
                                                UpdateFrequency.OFF
                                            }
                                        )
                                    )
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        NotificationPermissionRow()
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 0) {
                OutlinedButton(
                    shape = RoundedCornerShape(16.dp),
                    onClick = { step-- }
                ) { Text(stringResource(R.string.back)) }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }
            Button(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.height(52.dp),
                onClick = {
                    if (step < 4) step++ else onFinish(draft)
                }
            ) {
                Text(
                    text = stringResource(
                        when (step) {
                            1 -> R.string.button_start
                            4 -> R.string.button_open_store
                            else -> R.string.button_continue
                        }
                    ),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

private enum class SettingsSection(
    val titleRes: Int,
    val subtitleRes: Int,
    val icon: ImageVector
) {
    APPEARANCE(
        R.string.settings_appearance, R.string.settings_appearance_sub,
        Icons.Filled.Palette
    ),
    LANGUAGE(
        R.string.language, R.string.settings_language_sub,
        Icons.Filled.Language
    ),
    DOWNLOADS(
        R.string.downloads, R.string.settings_downloads_sub,
        Icons.Filled.Download
    ),
    UPDATES(
        R.string.updates_and_notifications, R.string.settings_updates_sub,
        Icons.Filled.Update
    ),
    CATALOG_DATA(
        R.string.settings_catalog_data, R.string.settings_catalog_data_sub,
        Icons.Filled.Storage
    ),
    GITHUB(
        R.string.settings_github, R.string.settings_github_sub,
        Icons.Filled.Code
    ),
    ABOUT(
        R.string.settings_about, R.string.settings_about_sub,
        Icons.Filled.Info
    )
}

/**
 * Settings home: a list of sections; each opens its own sub-page
 * (back returns to the list, then to the store).
 */

/**
 * Floating "liquid glass" tab bar: a translucent pill hovering above
 * the bottom edge, with a bright rim highlight, soft shadow and an
 * animated pill behind the selected tab.
 */
@Composable
private fun FloatingGlassTabBar(
    selectedTab: Tab?,
    updateCount: Int,
    onTab: (Tab) -> Unit
) {
    val shape = RoundedCornerShape(32.dp)
    val surface = MaterialTheme.colorScheme.surface
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 14.dp, top = 6.dp)
            .shadow(18.dp, shape, clip = false)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        surface.copy(alpha = 0.42f),
                        surface.copy(alpha = 0.30f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.38f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape
            )
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Tab.entries.forEach { t ->
                val selected = selectedTab == t
                val pillColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(200),
                    label = "tabPill"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(200),
                    label = "tabContent"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.12f else 1f,
                    animationSpec = tween(200),
                    label = "tabIconScale"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(pillColor)
                        .then(
                            if (selected) {
                                Modifier.border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary
                                        .copy(alpha = 0.35f),
                                    RoundedCornerShape(24.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onTab(t) }
                        .padding(vertical = 7.dp)
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                    ) {
                        if (t == Tab.MY_APPS && updateCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = RaveBadgeGreen,
                                        contentColor = Color.Black
                                    ) { Text(updateCount.toString()) }
                                }
                            ) {
                                Icon(
                                    t.icon,
                                    contentDescription = stringResource(t.labelRes),
                                    tint = contentColor
                                )
                            }
                        } else {
                            Icon(
                                t.icon,
                                contentDescription = stringResource(t.labelRes),
                                tint = contentColor
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(t.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** One tappable tool row inside a grouped card on the Other tab. */
@Composable
internal fun ToolRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(interactionSource = interaction, indication = null) {
                UiSounds.tap()
                onClick()
            }
            .pressScale(interaction)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Grouped card with a small section header, used on Other/Settings. */
@Composable
internal fun GroupCard(
    titleRes: Int,
    content: @Composable () -> Unit
) {
    Text(
        text = stringResource(titleRes).uppercase(Locale.getDefault()),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
    )
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp)) { content() }
    }
    Spacer(modifier = Modifier.height(22.dp))
}

@Composable
private fun SettingsScreen(
    settings: UserSettings,
    categories: List<String>,
    customCount: Int,
    onSettingsChange: (UserSettings) -> Unit,
    onLanguageChange: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    onCatalogChanged: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var sectionName by rememberSaveable { mutableStateOf<String?>(null) }
    val section = SettingsSection.entries.firstOrNull { it.name == sectionName }

    BackHandler(enabled = section != null) { sectionName = null }

    AnimatedContent(
        targetState = section,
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
        label = "settingsSection"
    ) { current ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (current == null) {
                ScreenTopBar(stringResource(R.string.settings), onBack)
                Spacer(modifier = Modifier.height(16.dp))
                // Header card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp, MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "RAVE STORE",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = stringResource(
                                    R.string.settings_header_sub
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme
                                    .onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                val groups = listOf(
                    R.string.settings_group_personal to listOf(
                        SettingsSection.APPEARANCE,
                        SettingsSection.LANGUAGE
                    ),
                    R.string.settings_group_app to listOf(
                        SettingsSection.DOWNLOADS,
                        SettingsSection.UPDATES
                    ),
                    R.string.settings_group_data to listOf(
                        SettingsSection.CATALOG_DATA,
                        SettingsSection.GITHUB,
                        SettingsSection.ABOUT
                    )
                )
                groups.forEach { (groupRes, entries) ->
                    GroupCard(groupRes) {
                        entries.forEach { entry ->
                            ToolRow(
                                icon = entry.icon,
                                title = stringResource(entry.titleRes),
                                subtitle = stringResource(entry.subtitleRes),
                                onClick = { sectionName = entry.name }
                            )
                        }
                    }
                }
            } else {
                ScreenTopBar(stringResource(current.titleRes)) {
                    sectionName = null
                }
                Spacer(modifier = Modifier.height(20.dp))
                when (current) {
                    SettingsSection.APPEARANCE -> {
                        Text(
                            text = stringResource(R.string.theme),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        ThemePresetPicker(
                            preset = settings.themePreset,
                            accent = settings.accent,
                            onChange = {
                                onSettingsChange(
                                    settings.copy(
                                        themePreset = it,
                                        darkTheme = it.isDark
                                    )
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = stringResource(R.string.accent_color),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        AccentPicker(
                            accent = settings.accent,
                            onChange = {
                                onSettingsChange(settings.copy(accent = it))
                            }
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.VolumeUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    R.string.settings_sounds_header
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        SettingsSwitchRow(
                            titleRes = R.string.settings_sound,
                            descRes = R.string.settings_sound_desc,
                            checked = settings.soundEnabled,
                            onChange = {
                                onSettingsChange(
                                    settings.copy(soundEnabled = it)
                                )
                                if (it) UiSounds.tap()
                            }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        SettingsSwitchRow(
                            titleRes = R.string.settings_animated_bg,
                            descRes = R.string.settings_animated_bg_desc,
                            checked = settings.animatedBackground,
                            onChange = {
                                onSettingsChange(
                                    settings.copy(animatedBackground = it)
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                        Text(
                            text = stringResource(R.string.interest_categories),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(
                                R.string.interests_settings_subtitle
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        CategoryPicker(
                            categories = categories,
                            selected = settings.interestCategories,
                            onChange = {
                                onSettingsChange(
                                    settings.copy(interestCategories = it)
                                )
                            }
                        )
                    }
                    SettingsSection.LANGUAGE -> {
                        LanguagePicker(
                            selectedTag = LocaleHelper.resolveTag(context),
                            onChange = onLanguageChange
                        )
                    }
                    SettingsSection.DOWNLOADS -> {
                        Button(
                            onClick = onOpenDownloads,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.open_downloads),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        NotificationPermissionRow()
                    }
                    SettingsSection.UPDATES -> {
                        Text(
                            text = stringResource(R.string.update_frequency),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        listOf(
                            UpdateFrequency.STARTUP to R.string.freq_startup,
                            UpdateFrequency.DAILY to R.string.freq_daily,
                            UpdateFrequency.OFF to R.string.freq_off
                        ).forEach { (frequency, labelRes) ->
                            val selected = settings.updateFrequency == frequency
                            Surface(
                                onClick = {
                                    onSettingsChange(
                                        settings.copy(
                                            updateFrequency = frequency,
                                            updateCheckEnabled =
                                                frequency != UpdateFrequency.OFF
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp, vertical = 14.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(labelRes),
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme
                                                .onPrimary
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        NotificationPermissionRow()
                    }
                    SettingsSection.CATALOG_DATA -> {
                        CatalogDataSettings(
                            settings = settings,
                            customCount = customCount,
                            onSettingsChange = onSettingsChange,
                            onCatalogChanged = onCatalogChanged
                        )
                    }
                    SettingsSection.GITHUB -> {
                        GitHubSettings()
                    }
                    SettingsSection.ABOUT -> {
                        Text(
                            text = "RAVE STORE",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.about_text),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = stringResource(
                                R.string.version_label,
                                remember {
                                    try {
                                        context.packageManager
                                            .getPackageInfo(
                                                context.packageName, 0
                                            ).versionName ?: ""
                                    } catch (e: Exception) {
                                        ""
                                    }
                                }
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/** Export/import of added repos + favorites, and clearing them. */
@Composable
private fun CatalogDataSettings(
    settings: UserSettings,
    customCount: Int,
    onSettingsChange: (UserSettings) -> Unit,
    onCatalogChanged: () -> Unit
) {
    val context = LocalContext.current
    var importText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var messageIsError by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }

    Text(
        text = stringResource(R.string.added_repos),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = pluralStringResource(R.plurals.app_count, customCount, customCount),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    if (customCount > 0) {
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { confirmClear = true },
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(stringResource(R.string.clear_added_repos))
        }
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.clear_added_repos)) },
            text = {
                Text(
                    pluralStringResource(
                        R.plurals.app_count, customCount, customCount
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    CatalogStore.clearCustom(context)
                    onCatalogChanged()
                    confirmClear = false
                    AppMessages.show(
                        context.getString(R.string.clear_added_done)
                    )
                    message = context.getString(R.string.clear_added_done)
                    messageIsError = false
                }) { Text(stringResource(R.string.clear_added_repos)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }

    Spacer(modifier = Modifier.height(28.dp))
    Text(
        text = stringResource(R.string.export_data),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.export_desc),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(12.dp))
    Button(
        onClick = {
            val clipboard = context.getSystemService(
                Context.CLIPBOARD_SERVICE
            ) as ClipboardManager
            clipboard.setPrimaryClip(
                ClipData.newPlainText(
                    "rave-store-export",
                    CatalogStore.exportJson(context, settings.favorites)
                )
            )
            UiSounds.tap()
            AppMessages.show(context.getString(R.string.export_copied))
            message = context.getString(R.string.export_copied)
            messageIsError = false
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(
            stringResource(R.string.export_data),
            fontWeight = FontWeight.Bold
        )
    }

    Spacer(modifier = Modifier.height(28.dp))
    Text(
        text = stringResource(R.string.import_data),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.import_desc),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(
        value = importText,
        onValueChange = { importText = it },
        placeholder = { Text(stringResource(R.string.import_hint)) },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
    )
    Spacer(modifier = Modifier.height(12.dp))
    Button(
        enabled = importText.isNotBlank(),
        onClick = {
            val imported = CatalogStore.importJson(context, importText)
            if (imported == null) {
                AppMessages.show(context.getString(R.string.import_failed))
                message = context.getString(R.string.import_failed)
                messageIsError = true
            } else {
                onSettingsChange(
                    settings.copy(favorites = settings.favorites + imported)
                )
                onCatalogChanged()
                importText = ""
                AppMessages.show(context.getString(R.string.import_done))
                message = context.getString(R.string.import_done)
                messageIsError = false
            }
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(
            stringResource(R.string.import_apply),
            fontWeight = FontWeight.Bold
        )
    }
    if (message != null) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = message!!,
            color = if (messageIsError) {
                MaterialTheme.colorScheme.error
            } else {
                RaveBadgeGreen
            },
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Optional GitHub token + request-budget indicator.
 *
 * Without a token GitHub allows 60 API requests/hour per IP; with
 * the user's own token it is 5000/hour. The token is stored only on
 * this device (never exported, never logged) and is only sent to
 * api.github.com. The budget line is refreshed via /rate_limit,
 * which does not count against the limit.
 */
@Composable
private fun GitHubSettings() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tokenInput by remember { mutableStateOf("") }
    var hasToken by remember {
        mutableStateOf(SettingsStore.loadGitHubToken(context) != null)
    }
    var rateInfo by remember { mutableStateOf(GitHubApi.rateInfo()) }
    var message by remember { mutableStateOf<String?>(null) }
    var messageIsError by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    fun refreshBudget() {
        scope.launch {
            try {
                rateInfo = withContext(Dispatchers.IO) {
                    GitHubApi.fetchRateLimit()
                } ?: rateInfo
            } catch (e: Exception) {
                // Keep showing the last known budget.
            }
        }
    }

    LaunchedEffect(Unit) { refreshBudget() }

    Text(
        text = stringResource(R.string.github_token_title),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.github_token_desc),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = stringResource(R.string.github_token_how),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedButton(
        onClick = {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/settings/tokens")
                )
            )
        },
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.github_open_token_page))
    }
    if (hasToken) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.github_token_active),
            color = RaveBadgeGreen,
            fontWeight = FontWeight.Bold
        )
    }
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = tokenInput,
        onValueChange = { tokenInput = it },
        placeholder = { Text(stringResource(R.string.github_token_hint)) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(12.dp))
    Button(
        enabled = tokenInput.isNotBlank() && !busy,
        onClick = {
            busy = true
            message = null
            SettingsStore.saveGitHubToken(context, tokenInput)
            GitHubApi.onTokenChanged()
            tokenInput = ""
            hasToken = true
            scope.launch {
                try {
                    rateInfo = withContext(Dispatchers.IO) {
                        GitHubApi.fetchRateLimit()
                    }
                    message = context.getString(
                        R.string.github_token_saved_msg
                    )
                    messageIsError = false
                    UiSounds.favorite()
                    AppMessages.show(message!!)
                } catch (e: Exception) {
                    // Rejected token: do not keep it.
                    SettingsStore.saveGitHubToken(context, null)
                    GitHubApi.onTokenChanged()
                    hasToken = false
                    message = e.localizedMessage(context)
                    messageIsError = true
                }
                busy = false
            }
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(
            stringResource(R.string.github_token_save),
            fontWeight = FontWeight.Bold
        )
    }
    if (hasToken) {
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            enabled = !busy,
            onClick = {
                SettingsStore.saveGitHubToken(context, null)
                GitHubApi.onTokenChanged()
                hasToken = false
                message = context.getString(R.string.github_token_removed_msg)
                messageIsError = false
                AppMessages.show(message!!)
                refreshBudget()
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.github_token_remove))
        }
    }
    if (message != null) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = message!!,
            color = if (messageIsError) {
                MaterialTheme.colorScheme.error
            } else {
                RaveBadgeGreen
            },
            fontWeight = FontWeight.Bold
        )
    }

    Spacer(modifier = Modifier.height(28.dp))
    Text(
        text = stringResource(R.string.github_budget_title),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(6.dp))
    val info = rateInfo
    Text(
        text = if (info != null) {
            stringResource(
                R.string.github_rate_remaining,
                info.remaining,
                info.limit,
                java.text.SimpleDateFormat(
                    "HH:mm", Locale.getDefault()
                ).format(java.util.Date(info.resetEpochSec * 1000))
            )
        } else {
            stringResource(R.string.github_rate_unknown)
        },
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
