package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Safely manages looping per-level MP3 background music from assets/audio/.
 * Smoothly crossfades (~300ms fade-out / fade-in) on track changes, respects Mute,
 * and pauses/resumes cleanly with the Activity lifecycle.
 */
class BgmManager {
    private val targetVolume = 0.26f
    private val fadeDurationMs = 300L
    private val fadeSteps = 12
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var activePlayer: MediaPlayer? = null
    private var currentTrackName: String? = null
    private var isMuted: Boolean = false
    private var isPausedByLifecycle: Boolean = false
    private var fadeJob: Job? = null
    private var released: Boolean = false

    fun trackForLevelIndex(levelIndex: Int): String = when (levelIndex) {
        1 -> "bgm_garden.mp3"
        2 -> "bgm_gingerbread.mp3"
        3 -> "bgm_space.mp3"
        4 -> "bgm_royal.mp3"
        else -> "bgm_bakery.mp3"
    }

    fun playTrack(context: Context, trackName: String) {
        if (released) return
        val appContext = context.applicationContext

        if (trackName == currentTrackName && activePlayer != null) {
            applyCurrentVolume()
            if (!isPausedByLifecycle) {
                runCatching {
                    if (activePlayer?.isPlaying == false) activePlayer?.start()
                }
            }
            return
        }

        currentTrackName = trackName
        fadeJob?.cancel()
        fadeJob = scope.launch {
            // Smooth fade-out of previous track (~300ms)
            val oldPlayer = activePlayer
            activePlayer = null
            if (oldPlayer != null) {
                val startVol = if (isMuted) 0f else targetVolume
                val stepDelay = (fadeDurationMs / fadeSteps).coerceAtLeast(10L)
                for (i in fadeSteps - 1 downTo 0) {
                    val v = startVol * (i.toFloat() / fadeSteps)
                    runCatching { oldPlayer.setVolume(v, v) }
                    delay(stepDelay)
                }
                runCatching {
                    if (oldPlayer.isPlaying) oldPlayer.stop()
                    oldPlayer.release()
                }
            }

            if (released || currentTrackName != trackName) return@launch

            // Safely load new track from assets/audio/; gracefully no-op if missing
            val newPlayer = runCatching {
                appContext.assets.openFd("audio/$trackName").use { afd ->
                    MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        isLooping = true
                        setVolume(0f, 0f)
                        prepare()
                    }
                }
            }.getOrNull() ?: return@launch

            if (released || currentTrackName != trackName) {
                runCatching { newPlayer.release() }
                return@launch
            }

            activePlayer = newPlayer
            if (isPausedByLifecycle) {
                applyCurrentVolume()
                return@launch
            }

            runCatching { newPlayer.start() }

            // Smooth fade-in of new track (~300ms)
            val endVol = if (isMuted) 0f else targetVolume
            if (endVol > 0f) {
                val stepDelay = (fadeDurationMs / fadeSteps).coerceAtLeast(10L)
                for (i in 1..fadeSteps) {
                    if (released || activePlayer !== newPlayer || isPausedByLifecycle) break
                    val v = (if (isMuted) 0f else targetVolume) * (i.toFloat() / fadeSteps)
                    runCatching { newPlayer.setVolume(v, v) }
                    delay(stepDelay)
                }
            }
            applyCurrentVolume()
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
        applyCurrentVolume()
    }

    fun onPause() {
        isPausedByLifecycle = true
        runCatching {
            if (activePlayer?.isPlaying == true) {
                activePlayer?.pause()
            }
        }
    }

    fun onResume() {
        isPausedByLifecycle = false
        if (released) return
        applyCurrentVolume()
        runCatching {
            val player = activePlayer ?: return@runCatching
            if (!player.isPlaying) {
                player.start()
            }
        }
    }

    fun release() {
        released = true
        fadeJob?.cancel()
        fadeJob = null
        scope.cancel()
        runCatching {
            activePlayer?.let { p ->
                if (p.isPlaying) p.stop()
                p.release()
            }
        }
        activePlayer = null
        currentTrackName = null
    }

    private fun applyCurrentVolume() {
        val vol = if (isMuted) 0f else targetVolume
        runCatching { activePlayer?.setVolume(vol, vol) }
    }
}
