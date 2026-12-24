package com.unibo.cyberopoli.testing

import com.unibo.cyberopoli.util.IUsageStatsHelper
import com.unibo.cyberopoli.util.SessionStats

class FakeUsageStatsHelper(
    var permission: Boolean = true,
    var weeklyHours: Double = 10.0,
) : IUsageStatsHelper {
    override fun hasUsageStatsPermission() = permission

    override suspend fun getTopUsedApps(limit: Int) = listOf("TikTok" to 12.5, "YouTube" to 4.0).take(limit)

    override suspend fun getWeeklyUsageTime() = weeklyHours

    override suspend fun getSessionStats(pastMillis: Long) =
        SessionStats(sessionCount = 40, averageSessionDuration = 90_000, unlockCount = 80)
}
