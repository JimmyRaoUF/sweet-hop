package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight, fully offline synthesized sound engine using AudioTrack.
 * Generates soft, warm toy-like chimes, boings, giggles, pipe whooshes, coin clinks, and cha-ching bell.
 */
class SoundManager {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    @Volatile
    private var released = false

    private enum class SoundId {
        BOING,
        BOUNCE_1,
        BOUNCE_2,
        BOUNCE_3,
        BOUNCE_4,
        BUMPER,
        BUTTON_CLICK,
        STAR_1,
        STAR_2,
        STAR_3,
        STAR_4,
        ELEVATOR_UP,
        ELEVATOR_DOWN,
        CRANE_GRAB,
        CRANE_DROP,
        GIGGLE,
        CELEBRATION,
        TOPPING_POP,
        UI_TAP,
        CUSTOMER_WAVE,
        CHUTE_DROP,
        PIPE_WHOOSH,
        FROSTING_SPLASH,
        COIN_1,
        COIN_2,
        COIN_3,
        CHA_CHING,
        RECEIPT_ZIP,
        OVEN_TICK,
        OVEN_DING,
        CONVEYOR_FLIP,
        PLUNGER_LAUNCH,
        WHEEL_CHIME
    }

    private val tracks = mutableMapOf<SoundId, AudioTrack>()

    init {
        scope.launch {
            prepareAllSounds()
        }
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        if (!next) {
            playUiTap()
        }
    }

    fun playBoing() = play(SoundId.BOING)
    fun playBounce(comboIndex: Int) {
        val id = when (comboIndex.coerceIn(0, 3)) {
            0 -> SoundId.BOUNCE_1
            1 -> SoundId.BOUNCE_2
            2 -> SoundId.BOUNCE_3
            else -> SoundId.BOUNCE_4
        }
        play(id)
    }
    fun playBumper() = play(SoundId.BUMPER)
    fun playButtonClick() = play(SoundId.BUTTON_CLICK)
    fun playStarChime(comboIndex: Int) {
        val id = when (comboIndex.coerceIn(0, 3)) {
            0 -> SoundId.STAR_1
            1 -> SoundId.STAR_2
            2 -> SoundId.STAR_3
            else -> SoundId.STAR_4
        }
        play(id)
    }

    fun playElevator(goingUp: Boolean) = play(if (goingUp) SoundId.ELEVATOR_UP else SoundId.ELEVATOR_DOWN)
    fun playCraneGrab() = play(SoundId.CRANE_GRAB)
    fun playCraneDrop() = play(SoundId.CRANE_DROP)
    fun playGiggle() = play(SoundId.GIGGLE)
    fun playCelebration() = play(SoundId.CELEBRATION)
    fun playToppingPop() = play(SoundId.TOPPING_POP)
    fun playUiTap() = play(SoundId.UI_TAP)
    fun playCustomerWave() = play(SoundId.CUSTOMER_WAVE)
    fun playChuteDrop() = play(SoundId.CHUTE_DROP)
    fun playPipeWhoosh() = play(SoundId.PIPE_WHOOSH)
    fun playFrostingSplash() = play(SoundId.FROSTING_SPLASH)
    fun playCoinClink(index: Int) {
        val id = when (index.coerceIn(0, 2)) {
            0 -> SoundId.COIN_1
            1 -> SoundId.COIN_2
            else -> SoundId.COIN_3
        }
        play(id)
    }
    fun playChaChing() = play(SoundId.CHA_CHING)
    fun playReceiptZip() = play(SoundId.RECEIPT_ZIP)
    fun playOvenTick() = play(SoundId.OVEN_TICK)
    fun playOvenDing() = play(SoundId.OVEN_DING)
    fun playConveyorFlip() = play(SoundId.CONVEYOR_FLIP)
    fun playPlungerLaunch() = play(SoundId.PLUNGER_LAUNCH)
    fun playWheelChime() = play(SoundId.WHEEL_CHIME)

    fun release() {
        released = true
        scope.cancel()
        synchronized(tracks) {
            tracks.values.forEach { track ->
                runCatching {
                    track.stop()
                    track.release()
                }
            }
            tracks.clear()
        }
    }

    private fun play(id: SoundId) {
        if (released || _isMuted.value) return
        val track = synchronized(tracks) { tracks[id] } ?: return
        runCatching {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
            track.reloadStaticData()
            track.play()
        }
    }

    private fun prepareAllSounds() {
        val generated = mapOf(
            SoundId.BOING to synthBoing(durationMs = 290, startHz = 210.0, endHz = 560.0, wobbleHz = 18.0, volume = 0.52),
            // Ascending playful marimba bounces (C5, D5, E5, G5) paired with a soft spring thump
            SoundId.BOUNCE_1 to synthMarimbaBoing(noteHz = 523.25, startHz = 195.0, endHz = 440.0, volume = 0.50),
            SoundId.BOUNCE_2 to synthMarimbaBoing(noteHz = 587.33, startHz = 220.0, endHz = 494.0, volume = 0.52),
            SoundId.BOUNCE_3 to synthMarimbaBoing(noteHz = 659.25, startHz = 248.0, endHz = 555.0, volume = 0.54),
            SoundId.BOUNCE_4 to synthMarimbaBoing(noteHz = 783.99, startHz = 290.0, endHz = 660.0, volume = 0.56),
            SoundId.BUMPER to synthBoing(durationMs = 210, startHz = 300.0, endHz = 510.0, wobbleHz = 26.0, volume = 0.45),
            SoundId.BUTTON_CLICK to synthSequence(
                listOf(
                    Tone(freq = 520.0, startMs = 0, durMs = 55, volume = 0.46, harmonic = 0.25),
                    Tone(freq = 780.0, startMs = 35, durMs = 110, volume = 0.36, harmonic = 0.35)
                )
            ),
            // Ascending bright xylophone/marimba star chimes (C5 -> E5 -> G5 -> C6)
            SoundId.STAR_1 to synthMarimbaChime(freq = 523.25, durationMs = 320, volume = 0.52),
            SoundId.STAR_2 to synthMarimbaChime(freq = 659.25, durationMs = 320, volume = 0.54),
            SoundId.STAR_3 to synthMarimbaChime(freq = 783.99, durationMs = 340, volume = 0.55),
            SoundId.STAR_4 to synthMarimbaChime(freq = 1046.50, durationMs = 390, volume = 0.56),
            SoundId.ELEVATOR_UP to synthSweep(durationMs = 380, startHz = 260.0, endHz = 450.0, volume = 0.28),
            SoundId.ELEVATOR_DOWN to synthSweep(durationMs = 380, startHz = 430.0, endHz = 240.0, volume = 0.28),
            SoundId.CRANE_GRAB to synthSequence(
                listOf(
                    Tone(freq = 420.0, startMs = 0, durMs = 60, volume = 0.38, harmonic = 0.15),
                    Tone(freq = 630.0, startMs = 55, durMs = 90, volume = 0.42, harmonic = 0.22)
                )
            ),
            SoundId.CRANE_DROP to synthSweep(durationMs = 200, startHz = 620.0, endHz = 280.0, volume = 0.38),
            SoundId.GIGGLE to synthSequence(
                listOf(
                    Tone(freq = 660.0, startMs = 0, durMs = 70, volume = 0.38, harmonic = 0.25),
                    Tone(freq = 820.0, startMs = 85, durMs = 70, volume = 0.40, harmonic = 0.25),
                    Tone(freq = 740.0, startMs = 170, durMs = 70, volume = 0.38, harmonic = 0.25),
                    Tone(freq = 920.0, startMs = 255, durMs = 120, volume = 0.44, harmonic = 0.30)
                )
            ),
            SoundId.CELEBRATION to synthSequence(
                listOf(
                    Tone(freq = 523.25, startMs = 0, durMs = 190, volume = 0.42, harmonic = 0.32),
                    Tone(freq = 659.25, startMs = 115, durMs = 190, volume = 0.42, harmonic = 0.32),
                    Tone(freq = 783.99, startMs = 230, durMs = 220, volume = 0.46, harmonic = 0.35),
                    Tone(freq = 1046.50, startMs = 345, durMs = 420, volume = 0.50, harmonic = 0.35),
                    Tone(freq = 1318.51, startMs = 450, durMs = 390, volume = 0.36, harmonic = 0.25),
                    Tone(freq = 1567.98, startMs = 530, durMs = 450, volume = 0.30, harmonic = 0.22)
                )
            ),
            SoundId.TOPPING_POP to synthBoing(durationMs = 120, startHz = 380.0, endHz = 780.0, wobbleHz = 0.0, volume = 0.42),
            SoundId.UI_TAP to synthMarimbaChime(freq = 587.33, durationMs = 120, volume = 0.34),
            SoundId.CUSTOMER_WAVE to synthSequence(
                listOf(
                    Tone(freq = 659.25, startMs = 0, durMs = 140, volume = 0.36, harmonic = 0.28),
                    Tone(freq = 880.00, startMs = 95, durMs = 240, volume = 0.42, harmonic = 0.32)
                )
            ),
            SoundId.CHUTE_DROP to synthSweep(durationMs = 480, startHz = 780.0, endHz = 210.0, volume = 0.36),
            SoundId.PIPE_WHOOSH to synthSlidingAirWhoosh(durationMs = 820, volume = 0.46),
            SoundId.FROSTING_SPLASH to synthSequence(
                listOf(
                    Tone(freq = 415.0, startMs = 0, durMs = 75, volume = 0.34, harmonic = 0.18),
                    Tone(freq = 560.0, startMs = 50, durMs = 85, volume = 0.38, harmonic = 0.24),
                    Tone(freq = 840.0, startMs = 105, durMs = 140, volume = 0.40, harmonic = 0.30)
                )
            ),
            SoundId.COIN_1 to synthMarimbaChime(freq = 1174.66, durationMs = 230, volume = 0.46), // D6
            SoundId.COIN_2 to synthMarimbaChime(freq = 1396.91, durationMs = 230, volume = 0.48), // F6
            SoundId.COIN_3 to synthMarimbaChime(freq = 1760.00, durationMs = 280, volume = 0.50), // A6
            SoundId.CHA_CHING to synthChaChing(),
            SoundId.RECEIPT_ZIP to synthWhoosh(durationMs = 240, volume = 0.24),
            SoundId.OVEN_TICK to synthOvenTick(),
            SoundId.OVEN_DING to synthToasterDing(),
            SoundId.CONVEYOR_FLIP to synthSequence(
                listOf(
                    Tone(freq = 320.0, startMs = 0, durMs = 55, volume = 0.4, harmonic = 0.2),
                    Tone(freq = 480.0, startMs = 40, durMs = 80, volume = 0.38, harmonic = 0.24)
                )
            ),
            SoundId.PLUNGER_LAUNCH to synthMarimbaBoing(noteHz = 698.46, startHz = 160.0, endHz = 660.0, volume = 0.58),
            SoundId.WHEEL_CHIME to synthMarimbaChime(freq = 880.0, durationMs = 280, volume = 0.42)
        )

        generated.forEach { (id, samples) ->
            if (released) return
            val track = createStaticTrack(samples)
            if (track != null) {
                synchronized(tracks) {
                    if (released) {
                        runCatching { track.release() }
                    } else {
                        tracks[id] = track
                    }
                }
            }
        }
    }

    private fun createStaticTrack(samples: ShortArray): AudioTrack? {
        return runCatching {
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
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track
        }.getOrNull()
    }

    private data class Tone(
        val freq: Double,
        val startMs: Int,
        val durMs: Int,
        val volume: Double,
        val harmonic: Double = 0.2
    )

    private fun synthBoing(
        durationMs: Int,
        startHz: Double,
        endHz: Double,
        wobbleHz: Double,
        volume: Double
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val timeSec = i.toDouble() / sampleRate
            val baseFreq = startHz + (endHz - startHz) * (1.0 - exp(-5.0 * t))
            val wobble = if (wobbleHz > 0) 1.0 + 0.14 * sin(2.0 * PI * wobbleHz * timeSec) * (1.0 - t) else 1.0
            phase += 2.0 * PI * baseFreq * wobble / sampleRate
            val attack = (t / 0.06).coerceAtMost(1.0)
            val decay = (1.0 - t) * (1.0 - t)
            val sample = (sin(phase) + 0.18 * sin(2.0 * phase)) * volume * attack * decay
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthSweep(
        durationMs: Int,
        startHz: Double,
        endHz: Double,
        volume: Double
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * t)
            val sample = (sin(phase) + 0.12 * sin(2.0 * phase)) * volume * env
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthWhoosh(durationMs: Int, volume: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(42)
        var lp = 0.0
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val white = rng.nextDouble() * 2.0 - 1.0
            val alpha = 0.08 + 0.25 * sin(PI * t)
            lp += alpha * (white - lp)
            val sweepFreq = 260.0 + 480.0 * t
            phase += 2.0 * PI * sweepFreq / sampleRate
            val env = sin(PI * t)
            val sample = (lp * 0.72 + sin(phase) * 0.28) * volume * env
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthMarimbaBoing(
        noteHz: Double,
        startHz: Double,
        endHz: Double,
        volume: Double
    ): ShortArray {
        val durationMs = 310
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val timeSec = i.toDouble() / sampleRate
            // Spring bounce sweep
            val baseFreq = startHz + (endHz - startHz) * (1.0 - exp(-5.2 * t))
            val wobble = 1.0 + 0.12 * sin(2.0 * PI * 19.0 * timeSec) * (1.0 - t)
            phase += 2.0 * PI * baseFreq * wobble / sampleRate
            val boing = sin(phase) * (t / 0.05).coerceAtMost(1.0) * (1.0 - t) * (1.0 - t) * 0.56
            // Wooden marimba bar overtone (fundamental + 4th harmonic fast decay)
            val mEnv = (t / 0.015).coerceAtMost(1.0) * exp(-6.2 * t)
            val marimba = (sin(2.0 * PI * noteHz * timeSec) + 0.34 * sin(2.0 * PI * noteHz * 3.98 * timeSec) * exp(-18.0 * t)) * mEnv * 0.58
            val sample = (boing + marimba) * volume
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthMarimbaChime(
        freq: Double,
        durationMs: Int,
        volume: Double
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val timeSec = i.toDouble() / sampleRate
            val attack = (t / 0.018).coerceAtMost(1.0)
            val env = attack * exp(-4.8 * t)
            // Classic warm wooden bar + sparkling bell harmonic
            val wave = sin(2.0 * PI * freq * timeSec) +
                0.38 * sin(2.0 * PI * freq * 2.0 * timeSec) * exp(-7.5 * t) +
                0.24 * sin(2.0 * PI * freq * 4.0 * timeSec) * exp(-16.0 * t) +
                0.10 * sin(2.0 * PI * freq * 3.0 * timeSec) * exp(-11.0 * t)
            val sample = wave * volume * 0.72 * env
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthSlidingAirWhoosh(durationMs: Int, volume: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(42)
        var lp1 = 0.0
        var lp2 = 0.0
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val white = rng.nextDouble() * 2.0 - 1.0
            // Two-pole sweeping lowpass filter gives smooth pneumatic air suction feel!
            val cutoff = 0.04 + 0.34 * sin(PI * t) * sin(PI * t)
            lp1 += cutoff * (white - lp1)
            lp2 += (cutoff * 0.85) * (lp1 - lp2)
            // High-velocity suction swoosh pitch curve rising then settling
            val whistleHz = 230.0 + 760.0 * t - 260.0 * t * t
            phase += 2.0 * PI * whistleHz / sampleRate
            val env = sin(PI * t)
            val pop = if (t > 0.86) sin(2.0 * PI * 520.0 * (t - 0.86) * 2.0) * exp(-28.0 * (t - 0.86)) * 0.35 else 0.0
            val sample = (lp2 * 0.78 + sin(phase) * 0.24 + pop) * volume * env
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthOvenTick(): ShortArray {
        val durationMs = 75
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(17)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val timeSec = i.toDouble() / sampleRate
            val env = exp(-28.0 * t)
            val click = (sin(2.0 * PI * 1180.0 * timeSec) * 0.65 + (rng.nextDouble() * 2.0 - 1.0) * 0.35) * env * 0.34
            out[i] = (click.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthToasterDing(): ShortArray {
        val durationMs = 720
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val timeSec = i.toDouble() / sampleRate
            var sample = 0.0
            // Crisp mechanical toaster pop click (0..25ms)
            if (timeSec < 0.03) {
                sample += sin(2.0 * PI * 640.0 * timeSec) * exp(-85.0 * timeSec) * 0.35
            }
            // Warm shimmering brass oven bell!
            val env = exp(-4.2 * timeSec)
            val bell = sin(2.0 * PI * 1567.98 * timeSec) + // G6
                0.48 * sin(2.0 * PI * 2093.00 * timeSec) * exp(-3.5 * timeSec) + // C7
                0.32 * sin(2.0 * PI * 3135.96 * timeSec) * exp(-6.8 * timeSec) // G7 shimmer
            sample += bell * 0.36 * env
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthChaChing(): ShortArray {
        val durationMs = 880
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(99)
        for (i in 0 until count) {
            val timeSec = i.toDouble() / sampleRate
            var sample = 0.0
            // Mechanical cash drawer latch "CHA-" (0..95ms)
            if (timeSec < 0.11) {
                val lt = timeSec / 0.11
                val rattle = (rng.nextDouble() * 2.0 - 1.0) * 0.22 * exp(-18.0 * timeSec)
                sample += (sin(2.0 * PI * 920.0 * timeSec) + 0.55 * sin(2.0 * PI * 1440.0 * timeSec)) * 0.24 * (1.0 - lt) + rattle
            }
            // Bright two-tone mechanical bell "-CHING!" (E7 -> G7 sparkle!)
            if (timeSec >= 0.075) {
                val bt = timeSec - 0.075
                val bell1 = (sin(2.0 * PI * 1318.51 * bt) + 0.45 * sin(2.0 * PI * 2637.02 * bt)) * exp(-5.0 * bt) * 0.26
                sample += bell1
            }
            if (timeSec >= 0.145) {
                val bt2 = timeSec - 0.145
                val env2 = exp(-3.6 * bt2)
                val bell2 = sin(2.0 * PI * 2093.00 * bt2) + // C7
                    0.50 * sin(2.0 * PI * 2637.02 * bt2) + // E7 shimmer
                    0.38 * sin(2.0 * PI * 3135.96 * bt2) * exp(-4.8 * bt2) // G7 bright sparkle
                sample += bell2 * 0.34 * env2
            }
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthChime(
        freq: Double,
        durationMs: Int,
        volume: Double
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val timeSec = i.toDouble() / sampleRate
            val attack = (t / 0.03).coerceAtMost(1.0)
            val env = attack * exp(-4.8 * t)
            val wave = sin(2.0 * PI * freq * timeSec) +
                0.35 * sin(2.0 * PI * freq * 2.0 * timeSec) * exp(-6.0 * t) +
                0.15 * sin(2.0 * PI * freq * 3.0 * timeSec) * exp(-9.0 * t)
            val sample = wave * volume * 0.72 * env
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthSequence(tones: List<Tone>): ShortArray {
        val totalMs = tones.maxOfOrNull { it.startMs + it.durMs } ?: 100
        val count = (sampleRate * totalMs) / 1000
        val mix = DoubleArray(count)
        for (tone in tones) {
            val startIdx = (sampleRate * tone.startMs) / 1000
            val durCount = (sampleRate * tone.durMs) / 1000
            for (i in 0 until durCount) {
                val idx = startIdx + i
                if (idx >= count) break
                val t = i.toDouble() / durCount
                val timeSec = i.toDouble() / sampleRate
                val attack = (t / 0.06).coerceAtMost(1.0)
                val env = attack * exp(-3.5 * t)
                val wave = sin(2.0 * PI * tone.freq * timeSec) +
                    tone.harmonic * sin(2.0 * PI * tone.freq * 2.0 * timeSec)
                mix[idx] += wave * tone.volume * 0.75 * env
            }
        }
        val out = ShortArray(count)
        for (i in 0 until count) {
            out[i] = (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
