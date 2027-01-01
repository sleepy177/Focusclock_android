package com.focusclock.android.platform

import android.content.Context
import com.focusclock.android.data.ReadinessSnapshot

/**
 * Health Connect 适配层（对应原版 HealthKitService）：
 * 检查设备是否可用 Health Connect；未安装或未授权时平滑降级为本地快照/手动调节。
 */
class HealthConnectAdapter(private val context: Context) {
    fun isProviderInstalled(): Boolean = runCatching {
        context.packageManager.getPackageInfo("com.google.android.apps.healthdata", 0)
        true
    }.getOrDefault(false)

    fun syncSnapshot(fallback: ReadinessSnapshot): ReadinessSnapshot {
        // 真实项目在集成 androidx.health.connect:connect-client 并获取授权后，
        // 在此处读取 SleepSessionRecord / RestingHeartRateRecord / HeartRateVariabilityRmssdRecord / ActiveCaloriesBurnedRecord。
        return fallback.copy(updatedAtMillis = System.currentTimeMillis())
    }
}
