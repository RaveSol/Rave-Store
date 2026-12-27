package app.ravestore

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Movie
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/*
 * Rave identity: black background + selectable accent color (light
 * blue by default, from the Rave theme).
 */
private val RaveBadgeGreen = Color(0xFF9BE15D)

private fun raveColorScheme(settings: UserSettings): ColorScheme {
    val accent = settings.accent
    return if (settings.darkTheme) {
        darkColorScheme(
            primary = accent.color,
            onPrimary = accent.onColor,
            secondary = accent.color,
            onSecondary = accent.onColor,
            tertiary = RaveBadgeGreen,
            onTertiary = Color(0xFF1E3305),
            background = Color(0xFF000000),
            onBackground = Color.White,
            surface = Color(0xFF101216),
            onSurface = Color.White,
            surfaceVariant = Color(0xFF1B1E24),
            onSurfaceVariant = Color(0xFFA7ADB8),
            outline = Color(0xFF343943)
        )
    } else {
        lightColorScheme(
            primary = accent.color,
            onPrimary = accent.onColor,
            secondary = accent.color,
            onSecondary = accent.onColor,
            tertiary = Color(0xFF3E7C1F),
            onTertiary = Color.White,
            background = Color(0xFFF6F8FB),
            onBackground = Color(0xFF101216),
            surface = Color.White,
            onSurface = Color(0xFF101216),
            surfaceVariant = Color(0xFFE3E8F0),
            onSurfaceVariant = Color(0xFF4A5260),
            outline = Color(0xFFB9C2D0)
        )
    }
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
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(140),
        label = "pressScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

class MainActivity : ComponentActivity() {

    // Apply the chosen UI language to every resource lookup.
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var settings by remember { mutableStateOf(SettingsStore.load(context)) }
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

private enum class Tab(val labelRes: Int, val icon: ImageVector) {
    DISCOVER(R.string.tab_discover, Icons.Filled.Explore),
    SEARCH(R.string.tab_search, Icons.Filled.Search),
    MY_APPS(R.string.tab_my_apps, Icons.Filled.Apps)
}

private sealed interface Route {
    data class TabRoute(val tab: Tab) : Route
    data class Detail(val app: CatalogApp) : Route
    data object AddRepo : Route
    data object Settings : Route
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
    var searchCategory by rememberSaveable { mutableStateOf("Tümü") }
    var catalogVersion by remember { mutableStateOf(0) }
    val apps = remember(catalogVersion) {
        try {
            CatalogStore.loadAll(context)
        } catch (e: Exception) {
            emptyList()
        }
    }

    val detailApp = apps.firstOrNull { it.id == detailAppId }
    fun openDetail(app: CatalogApp?) {
        detailAppId = app?.id
    }

    val installedApps = remember(apps, tab, detailApp == null) {
        apps.mapNotNull { app ->
            Installer.installedVersion(context, app.packageName)?.let { app to it }
        }
    }
    val updateResults = remember { mutableStateMapOf<String, ReleaseInfo>() }
    var checkingUpdates by remember { mutableStateOf(false) }
    var checkError by remember { mutableStateOf<String?>(null) }

    fun checkUpdates(targets: List<Pair<CatalogApp, String>>) {
        if (checkingUpdates || targets.isEmpty()) return
        checkingUpdates = true
        checkError = null
        scope.launch {
            var failures = 0
            for ((app, _) in targets) {
                try {
                    val r = withContext(Dispatchers.IO) {
                        GitHubApi.fetchLatestRelease(app.owner, app.repo)
                    }
                    updateResults[app.id] = r
                } catch (e: Exception) {
                    failures++
                }
            }
            if (failures > 0) {
                checkError = context.resources.getQuantityString(
                    R.plurals.check_failed_count, failures, failures
                )
            }
            checkingUpdates = false
        }
    }

    // One update check at startup (depends on the user preference)
    LaunchedEffect(apps, settings.updateCheckEnabled) {
        if (settings.updateCheckEnabled && installedApps.isNotEmpty()) {
            checkUpdates(installedApps)
        }
    }

    val updateCount = installedApps.count { (app, version) ->
        val r = updateResults[app.id]
        r != null && Installer.hasUpdate(version, r.tag)
    }

    val route: Route = when {
        detailApp != null -> Route.Detail(detailApp!!)
        showAddRepo -> Route.AddRepo
        showSettings -> Route.Settings
        else -> Route.TabRoute(tab)
    }

    BackHandler(enabled = route !is Route.TabRoute) {
        openDetail(null)
        showAddRepo = false
        showSettings = false
    }

    Scaffold(
        bottomBar = {
            Column {
                // Download mini bar + finished popup, above the bottom bar
                DownloadOverlay()
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Tab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t && route is Route.TabRoute,
                            onClick = {
                                tabName = t.name
                                openDetail(null)
                                showAddRepo = false
                                showSettings = false
                            },
                            icon = {
                                if (t == Tab.MY_APPS && updateCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = RaveBadgeGreen,
                                                contentColor = Color.Black
                                            ) { Text(updateCount.toString()) }
                                        }
                                    ) {
                                        Icon(t.icon, contentDescription = stringResource(t.labelRes))
                                    }
                                } else {
                                    Icon(t.icon, contentDescription = stringResource(t.labelRes))
                                }
                            },
                            label = { Text(stringResource(t.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AnimatedContent(
                targetState = route,
                contentKey = { r ->
                    when (r) {
                        is Route.TabRoute -> "tab-${r.tab}"
                        is Route.Detail -> "detail-${r.app.id}"
                        Route.AddRepo -> "add"
                        Route.Settings -> "settings"
                    }
                },
                transitionSpec = {
                    val initial = initialState
                    val target = targetState
                    when {
                        // Detail/sub-screen opens: slide up + fade
                        target !is Route.TabRoute && initial is Route.TabRoute ->
                            (slideInVertically(tween(300)) { it / 8 } + fadeIn(tween(300)))
                                .togetherWith(fadeOut(tween(200)))
                        // Going back
                        target is Route.TabRoute && initial !is Route.TabRoute ->
                            fadeIn(tween(260))
                                .togetherWith(
                                    slideOutVertically(tween(260)) { it / 8 } +
                                        fadeOut(tween(220))
                                )
                        // Tab switch: horizontal slide in travel direction
                        initial is Route.TabRoute && target is Route.TabRoute -> {
                            val forward = target.tab.ordinal > initial.tab.ordinal
                            val enterOffset: (Int) -> Int =
                                { if (forward) it / 6 else -it / 6 }
                            val exitOffset: (Int) -> Int =
                                { if (forward) -it / 6 else it / 6 }
                            (slideInHorizontally(tween(280), enterOffset) + fadeIn(tween(280)))
                                .togetherWith(
                                    slideOutHorizontally(tween(240), exitOffset) +
                                        fadeOut(tween(200))
                                )
                        }
                        else -> fadeIn(tween(260)).togetherWith(fadeOut(tween(200)))
                    }
                },
                label = "route"
            ) { current ->
                when (current) {
                    is Route.Detail -> DetailScreen(
                        app = current.app,
                        onBack = { openDetail(null) }
                    )
                    Route.AddRepo -> AddRepoScreen(
                        onBack = { showAddRepo = false },
                        onAdded = {
                            catalogVersion++
                            showAddRepo = false
                            searchCategory = "Eklediklerim"
                            tabName = Tab.SEARCH.name
                        }
                    )
                    Route.Settings -> SettingsScreen(
                        settings = settings,
                        categories = apps.map { it.category }.distinct().sorted(),
                        onSettingsChange = onSettingsChange,
                        onLanguageChange = onLanguageChange,
                        onBack = { showSettings = false }
                    )
                    is Route.TabRoute -> when (current.tab) {
                        Tab.DISCOVER -> DiscoverScreen(
                            apps = apps,
                            settings = settings,
                            updateCount = updateCount,
                            onOpen = { openDetail(it) },
                            onSearchClick = { tabName = Tab.SEARCH.name },
                            onAddRepo = { showAddRepo = true },
                            onSettings = { showSettings = true },
                            onCategory = { category ->
                                searchCategory = category
                                tabName = Tab.SEARCH.name
                            },
                            onMyApps = { tabName = Tab.MY_APPS.name }
                        )
                        Tab.SEARCH -> SearchScreen(
                            apps = apps,
                            initialCategory = searchCategory,
                            onOpen = { openDetail(it) },
                            onAddRepo = { showAddRepo = true }
                        )
                        Tab.MY_APPS -> MyAppsScreen(
                            installedApps = installedApps,
                            updateResults = updateResults,
                            checking = checkingUpdates,
                            checkError = checkError,
                            onCheck = { checkUpdates(installedApps) },
                            onOpen = { openDetail(it) },
                            onSettings = { showSettings = true }
                        )
                    }
                }
            }
        }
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
                        }
                        if (task.status == DownloadStatus.DONE) {
                            Button(
                                shape = RoundedCornerShape(16.dp),
                                onClick = {
                                    if (!Installer.canInstall(context)) {
                                        Installer.openInstallPermissionSettings(context)
                                    } else if (task.filePath != null) {
                                        Installer.launchInstall(context, File(task.filePath))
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

/** App icon: iconUrl via Coil, colored letter avatar if it fails to load. */
@Composable
private fun AppIcon(app: CatalogApp, size: Dp) {
    var failed by remember(app.id, app.iconUrl) { mutableStateOf(false) }
    val shape = RoundedCornerShape(size * 0.24f)
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(colorFor(app.id)),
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
        if (app.iconUrl.isNotBlank() && !failed) {
            AsyncImage(
                model = app.iconUrl,
                contentDescription = app.name,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
                contentScale = ContentScale.Crop,
                onError = { failed = true }
            )
        }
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

/** A single app in a horizontal icon row. */
@Composable
private fun AppTile(app: CatalogApp, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .width(84.dp)
            .pressScale(interaction)
            .clickable(interactionSource = interaction, indication = null) { onClick() }
    ) {
        AppIcon(app = app, size = 76.dp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = app.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = categoryLabel(app.category),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** List row with icon (Search / My Apps / Discover bottom list). */
@Composable
private fun AppRow(
    app: CatalogApp,
    subtitle: String,
    trailing: String? = null,
    trailingColor: Color? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .clip(RoundedCornerShape(16.dp))
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(app = app, size = 52.dp)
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
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = trailingColor ?: MaterialTheme.colorScheme.primary
            )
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
    onOpen: (CatalogApp) -> Unit,
    onSearchClick: () -> Unit,
    onAddRepo: () -> Unit,
    onSettings: () -> Unit,
    onCategory: (String) -> Unit,
    onMyApps: () -> Unit
) {
    val featured = remember(apps) { apps.filter { it.featured } }
    val popular = remember(apps) { apps.filter { it.popular } }
    val fresh = remember(apps) {
        apps.filter { !it.featured && !it.popular }.take(12)
            .ifEmpty { apps.take(12) }
    }
    val forYou = remember(apps, settings.interestCategories) {
        if (settings.interestCategories.isEmpty()) {
            emptyList()
        } else {
            apps.filter { it.category in settings.interestCategories }.take(12)
        }
    }
    val categories = remember(apps) {
        apps.groupingBy { it.category }.eachCount().entries
            .sortedByDescending { it.value }
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        // Compact header + add repo + settings
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 18.dp),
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
                IconButton(onClick = onAddRepo) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_repo_title))
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings))
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                onClick = onSearchClick,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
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
                    )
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

        // Based on interests (if picked during setup)
        if (forYou.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.section_for_you)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(forYou, key = { "you-${it.id}" }) { app ->
                        AppTile(app = app, onClick = { onOpen(app) })
                    }
                }
            }
        }

        // Featured: horizontal, compact cards
        if (featured.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.section_featured)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featured, key = { "feat-${it.id}" }) { app ->
                        val interaction = remember { MutableInteractionSource() }
                        Card(
                            onClick = { onOpen(app) },
                            interactionSource = interaction,
                            modifier = Modifier
                                .width(216.dp)
                                .height(118.dp)
                                .pressScale(interaction),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .width(5.dp)
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AppIcon(app = app, size = 48.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = app.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = categoryLabel(app.category),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = appDescription(app),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Categories: compact chips
        item { SectionHeader(stringResource(R.string.section_categories)) }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categories, key = { "cat-${it.key}" }) { (category, count) ->
                    val interaction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { onCategory(category) },
                        interactionSource = interaction,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.pressScale(interaction)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                categoryIcon(category),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = categoryLabel(category),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = pluralStringResource(
                                        R.plurals.app_count, count, count
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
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
                items(fresh, key = { "fresh-${it.id}" }) { app ->
                    AppTile(app = app, onClick = { onOpen(app) })
                }
            }
        }

        // Most popular: numbered ranking list
        if (popular.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.section_popular), onArrow = onSearchClick) }
            itemsIndexed(popular, key = { _, app -> "pop-${app.id}" }) { index, app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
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
                            trailing = categoryLabel(app.category),
                            onClick = { onOpen(app) }
                        )
                    }
                }
            }
        }

        // All apps (first 8, the rest under Search)
        item { SectionHeader(stringResource(R.string.section_all_apps), onArrow = onSearchClick) }
        items(apps.take(8), key = { "all-${it.id}" }) { app ->
            Box(modifier = Modifier.animateItem()) {
                AppRow(
                    app = app,
                    subtitle = appDescription(app),
                    trailing = categoryLabel(app.category),
                    onClick = { onOpen(app) }
                )
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchScreen(
    apps: List<CatalogApp>,
    initialCategory: String,
    onOpen: (CatalogApp) -> Unit,
    onAddRepo: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var category by remember(initialCategory) { mutableStateOf(initialCategory) }
    val categories = remember(apps) {
        listOf("Tümü") + apps.map { it.category }.distinct().sorted()
    }
    val filtered = apps.filter { app ->
        (category == "Tümü" || app.category == category) &&
            (query.isBlank() ||
                app.name.contains(query, ignoreCase = true) ||
                app.description.contains(query, ignoreCase = true) ||
                app.descriptionEn.contains(query, ignoreCase = true) ||
                app.id.contains(query, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.tab_search),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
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

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.no_results))
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.id }) { app ->
                    Box(modifier = Modifier.animateItem()) {
                        AppRow(
                            app = app,
                            subtitle = appDescription(app),
                            trailing = categoryLabel(app.category),
                            onClick = { onOpen(app) }
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun MyAppsScreen(
    installedApps: List<Pair<CatalogApp, String>>,
    updateResults: Map<String, ReleaseInfo>,
    checking: Boolean,
    checkError: String?,
    onCheck: () -> Unit,
    onOpen: (CatalogApp) -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    val tasks by DownloadManager.tasks.collectAsState()
    var updateStatus by remember { mutableStateOf<String?>(null) }

    val updates = installedApps.mapNotNull { (app, version) ->
        val r = updateResults[app.id]
        if (r != null && Installer.hasUpdate(version, r.tag)) {
            Triple(app, version, r)
        } else {
            null
        }
    }
    val anyDownloading = tasks.any { it.isActive }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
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
                    color = MaterialTheme.colorScheme.error,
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
            items(updates, key = { "upd-${it.first.id}" }) { (app, version, r) ->
                val task = tasks.firstOrNull { it.id == app.id }
                Box(modifier = Modifier.animateItem()) {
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
            items(installedApps, key = { "inst-${it.first.id}" }) { (app, version) ->
                val r = updateResults[app.id]
                val hasUpdate = r != null && Installer.hasUpdate(version, r.tag)
                val trailing = when {
                    r == null -> null
                    hasUpdate -> stringResource(R.string.update_available_label)
                    else -> stringResource(R.string.up_to_date_label)
                }
                Box(modifier = Modifier.animateItem()) {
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

@Composable
private fun DetailScreen(app: CatalogApp, onBack: () -> Unit) {
    val context = LocalContext.current
    var release by remember(app.id) { mutableStateOf<ReleaseInfo?>(null) }
    var loading by remember(app.id) { mutableStateOf(true) }
    var error by remember(app.id) { mutableStateOf<String?>(null) }
    var status by remember(app.id) { mutableStateOf<String?>(null) }
    val installed = remember(app.id) { Installer.installedVersion(context, app.packageName) }
    // Download state is app-wide; it survives going back and returning.
    val tasks by DownloadManager.tasks.collectAsState()
    val task = tasks.firstOrNull { it.id == app.id }

    LaunchedEffect(app.id) {
        loading = true
        error = null
        try {
            release = withContext(Dispatchers.IO) {
                GitHubApi.fetchLatestRelease(app.owner, app.repo)
            }
        } catch (e: Exception) {
            error = e.localizedMessage(context)
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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
        Spacer(modifier = Modifier.height(20.dp))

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
                                    Installer.launchInstall(context, File(task.filePath))
                                    DownloadManager.dismiss(task.id)
                                }
                            }
                            task?.status == DownloadStatus.FAILED -> {
                                DownloadManager.retry(context, task.id)
                                status = context.getString(R.string.download_restarted)
                            }
                            else -> {
                                DownloadManager.enqueue(context, app, r)
                                status = context.getString(
                                    R.string.download_started_status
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
                        InfoRow(Icons.Filled.Code, stringResource(R.string.info_repo), app.id)
                        InfoRow(Icons.Filled.Terminal, stringResource(R.string.info_file), r.apkName)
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
                        cleanMarkdown(r.notes).take(4000),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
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

@Composable
private fun formatSize(bytes: Long): String {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModePicker(
    darkTheme: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(
            true to R.string.theme_dark,
            false to R.string.theme_light
        ).forEach { (dark, labelRes) ->
            val selected = darkTheme == dark
            Surface(
                onClick = { onChange(dark) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (dark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                        contentDescription = null,
                        tint = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(labelRes),
                        fontWeight = FontWeight.Bold,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    if (selected) {
                        Spacer(modifier = Modifier.weight(1f))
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
private fun AccentPicker(
    accent: AccentOption,
    onChange: (AccentOption) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        AccentOption.entries.forEach { option ->
            val selected = accent == option
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(option.color)
                        .clickable { onChange(option) },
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
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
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
                        ThemeModePicker(
                            darkTheme = draft.darkTheme,
                            onChange = { update(draft.copy(darkTheme = it)) }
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
                                checked = draft.updateCheckEnabled,
                                onCheckedChange = {
                                    update(draft.copy(updateCheckEnabled = it))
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

@Composable
private fun SettingsScreen(
    settings: UserSettings,
    categories: List<String>,
    onSettingsChange: (UserSettings) -> Unit,
    onLanguageChange: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.language),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(14.dp))
        LanguagePicker(
            selectedTag = LocaleHelper.resolveTag(context),
            onChange = onLanguageChange
        )

        Spacer(modifier = Modifier.height(28.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.theme),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(14.dp))
        ThemeModePicker(
            darkTheme = settings.darkTheme,
            onChange = { onSettingsChange(settings.copy(darkTheme = it)) }
        )
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.accent_color),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(14.dp))
        AccentPicker(
            accent = settings.accent,
            onChange = { onSettingsChange(settings.copy(accent = it)) }
        )

        Spacer(modifier = Modifier.height(28.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.interest_categories),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.interests_settings_subtitle),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        CategoryPicker(
            categories = categories,
            selected = settings.interestCategories,
            onChange = { onSettingsChange(settings.copy(interestCategories = it)) }
        )

        Spacer(modifier = Modifier.height(28.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.updates_and_notifications),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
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
                checked = settings.updateCheckEnabled,
                onCheckedChange = {
                    onSettingsChange(settings.copy(updateCheckEnabled = it))
                }
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        NotificationPermissionRow()
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = stringResource(
                R.string.version_label,
                remember {
                    try {
                        context.packageManager
                            .getPackageInfo(context.packageName, 0).versionName ?: ""
                    } catch (e: Exception) {
                        ""
                    }
                }
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}
