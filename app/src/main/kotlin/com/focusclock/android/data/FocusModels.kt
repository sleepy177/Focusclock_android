package com.focusclock.android.data

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class DockTab(val rawValue: Int) {
    TIMER(0),
    READINESS(2),
    TASKS(3),
    TIMELINE(4),
    SETTINGS(5);

    val primaryDockTab: DockTab get() = if (this == READINESS) TIMELINE else this

    companion object {
        val primaryTabs = listOf(TIMER, TASKS, TIMELINE, SETTINGS)
    }
}

sealed interface TimelineRoute {
    data object Readiness : TimelineRoute
    data class Day(val epochDay: Long) : TimelineRoute
}

/**
 * 原版 GlassAppearance（liquidGlass / frosted）→ 安卓版 1:1 对应：
 * LIQUID_GLASS（液态玻璃）与 FLUID（流体）。
 */
enum class SurfaceAppearance(val rawValue: String) {
    LIQUID_GLASS("liquidGlass"),
    FLUID("fluid");

    companion object {
        fun fromRaw(raw: String?): SurfaceAppearance = when (raw) {
            "fluid", "frosted" -> FLUID
            else -> LIQUID_GLASS
        }
    }
}

enum class ClockMode(val rawValue: String) {
    COUNTDOWN("countdown"),
    STOPWATCH("stopwatch");

    companion object {
        fun fromRaw(raw: String?): ClockMode =
            entries.firstOrNull { it.rawValue == raw } ?: COUNTDOWN
    }
}

enum class FocusTaskPriority(val rawValue: String) {
    LOW("low"),
    NORMAL("normal"),
    HIGH("high");

    companion object {
        fun fromRaw(raw: String?): FocusTaskPriority =
            entries.firstOrNull { it.rawValue == raw } ?: NORMAL
    }
}

enum class CognitiveLoad(val rawValue: String) {
    HIGH("high"),
    MEDIUM("medium"),
    LOW("low"),
    RECOVERY("recovery");

    companion object {
        fun fromRaw(raw: String?): CognitiveLoad =
            entries.firstOrNull { it.rawValue == raw } ?: MEDIUM
    }
}

enum class ReadinessLevel(val rawValue: String) {
    LOW("low"),
    MODERATE("moderate"),
    HIGH("high"),
}

enum class StatsRange(val rawValue: String) {
    DAY("day"),
    WEEK("week"),
    MONTH("month"),
}

enum class AppLanguage(val rawValue: String, val displayName: String) {
    ZH_HANS("zh-Hans", "中文"),
    EN("en", "English"),
    KO("ko", "한국어"),
    JA("ja", "日本語"),
    RU("ru", "Русский");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.rawValue == raw } ?: ZH_HANS
    }
}

data class SavedBgImage(
    val id: String = UUID.randomUUID().toString(),
    val path: String,
    val isDark: Boolean = false,
)

data class ColorSwatchOption(
    val id: String,
    val labelZh: String,
    val hex: String,
)

object ColorSwatches {
    val themes = listOf(
        ColorSwatchOption("blue", "湛蓝", "#0A84FF"),
        ColorSwatchOption("teal", "青碧", "#30B0C7"),
        ColorSwatchOption("green", "森绿", "#34C759"),
        ColorSwatchOption("purple", "星紫", "#AF52DE"),
        ColorSwatchOption("orange", "琥珀", "#FF9500"),
        ColorSwatchOption("rose", "绯红", "#FF375F"),
    )

    val backgrounds = listOf(
        ColorSwatchOption("auto", "自动", ""),
        ColorSwatchOption("ocean", "海蓝", "#0E2B52"),
        ColorSwatchOption("mist", "雾蓝", "#EAF2FF"),
        ColorSwatchOption("mint", "薄荷", "#E6F5F0"),
        ColorSwatchOption("iris", "鸢尾", "#EFEAFF"),
        ColorSwatchOption("peach", "暖桃", "#FFF1E6"),
    )

    fun parseColor(hex: String?, fallback: Color = Color(0xFF0A84FF)): Color {
        if (hex.isNullOrBlank()) return fallback
        return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)
    }
}

data class FocusTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String = "",
    val priority: FocusTaskPriority = FocusTaskPriority.NORMAL,
    val estimatedMinutes: Int = 25,
    val dueDateMillis: Long? = null,
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val mode: ClockMode = ClockMode.COUNTDOWN,
    val cognitiveLoad: CognitiveLoad = CognitiveLoad.MEDIUM,
    val colorHex: String = "#0A84FF",
) {
    val clampedEstimatedMinutes: Int get() = estimatedMinutes.coerceIn(1, 720)
    val accentColor: Color get() = ColorSwatches.parseColor(colorHex)
}

data class FocusRecord(
    val id: String = UUID.randomUUID().toString(),
    val taskId: String? = null,
    val taskTitle: String,
    val category: String = "",
    val mode: ClockMode = ClockMode.COUNTDOWN,
    val durationSeconds: Int,
    val completedAtMillis: Long = System.currentTimeMillis(),
    val colorHex: String = "#0A84FF",
    val wasInterrupted: Boolean = false,
)

data class TaskFocusSummary(
    val task: FocusTask,
    val totalSeconds: Int,
    val sessionCount: Int,
) {
    val id: String get() = task.id
}

data class ReadinessSnapshot(
    val sleepRatio: Float? = 0.92f,
    val rhrDelta: Float? = 1.0f,
    val hrvRatio: Float? = 0.96f,
    val yesterdayLoad: Float? = 1.05f,
    val manualScore: Int? = null,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

data class ReadinessEvaluation(
    val score: Int,
    val level: ReadinessLevel,
    val recommendedFocusMinutes: Int,
    val recommendedBreakMinutes: Int,
)

sealed interface PostSessionKind {
    data class Rest(val minutes: Int) : PostSessionKind
    data object Recover : PostSessionKind
}

data class PieSlice(
    val label: String,
    val seconds: Int,
    val fraction: Float,
    val color: Color,
)

data class FocusUiState(
    val selectedTab: DockTab = DockTab.TIMER,
    val timelineRoute: TimelineRoute? = null,
    val surfaceAppearance: SurfaceAppearance = SurfaceAppearance.LIQUID_GLASS,
    val language: AppLanguage = AppLanguage.ZH_HANS,
    val motto: String = "",
    val mottoDraft: String = "",
    val focusMinutes: Int = 25,
    val soundEnabled: Boolean = false,
    val soundID: Int = 1007,
    val themeHex: String = "#0A84FF",
    val bgHex: String = "",
    val bgImageBlur: Float = 0f,
    val savedBgImages: List<SavedBgImage> = emptyList(),
    val activeBgImageID: String = "",
    val darkMode: Boolean = false,
    val healthConnectEnabled: Boolean = false,

    val mode: ClockMode = ClockMode.COUNTDOWN,
    val activeSessionTaskID: String? = null,
    val activeSessionTaskTitle: String = "",
    val activeSessionColorHex: String = "#0A84FF",
    val remainingSeconds: Int = 25 * 60,
    val elapsedSeconds: Int = 0,
    val totalSessionSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isBreakMode: Boolean = false,
    val confirmEndInline: Boolean = false,
    val showDurationWheel: Boolean = false,
    val wheelHours: Int = 0,
    val wheelMinutes: Int = 25,
    val isDraggingWheel: Boolean = false,
    val postSessionKind: PostSessionKind? = null,

    val tasks: List<FocusTask> = emptyList(),
    val records: List<FocusRecord> = emptyList(),
    val selectedTaskID: String? = null,
    val activeSwipedKey: String? = null,
    val statsRange: StatsRange = StatsRange.WEEK,
    val statsAnchorEpochDay: Long = System.currentTimeMillis() / 86_400_000L,

    val readinessSnapshot: ReadinessSnapshot = ReadinessSnapshot(),
    val buddyReactionIndex: Int = 0,
) {
    val themeColor: Color get() = ColorSwatches.parseColor(themeHex)
    val activeBgImage: SavedBgImage? get() = savedBgImages.firstOrNull { it.id == activeBgImageID }
}
