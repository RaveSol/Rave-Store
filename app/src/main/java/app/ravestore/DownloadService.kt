package app.ravestore

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

/**
 * İndirme sürerken süreci ayakta tutan foreground service.
 * Asıl indirme işini DownloadManager yapar; bu servis sadece
 * bildirimi gösterir ve Android'in uygulamayı öldürmesini engeller.
 */
class DownloadService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        DownloadNotifications.ensureChannel(this)
        val notification = DownloadNotifications.progressNotification(
            this,
            title = "Rave Store",
            text = "İndirme hazırlanıyor…",
            progress = -1
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    DownloadNotifications.PROGRESS_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(DownloadNotifications.PROGRESS_ID, notification)
            }
        } catch (e: Exception) {
            // Servis başlatılamazsa indirme uygulama içi ilerlemeyle sürer.
            stopSelf()
        }
        return START_NOT_STICKY
    }
}

object DownloadNotifications {
    const val CHANNEL_ID = "rave_downloads"
    const val PROGRESS_ID = 1001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "İndirmeler",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "APK indirme ilerlemesi ve tamamlanma bildirimi"
                }
            )
        }
    }

    /** Android 13+ bildirim izni var mı? Yoksa uygulama içi pop-up yine çalışır. */
    fun canNotify(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun progressNotification(
        context: Context,
        title: String,
        text: String,
        progress: Int
    ): Notification {
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppIntent(context))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        if (progress in 0..100) {
            builder.setProgress(100, progress, false)
        } else {
            builder.setProgress(0, 0, true)
        }
        return builder.build()
    }

    fun showProgress(context: Context, appName: String, progress: Float) {
        if (!canNotify(context)) return
        ensureChannel(context)
        val percent = if (progress >= 0f) (progress * 100).toInt() else -1
        val text = if (percent >= 0) "İndiriliyor: %$percent" else "İndiriliyor…"
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(
            PROGRESS_ID,
            progressNotification(context, appName, text, percent)
        )
    }

    fun showDone(context: Context, appName: String) {
        if (!canNotify(context)) return
        ensureChannel(context)
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(PROGRESS_ID)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("$appName indi")
            .setContentText("Kurmak için Rave Store'u aç.")
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        // Her uygulama için ayrı bildirim kimliği
        manager.notify(2000 + (appName.hashCode() and 0x3FF), notification)
    }

    fun showFailed(context: Context, appName: String, error: String?) {
        if (!canNotify(context)) return
        ensureChannel(context)
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(PROGRESS_ID)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle("$appName indirilemedi")
            .setContentText(error ?: "Bilinmeyen hata")
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        manager.notify(3000 + (appName.hashCode() and 0x3FF), notification)
    }

    fun cancelProgress(context: Context) {
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(PROGRESS_ID)
    }
}
