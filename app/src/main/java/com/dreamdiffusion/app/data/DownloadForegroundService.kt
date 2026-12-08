package com.dreamdiffusion.app.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.dreamdiffusion.app.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class DownloadForegroundService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var currentJob: Job? = null
    private var lastNotifyMs = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                ModelDownloader.requestCancel()
                currentJob?.cancel()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val modelId = intent.getStringExtra(EXTRA_MODEL_ID) ?: return START_NOT_STICKY
                val spec = ModelCatalog.builtInModels.firstOrNull { it.id == modelId } ?: return START_NOT_STICKY
                if (currentJob?.isActive == true) return START_STICKY

                val initial = buildNotification(
                    title = "Downloading ${spec.name}",
                    text = "Connecting (resumable)…",
                    percent = 0,
                    indeterminate = true
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(NOTIF_ID, initial, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
                } else {
                    startForeground(NOTIF_ID, initial)
                }

                currentJob = serviceScope.launch {
                    val result = ModelDownloader.downloadModel(applicationContext, spec) { p ->
                        val now = System.currentTimeMillis()
                        if (now - lastNotifyMs >= 800L) {
                            lastNotifyMs = now
                            val pct = (p.fraction * 100f).toInt().coerceIn(0, 100)
                            val speedMb = p.speedBytesPerSec / (1024.0 * 1024.0)
                            val subtitle = when {
                                p.stepLabel.startsWith("Extracting") -> p.stepLabel
                                p.isRetrying -> "Reconnecting… (${ModelCatalog.formatSize(p.downloadedBytes)} saved)"
                                else -> "${ModelCatalog.formatSize(p.downloadedBytes)} / ${ModelCatalog.formatSize(p.totalBytes)} · ${String.format("%.1f", speedMb)} MB/s"
                            }
                            updateNotification(
                                buildNotification("Downloading ${p.modelName}", subtitle, pct, false)
                            )
                        }
                    }

                    stopForeground(STOP_FOREGROUND_REMOVE)
                    val nm = getSystemService(NotificationManager::class.java)
                    if (result.isSuccess) {
                        nm.notify(
                            NOTIF_DONE_ID,
                            buildNotification("${spec.name} Ready!", "Tap to generate offline images", 100, false, ongoing = false)
                        )
                    }
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "Model Downloads",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Resumable offline AI model downloads"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun updateNotification(notification: Notification) {
        try {
            getSystemService(NotificationManager::class.java).notify(NOTIF_ID, notification)
        } catch (_: Throwable) {
        }
    }

    private fun buildNotification(
        title: String,
        text: String,
        percent: Int,
        indeterminate: Boolean,
        ongoing: Boolean = true
    ): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancelIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, DownloadForegroundService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openIntent)
            .setOngoing(ongoing)
            .setOnlyAlertOnce(true)
            .apply {
                if (ongoing) {
                    setProgress(100, percent, indeterminate)
                    addAction(android.R.drawable.ic_menu_close_clear_cancel, "Pause", cancelIntent)
                } else {
                    setSmallIcon(android.R.drawable.stat_sys_download_done)
                    setAutoCancel(true)
                }
            }
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "dream_model_downloads"
        private const val NOTIF_ID = 4001
        private const val NOTIF_DONE_ID = 4002
        private const val ACTION_START = "com.dreamdiffusion.START_DOWNLOAD"
        private const val ACTION_CANCEL = "com.dreamdiffusion.CANCEL_DOWNLOAD"
        private const val EXTRA_MODEL_ID = "model_id"

        fun start(context: Context, modelId: String) {
            val intent = Intent(context, DownloadForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_MODEL_ID, modelId)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun cancel(context: Context) {
            ModelDownloader.requestCancel()
            val intent = Intent(context, DownloadForegroundService::class.java).apply {
                action = ACTION_CANCEL
            }
            context.startService(intent)
        }
    }
}
