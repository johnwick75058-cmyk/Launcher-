package com.kumkum.home

import com.kumkum.home.data.AppFilterBuilder
import com.kumkum.home.model.CustomIconSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppFilterParserTest {

    @Test
    fun parsesComponentInfoAndRelativeActivities() {
        val full = AppFilterBuilder.parseComponentInfo("ComponentInfo{com.whatsapp/com.whatsapp.Main}")
        assertEquals("com.whatsapp/com.whatsapp.Main", full?.componentKey)
        assertEquals("com.whatsapp", full?.packageName)

        val relative = AppFilterBuilder.parseComponentInfo("ComponentInfo{com.example.app/.HomeActivity}")
        assertEquals("com.example.app/com.example.app.HomeActivity", relative?.componentKey)

        assertNull(AppFilterBuilder.parseComponentInfo("invalid"))
        assertNull(AppFilterBuilder.parseComponentInfo("ComponentInfo{/Activity}"))
    }

    @Test
    fun resolvesExactComponentThenCalendarThenPackageFallback() {
        val builder = AppFilterBuilder()
        builder.recordItem("ComponentInfo{com.example.cam/.Main}", "ic_camera_pro")
        builder.recordItem("ComponentInfo{com.example.cam/.Alt}", "ic_camera_alt")
        builder.recordCalendar("ComponentInfo{com.example.cal/.CalActivity}", "ic_cal_")
        builder.recordDrawableName("ic_extra_star")

        val parsed = builder.build()

        // Exact component match wins
        assertEquals(
            "ic_camera_alt",
            parsed.lookupDrawable("com.example.cam/com.example.cam.Alt", "com.example.cam", 5)
        )
        // Package fallback uses first mapped drawable
        assertEquals(
            "ic_camera_pro",
            parsed.lookupDrawable("com.example.cam/com.example.cam.Other", "com.example.cam", 5)
        )
        // Calendar prefix appends day of month
        assertEquals(
            "ic_cal_14",
            parsed.lookupDrawable("com.example.cal/com.example.cal.CalActivity", "com.example.cal", 14)
        )
        // Drawables list merges appfilter + drawable.xml entries uniquely & sorted
        assertEquals(
            listOf("ic_camera_alt", "ic_camera_pro", "ic_extra_star"),
            parsed.drawableNames
        )
    }

    @Test
    fun customIconSpecRoundTripsPackAndGalleryValues() {
        val pack = CustomIconSpec.PackIcon("com.pack.pastel", "ic_whatsapp")
        assertEquals(pack, CustomIconSpec.decode(pack.encode()))

        val gallery = CustomIconSpec.GalleryImage("/data/user/0/com.kumkum.home/files/custom_icons/a.png")
        assertEquals(gallery, CustomIconSpec.decode(gallery.encode()))

        assertNull(CustomIconSpec.decode("unknown:value"))
        assertNull(CustomIconSpec.decode("pack:missing_pipe"))
    }
}
