package app.ravestore

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import java.io.File

/**
 * App-wide Coil configuration: generous memory + disk caches so app
 * icons load once and then appear instantly on every tab switch.
 * Cache headers are ignored because icon URLs are stable raw-file
 * links; the disk cache is what makes repeat visits fast.
 */
class RaveStoreApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        // Disk cache + rate-limit state for the GitHub API client.
        GitHubApi.init(this)
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(cacheDir, "image_cache"))
                    .maxSizePercent(0.05)
                    .build()
            }
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
}
