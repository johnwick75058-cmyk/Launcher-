package com.kumkum.home

import com.kumkum.home.model.LiveWallpaperType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveWallpaperTypeTest {

    @Test
    fun hasExactlySixBuiltInLiveWallpapers() {
        val builtIns = LiveWallpaperType.entries.filter { it != LiveWallpaperType.CUSTOM_PHOTO }
        assertEquals(6, builtIns.size)
        assertTrue(builtIns.contains(LiveWallpaperType.BLUSH_GRADIENT))
        assertTrue(builtIns.contains(LiveWallpaperType.ROSE_PETALS))
        assertTrue(builtIns.contains(LiveWallpaperType.SHOOTING_STARS))
        assertTrue(builtIns.contains(LiveWallpaperType.PINK_CLOUDS))
        assertTrue(builtIns.contains(LiveWallpaperType.HEART_BUBBLES))
        assertTrue(builtIns.contains(LiveWallpaperType.MINIMAL_LINES))
        assertFalse(builtIns.contains(LiveWallpaperType.CUSTOM_PHOTO))
    }

    @Test
    fun defaultWallpaperIsBlushGradient() {
        assertEquals(LiveWallpaperType.BLUSH_GRADIENT, LiveWallpaperType.DEFAULT)
    }

    @Test
    fun fromIdResolvesKnownAndFallsBackToDefault() {
        for (type in LiveWallpaperType.entries) {
            assertEquals(type, LiveWallpaperType.fromId(type.id))
        }
        assertEquals(LiveWallpaperType.BLUSH_GRADIENT, LiveWallpaperType.fromId(null))
        assertEquals(LiveWallpaperType.BLUSH_GRADIENT, LiveWallpaperType.fromId(""))
        assertEquals(LiveWallpaperType.BLUSH_GRADIENT, LiveWallpaperType.fromId("unknown_id"))
    }
}
