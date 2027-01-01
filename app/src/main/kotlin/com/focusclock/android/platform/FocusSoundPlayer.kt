package com.focusclock.android.platform

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator

data class SoundPreset(
    val id: Int,
    val labelZh: String,
    val labelEn: String,
    val toneType: Int,
    val durationMs: Int,
)

/**
 * 1:1 复刻原版 soundEnabled / soundID（AudioToolbox）音效选择与播放能力。
 */
class FocusSoundPlayer(@Suppress("UNUSED_PARAMETER") context: Context) {
    private var generator: ToneGenerator? = null

    fun play(soundID: Int, enabled: Boolean) {
        if (!enabled) return
        playPreview(soundID)
    }

    fun playPreview(soundID: Int) {
        val preset = presets.firstOrNull { it.id == soundID } ?: presets.first()
        runCatching {
            if (generator == null) {
                generator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            }
            generator?.startTone(preset.toneType, preset.durationMs)
        }
    }

    fun release() {
        runCatching {
            generator?.release()
            generator = null
        }
    }

    companion object {
        val presets = listOf(
            SoundPreset(1007, "柔和铃声", "Soft Chime", ToneGenerator.TONE_PROP_BEEP2, 260),
            SoundPreset(1005, "清脆提示", "Crisp Ping", ToneGenerator.TONE_PROP_ACK, 180),
            SoundPreset(1013, "双音提醒", "Double Bell", ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 320),
            SoundPreset(1022, "沉稳低音", "Deep Pulse", ToneGenerator.TONE_SUP_PIP, 280),
        )
    }
}
