package app.ravestore

import java.util.Locale

/** One release's notes, shown in the "What's New" dialog after an update. */
data class ReleaseNotes(
    val versionCode: Int,
    val versionName: String,
    val newItems: List<String>,
    val fixItems: List<String>
)

/**
 * Built-in changelog. Add an entry here for every release; the dialog
 * shows every entry newer than the version the user last saw.
 */
object WhatsNew {

    private fun tr(): Boolean = Locale.getDefault().language == "tr"

    private fun notes(
        versionCode: Int,
        versionName: String,
        newEn: List<String>,
        newTr: List<String>,
        fixEn: List<String>,
        fixTr: List<String>
    ): ReleaseNotes = ReleaseNotes(
        versionCode = versionCode,
        versionName = versionName,
        newItems = if (tr()) newTr else newEn,
        fixItems = if (tr()) fixTr else fixEn
    )

    private fun all(): List<ReleaseNotes> = listOf(
        notes(
            versionCode = 22,
            versionName = "1.2.1",
            newEn = listOf(),
            newTr = listOf(),
            fixEn = listOf(
                "Batch Uninstaller now actually uninstalls instead of skipping every app",
                "Wi-Fi QR scanner reads photos from the gallery reliably",
                "Tap sound only plays on the bottom tab buttons, and not when tapping the tab you are already on"
            ),
            fixTr = listOf(
                "Toplu kaldırıcı artık uygulamaları gerçekten kaldırıyor, hepsini atlamıyor",
                "Wi-Fi QR tarayıcı galerideki fotoğrafları güvenilir şekilde okuyor",
                "Tıklama sesi sadece alttaki sekme tuşlarında çıkıyor, olduğun sekmenin tuşuna basınca çıkmıyor"
            )
        ),
        notes(
            versionCode = 21,
            versionName = "1.2.0",
            newEn = listOf(
                "What's New screen: after every update you now see what changed, split into New and Fixes",
                "Floating liquid-glass tab bar",
                "Theme presets (AMOLED, Graphite, Midnight, Deep Purple, Forest, Light) and 4 new accent colors",
                "Redesigned Settings with grouped sections",
                "Discover sections now rotate daily, so the home screen changes every day",
                "Popular in each category rows on Discover (Tools, Media, Security and more)",
                "New Other tab with built-in tools: APK extractor, QR share, device info and a batch uninstaller you can sort by size or date",
                "Wi-Fi QR scanner: scan a Wi-Fi QR code with the camera or from the gallery and see its password"
            ),
            newTr = listOf(
                "What's New ekranı: her güncellemeden sonra neler değiştiğini artık görüyorsun, Yeni ve Düzeltmeler diye ayrılmış",
                "Havada duran liquid glass sekme çubuğu",
                "Tema presetleri (AMOLED, Grafit, Gece Mavisi, Derin Mor, Orman, Açık) ve 4 yeni vurgu rengi",
                "Gruplu bölümlerle yenilenmiş Ayarlar ekranı",
                "Keşfet bölümleri artık her gün değişiyor, ana ekran her gün farklı",
                "Keşfet'te kategori başına popüler uygulamalar (Araçlar, Medya, Güvenlik ve daha fazlası)",
                "Kendi araçlarıyla yeni Diğer sekmesi: APK çıkarıcı, QR ile paylaş, cihaz bilgisi ve boyuta/tarihe göre sıralanabilen toplu kaldırıcı",
                "Wi-Fi QR tarayıcı: Wi-Fi QR kodunu kamerayla veya galeriden tara, şifresini gör"
            ),
            fixEn = listOf(
                "Update checks no longer blame the GitHub limit when it is not exhausted",
                "Performance improvements: smoother scrolling and a lighter animated background",
                "Smooth animated transitions when switching tabs",
                "Batch uninstaller can show real total app sizes (app + data + cache) with usage access"
            ),
            fixTr = listOf(
                "Güncelleme kontrolleri artık sınır dolmamışken GitHub sınırını suçlamıyor",
                "Performans iyileştirmeleri: daha akıcı kaydırma ve daha hafif animasyonlu arka plan",
                "Sekmeler arası geçişte akıcı animasyon",
                "Toplu kaldırıcı, kullanım erişimiyle gerçek toplam boyutları (uygulama + veri + önbellek) gösterebiliyor"
            )
        ),
        notes(
            versionCode = 20,
            versionName = "1.1.2",
            newEn = emptyList(),
            newTr = emptyList(),
            fixEn = listOf("UI sounds replaced with a softer deep-pop sound"),
            fixTr = listOf("Arayüz sesleri daha yumuşak derin pop sesiyle değiştirildi")
        ),
        notes(
            versionCode = 19,
            versionName = "1.1.1",
            newEn = listOf(
                "APK signature and SHA-256 checks before installing",
                "Split APK (APKM/XAPK) support",
                "Developer and architecture info on app pages",
                "Stable / pre-release filter in the version picker"
            ),
            newTr = listOf(
                "Kurulum öncesi APK imza ve SHA-256 kontrolü",
                "Split APK (APKM/XAPK) desteği",
                "Uygulama sayfalarında geliştirici ve mimari bilgisi",
                "Sürüm seçicide kararlı / ön sürüm filtresi"
            ),
            fixEn = listOf(
                "UI sounds are much quieter now, with a small tick when you reach the top",
                "Warning when an update is signed with a different key"
            ),
            fixTr = listOf(
                "Arayüz sesleri artık çok daha kısık, en üste çıkınca küçük bir tık sesi var",
                "Güncelleme farklı anahtarla imzalanmışsa uyarı"
            )
        )
    )

    /**
     * Notes for versions in (lastSeenVersionCode, currentVersionCode],
     * newest first. A lastSeen of 0 (first run with this feature)
     * shows the three most recent releases.
     */
    fun forUpdate(lastSeenVersionCode: Int, currentVersionCode: Int): List<ReleaseNotes> {
        val entries = all().filter { it.versionCode <= currentVersionCode }
        return if (lastSeenVersionCode <= 0) {
            entries.take(3)
        } else {
            entries.filter { it.versionCode > lastSeenVersionCode }
        }
    }
}
