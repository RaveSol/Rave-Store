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
 * Foreground service that keeps the process alive while a download
 * runs. DownloadManager does the actual work; this service only shows
 * the notification and stops Android from killing the app.
 */
class DownloadService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        DownloadNotifications.ensureChannel(this)
        val notification = DownloadNotifications.progressNotification(
            this,
            title = getString(R.string.app_name),
            text = LocaleHelper.wrap(this).getString(R.string.preparing_download),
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
            // If the service cannot start, the download continues in-app.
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
        val localized = LocaleHelper.wrap(context)
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    localized.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description =
                        localized.getString(R.string.notification_channel_desc)
                }
            )
        }
    }

    /** Android 13+ notification permission? Without it the in-app popup still works. */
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
        val localized = LocaleHelper.wrap(context)
        val text = if (percent >= 0) {
            localized.getString(R.string.notification_downloading_percent, percent)
        } else {
            localized.getString(R.string.notification_downloading)
        }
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
            .setContentTitle(
                LocaleHelper.wrap(context)
                    .getString(R.string.download_done_title, appName)
            )
            .setContentText(
                LocaleHelper.wrap(context)
                    .getString(R.string.notification_done_text)
            )
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        // A separate notification id per app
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
            .setContentTitle(
                LocaleHelper.wrap(context)
                    .getString(R.string.download_failed_title, appName)
            )
            .setContentText(
                error ?: LocaleHelper.wrap(context)
                    .getString(R.string.unknown_error)
            )
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        manager.notify(3000 + (appName.hashCode() and 0x3FF), notification)
    }

    /** Split-bundle install outcome (session installs report async). */
    fun showInstallResult(context: Context, message: String, success: Boolean) {
        if (!canNotify(context)) return
        ensureChannel(context)
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(
                if (success) android.R.drawable.stat_sys_download_done
                else android.R.drawable.stat_notify_error
            )
            .setContentTitle(
                LocaleHelper.wrap(context).getString(R.string.app_name)
            )
            .setContentText(message)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        manager.notify(4000, notification)
    }

    fun cancelProgress(context: Context) {
        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(PROGRESS_ID)
    }
}
