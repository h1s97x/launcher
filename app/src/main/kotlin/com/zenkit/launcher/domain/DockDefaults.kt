package com.zenkit.launcher.domain

import java.util.Locale

/** 首次进入桌面时按「电话 / 短信 / 浏览器 / 相机 / 设置」优先级挑选底栏固定应用。 */
object DockDefaults {
    private val preferredGroups: List<List<String>> = listOf(
        listOf(
            "com.android.dialer",
            "com.google.android.dialer",
            "com.android.phone",
            "com.android.contacts",
            "com.samsung.android.dialer",
            "com.huawei.contacts",
        ),
        listOf(
            "com.android.messaging",
            "com.google.android.apps.messaging",
            "com.android.mms",
            "com.samsung.android.messaging",
            "com.huawei.message",
        ),
        listOf(
            "com.android.browser",
            "com.android.chrome",
            "com.chrome.beta",
            "org.mozilla.firefox",
            "com.microsoft.emmx",
            "com.huawei.browser",
        ),
        listOf(
            "com.android.camera",
            "com.android.camera2",
            "com.google.android.GoogleCamera",
            "com.sec.android.app.camera",
            "com.huawei.camera",
        ),
        listOf("com.android.settings"),
    )

    fun pickDefaults(apps: List<AppEntry>, limit: Int = 4): List<String> {
        if (limit <= 0 || apps.isEmpty()) return emptyList()
        val installed = apps.map { it.packageName }.toSet()
        val result = mutableListOf<String>()
        for (group in preferredGroups) {
            if (result.size >= limit) break
            val hit = group.firstOrNull { it in installed && it !in result } ?: continue
            result += hit
        }
        if (result.size < limit) {
            val fillers = apps.asSequence()
                .map { it.packageName }
                .distinct()
                .filter { it !in result }
                .sortedBy { pkg ->
                    apps.first { it.packageName == pkg }.label.lowercase(Locale.ROOT)
                }
            for (pkg in fillers) {
                if (result.size >= limit) break
                result += pkg
            }
        }
        return result
    }
}
