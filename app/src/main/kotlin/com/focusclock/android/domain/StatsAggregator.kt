package com.focusclock.android.domain

import com.focusclock.android.data.ColorSwatches
import com.focusclock.android.data.FocusRecord
import com.focusclock.android.data.FocusTask
import com.focusclock.android.data.PieSlice
import com.focusclock.android.data.StatsRange
import com.focusclock.android.data.TaskFocusSummary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object StatsAggregator {
    private const val DAY_MILLIS = 86_400_000L
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun filterRecords(records: List<FocusRecord>, range: StatsRange, anchorEpochDay: Long): List<FocusRecord> {
        val windowDays = when (range) {
            StatsRange.DAY -> 1L
            StatsRange.WEEK -> 7L
            StatsRange.MONTH -> 30L
        }
        val startMillis = (anchorEpochDay - windowDays + 1L) * DAY_MILLIS
        val endMillis = (anchorEpochDay + 1L) * DAY_MILLIS
        return records.filter { it.completedAtMillis in startMillis..endMillis }
    }

    fun recordsForDay(records: List<FocusRecord>, epochDay: Long): List<FocusRecord> {
        val start = epochDay * DAY_MILLIS
        val end = (epochDay + 1L) * DAY_MILLIS
        return records.filter { it.completedAtMillis in start until end }
            .sortedByDescending { it.completedAtMillis }
    }

    fun summarizeByTask(tasks: List<FocusTask>, records: List<FocusRecord>): List<TaskFocusSummary> {
        val grouped = records.filter { !it.taskId.isNullOrBlank() }.groupBy { it.taskId }
        return tasks.map { task ->
            val list = grouped[task.id].orEmpty()
            TaskFocusSummary(task = task, totalSeconds = list.sumOf { it.durationSeconds }, sessionCount = list.size)
        }
    }

    fun buildPieSlices(records: List<FocusRecord>): List<PieSlice> {
        val valid = records.filter { it.durationSeconds > 0 }
        if (valid.isEmpty()) return emptyList()
        val grouped = valid.groupBy { it.category.ifBlank { it.taskTitle.ifBlank { "Focus" } } }
            .entries
            .map { (label, items) -> Triple(label, items.sumOf { it.durationSeconds }, items.first().colorHex) }
            .sortedByDescending { it.second }
        val total = grouped.sumOf { it.second }.toFloat().coerceAtLeast(1f)
        return grouped.mapIndexed { idx, (label, seconds, hex) ->
            val fallback = ColorSwatches.parseColor(ColorSwatches.themes[idx % ColorSwatches.themes.size].hex)
            PieSlice(label, seconds, seconds / total, if (hex.isNotBlank()) ColorSwatches.parseColor(hex, fallback) else fallback)
        }
    }

    fun formatDurationSummary(totalSeconds: Int): String {
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        return if (h > 0) "${h}h ${m}m" else "${m}m"
    }

    fun formatClockDigits(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }

    fun formatEpochDay(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(dateFormatter)

    fun formatMillisDate(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().format(dateFormatter)
}
