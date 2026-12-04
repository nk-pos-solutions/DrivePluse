package com.example.ui.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.model.PowertrainType
import kotlin.coroutines.coroutineContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

const val STARTUP_SAMPLE_RATE = 22050
const val DEFAULT_STARTUP_DURATION_SEC = 2.85f

/**
 * Generates realistic multi-phase 16-bit PCM startup audio tailored to the vehicle's powertrain:
 * - [PowertrainType.FUEL]: Solenoid click -> rhythmic compression cranking -> RPM flare -> warm idle settle
 * - [PowertrainType.HYBRID]: Cockpit ready chime -> HV inverter prime -> muted hybrid engine check
 * - [PowertrainType.EV]: Dual-harmonic electric turbine shimmer -> crisp EV Ready chime
 */
fun generateStartupPcmSamples(
    powertrain: PowertrainType,
    durationSec: Float = DEFAULT_STARTUP_DURATION_SEC,
    sampleRate: Int = STARTUP_SAMPLE_RATE
): ShortArray {
    val totalSamples = max(1, (durationSec * sampleRate).roundToInt())
    val raw = DoubleArray(totalSamples)
    val twoPi = 2.0 * PI

    when (powertrain) {
        PowertrainType.FUEL -> {
            var starterPhase = 0.0
            var crankPulsePhase = 0.0
            var enginePhase = 0.0
            var lfsr = 0x5A3C19

            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                var sample = 0.0

                // Deterministic lightweight noise for intake air & combustion texture
                lfsr = lfsr xor (lfsr shl 13)
                lfsr = lfsr xor (lfsr ushr 17)
                lfsr = lfsr xor (lfsr shl 5)
                val noise = ((lfsr and 0xFFFF) / 32768.0) - 1.0

                // Phase 1: Starter solenoid click (0.02s - 0.11s)
                if (t in 0.02..0.12) {
                    val dt = t - 0.02
                    val clickEnv = exp(-dt * 55.0)
                    sample += (sin(twoPi * 185.0 * dt) * 0.45 + sin(twoPi * 920.0 * dt) * 0.25 + noise * 0.18) * clickEnv
                }

                // Phase 2: Rhythmic starter motor + cylinder compression cranking (0.08s - 0.94s)
                if (t in 0.08..0.96) {
                    val crankEnv = smoothGate(t, 0.08, 0.16, 0.84, 0.96)
                    val crankCadenceHz = 10.5 + 3.2 * ((t - 0.08) / 0.88).coerceIn(0.0, 1.0)
                    crankPulsePhase += twoPi * crankCadenceHz / sampleRate
                    val compressionLobe = 0.35 + 0.65 * (0.5 - 0.5 * sin(crankPulsePhase))

                    val starterWhineHz = 162.0 + 26.0 * sin(crankPulsePhase)
                    starterPhase += twoPi * starterWhineHz / sampleRate
                    val starterTone = sin(starterPhase) * 0.28 + sin(2.0 * starterPhase) * 0.12
                    val compressionThump = sin(crankPulsePhase) * 0.42
                    sample += (starterTone + compressionThump + noise * 0.06) * compressionLobe * crankEnv
                }

                // Phase 3 & 4: Ignition catch, RPM flare (0.86s - 1.65s) -> warm idle settle (1.65s - end)
                if (t >= 0.84) {
                    val engEnv = smoothGate(t, 0.84, 1.02, durationSec - 0.48, durationSec.toDouble())
                    val fireFreqHz = when {
                        t < 1.38 -> {
                            val u = ((t - 0.84) / (1.38 - 0.84)).coerceIn(0.0, 1.0)
                            val eased = 1.0 - (1.0 - u) * (1.0 - u)
                            44.0 + (106.0 - 44.0) * eased
                        }
                        t < 2.08 -> {
                            val u = ((t - 1.38) / (2.08 - 1.38)).coerceIn(0.0, 1.0)
                            val eased = u * u * (3.0 - 2.0 * u)
                            106.0 - (106.0 - 29.0) * eased
                        }
                        else -> 29.0 + 1.2 * sin(twoPi * 4.5 * t)
                    }
                    enginePhase += twoPi * fireFreqHz / sampleRate

                    // Rich combustion harmonics (softly clipped wave shaping for warm exhaust growl)
                    val harmonics =
                        0.58 * sin(enginePhase) +
                            0.36 * sin(2.0 * enginePhase + 0.3) +
                            0.22 * sin(3.0 * enginePhase + 0.7) +
                            0.12 * sin(4.0 * enginePhase) +
                            0.06 * sin(6.0 * enginePhase)
                    val shapedExhaust = kotlin.math.tanh(harmonics * 1.45)
                    val flareBoost = if (t in 0.92..1.62) 1.18 else 0.72
                    sample += (shapedExhaust * 0.65 + noise * 0.04) * flareBoost * engEnv
                }

                raw[i] = sample
            }
        }

        PowertrainType.HYBRID -> {
            var invPhase = 0.0
            var engPhase = 0.0
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                var sample = 0.0

                // Two-tone infotainment READY chime (0.04s & 0.28s)
                if (t in 0.04..0.75) {
                    val dt = t - 0.04
                    val env = smoothAttackDecay(dt, 0.015, 0.55)
                    sample += (sin(twoPi * 587.33 * dt) * 0.35 + sin(twoPi * 1174.66 * dt) * 0.12) * env
                }
                if (t in 0.26..1.15) {
                    val dt = t - 0.26
                    val env = smoothAttackDecay(dt, 0.015, 0.72)
                    sample += (sin(twoPi * 880.0 * dt) * 0.40 + sin(twoPi * 1760.0 * dt) * 0.12) * env
                }

                // High-voltage inverter prime glide (0.48s - 1.55s)
                if (t in 0.46..1.65) {
                    val u = ((t - 0.46) / 1.19).coerceIn(0.0, 1.0)
                    val invEnv = smoothGate(t, 0.46, 0.68, 1.32, 1.65)
                    val invHz = 185.0 + 175.0 * u
                    invPhase += twoPi * invHz / sampleRate
                    sample += (sin(invPhase) * 0.22 + sin(invPhase * 1.5) * 0.12) * invEnv
                }

                // Subtle hybrid engine warm-check idle (1.10s - end)
                if (t >= 1.08) {
                    val engEnv = smoothGate(t, 1.08, 1.38, durationSec - 0.55, durationSec.toDouble())
                    val freq = if (t < 1.65) 46.0 - 14.0 * ((t - 1.08) / 0.57) else 32.0
                    engPhase += twoPi * freq / sampleRate
                    val warmPurr = 0.45 * sin(engPhase) + 0.22 * sin(2.0 * engPhase) + 0.08 * sin(3.0 * engPhase)
                    sample += warmPurr * 0.44 * engEnv
                }

                raw[i] = sample
            }
        }

        PowertrainType.EV -> {
            var bassPhase = 0.0
            var fifthPhase = 0.0
            var shimmerPhase = 0.0
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                var sample = 0.0

                // Futuristic EV power-on acoustic sweep (0.04s - 1.85s)
                if (t in 0.04..1.90) {
                    val u = ((t - 0.04) / 1.86).coerceIn(0.0, 1.0)
                    val eased = u * u * (3.0 - 2.0 * u)
                    val sweepEnv = smoothGate(t, 0.04, 0.34, 1.35, 1.90)

                    val bassHz = 92.0 + 56.0 * eased
                    val fifthHz = bassHz * 1.5
                    val shimmerHz = 280.0 + 260.0 * eased

                    bassPhase += twoPi * bassHz / sampleRate
                    fifthPhase += twoPi * fifthHz / sampleRate
                    shimmerPhase += twoPi * shimmerHz / sampleRate

                    sample += (sin(bassPhase) * 0.34 + sin(fifthPhase) * 0.24 + sin(shimmerPhase) * 0.16) * sweepEnv
                }

                // Crisp crystal READY chord chime (1.18s & 1.40s)
                if (t >= 1.16) {
                    val dt1 = t - 1.16
                    val env1 = smoothAttackDecay(dt1, 0.018, 1.05)
                    sample += (sin(twoPi * 659.25 * dt1) * 0.34 + sin(twoPi * 1318.51 * dt1) * 0.10) * env1
                }
                if (t >= 1.38) {
                    val dt2 = t - 1.38
                    val env2 = smoothAttackDecay(dt2, 0.018, 1.25)
                    sample += (sin(twoPi * 987.77 * dt2) * 0.36 + sin(twoPi * 1479.98 * dt2) * 0.12) * env2
                }

                raw[i] = sample
            }
        }
    }

    // Normalize safely to 16-bit PCM avoiding clipping
    var maxAbs = 0.0
    for (v in raw) {
        val a = abs(v)
        if (a > maxAbs) maxAbs = a
    }
    val gain = if (maxAbs > 1e-6) (27500.0 / maxAbs) else 0.0

    val fadeTailSamples = min(totalSamples, (0.04f * sampleRate).roundToInt())
    return ShortArray(totalSamples) { idx ->
        val tailAttenuation = if (idx >= totalSamples - fadeTailSamples && fadeTailSamples > 0) {
            (totalSamples - 1 - idx).toDouble() / fadeTailSamples.toDouble()
        } else {
            1.0
        }
        (raw[idx] * gain * tailAttenuation)
            .roundToInt()
            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            .toShort()
    }
}

private fun smoothGate(t: Double, fadeInStart: Double, fadeInEnd: Double, fadeOutStart: Double, fadeOutEnd: Double): Double {
    val attack = if (fadeInEnd > fadeInStart) {
        ((t - fadeInStart) / (fadeInEnd - fadeInStart)).coerceIn(0.0, 1.0)
    } else 1.0
    val release = if (fadeOutEnd > fadeOutStart) {
        1.0 - ((t - fadeOutStart) / (fadeOutEnd - fadeOutStart)).coerceIn(0.0, 1.0)
    } else 1.0
    val sAttack = attack * attack * (3.0 - 2.0 * attack)
    val sRelease = release * release * (3.0 - 2.0 * release)
    return sAttack * sRelease
}

private fun smoothAttackDecay(dt: Double, attackSec: Double, decaySec: Double): Double {
    if (dt < 0.0) return 0.0
    val att = (dt / attackSec).coerceIn(0.0, 1.0)
    val dec = exp(-dt * (3.4 / decaySec))
    return att * dec
}

/**
 * Plays synthesized vehicle startup sound asynchronously on [Dispatchers.IO].
 * Safely exits on headless/test environments where [AudioTrack] is unavailable,
 * and stops instantaneously if the calling coroutine is cancelled.
 */
suspend fun playVehicleStartupSound(
    powertrain: PowertrainType,
    durationSec: Float = DEFAULT_STARTUP_DURATION_SEC
) = withContext(Dispatchers.IO) {
    val samples = generateStartupPcmSamples(
        powertrain = powertrain,
        durationSec = durationSec,
        sampleRate = STARTUP_SAMPLE_RATE
    )

    var audioTrack: AudioTrack? = null
    try {
        val minBufBytes = AudioTrack.getMinBufferSize(
            STARTUP_SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBufBytes <= 0) return@withContext

        val bufferBytes = max(minBufBytes, 4096)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(STARTUP_SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track.release() }
            return@withContext
        }

        audioTrack = track
        track.play()

        var offset = 0
        val chunkSize = 2048
        while (coroutineContext.isActive && offset < samples.size) {
            val count = min(chunkSize, samples.size - offset)
            val written = track.write(samples, offset, count)
            if (written <= 0) break
            offset += written
        }
    } catch (_: Throwable) {
        // Ignore gracefully in Robolectric/headless audio environments
    } finally {
        audioTrack?.let { track ->
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                }
                track.stop()
            }
            runCatching { track.release() }
        }
    }
}
