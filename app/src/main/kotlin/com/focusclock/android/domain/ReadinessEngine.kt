package com.focusclock.android.domain

import com.focusclock.android.data.CognitiveLoad
import com.focusclock.android.data.ReadinessEvaluation
import com.focusclock.android.data.ReadinessLevel
import com.focusclock.android.data.ReadinessSnapshot
import kotlin.math.min
import kotlin.math.roundToInt

object ReadinessEngine {
    private const val BASE_SCORE = 60.0
    private const val W_SLEEP = 0.45
    private const val W_RHR = 0.25
    private const val W_HRV = 0.15
    private const val W_LOAD = 0.15

    fun evaluate(snapshot: ReadinessSnapshot): ReadinessEvaluation {
        val rawScore = snapshot.manualScore ?: run {
            var delta = 0.0
            var totalWeight = 0.0

            snapshot.sleepRatio?.let { r ->
                val impact = if (r < 0.85f) (r - 0.85) * 120.0 else min((r - 1.0) * 30.0, 12.0)
                delta += impact * W_SLEEP
                totalWeight += W_SLEEP
            }
            snapshot.rhrDelta?.let { d ->
                val impact = when {
                    d > 5f -> -min((d - 5.0) * 4.0, 25.0)
                    d < -2f -> 4.0
                    else -> 0.0
                }
                delta += impact * W_RHR
                totalWeight += W_RHR
            }
            snapshot.hrvRatio?.let { h ->
                val impact = if (h < 0.8f) (h - 0.8) * 60.0 else min((h - 1.0) * 20.0, 8.0)
                delta += impact * W_HRV
                totalWeight += W_HRV
            }
            snapshot.yesterdayLoad?.let { l ->
                val impact = if (l > 1.4f) -min((l - 1.4) * 25.0, 15.0) else 0.0
                delta += impact * W_LOAD
                totalWeight += W_LOAD
            }

            if (totalWeight <= 0.0) BASE_SCORE.roundToInt()
            else (BASE_SCORE + delta / totalWeight).roundToInt().coerceIn(0, 100)
        }

        val score = rawScore.coerceIn(0, 100)
        val level = when {
            score < 45 -> ReadinessLevel.LOW
            score <= 72 -> ReadinessLevel.MODERATE
            else -> ReadinessLevel.HIGH
        }
        val recommendedFocus = when (level) {
            ReadinessLevel.LOW -> 8
            ReadinessLevel.MODERATE -> 25
            ReadinessLevel.HIGH -> 45
        }
        val recommendedBreak = when (level) {
            ReadinessLevel.LOW, ReadinessLevel.MODERATE -> 5
            ReadinessLevel.HIGH -> 10
        }
        return ReadinessEvaluation(score, level, recommendedFocus, recommendedBreak)
    }

    fun recommendMinutes(load: CognitiveLoad, level: ReadinessLevel): Int = when (load) {
        CognitiveLoad.HIGH -> when (level) {
            ReadinessLevel.LOW -> 10
            ReadinessLevel.MODERATE -> 25
            ReadinessLevel.HIGH -> 45
        }
        CognitiveLoad.MEDIUM -> when (level) {
            ReadinessLevel.LOW -> 15
            ReadinessLevel.MODERATE -> 25
            ReadinessLevel.HIGH -> 45
        }
        CognitiveLoad.LOW -> when (level) {
            ReadinessLevel.LOW -> 25
            ReadinessLevel.MODERATE -> 30
            ReadinessLevel.HIGH -> 45
        }
        CognitiveLoad.RECOVERY -> 15
    }
}
