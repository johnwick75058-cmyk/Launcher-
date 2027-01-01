package com.kumkum.home.model

import androidx.compose.runtime.Immutable

enum class MusicSource {
    SPOTIFY,
    YOUTUBE_MUSIC,
    OTHER
}

@Immutable
data class DailyMusicStats(
    val dateKey: String, // YYYY-MM-DD
    val spotifyMs: Long = 0L,
    val ytMusicMs: Long = 0L,
    val otherMs: Long = 0L,
    val totalMs: Long = 0L
)

@Immutable
data class MusicTrackerData(
    val days: Map<String, DailyMusicStats> = emptyMap(),
    val activeSource: MusicSource? = null,
    val activeSinceMillis: Long? = null
)

@Immutable
data class VanshMessage(
    val id: String,
    val text: String,
    val receivedAtMillis: Long,
    val expiresAtMillis: Long
)
