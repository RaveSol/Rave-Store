package app.ravestore

import android.Manifest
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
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
import androidx.compose.ui.platform.LocalContext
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
 * Rave kimliği: siyah zemin + seçilebilir vurgu rengi (varsayılan açık
 * mavi, Rave Launcher teması). v0.2'deki morumsu Orion havası bırakıldı.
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

// Harf avatarları için sakin renk paleti (kartları boyamak için değil)
private val AvatarPalette = listOf(
    Color(0xFF14555A), Color(0xFF5E2B33), Color(0xFF2E3A67), Color(0xFF4A2E5E),
    Color(0xFF1F4D3A), Color(0xFF5E4520), Color(0xFF274156), Color(0xFF55284F)
)

private fun colorFor(key: String): Color {
    val index = (key.hashCode() and 0x7fffffff) % AvatarPalette.size
    return AvatarPalette[index]
}

/** Basınca hafif küçülme efekti. */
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var settings by remember { mutableStateOf(SettingsStore.load(context)) }
            fun updateSettings(new: UserSettings) {
                settings = new
                SettingsStore.save(context, new)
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
                                onSettingsChange = ::updateSettings
                            )
                        } else {
                            OnboardingScreen(
                                initial = settings,
                                onPreview = { preview ->
                                    // Tema seçimi anında görünsün ama kurulum
                                    // bitene kadar bayrak işaretlenmesin.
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

private enum class Tab(val label: String, val icon: ImageVector) {
    DISCOVER("Keşfet", Icons.Filled.Explore),
    SEARCH("Ara", Icons.Filled.Search),
    MY_APPS("Uygulamalarım", Icons.Filled.Apps)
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
    onSettingsChange: (UserSettings) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(Tab.DISCOVER) }
    var detailApp by remember { mutableStateOf<CatalogApp?>(null) }
    var showAddRepo by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var searchCategory by remember { mutableStateOf("Tümü") }
    var catalogVersion by remember { mutableStateOf(0) }
    val apps = remember(catalogVersion) {
        try {
            CatalogStore.loadAll(context)
        } catch (e: Exception) {
            emptyList()
        }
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
                checkError =
                    "$failures uygulama kontrol edilemedi (ağ veya GitHub sınırı olabilir)."
            }
            checkingUpdates = false
        }
    }

    // Açılışta bir kez güncelleme kontrolü (kullanıcı tercihine bağlı)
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
        detailApp = null
        showAddRepo = false
        showSettings = false
    }

    Scaffold(
        bottomBar = {
            Column {
                // İndirme mini barı + bitince pop-up, alt menünün üstünde
                DownloadOverlay()
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Tab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t && route is Route.TabRoute,
                            onClick = {
                                tab = t
                                detailApp = null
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
                                        Icon(t.icon, contentDescription = t.label)
                                    }
                                } else {
                                    Icon(t.icon, contentDescription = t.label)
                                }
                            },
                            label = { Text(t.label) }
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
                        // Detay/alt ekran açılışı: alttan yukarı + fade
                        target !is Route.TabRoute && initial is Route.TabRoute ->
                            (slideInVertically(tween(300)) { it / 8 } + fadeIn(tween(300)))
                                .togetherWith(fadeOut(tween(200)))
                        // Geri dönüş
                        target is Route.TabRoute && initial !is Route.TabRoute ->
                            fadeIn(tween(260))
                                .togetherWith(
                                    slideOutVertically(tween(260)) { it / 8 } +
                                        fadeOut(tween(220))
                                )
                        // Sekme geçişi: yönüne göre yatay kayma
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
                        onBack = { detailApp = null }
                    )
                    Route.AddRepo -> AddRepoScreen(
                        onBack = { showAddRepo = false },
                        onAdded = {
                            catalogVersion++
                            showAddRepo = false
                            searchCategory = "Eklediklerim"
                            tab = Tab.SEARCH
                        }
                    )
                    Route.Settings -> SettingsScreen(
                        settings = settings,
                        categories = apps.map { it.category }.distinct().sorted(),
                        onSettingsChange = onSettingsChange,
                        onBack = { showSettings = false }
                    )
                    is Route.TabRoute -> when (current.tab) {
                        Tab.DISCOVER -> DiscoverScreen(
                            apps = apps,
                            settings = settings,
                            updateCount = updateCount,
                            onOpen = { detailApp = it },
                            onSearchClick = { tab = Tab.SEARCH },
                            onAddRepo = { showAddRepo = true },
                            onSettings = { showSettings = true },
                            onCategory = { category ->
                                searchCategory = category
                                tab = Tab.SEARCH
                            },
                            onMyApps = { tab = Tab.MY_APPS }
                        )
                        Tab.SEARCH -> SearchScreen(
                            apps = apps,
                            initialCategory = searchCategory,
                            onOpen = { detailApp = it },
                            onAddRepo = { showAddRepo = true }
                        )
                        Tab.MY_APPS -> MyAppsScreen(
                            installedApps = installedApps,
                            updateResults = updateResults,
                            checking = checkingUpdates,
                            checkError = checkError,
                            onCheck = { checkUpdates(installedApps) },
                            onOpen = { detailApp = it },
                            onSettings = { showSettings = true }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Alt menünün üstünde: aktif indirme için ince ilerleme barı,
 * biten/başarısız indirme için alttan kayarak gelen pop-up.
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
                                    "${task.app.name} indi"
                                } else {
                                    "${task.app.name} indirilemedi"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (task.status == DownloadStatus.DONE) {
                                    "Kurmaya hazır."
                                } else {
                                    task.error ?: "Bilinmeyen hata"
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
                            ) { Text("Kur") }
                        } else {
                            Button(
                                shape = RoundedCornerShape(16.dp),
                                onClick = { DownloadManager.retry(context, task.id) }
                            ) { Text("Tekrar dene") }
                        }
                        IconButton(onClick = { DownloadManager.dismiss(task.id) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Kapat")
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
                                task.status == DownloadStatus.QUEUED ->
                                    "${task.app.name} kuyrukta bekliyor"
                                task.progress >= 0f ->
                                    "${task.app.name} indiriliyor: %${(task.progress * 100).toInt()}"
                                else -> "${task.app.name} indiriliyor…"
                            } + if (queuedCount > 0 && task.status == DownloadStatus.DOWNLOADING) {
                                "  •  kuyrukta $queuedCount"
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
                                contentDescription = "İndirmeyi iptal et",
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

/** Uygulama ikonu: Coil ile iconUrl, yüklenemezse renkli harf avatarı. */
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
            // Rave imzası: başlığın solunda ince vurgu çizgisi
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
                Icon(Icons.Filled.ArrowForward, contentDescription = "Tümünü gör")
            }
        }
    }
}

/** Yatay ikon satırındaki tek uygulama. */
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
            text = app.category,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** İkonlu liste satırı (Ara / Uygulamalarım / Keşfet alt liste). */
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
        // Kompakt başlık + repo ekle + ayarlar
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
                        text = "GitHub uygulamaları, tek mağazada",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                IconButton(onClick = onAddRepo) {
                    Icon(Icons.Filled.Add, contentDescription = "GitHub repo linki ekle")
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "Ayarlar")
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
                        text = "Uygulama ara",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        // Güncelleme bandı: ince, siyah üstüne vurgu çerçeveli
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
                            text = "$updateCount güncelleme var",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // İlgi alanlarına göre (kurulumda seçildiyse)
        if (forYou.isNotEmpty()) {
            item { SectionHeader("İlgi Alanlarına Göre") }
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

        // Öne Çıkanlar: yatay, kompakt kartlar (büyük renkli Orion kartları değil)
        if (featured.isNotEmpty()) {
            item { SectionHeader("Öne Çıkanlar") }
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
                                                text = app.category,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = app.description,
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

        // Kategoriler: kompakt çipler
        item { SectionHeader("Kategoriler") }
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
                                    text = category,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "$count uygulama",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Yeni ve Güncellenen
        item { SectionHeader("Yeni ve Güncellenen", onArrow = onSearchClick) }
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

        // En Popüler: numaralı sıralama listesi
        if (popular.isNotEmpty()) {
            item { SectionHeader("En Popüler", onArrow = onSearchClick) }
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
                            subtitle = app.description,
                            trailing = app.category,
                            onClick = { onOpen(app) }
                        )
                    }
                }
            }
        }

        // Tüm uygulamalar (ilk 8, devamı Ara'da)
        item { SectionHeader("Tüm Uygulamalar", onArrow = onSearchClick) }
        items(apps.take(8), key = { "all-${it.id}" }) { app ->
            Box(modifier = Modifier.animateItem()) {
                AppRow(
                    app = app,
                    subtitle = app.description,
                    trailing = app.category,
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
                app.id.contains(query, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Ara",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Uygulama ara") },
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
                    label = { Text(c) }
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
                        text = "GitHub repo linki ekle",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Katalogda olmayan bir uygulamayı linkiyle ekle",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Sonuç bulunamadı.")
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.id }) { app ->
                    Box(modifier = Modifier.animateItem()) {
                        AppRow(
                            app = app,
                            subtitle = app.description,
                            trailing = app.category,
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
                    text = "Uygulamalarım",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "Ayarlar")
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
                    text = "Güncellemeler",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    enabled = updates.isNotEmpty() && !anyDownloading,
                    shape = RoundedCornerShape(16.dp),
                    onClick = {
                        // Hepsini arka plan kuyruğuna at; indirme ekran
                        // değişse de sürer, bitenler pop-up ile haber verir.
                        updates.forEach { (app, _, r) ->
                            DownloadManager.enqueue(context, app, r)
                        }
                        updateStatus =
                            "${updates.size} güncelleme indirme kuyruğuna eklendi. " +
                                "İndirmeler arka planda sürer; bitince altta " +
                                "\"Kur\" pop-up'ı çıkar. Android her kurulumda onay ister."
                    }
                ) {
                    Text(if (anyDownloading) "İndiriliyor…" else "Tümünü güncelle")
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
                Text(if (checking) "Kontrol ediliyor…" else "Güncellemeleri Kontrol Et")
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
                    Text("  Son sürümler kontrol ediliyor…")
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
                    text = if (installedApps.isEmpty()) {
                        "Katalogdaki uygulamalardan kurulu olan yok."
                    } else if (updateResults.isEmpty()) {
                        "Henüz güncelleme kontrolü yapılmadı."
                    } else {
                        "Her şey güncel görünüyor. 🎉"
                    },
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
                            DownloadStatus.QUEUED -> "Kuyrukta"
                            DownloadStatus.DOWNLOADING ->
                                if (task.progress >= 0f) {
                                    "%${(task.progress * 100).toInt()}"
                                } else {
                                    "İndiriliyor"
                                }
                            DownloadStatus.DONE -> "İndi"
                            else -> "Güncelle"
                        },
                        trailingColor = RaveBadgeGreen,
                        onClick = { onOpen(app) }
                    )
                }
            }
        }

        if (installedApps.isNotEmpty()) {
            item { SectionHeader("Kurulu Uygulamalar") }
            items(installedApps, key = { "inst-${it.first.id}" }) { (app, version) ->
                val r = updateResults[app.id]
                val trailing = when {
                    r == null -> null
                    Installer.hasUpdate(version, r.tag) -> "Güncelleme var"
                    else -> "Güncel"
                }
                Box(modifier = Modifier.animateItem()) {
                    AppRow(
                        app = app,
                        subtitle = "Kurulu sürüm: $version",
                        trailing = trailing,
                        trailingColor = if (trailing == "Güncelleme var") {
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
    // İndirme durumu uygulama genelinde; geri gidip dönsen de kaybolmaz.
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
            error = e.message ?: "Bilinmeyen hata"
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
            Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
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
                        text = app.category,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(app.description, style = MaterialTheme.typography.bodyLarge)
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
                Text("Kurulu sürüm: $installed", color = RaveBadgeGreen)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        when {
            loading -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text("  Son sürüm kontrol ediliyor…")
                }
            }
            error != null -> {
                Text("Hata: $error", color = MaterialTheme.colorScheme.error)
            }
            release != null -> {
                val r = release!!
                val update = Installer.hasUpdate(installed, r.tag)

                // Aktif indirme ilerlemesi (animasyonlu)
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
                            Text("İndiriliyor: %${(task.progress * 100).toInt()}")
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                if (task?.status == DownloadStatus.QUEUED) {
                                    "Kuyrukta bekliyor…"
                                } else {
                                    "İndiriliyor…"
                                }
                            )
                        }
                        Text(
                            text = "Geri gitsen de indirme arka planda sürer.",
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
                                    status =
                                        "Önce Rave Store'a uygulama kurma izni vermen gerekiyor."
                                    Installer.openInstallPermissionSettings(context)
                                } else {
                                    Installer.launchInstall(context, File(task.filePath))
                                    DownloadManager.dismiss(task.id)
                                }
                            }
                            task?.status == DownloadStatus.FAILED -> {
                                DownloadManager.retry(context, task.id)
                                status = "İndirme yeniden başlatıldı."
                            }
                            else -> {
                                DownloadManager.enqueue(context, app, r)
                                status =
                                    "İndirme başladı. Geri gitsen de arka planda sürer; " +
                                        "bitince altta \"Kur\" pop-up'ı çıkar."
                            }
                        }
                    }
                ) {
                    Text(
                        text = when {
                            task?.status == DownloadStatus.QUEUED -> "Kuyrukta…"
                            task?.status == DownloadStatus.DOWNLOADING -> "İndiriliyor…"
                            task?.status == DownloadStatus.DONE -> "Kur"
                            task?.status == DownloadStatus.FAILED -> "Tekrar dene"
                            installed == null -> "Kur"
                            update -> "Güncelle"
                            else -> "Tekrar Kur"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (update && task == null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Güncelleme var: $installed → ${r.tag}",
                        color = RaveBadgeGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (task?.status == DownloadStatus.FAILED && task.error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "İndirme başarısız: ${task.error}",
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
                        InfoRow(Icons.Filled.Info, "Sürüm", r.tag)
                        InfoRow(Icons.Filled.Storage, "Boyut", formatSize(r.apkSizeBytes))
                        if (r.publishedAt.isNotBlank()) {
                            InfoRow(Icons.Filled.Event, "Yayın tarihi", r.publishedAt.take(10))
                        }
                        InfoRow(Icons.Filled.Category, "Kategori", app.category)
                        InfoRow(Icons.Filled.Code, "Repo", app.id)
                        InfoRow(Icons.Filled.Terminal, "Dosya", r.apkName)
                    }
                }

                if (r.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "Sürüm notları",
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

/** Release notlarındaki ham markdown işaretlerini temizler. */
private fun cleanMarkdown(raw: String): String {
    var text = raw
    // Resimler ve HTML etiketleri
    text = text.replace(Regex("!\\[[^]]*]\\([^)]*\\)"), "")
    text = text.replace(Regex("<[^>]+>"), "")
    // Linkler: [metin](url) -> metin
    text = text.replace(Regex("\\[([^]]+)]\\([^)]*\\)"), "$1")
    val lines = text.lines().map { line ->
        var l = line.trimEnd()
        l = l.replace(Regex("^\\s{0,3}#{1,6}\\s+"), "")       // başlıklar
        l = l.replace(Regex("^\\s*>\\s?"), "")                  // alıntı
        l = l.replace(Regex("^\\s*[-*+]\\s+"), "• ")           // liste
        l = l.replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")      // kalın
        l = l.replace(Regex("__([^_]+)__"), "$1")
        l = l.replace(Regex("(?<!\\*)\\*([^*]+)\\*(?!\\*)"), "$1") // italik
        l = l.replace("`", "")                                  // kod işareti
        if (l.trim().matches(Regex("[-=*_]{3,}"))) "" else l    // yatay çizgi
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
            Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "GitHub repo linki ekle",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Release sayfasında APK yayınlayan bir repo ekle. " +
                "Örnek: TeamNewPipe/NewPipe veya https://github.com/TeamNewPipe/NewPipe",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))
        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                error = null
            },
            placeholder = { Text("owner/repo veya GitHub linki") },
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
                    error = "Geçerli bir repo yaz: owner/repo biçiminde olmalı."
                } else {
                    val (owner, repo) = parsed
                    CatalogStore.addCustom(
                        context,
                        CatalogApp(
                            name = repo,
                            owner = owner,
                            repo = repo,
                            category = "Eklediklerim",
                            description = "Senin eklediğin repo.",
                            packageName = "",
                            iconUrl = "https://raw.githubusercontent.com/$owner/$repo/HEAD/" +
                                "fastlane/metadata/android/en-US/images/icon.png"
                        )
                    )
                    onAdded()
                }
            }
        ) {
            Text("Mağazaya Ekle", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            onClick = { input = "" }
        ) {
            Text("Temizle")
        }
    }
}

private fun formatSize(bytes: Long): String {
    if (bytes <= 0) return "boyut bilinmiyor"
    val mb = bytes / 1024.0 / 1024.0
    return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f MB", mb)
    } else {
        String.format(Locale.US, "%.0f KB", bytes / 1024.0)
    }
}

/* ------------------------------------------------------------------ */
/* İlk açılış kurulumu + Ayarlar                                       */
/* ------------------------------------------------------------------ */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeModePicker(
    darkTheme: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(true to "Koyu", false to "Açık").forEach { (dark, label) ->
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
                        text = label,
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
                            contentDescription = option.label,
                            tint = option.onColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = option.label,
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
                        label = { Text(category) },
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
            Text("İndirme bildirimlerine izin ver")
        }
        Text(
            text = "İzin vermezsen indirmeler yine arka planda sürer; " +
                "ilerlemeyi uygulama içinde görürsün, bildirim çıkmaz.",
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
            Text("İndirme bildirimleri açık.")
        }
    }
}

/**
 * İlk açılış kurulumu: hoş geldin -> tema/vurgu -> ilgi kategorileri ->
 * güncelleme tercihi. Seçimler anında önizlenir, bitince kaydedilir.
 */
@Composable
private fun OnboardingScreen(
    initial: UserSettings,
    onPreview: (UserSettings) -> Unit,
    onFinish: (UserSettings) -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableStateOf(0) }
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
        // İlerleme noktaları
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) { index ->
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
                            text = "RAVE STORE",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Hoş geldin! GitHub'da yayınlanan Android " +
                                "uygulamalarını buradan keşfedip indirebilir, " +
                                "güncellemelerini tek yerden takip edebilirsin.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Başlamadan önce mağazayı sana göre ayarlayalım. " +
                                "Bir dakikadan kısa sürer, sonra ayarlardan değiştirebilirsin.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    1 -> {
                        Text(
                            text = "Temanı seç",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Seçimin anında uygulanır.",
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
                                text = "Vurgu rengi",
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
                    2 -> {
                        Text(
                            text = "Neler ilgini çeker?",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Seçtiğin kategoriler Keşfet ekranında öne çıkar. " +
                                "Boş da bırakabilirsin.",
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
                            text = "Güncellemeler",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Rave Store, kurulu uygulamaların için yeni sürüm " +
                                "var mı diye açılışta kontrol edebilir.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Açılışta güncelleme kontrolü",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Kapatırsan Uygulamalarım'dan elle kontrol edersin.",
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
                ) { Text("Geri") }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }
            Button(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.height(52.dp),
                onClick = {
                    if (step < 3) step++ else onFinish(draft)
                }
            ) {
                Text(
                    text = when (step) {
                        0 -> "Başlayalım"
                        3 -> "Mağazayı Aç"
                        else -> "Devam"
                    },
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    settings: UserSettings,
    categories: List<String>,
    onSettingsChange: (UserSettings) -> Unit,
    onBack: () -> Unit
) {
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
                Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Ayarlar",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Tema",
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
            text = "Vurgu rengi",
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
            text = "İlgi kategorileri",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Seçtiklerin Keşfet ekranında öne çıkar.",
            style = MaterialTheme.colorScheme.onSurfaceVariant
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
            text = "Güncellemeler ve bildirimler",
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
                    text = "Açılışta güncelleme kontrolü",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Kapatırsan Uygulamalarım'dan elle kontrol edersin.",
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
            text = "Rave Store v0.3.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}
