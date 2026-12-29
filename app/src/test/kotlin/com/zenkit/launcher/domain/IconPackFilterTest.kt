package com.zenkit.launcher.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IconPackFilterTest {
    @Test
    fun parseMapsExactAndPackageFallbackComponents() {
        val filter = IconPackFilter.parse(
            """
            <resources>
                <item component="ComponentInfo{com.android.camera/com.android.camera.Camera}" drawable="camera_pack"/>
                <item drawable='dialer_pack' component='ComponentInfo{com.android.dialer}'/>
                <item component="ComponentInfo{com.android.mms/.MainActivity}" drawable="mms_pack"/>
                <item component="ComponentInfo{com.pkg/com.pkg.Two}" drawable="ignored"/>
                <item component="ComponentInfo{com.pkg/com.pkg.Two}" drawable="second"/>
                <item component="ComponentInfo{com.empty/}" drawable="bad"/>
                <item component="ComponentInfo{com.nodrawable/com.nodrawable.Main}"/>
            </resources>
            """.trimIndent(),
        )
        assertEquals(4, filter.size)
        assertEquals("camera_pack", filter.drawableFor("com.android.camera", "com.android.camera.Camera"))
        assertEquals("dialer_pack", filter.drawableFor("com.android.dialer", "com.android.dialer.Main"))
        assertEquals("mms_pack", filter.drawableFor("com.android.mms", "com.android.mms.MainActivity"))
        assertEquals("ignored", filter.drawableFor("com.pkg", "com.pkg.Two"))
        assertNull(filter.drawableFor("com.missing", "com.missing.Main"))
        assertNull(filter.drawableFor("com.nodrawable", "com.nodrawable.Main"))
    }

    @Test
    fun exactComponentWinsOverPackageFallback() {
        val filter = IconPackFilter.parse(
            """
            <resources>
                <item component="ComponentInfo{com.pkg}" drawable="pkg_icon"/>
                <item component="ComponentInfo{com.pkg/com.pkg.One}" drawable="one_icon"/>
            </resources>
            """.trimIndent(),
        )
        assertEquals("one_icon", filter.drawableFor("com.pkg", "com.pkg.One"))
        assertEquals("pkg_icon", filter.drawableFor("com.pkg", "com.pkg.Other"))
    }

    @Test
    fun normalizeComponentHandlesCommonForms() {
        assertEquals("com.pkg/com.pkg.Act", IconPackFilter.normalizeComponent("ComponentInfo{com.pkg/com.pkg.Act}"))
        assertEquals("com.pkg/com.pkg.Act", IconPackFilter.normalizeComponent("ComponentInfo{com.pkg/.Act}"))
        assertEquals("com.pkg/com.pkg.Act", IconPackFilter.normalizeComponent("com.pkg/Act"))
        assertEquals("com.pkg", IconPackFilter.normalizeComponent(" ComponentInfo{com.pkg} "))
        assertNull(IconPackFilter.normalizeComponent(""))
        assertNull(IconPackFilter.normalizeComponent("ComponentInfo{}"))
        assertNull(IconPackFilter.normalizeComponent("ComponentInfo{com.pkg/}"))
        assertNull(IconPackFilter.normalizeComponent(null))
    }

    @Test
    fun malformedOrEmptyXmlYieldsEmptyFilter() {
        assertTrue(IconPackFilter.parse(null).size == 0)
        assertTrue(IconPackFilter.parse("").size == 0)
        assertTrue(IconPackFilter.parse("not xml at all").size == 0)
        assertNull(IconPackFilter.parse("<resources><item bad='x'/></resources>").drawableFor("com.a", "com.a.Main"))
    }
}
