package com.focusclock.android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.focusclock.android.MainActivity
import com.focusclock.android.R
import com.focusclock.android.domain.StatsAggregator

/**
 * 桌面小组件：实时展示当前专注模式、状态、倒计时/正计时数字、任务标题与进度条。
 */
class FocusAppWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
        val title = prefs.getString("title", "自由专注") ?: "自由专注"
        val mode = prefs.getString("mode", "倒计时") ?: "倒计时"
        val status = prefs.getString("status", "就绪") ?: "就绪"
        val digits = prefs.getString("digits", "25:00") ?: "25:00"
        val progress = prefs.getInt("progress", 0).coerceIn(0, 100)

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_focus_clock)
            views.setTextViewText(R.id.widget_mode, "自律钟 · $mode")
            views.setTextViewText(R.id.widget_status, status)
            views.setTextViewText(R.id.widget_digits, digits)
            views.setTextViewText(R.id.widget_title, title)
            views.setProgressBar(R.id.widget_progress, 100, progress, false)

            val launchIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    companion object {
        private const val WIDGET_PREFS = "focus_widget_state"

        fun pushUpdate(
            context: Context,
            title: String,
            modeRaw: String,
            isRunning: Boolean,
            isPaused: Boolean,
            displaySeconds: Int,
            totalSeconds: Int,
        ) {
            val status = when {
                !isRunning -> "就绪"
                isPaused -> "已暂停"
                else -> "专注中"
            }
            val modeLabel = if (modeRaw == "countdown") "倒计时" else "正计时"
            val progress = if (modeRaw == "countdown" && totalSeconds > 0 && isRunning) {
                ((totalSeconds - displaySeconds).toFloat() / totalSeconds * 100f).toInt().coerceIn(0, 100)
            } else 0

            context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString("title", title.ifBlank { "自由专注" })
                .putString("mode", modeLabel)
                .putString("status", status)
                .putString("digits", StatsAggregator.formatClockDigits(displaySeconds))
                .putInt("progress", progress)
                .apply()

            runCatching {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, FocusAppWidgetProvider::class.java))
                if (ids.isNotEmpty()) {
                    val intent = Intent(context, FocusAppWidgetProvider::class.java).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    }
                    context.sendBroadcast(intent)
                }
            }
        }
    }
}
