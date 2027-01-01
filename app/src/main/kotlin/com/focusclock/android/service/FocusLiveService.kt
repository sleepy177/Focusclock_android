package com.focusclock.android.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.focusclock.android.MainActivity
import com.focusclock.android.R
import com.focusclock.android.domain.StatsAggregator

/**
 * 1:1 复刻 FocusLiveActivityWidget + FocusActivityAttributes.ContentState 的「上岛」实时活动服务。
 * 由 FocusViewModel 在开始/暂停/恢复/每秒走时/结束时自动驱动更新。
 */
class FocusLiveService : Service() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel()
        if (intent?.action == ACTION_STOP) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val modeRaw = intent?.getStringExtra(EXTRA_MODE_RAW) ?: "countdown"
        val title = intent?.getStringExtra(EXTRA_TITLE)?.ifBlank { "自由专注" } ?: "自律钟"
        val isPaused = intent?.getBooleanExtra(EXTRA_IS_PAUSED, false) ?: false
        val isCompleted = intent?.getBooleanExtra(EXTRA_IS_COMPLETED, false) ?: false
        val totalSeconds = intent?.getIntExtra(EXTRA_TOTAL_SECONDS, 0) ?: 0
        val frozenSeconds = intent?.getIntExtra(EXTRA_FROZEN_SECONDS, 0) ?: 0

        val status = when {
            isCompleted -> "已完成"
            isPaused -> "已暂停"
            modeRaw == "countdown" -> "倒计时进行中"
            else -> "正计时进行中"
        }
        val progress = if (modeRaw == "countdown" && totalSeconds > 0) {
            ((totalSeconds - frozenSeconds).toFloat() / totalSeconds * 100f).toInt().coerceIn(0, 100)
        } else 0

        val launchIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText("$status · ${StatsAggregator.formatClockDigits(frozenSeconds)}")
            .setContentIntent(pendingIntent)
            .setOngoing(!isCompleted)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        if (modeRaw == "countdown" && totalSeconds > 0) {
            builder.setProgress(100, if (isCompleted) 100 else progress, false)
        }

        startForeground(NOTIFICATION_ID, builder.build())
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun ensureChannel() {
        val manager = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.focus_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.focus_channel_desc)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "focus_live_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.focusclock.android.action.STOP_LIVE"
        const val EXTRA_MODE_RAW = "modeRaw"
        const val EXTRA_TITLE = "title"
        const val EXTRA_COLOR_HEX = "colorHex"
        const val EXTRA_IS_PAUSED = "isPaused"
        const val EXTRA_IS_COMPLETED = "isCompleted"
        const val EXTRA_TOTAL_SECONDS = "totalSeconds"
        const val EXTRA_FROZEN_SECONDS = "frozenSeconds"

        fun update(
            context: Context,
            modeRaw: String,
            title: String,
            colorHex: String,
            isPaused: Boolean,
            isCompleted: Boolean,
            totalSeconds: Int,
            displaySeconds: Int,
        ) {
            runCatching {
                val intent = Intent(context, FocusLiveService::class.java).apply {
                    putExtra(EXTRA_MODE_RAW, modeRaw)
                    putExtra(EXTRA_TITLE, title)
                    putExtra(EXTRA_COLOR_HEX, colorHex)
                    putExtra(EXTRA_IS_PAUSED, isPaused)
                    putExtra(EXTRA_IS_COMPLETED, isCompleted)
                    putExtra(EXTRA_TOTAL_SECONDS, totalSeconds)
                    putExtra(EXTRA_FROZEN_SECONDS, displaySeconds)
                }
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stop(context: Context) {
            runCatching {
                val intent = Intent(context, FocusLiveService::class.java).apply {
                    action = ACTION_STOP
                }
                context.startService(intent)
            }
        }
    }
}
