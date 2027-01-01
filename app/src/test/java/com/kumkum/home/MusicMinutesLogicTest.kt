package com.kumkum.home

import com.kumkum.home.model.MusicSource
import com.kumkum.home.model.MusicTrackerData
import com.kumkum.home.music.MusicMinutesLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class MusicMinutesLogicTest {
    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    private fun millis(year: Int, month: Int, day: Int, hour: Int = 0, minute: Int = 0): Long {
        return Calendar.getInstance(utc).apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
        }.timeInMillis
    }

    @Test
    fun mapsKnownMusicPackagesToExpectedSources() {
        assertEquals(MusicSource.SPOTIFY, MusicMinutesLogic.sourceForPackage("com.spotify.music"))
        assertEquals(MusicSource.SPOTIFY, MusicMinutesLogic.sourceForPackage("com.spotify.lite"))
        assertEquals(MusicSource.YOUTUBE_MUSIC, MusicMinutesLogic.sourceForPackage("com.google.android.apps.youtube.music"))
        assertEquals(MusicSource.OTHER, MusicMinutesLogic.sourceForPackage("com.jio.media.jiobeats"))
    }

    @Test
    fun splitsPlaybackAcrossMidnightAndTracksPerAppBuckets() {
        val start = millis(2027, 1, 10, 23, 45)
        val end = millis(2027, 1, 11, 0, 20)

        val days = MusicMinutesLogic.addElapsedAcrossDays(
            existingDays = emptyMap(),
            startMillis = start,
            endMillis = end,
            source = MusicSource.SPOTIFY,
            timeZone = utc
        )

        assertEquals(15, MusicMinutesLogic.msToMinutes(days["2027-01-10"]!!.spotifyMs))
        assertEquals(15, MusicMinutesLogic.msToMinutes(days["2027-01-10"]!!.totalMs))
        assertEquals(20, MusicMinutesLogic.msToMinutes(days["2027-01-11"]!!.spotifyMs))
        assertEquals(20, MusicMinutesLogic.msToMinutes(days["2027-01-11"]!!.totalMs))

        // Add YouTube Music on Jan 11
        val withYt = MusicMinutesLogic.addElapsedAcrossDays(
            existingDays = days,
            startMillis = millis(2027, 1, 11, 1, 0),
            endMillis = millis(2027, 1, 11, 1, 27),
            source = MusicSource.YOUTUBE_MUSIC,
            timeZone = utc
        )
        assertEquals(20, MusicMinutesLogic.msToMinutes(withYt["2027-01-11"]!!.spotifyMs))
        assertEquals(27, MusicMinutesLogic.msToMinutes(withYt["2027-01-11"]!!.ytMusicMs))
        assertEquals(47, MusicMinutesLogic.msToMinutes(withYt["2027-01-11"]!!.totalMs))
    }

    @Test
    fun retainsOnlyLast7DaysAndIncludesLiveActiveSession() {
        val oldDays = MusicMinutesLogic.addElapsedAcrossDays(
            emptyMap(),
            millis(2027, 1, 1, 10, 0),
            millis(2027, 1, 1, 10, 30),
            MusicSource.OTHER,
            utc
        )
        val data = MusicTrackerData(
            days = oldDays,
            activeSource = MusicSource.SPOTIFY,
            activeSinceMillis = millis(2027, 1, 10, 9, 0)
        )
        val now = millis(2027, 1, 10, 9, 12)
        val todayLive = MusicMinutesLogic.liveStatsForToday(data, now, utc)
        assertEquals(12, MusicMinutesLogic.msToMinutes(todayLive.totalMs))

        val sevenDays = MusicMinutesLogic.last7DaysBreakdown(data, now, utc)
        assertEquals(7, sevenDays.size)
        assertEquals("Today", sevenDays[0].first)
        assertEquals("Yesterday", sevenDays[1].first)
        assertFalse(sevenDays.any { it.second.dateKey == "2027-01-01" })
    }

    @Test
    fun numberSlotsAnchorFromRightSoOnlyChangedDigitsRoll() {
        val before = MusicMinutesLogic.toNumberSlots(47)
        val after = MusicMinutesLogic.toNumberSlots(48)
        val changed = before.zip(after)
            .filter { (a, b) -> a.char != b.char }
            .map { it.second.key }
        assertEquals(listOf("n0"), changed)

        val ten = MusicMinutesLogic.toNumberSlots(10)
        assertTrue(ten.map { it.key } == listOf("n1", "n0"))
    }
}
