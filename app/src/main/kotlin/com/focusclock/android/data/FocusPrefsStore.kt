package com.focusclock.android.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class FocusPrefsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAppearance(): SurfaceAppearance =
        SurfaceAppearance.fromRaw(prefs.getString(KEY_GLASS_APPEARANCE, SurfaceAppearance.LIQUID_GLASS.rawValue))
    fun saveAppearance(value: SurfaceAppearance) =
        prefs.edit().putString(KEY_GLASS_APPEARANCE, value.rawValue).apply()

    fun loadLanguage(): AppLanguage =
        AppLanguage.fromRaw(prefs.getString(KEY_LANGUAGE, AppLanguage.ZH_HANS.rawValue))
    fun saveLanguage(value: AppLanguage) =
        prefs.edit().putString(KEY_LANGUAGE, value.rawValue).apply()

    fun loadMotto(): String = prefs.getString(KEY_MOTTO, "") ?: ""
    fun saveMotto(value: String) = prefs.edit().putString(KEY_MOTTO, value).apply()

    fun loadFocusMinutes(): Int = prefs.getInt(KEY_FOCUS_MINUTES, 25).coerceIn(1, 720)
    fun saveFocusMinutes(value: Int) = prefs.edit().putInt(KEY_FOCUS_MINUTES, value.coerceIn(1, 720)).apply()

    fun loadSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, false)
    fun saveSoundEnabled(value: Boolean) = prefs.edit().putBoolean(KEY_SOUND_ENABLED, value).apply()

    fun loadSoundID(): Int = prefs.getInt(KEY_SOUND_ID, 1007)
    fun saveSoundID(value: Int) = prefs.edit().putInt(KEY_SOUND_ID, value).apply()

    fun loadThemeHex(): String = prefs.getString(KEY_THEME_HEX, "#0A84FF") ?: "#0A84FF"
    fun saveThemeHex(value: String) = prefs.edit().putString(KEY_THEME_HEX, value).apply()

    fun loadBgHex(): String = prefs.getString(KEY_BG_HEX, "") ?: ""
    fun saveBgHex(value: String) = prefs.edit().putString(KEY_BG_HEX, value).apply()

    fun loadBgBlur(): Float = prefs.getFloat(KEY_BG_IMAGE_BLUR, 0f)
    fun saveBgBlur(value: Float) = prefs.edit().putFloat(KEY_BG_IMAGE_BLUR, value.coerceIn(0f, 32f)).apply()

    fun loadActiveBgImageID(): String = prefs.getString(KEY_ACTIVE_BG_IMAGE_ID, "") ?: ""
    fun saveActiveBgImageID(value: String) = prefs.edit().putString(KEY_ACTIVE_BG_IMAGE_ID, value).apply()

    fun loadSavedBgImages(): List<SavedBgImage> {
        val raw = prefs.getString(KEY_SAVED_BG_IMAGES_JSON, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val path = o.optString("path", "")
                    if (path.isNotBlank()) {
                        add(SavedBgImage(id = o.optString("id"), path = path, isDark = o.optBoolean("isDark", false)))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveSavedBgImages(images: List<SavedBgImage>) {
        val arr = JSONArray()
        images.take(MAX_SAVED_BG_IMAGES).forEach {
            arr.put(JSONObject().put("id", it.id).put("path", it.path).put("isDark", it.isDark))
        }
        prefs.edit().putString(KEY_SAVED_BG_IMAGES_JSON, arr.toString()).apply()
    }

    fun loadHealthEnabled(): Boolean = prefs.getBoolean(KEY_HEALTHKIT_ENABLED, false)
    fun saveHealthEnabled(value: Boolean) = prefs.edit().putBoolean(KEY_HEALTHKIT_ENABLED, value).apply()

    fun loadTasks(): List<FocusTask> {
        val raw = prefs.getString(KEY_TASKS_JSON, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val title = o.optString("title", "")
                    if (title.isBlank()) continue
                    add(
                        FocusTask(
                            id = o.optString("id"),
                            title = title,
                            category = o.optString("category", ""),
                            priority = FocusTaskPriority.fromRaw(o.optString("priority", "normal")),
                            estimatedMinutes = o.optInt("estimatedMinutes", 25).coerceIn(1, 720),
                            dueDateMillis = if (o.has("dueDateMillis") && !o.isNull("dueDateMillis")) o.optLong("dueDateMillis") else null,
                            isCompleted = o.optBoolean("isCompleted", false),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                            mode = ClockMode.fromRaw(o.optString("mode", "countdown")),
                            cognitiveLoad = CognitiveLoad.fromRaw(o.optString("cognitiveLoad", "medium")),
                            colorHex = o.optString("colorHex", "#0A84FF"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveTasks(tasks: List<FocusTask>) {
        val arr = JSONArray()
        tasks.forEach { t ->
            val o = JSONObject()
                .put("id", t.id)
                .put("title", t.title)
                .put("category", t.category)
                .put("priority", t.priority.rawValue)
                .put("estimatedMinutes", t.clampedEstimatedMinutes)
                .put("isCompleted", t.isCompleted)
                .put("createdAtMillis", t.createdAtMillis)
                .put("mode", t.mode.rawValue)
                .put("cognitiveLoad", t.cognitiveLoad.rawValue)
                .put("colorHex", t.colorHex)
            if (t.dueDateMillis != null) o.put("dueDateMillis", t.dueDateMillis)
            arr.put(o)
        }
        prefs.edit().putString(KEY_TASKS_JSON, arr.toString()).apply()
    }

    fun loadRecords(): List<FocusRecord> {
        val raw = prefs.getString(KEY_RECORDS_JSON, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        FocusRecord(
                            id = o.optString("id"),
                            taskId = o.optString("taskId").takeIf { it.isNotBlank() },
                            taskTitle = o.optString("taskTitle", ""),
                            category = o.optString("category", ""),
                            mode = ClockMode.fromRaw(o.optString("mode", "countdown")),
                            durationSeconds = o.optInt("durationSeconds", 0),
                            completedAtMillis = o.optLong("completedAtMillis", System.currentTimeMillis()),
                            colorHex = o.optString("colorHex", "#0A84FF"),
                            wasInterrupted = o.optBoolean("wasInterrupted", false),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveRecords(records: List<FocusRecord>) {
        val arr = JSONArray()
        records.forEach { r ->
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("taskId", r.taskId ?: "")
                    .put("taskTitle", r.taskTitle)
                    .put("category", r.category)
                    .put("mode", r.mode.rawValue)
                    .put("durationSeconds", r.durationSeconds)
                    .put("completedAtMillis", r.completedAtMillis)
                    .put("colorHex", r.colorHex)
                    .put("wasInterrupted", r.wasInterrupted),
            )
        }
        prefs.edit().putString(KEY_RECORDS_JSON, arr.toString()).apply()
    }

    companion object {
        const val MAX_SAVED_BG_IMAGES = 8
        private const val PREFS_NAME = "focusclock_prefs"
        const val KEY_GLASS_APPEARANCE = "zilvzhong.v7.glassAppearance"
        const val KEY_LANGUAGE = "zilvzhong.v7.language"
        const val KEY_MOTTO = "zilvzhong.v7.motto"
        const val KEY_FOCUS_MINUTES = "zilvzhong.v7.focusMinutes"
        const val KEY_SOUND_ENABLED = "zilvzhong.v7.soundEnabled"
        const val KEY_SOUND_ID = "zilvzhong.v7.soundID"
        const val KEY_THEME_HEX = "zilvzhong.v7.themeHex"
        const val KEY_BG_HEX = "zilvzhong.v7.bgHex"
        const val KEY_BG_IMAGE_BLUR = "zilvzhong.v7.bgImageBlur"
        const val KEY_SAVED_BG_IMAGES_JSON = "zilvzhong.v7.savedBgImagesJSON"
        const val KEY_ACTIVE_BG_IMAGE_ID = "zilvzhong.v7.activeBgImageID"
        const val KEY_RECORDS_JSON = "zilvzhong.v7.recordsJSON"
        const val KEY_TASKS_JSON = "focusclock.tasks.v1"
        const val KEY_HEALTHKIT_ENABLED = "zilvzhong.v7.healthKitEnabled"
        const val KEY_MANUAL_READINESS = "zilvzhong.v7.manualReadiness"
        const val KEY_READINESS_SNAPSHOT_JSON = "zilvzhong.v7.readinessSnapshotJSON"
    }
}
