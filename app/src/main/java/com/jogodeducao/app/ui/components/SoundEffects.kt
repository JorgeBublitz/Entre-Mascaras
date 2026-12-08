package com.jogodeducao.app.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Sintetizador leve e 100% offline de efeitos sonoros góticos via AudioTrack PCM.
 */
object SoundEffects {

    private const val SAMPLE_RATE = 22050

    fun playNightBell(enabled: Boolean = true) {
        if (!enabled) return
        playAsync {
            // Sino grave da catedral (harmônicos em 220Hz + 330Hz + 440Hz)
            val samples = synthesizeToneSequence(
                notes = listOf(
                    ToneNote(220.0, 420, harmonic = 0.45, decay = 5.0),
                    ToneNote(196.0, 380, harmonic = 0.40, decay = 5.5)
                ),
                volume = 0.35
            )
            playPcm(samples)
        }
    }

    fun playDawnChime(enabled: Boolean = true) {
        if (!enabled) return
        playAsync {
            val samples = synthesizeToneSequence(
                notes = listOf(
                    ToneNote(392.0, 140, harmonic = 0.25, decay = 6.0),
                    ToneNote(493.88, 160, harmonic = 0.25, decay = 5.5),
                    ToneNote(587.33, 280, harmonic = 0.30, decay = 4.5)
                ),
                volume = 0.30
            )
            playPcm(samples)
        }
    }

    fun playDeathSting(enabled: Boolean = true) {
        if (!enabled) return
        playAsync {
            val samples = synthesizeToneSequence(
                notes = listOf(
                    ToneNote(196.0, 180, harmonic = 0.50, decay = 6.0),
                    ToneNote(146.83, 360, harmonic = 0.55, decay = 4.0)
                ),
                volume = 0.38
            )
            playPcm(samples)
        }
    }

    fun playCardReveal(enabled: Boolean = true) {
        if (!enabled) return
        playAsync {
            val samples = synthesizeToneSequence(
                notes = listOf(
                    ToneNote(523.25, 80, harmonic = 0.20, decay = 9.0),
                    ToneNote(659.25, 140, harmonic = 0.20, decay = 8.0)
                ),
                volume = 0.22
            )
            playPcm(samples)
        }
    }

    fun playVoteGavel(enabled: Boolean = true) {
        if (!enabled) return
        playAsync {
            val samples = synthesizeToneSequence(
                notes = listOf(
                    ToneNote(170.0, 95, harmonic = 0.60, decay = 14.0)
                ),
                volume = 0.34
            )
            playPcm(samples)
        }
    }

    fun playVictoryFanfare(enabled: Boolean = true) {
        if (!enabled) return
        playAsync {
            val samples = synthesizeToneSequence(
                notes = listOf(
                    ToneNote(261.63, 120, harmonic = 0.30, decay = 6.0),
                    ToneNote(329.63, 120, harmonic = 0.30, decay = 6.0),
                    ToneNote(392.0, 140, harmonic = 0.30, decay = 5.5),
                    ToneNote(523.25, 340, harmonic = 0.35, decay = 3.8)
                ),
                volume = 0.32
            )
            playPcm(samples)
        }
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val harmonic: Double,
        val decay: Double
    )

    private fun synthesizeToneSequence(notes: List<ToneNote>, volume: Double): ShortArray {
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
        val buffer = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (SAMPLE_RATE * note.durationMs) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val progress = i.toDouble() / count
                val envelope = exp(-note.decay * progress) * minOf(1.0, i / 120.0)
                val wave = sin(2.0 * PI * note.freqHz * t) +
                    note.harmonic * sin(2.0 * PI * (note.freqHz * 1.5) * t)
                val value = (wave * envelope * volume * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[offset + i] = value.toShort()
            }
            offset += count
        }
        return buffer
    }

    private fun playAsync(block: () -> Unit) {
        thread(isDaemon = true) {
            runCatching { block() }
        }
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        val byteSize = samples.size * 2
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
            .setBufferSizeInBytes(byteSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 80L
            Thread.sleep(durationMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}
