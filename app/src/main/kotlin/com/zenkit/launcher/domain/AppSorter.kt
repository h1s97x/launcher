package com.zenkit.launcher.domain

import java.text.Collator
import java.util.Locale

/** 应用搜索与排序规则，纯 Kotlin 实现以便 JVM 单测覆盖。 */
object AppSorter {
    fun filter(apps: List<AppEntry>, query: String): List<AppEntry> {
        val needle = query.trim().lowercase(Locale.ROOT)
        if (needle.isEmpty()) return apps
        return apps.filter { app ->
            app.label.lowercase(Locale.ROOT).contains(needle) ||
                app.packageName.lowercase(Locale.ROOT).contains(needle)
        }
    }

    fun sort(apps: List<AppEntry>, mode: SortMode, usage: Map<String, AppUsage>): List<AppEntry> {
        fun countOf(app: AppEntry) = usage[app.packageName]?.launchCount ?: 0
        fun lastOf(app: AppEntry) = usage[app.packageName]?.lastLaunchedAt ?: 0L
        val byLabel = labelComparator()
        return when (mode) {
            SortMode.NAME -> apps.sortedWith(byLabel)
            SortMode.RECENT -> apps.sortedWith(
                compareByDescending<AppEntry> { lastOf(it) }.then(byLabel),
            )
            SortMode.FREQUENCY -> apps.sortedWith(
                compareByDescending<AppEntry> { countOf(it) }
                    .thenByDescending { lastOf(it) }
                    .then(byLabel),
            )
        }
    }

    private fun labelComparator(): Comparator<AppEntry> {
        val collator = Collator.getInstance(Locale.SIMPLIFIED_CHINESE)
        return Comparator { a, b ->
            val byName = collator.compare(a.label, b.label)
            if (byName != 0) return@Comparator byName
            val byPackage = a.packageName.compareTo(b.packageName)
            if (byPackage != 0) byPackage else a.activityName.compareTo(b.activityName)
        }
    }
}
