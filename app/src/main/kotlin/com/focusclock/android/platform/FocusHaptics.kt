package com.focusclock.android.platform

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * 1:1 复刻原版 compatHapticSelection / hapticMediumTrigger / hapticSuccessTrigger / hapticWarningTrigger。
 */
class FocusHaptics(context: Context) {
    private val vibrator: Vibrator? = runCatching {
        val manager = context.getSystemService(VibratorManager::class.java)
        manager?.defaultVibrator
    }.getOrNull()

    fun selection() {
        performPredefined(VibrationEffect.EFFECT_TICK)
    }

    fun medium() {
        performPredefined(VibrationEffect.EFFECT_CLICK)
    }

    fun success() {
        runCatching {
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 28, 55, 42), intArrayOf(0, 140, 0, 220), -1),
                )
            }
        }
    }

    fun warning() {
        runCatching {
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 38, 45, 38), intArrayOf(0, 180, 0, 180), -1),
                )
            }
        }
    }

    private fun performPredefined(effectId: Int) {
        runCatching {
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(VibrationEffect.createPredefined(effectId))
            }
        }
    }
}
