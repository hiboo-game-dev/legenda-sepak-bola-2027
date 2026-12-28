package com.example.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-asset procedural PCM Sound & Stadium Music engine using Android AudioTrack.
 * Generates kicks, whistles, goal roars, net swishes, UI clicks, and a lively football anthem loop.
 */
class SoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var musicJob: Job? = null
    private var crowdJob: Job? = null

    @Volatile var soundEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true

    private val sampleRate = 22050

    fun playKick(power: Float = 0.6f) {
        if (!soundEnabled) return
        scope.launch {
            val durSec = 0.14
            val count = (sampleRate * durSec).toInt()
            val samples = ShortArray(count)
            val baseFreq = 95f + power * 45f
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 32.0)
                val freq = baseFreq * exp(-t * 14.0) + 38.0
                val thump = sin(2.0 * PI * freq * t)
                val slap = (Random.nextFloat() * 2f - 1f) * exp(-t * 70.0) * 0.45
                val amp = ((thump * 0.85 + slap) * env * (0.45 + 0.55 * power)).coerceIn(-1.0, 1.0)
                samples[i] = (amp * Short.MAX_VALUE * 0.8).toInt().toShort()
            }
            playPcm(samples)
        }
        if (power > 0.7f) vibrate(24)
    }

    fun playPass() {
        if (!soundEnabled) return
        scope.launch {
            val durSec = 0.08
            val count = (sampleRate * durSec).toInt()
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 48.0)
                val sig = sin(2.0 * PI * 145.0 * t) * 0.7 + (Random.nextFloat() * 2f - 1f) * 0.25 * exp(-t * 95.0)
                samples[i] = (sig * env * Short.MAX_VALUE * 0.5).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(samples)
        }
    }

    fun playWhistle(longWhistle: Boolean = false) {
        if (!soundEnabled) return
        scope.launch {
            val durSec = if (longWhistle) 0.78 else 0.34
            val count = (sampleRate * durSec).toInt()
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.02).coerceIn(0.0, 1.0)
                val release = ((durSec - t) / 0.08).coerceIn(0.0, 1.0)
                val env = attack * release
                val trill = 1.0 + 0.065 * sin(2.0 * PI * 36.0 * t)
                val freq = 2650.0 * trill
                val tone = sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * freq * 1.98 * t) * 0.12
                val airy = (Random.nextFloat() * 2f - 1f) * 0.08
                samples[i] = ((tone + airy) * env * Short.MAX_VALUE * 0.42).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(samples)
        }
        vibrate(if (longWhistle) 70 else 35)
    }

    fun playDoubleWhistle() {
        if (!soundEnabled) return
        scope.launch {
            playWhistleSync(0.22)
            delay(95)
            playWhistleSync(0.45)
        }
    }

    private fun playWhistleSync(durSec: Double) {
        val count = (sampleRate * durSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (t / 0.02).coerceIn(0.0, 1.0) * ((durSec - t) / 0.06).coerceIn(0.0, 1.0)
            val freq = 2600.0 * (1.0 + 0.06 * sin(2.0 * PI * 35.0 * t))
            val tone = sin(2.0 * PI * freq * t) * 0.7
            samples[i] = (tone * env * Short.MAX_VALUE * 0.38).toInt().coerceIn(-32767, 32767).toShort()
        }
        playPcm(samples)
    }

    fun playGoalRoar() {
        if (!soundEnabled) return
        scope.launch {
            val durSec = 1.65
            val count = (sampleRate * durSec).toInt()
            val samples = ShortArray(count)
            var lp = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = (t / 0.14).coerceIn(0.0, 1.0) * ((durSec - t) / 0.55).coerceIn(0.0, 1.0)
                val white = Random.nextFloat() * 2.0 - 1.0
                lp += 0.18 * (white - lp)
                val chord = (sin(2.0 * PI * 261.6 * t) + sin(2.0 * PI * 329.6 * t) + sin(2.0 * PI * 392.0 * t)) * 0.06
                val swell = 0.7 + 0.3 * sin(2.0 * PI * 3.5 * t)
                val sig = (lp * 1.15 * swell + chord) * env
                samples[i] = (sig * Short.MAX_VALUE * 0.58).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(samples)
        }
        vibrate(140)
    }

    fun playTackle() {
        if (!soundEnabled) return
        scope.launch {
            val durSec = 0.16
            val count = (sampleRate * durSec).toInt()
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 22.0)
                val noise = (Random.nextFloat() * 2f - 1f) * 0.65
                val thud = sin(2.0 * PI * 75.0 * t) * 0.5
                samples[i] = ((noise + thud) * env * Short.MAX_VALUE * 0.45).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(samples)
        }
        vibrate(28)
    }

    fun playUiClick() {
        if (!soundEnabled) return
        scope.launch {
            val durSec = 0.045
            val count = (sampleRate * durSec).toInt()
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 65.0)
                val sig = sin(2.0 * PI * 680.0 * t) * env
                samples[i] = (sig * Short.MAX_VALUE * 0.25).toInt().toShort()
            }
            playPcm(samples)
        }
    }

    fun playSave() {
        if (!soundEnabled) return
        scope.launch {
            val durSec = 0.28
            val count = (sampleRate * durSec).toInt()
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 14.0)
                val tone = sin(2.0 * PI * (420.0 + t * 600.0) * t) * 0.35 + sin(2.0 * PI * 110.0 * t) * 0.4
                samples[i] = (tone * env * Short.MAX_VALUE * 0.45).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(samples)
        }
        vibrate(45)
    }

    fun playPostHit() {
        if (!soundEnabled) return
        scope.launch {
            val durSec = 0.38
            val count = (sampleRate * durSec).toInt()
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 9.5)
                val sig = sin(2.0 * PI * 320.0 * t) * 0.5 + sin(2.0 * PI * 760.0 * t) * 0.35 + sin(2.0 * PI * 1240.0 * t) * 0.15
                samples[i] = (sig * env * Short.MAX_VALUE * 0.6).toInt().coerceIn(-32767, 32767).toShort()
            }
            playPcm(samples)
        }
        vibrate(60)
    }

    /**
     * Gentle stadium anthem loop for the Main Menu.
     */
    fun startMenuMusic() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Energetic major stadium chord progression (C - G - Am - F)
            val melody = doubleArrayOf(
                523.25, 659.25, 783.99, 659.25,
                587.33, 783.99, 880.00, 783.99,
                659.25, 880.00, 1046.50, 880.00,
                698.46, 880.00, 783.99, 659.25
            )
            val bass = doubleArrayOf(
                130.81, 130.81, 196.00, 196.00,
                220.00, 220.00, 174.61, 174.61
            )
            val stepSec = 0.28
            val stepSamples = (sampleRate * stepSec).toInt()
            val buffer = ShortArray(stepSamples)
            var idx = 0
            while (isActive && musicEnabled) {
                val note = melody[idx % melody.size]
                val bassNote = bass[(idx / 2) % bass.size]
                val beatAccent = if (idx % 4 == 0) 1.0 else 0.55
                for (i in 0 until stepSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 5.8)
                    val kickEnv = exp(-t * 28.0) * if (idx % 2 == 0) 0.55 else 0.0
                    val lead = (sin(2.0 * PI * note * t) + 0.25 * sin(2.0 * PI * note * 2.0 * t)) * env * 0.20 * beatAccent
                    val low = sin(2.0 * PI * bassNote * t) * 0.24
                    val kick = sin(2.0 * PI * (60.0 + 70.0 * exp(-t * 30.0)) * t) * kickEnv * 0.35
                    val mix = (lead + low + kick).coerceIn(-0.95, 0.95)
                    buffer[i] = (mix * Short.MAX_VALUE * 0.28).toInt().toShort()
                }
                playPcm(buffer)
                idx++
            }
        }
    }

    fun stopMenuMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun startCrowdAmbience() {
        if (!soundEnabled || crowdJob?.isActive == true) return
        crowdJob = scope.launch {
            val chunk = (sampleRate * 0.8).toInt()
            val buffer = ShortArray(chunk)
            var lp = 0.0
            while (isActive && soundEnabled) {
                for (i in 0 until chunk) {
                    val white = Random.nextFloat() * 2.0 - 1.0
                    lp += 0.08 * (white - lp)
                    buffer[i] = (lp * Short.MAX_VALUE * 0.09).toInt().coerceIn(-32767, 32767).toShort()
                }
                playPcm(buffer)
            }
        }
    }

    fun stopCrowdAmbience() {
        crowdJob?.cancel()
        crowdJob = null
    }

    fun release() {
        stopMenuMusic()
        stopCrowdAmbience()
    }

    private fun playPcm(samples: ShortArray) {
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = (samples.size * 2).coerceAtLeast(minBuf)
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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val waitMs = ((samples.size.toDouble() / sampleRate) * 1000).toLong() + 30L
            Thread.sleep(waitMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Audio device unavailable in headless/test environments
        }
    }

    private fun vibrate(ms: Long) {
        if (!vibrationEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                v?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Throwable) {
        }
    }
}
