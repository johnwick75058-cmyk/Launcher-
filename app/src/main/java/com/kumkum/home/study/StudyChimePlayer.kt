package com.kumkum.home.study

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Plays a gentle two-note warm bell chime (C5 -> E5) synthesized in memory so zero
 * audio assets are needed and failures are caught safely.
 */
object StudyChimePlayer {
    suspend fun playSoftChime() = withContext(Dispatchers.IO) {
        val sampleRate = 22050
        val durationMs = 460
        val totalSamples = (sampleRate * durationMs) / 1000
        val pcm = ShortArray(totalSamples)

        val split = (totalSamples * 0.42f).toInt()
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val freq = if (i < split) 523.25 else 659.25 // C5 -> E5 warm interval
            val localT = if (i < split) t else (i - split).toDouble() / sampleRate
            val attack = (localT / 0.015).coerceIn(0.0, 1.0)
            val decay = exp(-localT * 6.2)
            val sample = (sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)) *
                attack * decay * 0.26
            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        try {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(pcm.size * 2)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuffer)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((durationMs + 80).toLong())
            track.release()
        } catch (_: Exception) {
            // Safe fallback if audio hardware is unavailable or muted
        }
    }
}
