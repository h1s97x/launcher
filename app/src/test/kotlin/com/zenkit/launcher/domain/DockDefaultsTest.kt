package com.zenkit.launcher.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DockDefaultsTest {
    private fun app(pkg: String, label: String) =
        AppEntry(pkg, "$pkg.Main", label)

    @Test
    fun prefersKnownSystemAppsInGroupOrder() {
        val apps = listOf(
            app("com.android.settings", "设置"),
            app("com.android.chrome", "Chrome"),
            app("com.android.dialer", "电话"),
            app("com.android.messaging", "短信"),
            app("com.other.zeta", "Zeta"),
        )
        assertEquals(
            listOf("com.android.dialer", "com.android.messaging", "com.android.chrome", "com.android.settings"),
            DockDefaults.pickDefaults(apps, limit = 4),
        )
    }

    @Test
    fun fillsRemainingSlotsWithAlphabeticalLabels() {
        val apps = listOf(
            app("com.other.b", "Beta"),
            app("com.other.a", "Alpha"),
            app("com.other.c", "Gamma"),
        )
        assertEquals(
            listOf("com.other.a", "com.other.b", "com.other.c"),
            DockDefaults.pickDefaults(apps, limit = 4),
        )
    }

    @Test
    fun respectsLimitAndEmptyInput() {
        val apps = listOf(app("com.a", "A"), app("com.b", "B"), app("com.c", "C"))
        assertEquals(2, DockDefaults.pickDefaults(apps, limit = 2).size)
        assertTrue(DockDefaults.pickDefaults(emptyList(), limit = 4).isEmpty())
        assertTrue(DockDefaults.pickDefaults(apps, limit = 0).isEmpty())
    }

    @Test
    fun doesNotDuplicatePackagesAcrossGroups() {
        val apps = listOf(
            app("com.android.contacts", "联系人"),
            app("com.android.phone", "电话"),
        )
        val picked = DockDefaults.pickDefaults(apps, limit = 4)
        assertEquals(listOf("com.android.phone", "com.android.contacts"), picked)
    }
}
