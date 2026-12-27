package app.ravestore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

// Orion Store benzeri morumsu koyu zemin + Rave mavisi vurgu
private val RaveBlue = Color(0xFF6EC6FF)
private val RaveBackground = Color(0xFF12101A)
private val RaveSurface = Color(0xFF1C1A28)
private val RaveSurfaceVariant = Color(0xFF28243A)
private val RaveBadgeGreen = Color(0xFFB9F27D)

private val RaveColorScheme = darkColorScheme(
    primary = RaveBlue,
    onPrimary = Color(0xFF06283D),
    secondary = Color(0xFFB39DDB),
    onSecondary = Color(0xFF241536),
    tertiary = RaveBadgeGreen,
    onTertiary = Color(0xFF1E3305),
    background = RaveBackground,
    onBackground = Color.White,
    surface = RaveSurface,
    onSurface = Color.White,
    surfaceVariant = RaveSurfaceVariant,
    onSurfaceVariant = Color(0xFFB8B2CC),
    outline = Color(0xFF4A4560)
)

// Önerilen kartlar / avatarlar için renk paleti
private val CardPalette = listOf(
    Color(0xFF14555A), // teal
    Color(0xFF5E2B33), // bordo
    Color(0xFF2E3A67), // lacivert
    Color(0xFF4A2E5E), // mor
    Color(0xFF1F4D3A), // yeşil
    Color(0xFF5E4520), // kahve
    Color(0xFF274156), // çelik mavi
    Color(0xFF55284F)  // mürdüm
)

private fun colorFor(key: String): Color {
    val index = (key.hashCode() and 0x7fffffff) % CardPalette.size
    return CardPalette[index]
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = RaveColorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RaveStoreApp()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RaveStoreApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(Tab.DISCOVER) }
    var detailApp by remember { mutableStateOf<CatalogApp?>(null) }
    var showAddRepo by remember { mutableStateOf(false) }
    var searchCategory by remember { mutableStateOf("Tümü") }
    // Katalog sürümü değişince listeyi yeniden yüklemek için sayaç
    var catalogVersion by remember { mutableStateOf(0) }
    val apps = remember(catalogVersion) {
        try {
            CatalogStore.loadAll(context)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Kurulu uygulamalar (sekme değişince / detay kapanınca tazelenir)
    val installedApps = remember(apps, tab, detailApp == null) {
        apps.mapNotNull { app ->
            Installer.installedVersion(context, app.packageName)?.let { app to it }
        }
    }
    // app.id -> son release (güncelleme kontrolü sonucu, sekmeler arası paylaşılır)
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

    // Açılışta bir kez güncelleme kontrolü (rozet için); sadece kurulu uygulamalar
    LaunchedEffect(apps) {
        if (installedApps.isNotEmpty()) checkUpdates(installedApps)
    }

    val updateCount = installedApps.count { (app, version) ->
        val r = updateResults[app.id]
        r != null && Installer.hasUpdate(version, r.tag)
    }

    Scaffold(
        bottomBar = {
            if (detailApp == null && !showAddRepo) {
                NavigationBar(containerColor = RaveSurface) {
                    Tab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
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
            val current = detailApp
            when {
                current != null -> DetailScreen(
                    app = current,
                    onBack = { detailApp = null }
                )
                showAddRepo -> AddRepoScreen(
                    onBack = { showAddRepo = false },
                    onAdded = {
                        catalogVersion++
                        showAddRepo = false
                        searchCategory = "Eklediklerim"
                        tab = Tab.SEARCH
                    }
                )
                else -> when (tab) {
                    Tab.DISCOVER -> DiscoverScreen(
                        apps = apps,
                        updateCount = updateCount,
                        onOpen = { detailApp = it },
                        onSearchClick = { tab = Tab.SEARCH },
                        onAddRepo = { showAddRepo = true },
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
                        onOpen = { detailApp = it }
                    )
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
            .padding(start = 16.dp, end = 8.dp, top = 24.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (onArrow != null) {
            IconButton(
                onClick = onArrow,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(RaveSurfaceVariant)
            ) {
                Icon(Icons.Filled.ArrowForward, contentDescription = "Tümünü gör")
            }
        }
    }
}

/** Yatay ikon satırındaki tek uygulama (F-Droid tarzı büyük ikon + isim). */
@Composable
private fun AppTile(app: CatalogApp, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(96.dp)
            .clickable { onClick() }
    ) {
        AppIcon(app = app, size = 88.dp)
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
    trailingColor: Color = RaveBlue,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppIcon(app = app, size = 56.dp)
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
                color = trailingColor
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
    updateCount: Int,
    onOpen: (CatalogApp) -> Unit,
    onSearchClick: () -> Unit,
    onAddRepo: () -> Unit,
    onCategory: (String) -> Unit,
    onMyApps: () -> Unit
) {
    val featured = remember(apps) { apps.filter { it.featured } }
    val popular = remember(apps) { apps.filter { it.popular } }
    val fresh = remember(apps) {
        apps.filter { !it.featured && !it.popular }.take(12)
            .ifEmpty { apps.take(12) }
    }
    val categories = remember(apps) {
        apps.groupingBy { it.category }.eachCount().entries
            .sortedByDescending { it.value }
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        // Başlık + repo ekle
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rave Store",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = RaveBlue
                )
                IconButton(
                    onClick = onAddRepo,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(RaveSurfaceVariant)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "GitHub repo linki ekle")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Arama çubuğu görünümü -> Ara sekmesi
            Surface(
                onClick = onSearchClick,
                shape = RoundedCornerShape(28.dp),
                color = RaveSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Uygulama ara",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        // Güncelleme bandı (Orion tarzı)
        if (updateCount > 0) {
            item {
                Card(
                    onClick = onMyApps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = RaveSurfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Update,
                            contentDescription = null,
                            tint = RaveBadgeGreen,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$updateCount güncelleme var",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Görmek için Uygulamalarım'a git",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }

        // Sizin İçin Önerilenler: büyük renkli kartlar
        if (featured.isNotEmpty()) {
            item { SectionHeader("Sizin İçin Önerilenler") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(featured, key = { it.id }) { app ->
                        val base = colorFor(app.id)
                        Card(
                            onClick = { onOpen(app) },
                            modifier = Modifier
                                .width(240.dp)
                                .height(200.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = base)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(base, base.copy(alpha = 0.55f))
                                        )
                                    )
                                    .padding(20.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    AppIcon(app = app, size = 76.dp)
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = app.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = app.category,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.75f)
                                    )
                                }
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
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(fresh, key = { it.id }) { app ->
                    AppTile(app = app, onClick = { onOpen(app) })
                }
            }
        }

        // En Popüler
        if (popular.isNotEmpty()) {
            item { SectionHeader("En Popüler", onArrow = onSearchClick) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(popular, key = { it.id }) { app ->
                        AppTile(app = app, onClick = { onOpen(app) })
                    }
                }
            }
        }

        // Kategoriye Göre Göz At
        item {
            SectionHeader("Kategoriye Göre Göz At")
            Text(
                text = "Bir kategoriye dokun, sadece o kategorideki uygulamaları gösterelim.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(categories, key = { it.key }) { (category, count) ->
                    val base = colorFor("kategori-$category")
                    Card(
                        onClick = { onCategory(category) },
                        modifier = Modifier
                            .width(150.dp)
                            .height(120.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = base)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Icon(
                                categoryIcon(category),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = category,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$count uygulama",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }

        // Tüm uygulamalar (ilk 8, devamı Ara'da)
        item { SectionHeader("Tüm Uygulamalar", onArrow = onSearchClick) }
        items(apps.take(8), key = { "all-${it.id}" }) { app ->
            AppRow(
                app = app,
                subtitle = app.description,
                trailing = app.category,
                onClick = { onOpen(app) }
            )
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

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
            shape = RoundedCornerShape(28.dp),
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

        // Repo ekleme kartı
        Card(
            onClick = onAddRepo,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = RaveSurfaceVariant)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = null,
                    tint = RaveBlue,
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
                    AppRow(
                        app = app,
                        subtitle = app.description,
                        trailing = app.category,
                        onClick = { onOpen(app) }
                    )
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
    onOpen: (CatalogApp) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var updatingAll by remember { mutableStateOf(false) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var updateProgress by remember { mutableStateOf(-1f) }

    val updates = installedApps.mapNotNull { (app, version) ->
        val r = updateResults[app.id]
        if (r != null && Installer.hasUpdate(version, r.tag)) {
            Triple(app, version, r)
        } else {
            null
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Text(
                text = "Uygulamalarım",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 20.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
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
                    enabled = updates.isNotEmpty() && !updatingAll,
                    shape = RoundedCornerShape(24.dp),
                    onClick = {
                        if (!Installer.canInstall(context)) {
                            updateStatus =
                                "Önce Rave Store'a uygulama kurma izni vermen gerekiyor."
                            Installer.openInstallPermissionSettings(context)
                        } else {
                            updatingAll = true
                            scope.launch {
                                var failures = 0
                                for ((app, _, r) in updates) {
                                    try {
                                        updateStatus = "${app.name} indiriliyor…"
                                        updateProgress = -1f
                                        val file = withContext(Dispatchers.IO) {
                                            Installer.downloadApk(
                                                context, r.downloadUrl, r.apkName
                                            ) { p -> updateProgress = p }
                                        }
                                        updateStatus =
                                            "${app.name} için kurulum ekranı açılıyor."
                                        Installer.launchInstall(context, file)
                                        // Kurulum ekranının açılması için kısa bekleme;
                                        // Android her güncellemede senden onay ister.
                                        delay(2000)
                                    } catch (e: Exception) {
                                        failures++
                                    }
                                }
                                updateStatus = if (failures == 0) {
                                    "Tüm güncellemeler sırayla açıldı."
                                } else {
                                    "$failures güncelleme indirilemedi."
                                }
                                updatingAll = false
                            }
                        }
                    }
                ) {
                    Text(if (updatingAll) "Güncelleniyor…" else "Tümünü güncelle")
                }
            }
            Text(
                text = "Android, her kurulumda senden onay ister; \"Tümünü güncelle\" " +
                    "güncellemeleri sırayla indirip kurulum ekranlarını açar.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            if (updatingAll) {
                if (updateProgress >= 0f) {
                    LinearProgressIndicator(
                        progress = { updateProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        color = RaveBlue
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        color = RaveBlue
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (updateStatus != null) {
                Text(
                    text = updateStatus!!,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            OutlinedButton(
                enabled = !checking && installedApps.isNotEmpty(),
                onClick = onCheck,
                shape = RoundedCornerShape(24.dp),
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
                    CircularProgressIndicator(color = RaveBlue, modifier = Modifier.size(20.dp))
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
                AppRow(
                    app = app,
                    subtitle = "$version → ${r.tag} • ${formatSize(r.apkSizeBytes)}",
                    trailing = "Güncelle",
                    trailingColor = RaveBadgeGreen,
                    onClick = { onOpen(app) }
                )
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
            tint = RaveBlue,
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
private fun DetailScreen(app: CatalogApp, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var release by remember(app.id) { mutableStateOf<ReleaseInfo?>(null) }
    var loading by remember(app.id) { mutableStateOf(true) }
    var error by remember(app.id) { mutableStateOf<String?>(null) }
    var downloading by remember(app.id) { mutableStateOf(false) }
    var progress by remember(app.id) { mutableStateOf(-1f) }
    var status by remember(app.id) { mutableStateOf<String?>(null) }
    val installed = remember(app.id) { Installer.installedVersion(context, app.packageName) }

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
                .background(RaveSurfaceVariant)
        ) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
        }
        Spacer(modifier = Modifier.height(20.dp))

        // Büyük ikon + isim
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIcon(app = app, size = 96.dp)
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
                    shape = RoundedCornerShape(12.dp),
                    color = RaveSurfaceVariant
                ) {
                    Text(
                        text = app.category,
                        style = MaterialTheme.typography.labelLarge,
                        color = RaveBlue,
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
                    CircularProgressIndicator(color = RaveBlue)
                    Text("  Son sürüm kontrol ediliyor…")
                }
            }
            error != null -> {
                Text("Hata: $error", color = MaterialTheme.colorScheme.error)
            }
            release != null -> {
                val r = release!!
                val update = Installer.hasUpdate(installed, r.tag)

                if (downloading) {
                    if (progress >= 0f) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = RaveBlue
                        )
                        Text("İndiriliyor: %${(progress * 100).toInt()}")
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = RaveBlue
                        )
                        Text("İndiriliyor…")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Button(
                    enabled = !downloading,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    onClick = {
                        if (!Installer.canInstall(context)) {
                            status = "Önce Rave Store'a uygulama kurma izni vermen gerekiyor."
                            Installer.openInstallPermissionSettings(context)
                        } else {
                            downloading = true
                            progress = -1f
                            status = null
                            scope.launch {
                                try {
                                    val file = withContext(Dispatchers.IO) {
                                        Installer.downloadApk(context, r.downloadUrl, r.apkName) { p ->
                                            progress = p
                                        }
                                    }
                                    status = "İndirme bitti, kurulum ekranı açılıyor."
                                    Installer.launchInstall(context, file)
                                } catch (e: Exception) {
                                    status = "İndirme başarısız: ${e.message}"
                                } finally {
                                    downloading = false
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        text = when {
                            downloading -> "İndiriliyor…"
                            installed == null -> "Kur"
                            update -> "Güncelle"
                            else -> "Tekrar Kur"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (update) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Güncelleme var: $installed → ${r.tag}",
                        color = RaveBadgeGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (status != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(status!!)
                }

                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = RaveSurface)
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
                    Text(r.notes.take(4000), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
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
                .background(RaveSurfaceVariant)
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
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            shape = RoundedCornerShape(28.dp),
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
                            // Fastlane ikonu varsa gösterilir, yoksa harf avatarı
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
            shape = RoundedCornerShape(28.dp),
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
