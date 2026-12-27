package app.ravestore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val RaveBlue = Color(0xFF6EC6FF)
private val RaveColorScheme = darkColorScheme(
    primary = RaveBlue,
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0D1117),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF161B22),
    onSurfaceVariant = Color(0xFFB0BEC5)
)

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

private enum class Tab(val label: String) {
    STORE("Mağaza"),
    INSTALLED("Kurulu"),
    ADD("Repo Ekle")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RaveStoreApp() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(Tab.STORE) }
    var detailApp by remember { mutableStateOf<CatalogApp?>(null) }
    // Katalog sürümü değişince listeyi yeniden yüklemek için sayaç
    var catalogVersion by remember { mutableStateOf(0) }
    val apps = remember(catalogVersion) {
        try {
            CatalogStore.loadAll(context)
        } catch (e: Exception) {
            emptyList()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = detailApp?.name ?: "Rave Store",
                        fontWeight = FontWeight.Bold,
                        color = RaveBlue
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                )
            )
        },
        bottomBar = {
            if (detailApp == null) {
                NavigationBar(containerColor = Color(0xFF0D1117)) {
                    Tab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
                            icon = { Text(t.label.first().toString()) },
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
            if (current != null) {
                DetailScreen(app = current, onBack = { detailApp = null })
            } else {
                when (tab) {
                    Tab.STORE -> StoreScreen(apps = apps, onOpen = { detailApp = it })
                    Tab.INSTALLED -> InstalledScreen(apps = apps, onOpen = { detailApp = it })
                    Tab.ADD -> AddRepoScreen(onAdded = {
                        catalogVersion++
                        tab = Tab.STORE
                    })
                }
            }
        }
    }
}

@Composable
private fun StoreScreen(apps: List<CatalogApp>, onOpen: (CatalogApp) -> Unit) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tümü") }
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
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Uygulama ara") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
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
        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Sonuç bulunamadı.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { app ->
                    AppCard(app = app, subtitle = null, badge = null, onClick = { onOpen(app) })
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AppCard(
    app: CatalogApp,
    subtitle: String?,
    badge: String?,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1117))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(app.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (badge != null) {
                    Text(badge, color = RaveBlue, style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                app.id,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(app.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                subtitle ?: app.category,
                style = MaterialTheme.typography.labelMedium,
                color = RaveBlue
            )
        }
    }
}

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
        TextButton(onClick = onBack) { Text("← Geri") }
        Text(app.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            app.repoUrl,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(app.description)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Kategori: ${app.category}", color = RaveBlue)
        if (installed != null) {
            Text("Kurulu sürüm: $installed", color = RaveBlue)
        }
        Spacer(modifier = Modifier.height(16.dp))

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
                Text("Son sürüm: ${r.tag}", fontWeight = FontWeight.Bold)
                if (update) {
                    Text("Güncelleme var!", color = RaveBlue, fontWeight = FontWeight.Bold)
                }
                if (r.publishedAt.isNotBlank()) {
                    Text("Yayın tarihi: ${r.publishedAt.take(10)}")
                }
                Text("Dosya: ${r.apkName} (${formatSize(r.apkSizeBytes)})")
                Spacer(modifier = Modifier.height(16.dp))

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
                    modifier = Modifier.fillMaxWidth(),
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
                        when {
                            downloading -> "İndiriliyor…"
                            installed == null -> "İndir ve Kur"
                            update -> "Güncelle"
                            else -> "Tekrar Kur"
                        }
                    )
                }
                if (status != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(status!!)
                }
                if (r.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Sürüm notları", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(r.notes.take(4000), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun InstalledScreen(apps: List<CatalogApp>, onOpen: (CatalogApp) -> Unit) {
    val context = LocalContext.current
    // app.id -> kurulu sürüm
    val installedApps = remember(apps) {
        apps.mapNotNull { app ->
            Installer.installedVersion(context, app.packageName)?.let { app to it }
        }
    }
    // app.id -> son release etiketi (güncelleme kontrolü sonucu)
    val latestTags = remember { mutableStateMapOf<String, String>() }
    var checking by remember { mutableStateOf(false) }
    var checkError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            enabled = !checking && installedApps.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                checking = true
                checkError = null
                scope.launch {
                    var failures = 0
                    for ((app, _) in installedApps) {
                        try {
                            val r = withContext(Dispatchers.IO) {
                                GitHubApi.fetchLatestRelease(app.owner, app.repo)
                            }
                            latestTags[app.id] = r.tag
                        } catch (e: Exception) {
                            failures++
                        }
                    }
                    if (failures > 0) {
                        checkError = "$failures uygulama kontrol edilemedi (ağ veya GitHub sınırı olabilir)."
                    }
                    checking = false
                }
            }
        ) {
            Text(if (checking) "Kontrol ediliyor…" else "Güncellemeleri Kontrol Et")
        }
        if (checkError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(checkError!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (installedApps.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Katalogdaki uygulamalardan kurulu olan yok.")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(installedApps, key = { it.first.id }) { (app, version) ->
                    val tag = latestTags[app.id]
                    val badge = when {
                        tag == null -> null
                        Installer.hasUpdate(version, tag) -> "Güncelleme var: $tag"
                        else -> "Güncel"
                    }
                    AppCard(
                        app = app,
                        subtitle = "Kurulu sürüm: $version",
                        badge = badge,
                        onClick = { onOpen(app) }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AddRepoScreen(onAdded: () -> Unit) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "GitHub repo linki ekle",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Release sayfasında APK yayınlayan bir repo ekle. " +
                "Örnek: TeamNewPipe/NewPipe veya https://github.com/TeamNewPipe/NewPipe"
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                error = null
            },
            label = { Text("owner/repo veya GitHub linki") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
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
                            packageName = ""
                        )
                    )
                    onAdded()
                }
            }
        ) {
            Text("Mağazaya Ekle")
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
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
