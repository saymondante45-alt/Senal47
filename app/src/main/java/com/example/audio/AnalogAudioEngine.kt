package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural analog horror sound synthesizer using Android AudioTrack.
 * Generates CRT hum, VHS static bursts, EAS emergency chirps, and degauss thumps
 * without requiring external audio assets.
 */
class AnalogAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var ambientJob: Job? = null
    @Volatile
    var isMuted: Boolean = false

    private val sampleRate = 22050

    fun startAmbientHum() {
        if (ambientJob?.isActive == true) return
        ambientJob = scope.launch {
            val bufferSamples = sampleRate / 4
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) return@launch

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(maxOf(minBuf, bufferSamples * 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val pcm = ShortArray(bufferSamples)
            var phase = 0.0
            try {
                track.play()
                while (isActive) {
                    if (isMuted) {
                        pcm.fill(0)
                    } else {
                        for (i in pcm.indices) {
                            val hum60 = sin(phase) * 0.35
                            val hum120 = sin(phase * 2.0) * 0.14
                            val hiss = (Random.nextFloat() * 2f - 1f) * 0.08
                            val sample = ((hum60 + hum120 + hiss) * 1400.0).toInt()
                                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            pcm[i] = sample.toShort()
                            phase += 2.0 * PI * 60.0 / sampleRate
                            if (phase > 2.0 * PI) phase -= 2.0 * PI
                        }
                    }
                    track.write(pcm, 0, pcm.size)
                }
            } catch (_: Throwable) {
                // Safe fallback if audio device is unavailable (e.g. unit tests)
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    fun stopAmbientHum() {
        ambientJob?.cancel()
        ambientJob = null
    }

    fun playStaticBurst(durationMs: Int = 110, intensity: Float = 0.45f) {
        if (isMuted) return
        playGeneratedSamples(durationMs) { i, total ->
            val env = 1.0 - (i.toDouble() / total)
            val noise = Random.nextDouble(-1.0, 1.0)
            (noise * env * intensity * 9500.0).toInt()
        }
    }

    fun playEasWarning() {
        if (isMuted) return
        playGeneratedSamples(260) { i, total ->
            val t = i.toDouble() / sampleRate
            val env = if (i < total * 0.85) 1.0 else (total - i) / (total * 0.15)
            val dual = sin(2.0 * PI * 853.0 * t) + sin(2.0 * PI * 960.0 * t)
            (dual * 0.5 * env * 5200.0).toInt()
        }
    }

    fun playPurgeChime() {
        if (isMuted) return
        playGeneratedSamples(180) { i, total ->
            val t = i.toDouble() / sampleRate
            val freq = if (i < total / 2) 520.0 else 780.0
            val env = 1.0 - (i.toDouble() / total) * 0.6
            (sin(2.0 * PI * freq * t) * env * 5500.0).toInt()
        }
    }

    fun playDegaussThump() {
        if (isMuted) return
        playGeneratedSamples(340) { i, total ->
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / total
            val freq = 110.0 - progress * 75.0
            val env = 1.0 - progress
            (sin(2.0 * PI * freq * t) * env * 11000.0).toInt()
        }
    }

    fun playBreachScreech() {
        if (isMuted) return
        playGeneratedSamples(420) { i, total ->
            val t = i.toDouble() / sampleRate
            val env = 1.0 - (i.toDouble() / total) * 0.3
            val dissonant = sin(2.0 * PI * 233.0 * t) + sin(2.0 * PI * 330.0 * t) + sin(2.0 * PI * 666.0 * t)
            val grit = Random.nextDouble(-0.6, 0.6)
            ((dissonant * 0.35 + grit) * env * 8500.0).toInt()
        }
    }

    private fun playGeneratedSamples(durationMs: Int, sampleAt: (index: Int, total: Int) -> Int) {
        scope.launch {
            val numSamples = (sampleRate * durationMs) / 1000
            if (numSamples <= 0) return@launch
            val buf = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                buf[i] = sampleAt(i, numSamples)
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(buf.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.write(buf, 0, buf.size)
                track.play()
                kotlinx.coroutines.delay(durationMs.toLong() + 40L)
            } catch (_: Throwable) {
                // Ignore audio errors on headless/emulated audio devices
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }
}
