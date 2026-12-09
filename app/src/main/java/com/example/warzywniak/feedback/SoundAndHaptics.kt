package com.example.warzywniak.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundPlayer {

    private val executor = Executors.newSingleThreadExecutor()
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()
    private val lastSpawnNano = AtomicLong(0L)

    fun playSpawn(enabled: Boolean) {
        if (!enabled) return
        val now = System.nanoTime()
        val prev = lastSpawnNano.get()
        if (prev != 0L && now - prev < SPAWN_DEBOUNCE_NANOS) return
        if (!lastSpawnNano.compareAndSet(prev, now)) return
        playToneSequence(
            listOf(
                ToneSpec(freqHz = 520.0, durationMs = 55, gain = 0.22),
                ToneSpec(freqHz = 690.0, durationMs = 60, gain = 0.20, delayMs = 25)
            )
        )
    }

    fun playMerge(enabled: Boolean, level: Int) {
        if (!enabled) return
        val base = 440.0 + level * 55.0
        playToneSequence(
            listOf(
                ToneSpec(freqHz = base, durationMs = 75, gain = 0.25),
                ToneSpec(freqHz = base * 1.25, durationMs = 110, gain = 0.26, delayMs = 45)
            )
        )
    }

    fun playDiscovery(enabled: Boolean) {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(freqHz = 523.25, durationMs = 95, gain = 0.26),
                ToneSpec(freqHz = 659.25, durationMs = 95, gain = 0.26, delayMs = 70),
                ToneSpec(freqHz = 783.99, durationMs = 140, gain = 0.28, delayMs = 140),
                ToneSpec(freqHz = 1046.5, durationMs = 210, gain = 0.26, delayMs = 210)
            )
        )
    }

    fun playTileUnlock(enabled: Boolean) {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(freqHz = 587.33, durationMs = 70, gain = 0.24),
                ToneSpec(freqHz = 880.0, durationMs = 90, gain = 0.25, delayMs = 55),
                ToneSpec(freqHz = 1174.66, durationMs = 140, gain = 0.24, delayMs = 115)
            )
        )
    }

    fun playStageComplete(enabled: Boolean) {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(freqHz = 523.25, durationMs = 85, gain = 0.25),
                ToneSpec(freqHz = 659.25, durationMs = 85, gain = 0.25, delayMs = 75),
                ToneSpec(freqHz = 783.99, durationMs = 100, gain = 0.26, delayMs = 150),
                ToneSpec(freqHz = 1046.50, durationMs = 135, gain = 0.28, delayMs = 230),
                ToneSpec(freqHz = 1318.51, durationMs = 230, gain = 0.26, delayMs = 320)
            )
        )
    }

    /**
     * Krótki dźwięk dzwoneczków przy pierwszym odkryciu sań w Świątecznej Pracowni.
     */
    fun playSleighBells(enabled: Boolean) {
        if (!enabled) return
        playToneSequence(
            listOf(
                // Metaliczny dźwięk janczarów (wysokie harmoniczne dzwonków)
                ToneSpec(freqHz = 1760.0, durationMs = 120, gain = 0.20, delayMs = 0, harmonic = 2.02),
                ToneSpec(freqHz = 2093.0, durationMs = 130, gain = 0.22, delayMs = 85, harmonic = 2.01),
                ToneSpec(freqHz = 2349.0, durationMs = 130, gain = 0.22, delayMs = 170, harmonic = 2.03),
                ToneSpec(freqHz = 2637.0, durationMs = 180, gain = 0.24, delayMs = 255, harmonic = 2.0),
                ToneSpec(freqHz = 3136.0, durationMs = 240, gain = 0.20, delayMs = 340, harmonic = 2.02)
            )
        )
    }

    fun playOrderDelivered(enabled: Boolean) {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(freqHz = 587.33, durationMs = 90, gain = 0.24),
                ToneSpec(freqHz = 783.99, durationMs = 110, gain = 0.26, delayMs = 75),
                ToneSpec(freqHz = 987.77, durationMs = 190, gain = 0.28, delayMs = 155)
            )
        )
    }

    fun playError(enabled: Boolean) {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(freqHz = 240.0, durationMs = 95, gain = 0.22)
            )
        )
    }

    fun playCozyChime(enabled: Boolean = true) {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(freqHz = 523.25, durationMs = 110, gain = 0.17, delayMs = 0, harmonic = 2.0),
                ToneSpec(freqHz = 659.25, durationMs = 120, gain = 0.18, delayMs = 70, harmonic = 2.0),
                ToneSpec(freqHz = 783.99, durationMs = 145, gain = 0.19, delayMs = 140, harmonic = 2.0),
                ToneSpec(freqHz = 987.77, durationMs = 220, gain = 0.17, delayMs = 215, harmonic = 2.0)
            )
        )
    }

    fun release() {
        executor.shutdownNow()
    }

    private data class ToneSpec(
        val freqHz: Double,
        val durationMs: Int,
        val gain: Double,
        val delayMs: Int = 0,
        val harmonic: Double = 1.5
    )

    private fun playToneSequence(notes: List<ToneSpec>) {
        if (executor.isShutdown || notes.isEmpty()) return
        val totalMs = notes.maxOfOrNull { it.delayMs + it.durationMs } ?: return
        val cacheKey = buildString {
            notes.forEachIndexed { index, note ->
                if (index > 0) append('|')
                append(note.freqHz).append(':')
                append(note.durationMs).append(':')
                append(note.gain).append(':')
                append(note.delayMs).append(':')
                append(note.harmonic)
            }
        }

        try {
            executor.execute {
                var track: AudioTrack? = null
                try {
                    val pcm = pcmCache.computeIfAbsent(cacheKey) {
                        synthesizePcm(notes, totalMs)
                    }
                    val bufferBytes = pcm.size * 2
                    track = AudioTrack.Builder()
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
                        .setBufferSizeInBytes(bufferBytes)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()

                    track.write(pcm, 0, pcm.size)
                    track.play()
                    Thread.sleep(totalMs.toLong() + 40L)
                } catch (_: Throwable) {
                    // Bezpieczny fallback, jeśli urządzenie nie obsługuje AudioTrack
                } finally {
                    if (track != null) {
                        runCatching { track.stop() }
                        runCatching { track.release() }
                    }
                }
            }
        } catch (_: Throwable) {
            // Ignoruj odrzucone zadania po zamknięciu executora
        }
    }

    private fun synthesizePcm(notes: List<ToneSpec>, totalMs: Int): ShortArray {
        val totalSamples = (SAMPLE_RATE * totalMs / 1000.0).toInt().coerceAtLeast(1)
        val mixBuffer = DoubleArray(totalSamples)

        for (note in notes) {
            val startSample = (SAMPLE_RATE * note.delayMs / 1000.0).toInt()
            val lenSamples = (SAMPLE_RATE * note.durationMs / 1000.0).toInt().coerceAtLeast(1)
            for (i in 0 until lenSamples) {
                val idx = startSample + i
                if (idx >= totalSamples) break
                val t = i.toDouble() / SAMPLE_RATE
                val progress = i.toDouble() / lenSamples
                val attack = (i / (SAMPLE_RATE * 0.008)).coerceAtMost(1.0)
                val decay = exp(-4.2 * progress)
                val fundamental = sin(2.0 * PI * note.freqHz * t)
                val overtone = 0.35 * sin(2.0 * PI * note.freqHz * note.harmonic * t)
                mixBuffer[idx] += (fundamental + overtone) * note.gain * attack * decay
            }
        }

        return ShortArray(totalSamples) { i ->
            val clamped = mixBuffer[i].coerceIn(-0.95, 0.95)
            (clamped * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private companion object {
        const val SAMPLE_RATE = 22050
        const val SPAWN_DEBOUNCE_NANOS = 55_000_000L
    }
}

class HapticController(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.applicationContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.applicationContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun tap(enabled: Boolean) {
        if (!enabled) return
        vibrate(14L, 70)
    }

    fun merge(enabled: Boolean) {
        if (!enabled) return
        vibrate(24L, 120)
    }

    fun discovery(enabled: Boolean) {
        if (!enabled) return
        vibrate(42L, 180)
    }

    fun warning(enabled: Boolean) {
        if (!enabled) return
        vibrate(32L, 140)
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            val effect = VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255))
            vib.vibrate(effect)
        } catch (_: Throwable) {
        }
    }
}
