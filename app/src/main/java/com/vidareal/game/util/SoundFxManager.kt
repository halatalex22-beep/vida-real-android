package com.vidareal.game.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundFxManager {
    private const val SAMPLE_RATE = 22050

    @Volatile
    var enabled: Boolean = true

    fun playCashChime() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(1318.5, 65, 0.25),
                ToneSpec(1760.0, 130, 0.28)
            )
        )
    }

    fun playLevelUp() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(523.25, 70, 0.22),
                ToneSpec(659.25, 70, 0.24),
                ToneSpec(783.99, 80, 0.26),
                ToneSpec(1046.5, 175, 0.28)
            )
        )
    }

    fun playSwipePop() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(620.0, 45, 0.18),
                ToneSpec(880.0, 60, 0.20)
            )
        )
    }

    fun playYearBell() {
        if (!enabled) return
        playSequence(
            listOf(
                ToneSpec(440.0, 80, 0.22),
                ToneSpec(659.25, 90, 0.24),
                ToneSpec(880.0, 150, 0.25)
            )
        )
    }

    private data class ToneSpec(val freqHz: Double, val durationMs: Int, val gain: Double)

    private fun playSequence(tones: List<ToneSpec>) {
        thread(isDaemon = true, name = "vidareal-sfx") {
            runCatching {
                val totalSamples = tones.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (tone in tones) {
                    val count = (SAMPLE_RATE * tone.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / SAMPLE_RATE
                        val progress = i.toDouble() / count.coerceAtLeast(1)
                        val attack = (progress * 18.0).coerceAtMost(1.0)
                        val decay = exp(-progress * 3.8)
                        val sample = sin(2.0 * PI * tone.freqHz * t) * attack * decay * tone.gain
                        pcm[offset + i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    offset += count
                }
                playPcm(pcm)
            }
        }
    }

    private fun playPcm(pcm: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufBytes = maxOf(minBuf, pcm.size * 2)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L) / SAMPLE_RATE + 40L
            Thread.sleep(sleepMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}
