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
        SEESAW_CLACK,
        PLUNGER_LAUNCH,
        WHEEL_CHIME,
        ELEVATOR_DING,
        BITE_1,
        BITE_2,
        BITE_3,
        YUMMY_GIGGLE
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
    fun playSeesawClack() = play(SoundId.SEESAW_CLACK)
    fun playPlungerLaunch() = play(SoundId.PLUNGER_LAUNCH)
    fun playWheelChime() = play(SoundId.WHEEL_CHIME)
    fun playElevatorDing() = play(SoundId.ELEVATOR_DING)
    fun playEatBite(biteIndex: Int) {
        val id = when (biteIndex.coerceIn(0, 2)) {
            0 -> SoundId.BITE_1
            1 -> SoundId.BITE_2
            else -> SoundId.BITE_3
        }
        play(id)
    }
    fun playYummyGiggle() = play(SoundId.YUMMY_GIGGLE)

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
            // Jelly boing + bright musical pluck for bumper balls
            SoundId.BUMPER to synthBumperJellyPluck(),
            // Crisp physical arcade button click + soft pneumatic air-slide whoosh
            SoundId.BUTTON_CLICK to synthButtonWithPneumaticSlide(),
            // Ascending bright xylophone/marimba star chimes (C5 -> E5 -> G5 -> C6)
            SoundId.STAR_1 to synthMarimbaChime(freq = 523.25, durationMs = 320, volume = 0.52),
            SoundId.STAR_2 to synthMarimbaChime(freq = 659.25, durationMs = 320, volume = 0.54),
            SoundId.STAR_3 to synthMarimbaChime(freq = 783.99, durationMs = 340, volume = 0.55),
            SoundId.STAR_4 to synthMarimbaChime(freq = 1046.50, durationMs = 390, volume = 0.56),
            // Gentle gliding hum for elevator lift
            SoundId.ELEVATOR_UP to synthElevatorGlideHum(goingUp = true),
            SoundId.ELEVATOR_DOWN to synthElevatorGlideHum(goingUp = false),
            // Soft warm arrival ding when elevator reaches destination
            SoundId.ELEVATOR_DING to synthMarimbaChime(freq = 1174.66, durationMs = 340, volume = 0.42),
            // Mechanical latch click on grab + soft release pop for overhead claw crane
            SoundId.CRANE_GRAB to synthCraneLatchClick(),
            SoundId.CRANE_DROP to synthCraneReleasePop(),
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
            // Twinkling sugar-shaker chimes for Sprinkle & Topping Carousel
            SoundId.TOPPING_POP to synthSugarShakerChimes(),
            SoundId.UI_TAP to synthMarimbaChime(freq = 587.33, durationMs = 120, volume = 0.34),
            SoundId.CUSTOMER_WAVE to synthSequence(
                listOf(
                    Tone(freq = 659.25, startMs = 0, durMs = 140, volume = 0.36, harmonic = 0.28),
                    Tone(freq = 880.00, startMs = 95, durMs = 240, volume = 0.42, harmonic = 0.32)
                )
            ),
            SoundId.CHUTE_DROP to synthSweep(durationMs = 480, startHz = 780.0, endHz = 210.0, volume = 0.36),
            // Airy suction whoosh + star-chime flourish for Pneumatic Vacuum Pipes
            SoundId.PIPE_WHOOSH to synthPipeWhooshWithFlourish(),
            // Creamy squish/pop for Frosting Dispenser
            SoundId.FROSTING_SPLASH to synthCreamySquishPop(),
            SoundId.COIN_1 to synthMarimbaChime(freq = 1174.66, durationMs = 230, volume = 0.46), // D6
            SoundId.COIN_2 to synthMarimbaChime(freq = 1396.91, durationMs = 230, volume = 0.48), // F6
            SoundId.COIN_3 to synthMarimbaChime(freq = 1760.00, durationMs = 280, volume = 0.50), // A6
            SoundId.CHA_CHING to synthChaChing(),
            SoundId.RECEIPT_ZIP to synthWhoosh(durationMs = 240, volume = 0.24),
            SoundId.OVEN_TICK to synthOvenTick(),
            SoundId.OVEN_DING to synthToasterDing(),
            // Short playful gear-whir & pitch flip for Reversible Conveyor Belt
            SoundId.CONVEYOR_FLIP to synthConveyorGearWhir(),
            // Warm wooden tip-clack for Cookie Seesaw Bridge
            SoundId.SEESAW_CLACK to synthWoodenTipClack(),
            // Bouncy cartoon "boing" pitch sweep for Spring Launcher
            SoundId.PLUNGER_LAUNCH to synthBoing(durationMs = 380, startHz = 155.0, endHz = 760.0, wobbleHz = 22.0, volume = 0.58),
            // Sparkling wind-chime arpeggio for Ferris Wheel
            SoundId.WHEEL_CHIME to synthWindChimeArpeggio(),
            // Crisp crunchy bite SFX ("crunch-munch-munch") + happy rising "yummy!" giggle chime
            SoundId.BITE_1 to synthCrunchyBite(pitchMul = 1.0, seed = 101),
            SoundId.BITE_2 to synthCrunchyBite(pitchMul = 1.12, seed = 202),
            SoundId.BITE_3 to synthCrunchyBite(pitchMul = 1.24, seed = 303),
            SoundId.YUMMY_GIGGLE to synthYummyGiggle()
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

    private fun synthButtonWithPneumaticSlide(): ShortArray {
        val durationMs = 280
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(31)
        var lp = 0.0
        for (i in 0 until count) {
            val tSec = i.toDouble() / sampleRate
            var s = 0.0
            // Crisp arcade click snap (0..45ms)
            if (tSec < 0.05) {
                s += (sin(2.0 * PI * 760.0 * tSec) + 0.4 * sin(2.0 * PI * 1520.0 * tSec)) * exp(-72.0 * tSec) * 0.52
            }
            // Bright confirmation pop (30..120ms)
            if (tSec >= 0.025 && tSec < 0.14) {
                val u = tSec - 0.025
                s += sin(2.0 * PI * 980.0 * u) * exp(-28.0 * u) * 0.34
            }
            // Soft pneumatic gate/bridge slide whoosh (45..280ms)
            if (tSec >= 0.045) {
                val u = (tSec - 0.045) / 0.235
                val white = rng.nextDouble() * 2.0 - 1.0
                lp += (0.09 + 0.18 * sin(PI * u)) * (white - lp)
                s += lp * sin(PI * u) * 0.32
            }
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthConveyorGearWhir(): ShortArray {
        val durationMs = 240
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val tSec = i.toDouble() / sampleRate
            // Playful rising-falling gear pitch flip
            val freq = 260.0 + 280.0 * t + 70.0 * sin(2.0 * PI * 28.0 * tSec)
            phase += 2.0 * PI * freq / sampleRate
            val ratchet = 0.65 + 0.35 * sin(2.0 * PI * 22.0 * tSec)
            val env = sin(PI * t)
            val s = (sin(phase) + 0.28 * sin(2.0 * phase)) * ratchet * env * 0.42
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthWoodenTipClack(): ShortArray {
        val durationMs = 190
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val tSec = i.toDouble() / sampleRate
            var s = 0.0
            // First warm hollow wood-block tap
            val tap1 = (sin(2.0 * PI * 420.0 * tSec) + 0.45 * sin(2.0 * PI * 860.0 * tSec)) * exp(-36.0 * tSec) * 0.50
            s += tap1
            // Second softer lower wooden settle clack (~65ms later)
            if (tSec >= 0.065) {
                val u = tSec - 0.065
                val tap2 = (sin(2.0 * PI * 315.0 * u) + 0.38 * sin(2.0 * PI * 645.0 * u)) * exp(-34.0 * u) * 0.44
                s += tap2
            }
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthElevatorGlideHum(goingUp: Boolean): ShortArray {
        val durationMs = 460
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val f = if (goingUp) 220.0 + 185.0 * t else 405.0 - 185.0 * t
            phase += 2.0 * PI * f / sampleRate
            val env = sin(PI * t)
            val s = (sin(phase) * 0.72 + sin(2.0 * phase) * 0.16 + sin(0.5 * phase) * 0.12) * env * 0.30
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthCraneLatchClick(): ShortArray {
        val durationMs = 190
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val tSec = i.toDouble() / sampleRate
            var s = 0.0
            if (tSec < 0.04) {
                s += (sin(2.0 * PI * 1240.0 * tSec) + 0.5 * sin(2.0 * PI * 2480.0 * tSec)) * exp(-85.0 * tSec) * 0.44
            }
            if (tSec >= 0.045) {
                val u = tSec - 0.045
                s += (sin(2.0 * PI * 520.0 * u) + 0.3 * sin(2.0 * PI * 1040.0 * u)) * exp(-26.0 * u) * 0.42
            }
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthCraneReleasePop(): ShortArray {
        val durationMs = 180
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val f = 680.0 * exp(-2.4 * t) + 190.0
            phase += 2.0 * PI * f / sampleRate
            val env = (t / 0.05).coerceAtMost(1.0) * exp(-5.0 * t)
            val s = sin(phase) * env * 0.44
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthBumperJellyPluck(): ShortArray {
        val durationMs = 280
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val tSec = i.toDouble() / sampleRate
            val baseFreq = 260.0 + 240.0 * (1.0 - exp(-5.5 * t))
            val wobble = 1.0 + 0.16 * sin(2.0 * PI * 24.0 * tSec) * (1.0 - t)
            phase += 2.0 * PI * baseFreq * wobble / sampleRate
            val jelly = sin(phase) * (t / 0.04).coerceAtMost(1.0) * (1.0 - t) * (1.0 - t) * 0.48
            val pluck = (sin(2.0 * PI * 880.0 * tSec) + 0.35 * sin(2.0 * PI * 1760.0 * tSec)) * exp(-10.5 * tSec) * 0.36
            val s = jelly + pluck
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthCreamySquishPop(): ShortArray {
        val durationMs = 290
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        val rng = Random(55)
        var lp = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val tSec = i.toDouble() / sampleRate
            // Creamy rising soft squish
            val freq = 240.0 + 520.0 * t * t
            phase += 2.0 * PI * freq / sampleRate
            val white = rng.nextDouble() * 2.0 - 1.0
            lp += (0.06 + 0.14 * sin(PI * t)) * (white - lp)
            val squish = (sin(phase) * 0.55 + lp * 0.45) * sin(PI * t) * 0.40
            // Cute icing bubble pop at ~160ms
            val pop = if (tSec >= 0.15) {
                val u = tSec - 0.15
                sin(2.0 * PI * (680.0 + 420.0 * u * 6.0) * u) * exp(-26.0 * u) * 0.36
            } else 0.0
            out[i] = ((squish + pop).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthSugarShakerChimes(): ShortArray {
        val durationMs = 420
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(77)
        val notes = listOf(1046.50 to 0.0, 1318.51 to 0.055, 1567.98 to 0.11, 2093.00 to 0.165)
        for (i in 0 until count) {
            val tSec = i.toDouble() / sampleRate
            var s = 0.0
            // Soft twinkling sugar-shaker sparkle dust
            if (tSec < 0.24) {
                val shake = (rng.nextDouble() * 2.0 - 1.0) * (0.5 + 0.5 * sin(2.0 * PI * 36.0 * tSec))
                s += shake * exp(-9.0 * tSec) * 0.12
            }
            // High sparkling bell cascade
            for ((freq, start) in notes) {
                if (tSec >= start) {
                    val u = tSec - start
                    s += (sin(2.0 * PI * freq * u) + 0.25 * sin(2.0 * PI * freq * 2.0 * u)) * exp(-9.5 * u) * 0.22
                }
            }
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthWindChimeArpeggio(): ShortArray {
        val durationMs = 520
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val notes = listOf(783.99 to 0.0, 987.77 to 0.065, 1174.66 to 0.13, 1567.98 to 0.195, 1975.53 to 0.26)
        for (i in 0 until count) {
            val tSec = i.toDouble() / sampleRate
            var s = 0.0
            for ((freq, start) in notes) {
                if (tSec >= start) {
                    val u = tSec - start
                    val chime = sin(2.0 * PI * freq * u) + 0.30 * sin(2.0 * PI * freq * 2.0 * u) * exp(-5.0 * u)
                    s += chime * exp(-6.8 * u) * 0.20
                }
            }
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthPipeWhooshWithFlourish(): ShortArray {
        val base = synthSlidingAirWhoosh(durationMs = 820, volume = 0.44)
        val flourishStart = (sampleRate * 540) / 1000
        val notes = listOf(1046.50 to 0.0, 1318.51 to 0.07, 1567.98 to 0.14)
        for (i in flourishStart until base.size) {
            val uTotal = (i - flourishStart).toDouble() / sampleRate
            var sparkle = 0.0
            for ((freq, offset) in notes) {
                if (uTotal >= offset) {
                    val u = uTotal - offset
                    sparkle += sin(2.0 * PI * freq * u) * exp(-10.0 * u) * 0.22
                }
            }
            val mixed = base[i] / Short.MAX_VALUE.toDouble() + sparkle
            base[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return base
    }

    private fun synthCrunchyBite(pitchMul: Double, seed: Int): ShortArray {
        val durationMs = 210
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(seed)
        var last = 0.0
        for (i in 0 until count) {
            val tSec = i.toDouble() / sampleRate
            var s = 0.0
            // Crisp cookie crunch texture: two short crackly bite bursts
            for ((start, amp) in listOf(0.0 to 0.48, 0.068 to 0.36)) {
                if (tSec >= start) {
                    val u = tSec - start
                    if (u < 0.07) {
                        val white = rng.nextDouble() * 2.0 - 1.0
                        // High-pass edge gives unmistakable crisp cookie crunch
                        val crisp = white - last * 0.55
                        last = white
                        val env = exp(-42.0 * u)
                        val body = sin(2.0 * PI * (240.0 * pitchMul) * u) * exp(-34.0 * u) * 0.38
                        s += (crisp * 0.62 + body) * env * amp * 1.4
                    }
                }
            }
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthYummyGiggle(): ShortArray {
        val durationMs = 540
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val notes = listOf(
            659.25 to 0.0,    // E5
            783.99 to 0.09,   // G5
            987.77 to 0.18,   // B5
            1046.50 to 0.27,  // C6
            1318.51 to 0.36   // E6 happy "yum-my!" sparkle
        )
        for (i in 0 until count) {
            val tSec = i.toDouble() / sampleRate
            var s = 0.0
            for ((freq, start) in notes) {
                if (tSec >= start) {
                    val u = tSec - start
                    val pitchLift = 1.0 + 0.04 * sin(2.0 * PI * 14.0 * u)
                    val tone = sin(2.0 * PI * freq * pitchLift * u) + 0.28 * sin(2.0 * PI * freq * 2.0 * u) * exp(-6.0 * u)
                    s += tone * exp(-7.5 * u) * 0.24
                }
            }
            out[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
