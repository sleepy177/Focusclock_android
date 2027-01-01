package com.focusclock.android.state

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusclock.android.data.AppLanguage
import com.focusclock.android.data.ClockMode
import com.focusclock.android.data.CognitiveLoad
import com.focusclock.android.data.DockTab
import com.focusclock.android.data.FocusPrefsStore
import com.focusclock.android.data.FocusRecord
import com.focusclock.android.data.FocusTask
import com.focusclock.android.data.FocusTaskPriority
import com.focusclock.android.data.FocusUiState
import com.focusclock.android.data.PostSessionKind
import com.focusclock.android.data.ReadinessSnapshot
import com.focusclock.android.data.SavedBgImage
import com.focusclock.android.data.StatsRange
import com.focusclock.android.data.SurfaceAppearance
import com.focusclock.android.data.TimelineRoute
import com.focusclock.android.domain.ReadinessEngine
import com.focusclock.android.platform.FocusHaptics
import com.focusclock.android.platform.FocusSoundPlayer
import com.focusclock.android.platform.HealthConnectAdapter
import com.focusclock.android.service.FocusLiveService
import com.focusclock.android.widget.FocusAppWidgetProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class FocusViewModel(
    private val appContext: Context,
    private val store: FocusPrefsStore,
    private val haptics: FocusHaptics,
    private val soundPlayer: FocusSoundPlayer,
) : ViewModel() {
    private val healthAdapter = HealthConnectAdapter(appContext)
    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private var tickerJob: Job? = null
    private var confirmResetJob: Job? = null

    private fun loadInitialState(): FocusUiState {
        val loadedTasks = store.loadTasks().ifEmpty { seedTasks() }
        val loadedRecords = store.loadRecords().ifEmpty { seedRecords(loadedTasks) }
        val focusMins = store.loadFocusMinutes()
        val motto = store.loadMotto()
        val firstActive = loadedTasks.firstOrNull { !it.isCompleted }
        return FocusUiState(
            surfaceAppearance = store.loadAppearance(),
            language = store.loadLanguage(),
            motto = motto,
            mottoDraft = motto,
            focusMinutes = focusMins,
            soundEnabled = store.loadSoundEnabled(),
            soundID = store.loadSoundID(),
            themeHex = store.loadThemeHex(),
            bgHex = store.loadBgHex(),
            bgImageBlur = store.loadBgBlur(),
            savedBgImages = store.loadSavedBgImages(),
            activeBgImageID = store.loadActiveBgImageID(),
            healthConnectEnabled = store.loadHealthEnabled(),
            remainingSeconds = focusMins * 60,
            totalSessionSeconds = focusMins * 60,
            wheelHours = focusMins / 60,
            wheelMinutes = focusMins % 60,
            activeSessionTaskID = firstActive?.id,
            activeSessionTaskTitle = firstActive?.title ?: "",
            activeSessionColorHex = firstActive?.colorHex ?: store.loadThemeHex(),
            tasks = loadedTasks,
            records = loadedRecords,
        )
    }

    private fun seedTasks(): List<FocusTask> = listOf(
        FocusTask(
            title = "核心模块架构设计",
            category = "Deep Work",
            priority = FocusTaskPriority.HIGH,
            estimatedMinutes = 45,
            mode = ClockMode.COUNTDOWN,
            cognitiveLoad = CognitiveLoad.HIGH,
            colorHex = "#0A84FF",
        ),
        FocusTask(
            title = "液态玻璃与流体材质调校",
            category = "Design",
            priority = FocusTaskPriority.NORMAL,
            estimatedMinutes = 25,
            mode = ClockMode.COUNTDOWN,
            cognitiveLoad = CognitiveLoad.MEDIUM,
            colorHex = "#30B0C7",
        ),
        FocusTask(
            title = "整理周度专注洞察",
            category = "Review",
            priority = FocusTaskPriority.LOW,
            estimatedMinutes = 20,
            mode = ClockMode.STOPWATCH,
            cognitiveLoad = CognitiveLoad.LOW,
            colorHex = "#34C759",
            isCompleted = true,
        ),
    )

    private fun seedRecords(tasks: List<FocusTask>): List<FocusRecord> {
        val now = System.currentTimeMillis()
        return listOf(
            FocusRecord(taskId = tasks.getOrNull(0)?.id, taskTitle = tasks.getOrNull(0)?.title ?: "Deep Work", category = "Deep Work", durationSeconds = 45 * 60, completedAtMillis = now - 3_600_000L, colorHex = "#0A84FF"),
            FocusRecord(taskId = tasks.getOrNull(1)?.id, taskTitle = tasks.getOrNull(1)?.title ?: "Design", category = "Design", durationSeconds = 25 * 60, completedAtMillis = now - 86_400_000L, colorHex = "#30B0C7"),
            FocusRecord(taskId = tasks.getOrNull(2)?.id, taskTitle = tasks.getOrNull(2)?.title ?: "Review", category = "Review", durationSeconds = 20 * 60, completedAtMillis = now - 2 * 86_400_000L, colorHex = "#34C759"),
        )
    }

    private fun syncLiveSurfaces(state: FocusUiState, completed: Boolean = false) {
        val display = if (state.mode == ClockMode.COUNTDOWN) state.remainingSeconds else state.elapsedSeconds
        if (state.isRunning || completed) {
            FocusLiveService.update(
                context = appContext,
                modeRaw = state.mode.rawValue,
                title = state.activeSessionTaskTitle.ifBlank { "自由专注" },
                colorHex = state.activeSessionColorHex,
                isPaused = state.isPaused,
                isCompleted = completed,
                totalSeconds = state.totalSessionSeconds,
                displaySeconds = display,
            )
        } else {
            FocusLiveService.stop(appContext)
        }
        FocusAppWidgetProvider.pushUpdate(
            context = appContext,
            title = state.activeSessionTaskTitle,
            modeRaw = state.mode.rawValue,
            isRunning = state.isRunning,
            isPaused = state.isPaused,
            displaySeconds = display,
            totalSeconds = state.totalSessionSeconds,
        )
    }

    fun selectTab(tab: DockTab) {
        haptics.selection()
        _uiState.update {
            it.copy(selectedTab = tab, timelineRoute = if (tab != DockTab.TIMELINE) null else it.timelineRoute, activeSwipedKey = null)
        }
    }

    fun openReadinessRoute() {
        haptics.selection()
        _uiState.update { it.copy(selectedTab = DockTab.TIMELINE, timelineRoute = TimelineRoute.Readiness) }
    }

    fun openDayRoute(epochDay: Long) {
        haptics.selection()
        _uiState.update { it.copy(selectedTab = DockTab.TIMELINE, timelineRoute = TimelineRoute.Day(epochDay)) }
    }

    fun closeTimelineRoute() {
        haptics.selection()
        _uiState.update { it.copy(timelineRoute = null) }
    }

    fun setSurfaceAppearance(appearance: SurfaceAppearance) {
        haptics.selection()
        store.saveAppearance(appearance)
        _uiState.update { it.copy(surfaceAppearance = appearance) }
    }

    fun setMode(mode: ClockMode) {
        if (_uiState.value.isRunning) return
        haptics.selection()
        _uiState.update {
            it.copy(
                mode = mode,
                elapsedSeconds = 0,
                remainingSeconds = it.focusMinutes * 60,
                totalSessionSeconds = it.focusMinutes * 60,
                confirmEndInline = false,
            )
        }
        syncLiveSurfaces(_uiState.value)
    }

    fun toggleDurationWheel() {
        if (_uiState.value.isRunning || _uiState.value.mode == ClockMode.STOPWATCH) return
        haptics.selection()
        _uiState.update { it.copy(showDurationWheel = !it.showDurationWheel) }
    }

    fun updateWheel(hours: Int, minutes: Int, emitHaptic: Boolean = false) {
        var h = hours.coerceIn(0, 12)
        var m = minutes.coerceIn(0, 59)
        if (h == 12) m = 0
        if (h == 0 && m == 0) m = 1
        val total = (h * 60 + m).coerceIn(1, 720)
        if (emitHaptic) haptics.selection()
        store.saveFocusMinutes(total)
        _uiState.update {
            it.copy(wheelHours = h, wheelMinutes = m, focusMinutes = total, remainingSeconds = total * 60, totalSessionSeconds = total * 60)
        }
        syncLiveSurfaces(_uiState.value)
    }

    fun setDraggingWheel(dragging: Boolean) {
        _uiState.update { it.copy(isDraggingWheel = dragging) }
    }

    fun applyQuickMinutes(minutes: Int) {
        haptics.success()
        val clamped = minutes.coerceIn(1, 720)
        updateWheel(clamped / 60, clamped % 60, emitHaptic = false)
    }

    fun startOrPause() {
        val state = _uiState.value
        if (!state.isRunning) {
            haptics.medium()
            _uiState.update {
                it.copy(isRunning = true, isPaused = false, showDurationWheel = false, confirmEndInline = false, postSessionKind = null, buddyReactionIndex = (it.buddyReactionIndex + 1) % 3)
            }
            syncLiveSurfaces(_uiState.value)
            startTicker()
        } else if (state.isPaused) {
            haptics.medium()
            _uiState.update { it.copy(isPaused = false, confirmEndInline = false) }
            syncLiveSurfaces(_uiState.value)
            startTicker()
        } else {
            haptics.selection()
            tickerJob?.cancel()
            _uiState.update { it.copy(isPaused = true) }
            syncLiveSurfaces(_uiState.value)
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _uiState.value
                if (!s.isRunning || s.isPaused) break
                if (s.mode == ClockMode.COUNTDOWN) {
                    if (s.remainingSeconds <= 1) {
                        finishSession(interrupted = false)
                        break
                    } else {
                        _uiState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
                        syncLiveSurfaces(_uiState.value)
                    }
                } else {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                    syncLiveSurfaces(_uiState.value)
                }
            }
        }
    }

    fun requestOrConfirmEnd() {
        val s = _uiState.value
        if (!s.isRunning) return
        if (!s.confirmEndInline) {
            haptics.warning()
            _uiState.update { it.copy(confirmEndInline = true) }
            confirmResetJob?.cancel()
            confirmResetJob = viewModelScope.launch {
                delay(2800L)
                _uiState.update { it.copy(confirmEndInline = false) }
            }
        } else {
            confirmResetJob?.cancel()
            finishSession(interrupted = true)
        }
    }

    private fun finishSession(interrupted: Boolean) {
        tickerJob?.cancel()
        if (interrupted) haptics.warning() else {
            haptics.success()
            soundPlayer.play(_uiState.value.soundID, _uiState.value.soundEnabled)
        }
        _uiState.update { s ->
            val duration = when (s.mode) {
                ClockMode.COUNTDOWN -> (s.totalSessionSeconds - s.remainingSeconds).coerceAtLeast(if (interrupted) 0 else s.totalSessionSeconds)
                ClockMode.STOPWATCH -> s.elapsedSeconds
            }
            val newRecords = if (!s.isBreakMode && duration >= 10) {
                val rec = FocusRecord(
                    taskId = s.activeSessionTaskID,
                    taskTitle = s.activeSessionTaskTitle.ifBlank { "Free Focus" },
                    category = s.tasks.firstOrNull { it.id == s.activeSessionTaskID }?.category ?: "",
                    mode = s.mode,
                    durationSeconds = duration,
                    colorHex = s.activeSessionColorHex,
                    wasInterrupted = interrupted,
                )
                (listOf(rec) + s.records).also { store.saveRecords(it) }
            } else s.records

            val readiness = ReadinessEngine.evaluate(s.readinessSnapshot)
            val postKind = if (s.isBreakMode) null else {
                if (interrupted) PostSessionKind.Recover else PostSessionKind.Rest(readiness.recommendedBreakMinutes)
            }
            s.copy(
                isRunning = false,
                isPaused = false,
                isBreakMode = false,
                confirmEndInline = false,
                remainingSeconds = s.focusMinutes * 60,
                totalSessionSeconds = s.focusMinutes * 60,
                elapsedSeconds = 0,
                records = newRecords,
                postSessionKind = postKind,
            )
        }
        syncLiveSurfaces(_uiState.value, completed = !interrupted)
    }

    fun startBreak(minutes: Int) {
        haptics.medium()
        val secs = minutes.coerceIn(1, 60) * 60
        _uiState.update {
            it.copy(isBreakMode = true, mode = ClockMode.COUNTDOWN, remainingSeconds = secs, totalSessionSeconds = secs, isRunning = true, isPaused = false, postSessionKind = null)
        }
        syncLiveSurfaces(_uiState.value)
        startTicker()
    }

    fun startRecovery() {
        val level = ReadinessEngine.evaluate(_uiState.value.readinessSnapshot).level
        applyQuickMinutes(ReadinessEngine.recommendMinutes(CognitiveLoad.RECOVERY, level))
        _uiState.update { it.copy(postSessionKind = null) }
    }

    fun dismissPostSession() {
        haptics.selection()
        _uiState.update { it.copy(postSessionKind = null) }
        FocusLiveService.stop(appContext)
    }

    fun selectTaskForSession(task: FocusTask) {
        haptics.medium()
        val mins = task.clampedEstimatedMinutes
        store.saveFocusMinutes(mins)
        _uiState.update {
            it.copy(
                selectedTab = DockTab.TIMER,
                selectedTaskID = task.id,
                activeSessionTaskID = task.id,
                activeSessionTaskTitle = task.title,
                activeSessionColorHex = task.colorHex,
                mode = task.mode,
                focusMinutes = mins,
                wheelHours = mins / 60,
                wheelMinutes = mins % 60,
                remainingSeconds = mins * 60,
                totalSessionSeconds = mins * 60,
                elapsedSeconds = 0,
                isRunning = false,
                isPaused = false,
                activeSwipedKey = null,
            )
        }
        syncLiveSurfaces(_uiState.value)
    }

    fun setActiveSwipedKey(key: String?) {
        _uiState.update { it.copy(activeSwipedKey = key) }
    }

    fun upsertTask(
        editingId: String?,
        title: String,
        category: String,
        priority: FocusTaskPriority,
        estimatedMinutes: Int,
        mode: ClockMode,
        cognitiveLoad: CognitiveLoad,
        colorHex: String,
        dueDateMillis: Long?,
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        haptics.success()
        val clampedMins = estimatedMinutes.coerceIn(1, 720)
        _uiState.update { s ->
            val updated = if (editingId == null) {
                listOf(FocusTask(title = cleanTitle, category = category.trim(), priority = priority, estimatedMinutes = clampedMins, dueDateMillis = dueDateMillis, mode = mode, cognitiveLoad = cognitiveLoad, colorHex = colorHex)) + s.tasks
            } else {
                s.tasks.map {
                    if (it.id == editingId) {
                        it.copy(title = cleanTitle, category = category.trim(), priority = priority, estimatedMinutes = clampedMins, dueDateMillis = dueDateMillis, mode = mode, cognitiveLoad = cognitiveLoad, colorHex = colorHex)
                    } else it
                }
            }
            store.saveTasks(updated)
            s.copy(tasks = updated)
        }
    }

    fun toggleTaskCompleted(taskId: String) {
        haptics.medium()
        _uiState.update { s ->
            val updated = s.tasks.map { if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it }
            store.saveTasks(updated)
            s.copy(tasks = updated, activeSwipedKey = null)
        }
    }

    fun deleteTask(taskId: String) {
        haptics.warning()
        _uiState.update { s ->
            val updated = s.tasks.filterNot { it.id == taskId }
            store.saveTasks(updated)
            s.copy(tasks = updated, activeSwipedKey = null)
        }
    }

    fun setStatsRange(range: StatsRange) {
        haptics.selection()
        _uiState.update { it.copy(statsRange = range) }
    }

    fun shiftStatsAnchor(direction: Int) {
        haptics.selection()
        _uiState.update { s ->
            val step = when (s.statsRange) {
                StatsRange.DAY -> 1L
                StatsRange.WEEK -> 7L
                StatsRange.MONTH -> 30L
            }
            s.copy(statsAnchorEpochDay = s.statsAnchorEpochDay + direction * step)
        }
    }

    fun updateReadiness(transform: (ReadinessSnapshot) -> ReadinessSnapshot) {
        _uiState.update { it.copy(readinessSnapshot = transform(it.readinessSnapshot)) }
    }

    fun setThemeHex(hex: String) {
        haptics.selection()
        store.saveThemeHex(hex)
        _uiState.update { it.copy(themeHex = hex) }
    }

    fun setBgHex(hex: String) {
        haptics.selection()
        store.saveBgHex(hex)
        store.saveActiveBgImageID("")
        _uiState.update { it.copy(bgHex = hex, activeBgImageID = "") }
    }

    fun setBgBlur(blur: Float) {
        store.saveBgBlur(blur)
        _uiState.update { it.copy(bgImageBlur = blur.coerceIn(0f, 32f)) }
    }

    fun addBgImageFromUri(uri: Uri) {
        runCatching {
            val dir = File(appContext.filesDir, "bg_images").apply { mkdirs() }
            val id = UUID.randomUUID().toString()
            val dest = File(dir, "$id.jpg")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return
            val isDark = estimateImageIsDark(dest)
            val entry = SavedBgImage(id = id, path = dest.absolutePath, isDark = isDark)
            _uiState.update { s ->
                val next = (listOf(entry) + s.savedBgImages).take(FocusPrefsStore.MAX_SAVED_BG_IMAGES)
                store.saveSavedBgImages(next)
                store.saveActiveBgImageID(id)
                s.copy(savedBgImages = next, activeBgImageID = id)
            }
            haptics.success()
        }
    }

    fun selectBgImage(id: String) {
        haptics.selection()
        store.saveActiveBgImageID(id)
        _uiState.update { it.copy(activeBgImageID = id) }
    }

    fun deleteBgImage(id: String) {
        haptics.warning()
        _uiState.update { s ->
            val target = s.savedBgImages.firstOrNull { it.id == id }
            if (target != null) runCatching { File(target.path).delete() }
            val next = s.savedBgImages.filterNot { it.id == id }
            val nextActive = if (s.activeBgImageID == id) "" else s.activeBgImageID
            store.saveSavedBgImages(next)
            store.saveActiveBgImageID(nextActive)
            s.copy(savedBgImages = next, activeBgImageID = nextActive)
        }
    }

    private fun estimateImageIsDark(file: File): Boolean = runCatching {
        val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
        val bmp = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return false
        var sum = 0.0
        var count = 0
        for (x in 0 until bmp.width step 2) {
            for (y in 0 until bmp.height step 2) {
                val p = bmp.getPixel(x, y)
                val lum = 0.299 * AndroidColor.red(p) + 0.587 * AndroidColor.green(p) + 0.114 * AndroidColor.blue(p)
                sum += lum
                count++
            }
        }
        bmp.recycle()
        if (count == 0) false else (sum / count) < 128.0
    }.getOrDefault(false)

    fun setDarkMode(dark: Boolean) {
        haptics.selection()
        _uiState.update { it.copy(darkMode = dark) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        haptics.selection()
        store.saveSoundEnabled(enabled)
        _uiState.update { it.copy(soundEnabled = enabled) }
    }

    fun selectAndPreviewSound(soundID: Int) {
        haptics.selection()
        store.saveSoundID(soundID)
        _uiState.update { it.copy(soundID = soundID) }
        soundPlayer.playPreview(soundID)
    }

    fun setHealthEnabled(enabled: Boolean) {
        haptics.selection()
        store.saveHealthEnabled(enabled)
        _uiState.update { s ->
            val snap = if (enabled) healthAdapter.syncSnapshot(s.readinessSnapshot) else s.readinessSnapshot
            s.copy(healthConnectEnabled = enabled, readinessSnapshot = snap)
        }
    }

    fun setLanguage(language: AppLanguage) {
        haptics.selection()
        store.saveLanguage(language)
        _uiState.update { it.copy(language = language) }
    }

    fun updateMottoDraft(draft: String) {
        _uiState.update { it.copy(mottoDraft = draft) }
    }

    fun saveMotto() {
        haptics.success()
        val m = _uiState.value.mottoDraft.trim()
        store.saveMotto(m)
        _uiState.update { it.copy(motto = m, mottoDraft = m) }
    }

    override fun onCleared() {
        tickerJob?.cancel()
        confirmResetJob?.cancel()
        soundPlayer.release()
        super.onCleared()
    }
}
