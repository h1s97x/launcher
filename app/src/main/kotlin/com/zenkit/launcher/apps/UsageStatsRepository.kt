package com.zenkit.launcher.apps

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import com.zenkit.launcher.domain.AppUsage
import java.util.concurrent.TimeUnit

/** 系统使用统计边界：判断是否已授予「使用情况访问」并读取最近一段时间的启动次数与最近启动时间。 */
interface UsageStatsRepository {
    fun isPermissionGranted(): Boolean
    fun loadUsage(): Map<String, AppUsage>
}

/** 基于 UsageStatsManager 的实现；未授权或读取失败时返回空表，由调用方回退本地统计。 */
class AndroidUsageStatsRepository(context: Context) : UsageStatsRepository {
    private val appContext = context.applicationContext

    override fun isPermissionGranted(): Boolean = runCatching {
        val appOps = appContext.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        @Suppress("DEPRECATION")
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), appContext.packageName)
        } else {
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), appContext.packageName)
        }
        mode == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)

    override fun loadUsage(): Map<String, AppUsage> = runCatching {
        val manager = appContext.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return emptyMap()
        val end = System.currentTimeMillis()
        val start = end - TimeUnit.DAYS.toMillis(RANGE_DAYS)
        val events = manager.queryEvents(start, end) ?: return emptyMap()
        val counts = HashMap<String, Int>()
        val lastSeen = HashMap<String, Long>()
        val event = UsageEvents.Event()
        val resumedType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            UsageEvents.Event.ACTIVITY_RESUMED
        } else {
            @Suppress("DEPRECATION")
            UsageEvents.Event.MOVE_TO_FOREGROUND
        }
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType != resumedType) continue
            val packageName = event.packageName?.takeIf { it.isNotBlank() } ?: continue
            counts[packageName] = (counts[packageName] ?: 0) + 1
            if (event.timeStamp > (lastSeen[packageName] ?: 0L)) lastSeen[packageName] = event.timeStamp
        }
        counts.mapValues { (packageName, count) ->
            AppUsage(launchCount = count, lastLaunchedAt = lastSeen[packageName] ?: 0L)
        }
    }.getOrDefault(emptyMap())

    companion object {
        const val RANGE_DAYS = 30L
    }
}
