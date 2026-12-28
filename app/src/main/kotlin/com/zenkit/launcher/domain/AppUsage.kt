package com.zenkit.launcher.domain

/** 本机记录的启动次数与最近启动时间（本地偏好持久化，不依赖系统使用统计权限）。 */
data class AppUsage(
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L,
) {
    fun recordedLaunch(nowMillis: Long): AppUsage = AppUsage(
        launchCount = launchCount + 1,
        lastLaunchedAt = nowMillis,
    )
}
