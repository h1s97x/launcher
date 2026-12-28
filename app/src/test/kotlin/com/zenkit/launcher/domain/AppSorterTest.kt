package com.zenkit.launcher.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppSorterTest {
    private val browser = AppEntry("com.example.browser", "com.example.browser.Main", "浏览器")
    private val camera = AppEntry("com.example.camera", "com.example.camera.Main", "相机")
    private val dialer = AppEntry("com.example.dialer", "com.example.dialer.Main", "电话")
    private val apps = listOf(browser, camera, dialer)

    @Test
    fun filterMatchesLabelCaseInsensitivelyAndTrims() {
        val appsWithAscii = apps + AppEntry("com.example.mail", "com.example.mail.Main", "Gmail")
        assertEquals(listOf("Gmail"), AppSorter.filter(appsWithAscii, "  gmail ").map { it.label })
        assertEquals(listOf("浏览器"), AppSorter.filter(appsWithAscii, "浏览").map { it.label })
    }

    @Test
    fun filterMatchesPackageName() {
        assertEquals(listOf("相机"), AppSorter.filter(apps, "example.CAMERA").map { it.label })
    }

    @Test
    fun blankQueryReturnsAllAppsUnchanged() {
        assertEquals(apps, AppSorter.filter(apps, "   "))
    }

    @Test
    fun noMatchReturnsEmptyList() {
        assertTrue(AppSorter.filter(apps, "不存在").isEmpty())
    }

    @Test
    fun sortByNameIsDeterministicForAnyInputOrder() {
        val forward = AppSorter.sort(apps, SortMode.NAME, emptyMap())
        val backward = AppSorter.sort(apps.reversed(), SortMode.NAME, emptyMap())
        assertEquals(forward, backward)
        assertEquals(apps.map { it.label }.toSet(), forward.map { it.label }.toSet())
    }

    @Test
    fun sortByNameOrdersLabelsAndBreaksTiesByPackageThenActivity() {
        val alpha = AppEntry("com.b", "com.b.Main", "Alpha")
        val beta = AppEntry("com.a", "com.a.Main", "Beta")
        val alphaVariant = AppEntry("com.a", "com.a.Alias", "Alpha")
        val sorted = AppSorter.sort(listOf(beta, alphaVariant, alpha), SortMode.NAME, emptyMap())
        assertEquals(listOf(alphaVariant, alpha, beta), sorted)
    }

    @Test
    fun sortByRecentPutsMostRecentFirstThenUnusedByLabel() {
        val usage = mapOf(
            "com.example.camera" to AppUsage(launchCount = 1, lastLaunchedAt = 100L),
            "com.example.browser" to AppUsage(launchCount = 9, lastLaunchedAt = 300L),
        )
        val sorted = AppSorter.sort(apps, SortMode.RECENT, usage)
        assertEquals(listOf("浏览器", "相机", "电话"), sorted.map { it.label })
    }

    @Test
    fun sortByFrequencyPutsMostLaunchedFirst() {
        val usage = mapOf(
            "com.example.camera" to AppUsage(launchCount = 5, lastLaunchedAt = 100L),
            "com.example.browser" to AppUsage(launchCount = 9, lastLaunchedAt = 300L),
            "com.example.dialer" to AppUsage(launchCount = 2, lastLaunchedAt = 400L),
        )
        val sorted = AppSorter.sort(apps, SortMode.FREQUENCY, usage)
        assertEquals(listOf("浏览器", "相机", "电话"), sorted.map { it.label })
    }

    @Test
    fun frequencyTiesBreakByRecentThenLabel() {
        val usage = mapOf(
            "com.example.camera" to AppUsage(launchCount = 3, lastLaunchedAt = 500L),
            "com.example.browser" to AppUsage(launchCount = 3, lastLaunchedAt = 900L),
        )
        val sorted = AppSorter.sort(apps, SortMode.FREQUENCY, usage)
        assertEquals(listOf("浏览器", "相机", "电话"), sorted.map { it.label })
    }

    @Test
    fun recordedLaunchIncrementsCountAndUpdatesTime() {
        val first = AppUsage().recordedLaunch(1_000L)
        val second = first.recordedLaunch(2_000L)
        assertEquals(1, first.launchCount)
        assertEquals(2, second.launchCount)
        assertEquals(2_000L, second.lastLaunchedAt)
    }
}
