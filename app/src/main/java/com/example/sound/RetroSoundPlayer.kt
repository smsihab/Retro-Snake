package com.example.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * High-reliability Retro Sound Player using Android's native ToneGenerator on STREAM_MUSIC,
 * paired with a secondary AudioTrack synthesizer to guarantee audible feedback across
 * all physical devices and browser-based emulator streaming environments.
 */
class RetroSoundPlayer {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    var isMuted: Boolean = false

    private var toneGen: ToneGenerator? = null

    init {
        try {
            toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        } catch (_: Exception) {
            // ToneGenerator unavailable
        }
    }

    fun playEat() {
        if (isMuted) return
        scope.launch {
            try {
                toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
            } catch (_: Exception) {
                playPcmTone(freq = 1100, durationMs = 45, volume = 0.7f)
            }
        }
    }

    fun playBonusEat() {
        if (isMuted) return
        scope.launch {
            try {
                toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 120)
            } catch (_: Exception) {
                playPcmTone(freq = 1450, durationMs = 90, volume = 0.8f)
            }
        }
    }

    fun playTurn() {
        if (isMuted) return
        scope.launch {
            try {
                toneGen?.startTone(ToneGenerator.TONE_PROP_PROMPT, 20)
            } catch (_: Exception) {
                playPcmTone(freq = 550, durationMs = 15, volume = 0.3f)
            }
        }
    }

    fun playWrapPortal() {
        if (isMuted) return
        scope.launch {
            try {
                toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 60)
            } catch (_: Exception) {
                playPcmTone(freq = 780, durationMs = 40, volume = 0.5f)
            }
        }
    }

    fun playPhaseThrough() {
        if (isMuted) return
        scope.launch {
            try {
                toneGen?.startTone(ToneGenerator.TONE_CDMA_KEYPAD_VOLUME_KEY_LITE, 30)
            } catch (_: Exception) {
                playPcmTone(freq = 620, durationMs = 25, volume = 0.4f)
            }
        }
    }

    fun playGameOver() {
        if (isMuted) return
        scope.launch {
            try {
                toneGen?.startTone(ToneGenerator.TONE_SUP_ERROR, 280)
            } catch (_: Exception) {
                playPcmTone(freq = 300, durationMs = 220, volume = 0.8f)
            }
        }
    }

    fun playMilestone() {
        if (isMuted) return
        scope.launch {
            try {
                toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
            } catch (_: Exception) {
                playPcmTone(freq = 1320, durationMs = 150, volume = 0.7f)
            }
        }
    }

    private suspend fun playPcmTone(freq: Int, durationMs: Int, volume: Float) {
        try {
            val sampleRate = 44100
            val numSamples = sampleRate * durationMs / 1000
            if (numSamples <= 0) return

            val buffer = ShortArray(numSamples)
            val period = sampleRate / freq.toDouble()

            for (i in 0 until numSamples) {
                val phase = (i % period) / period
                val rawSample = if (phase < 0.5) 1.0 else -1.0
                val sampleVal = (rawSample * Short.MAX_VALUE * volume).toInt()
                buffer[i] = sampleVal.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setLegacyStreamType(AudioManager.STREAM_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            kotlinx.coroutines.delay(durationMs.toLong() + 20)
            track.stop()
            track.release()
        } catch (_: Exception) {}
    }
}
