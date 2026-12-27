package com.khytron.flappytron.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.khytron.flappytron.R

/**
 * Manages background music (MediaPlayer) and low-latency game SFX (SoundPool),
 * replicating AudioManager.cs and the 4-step volume cycle from volumeScript.cs.
 */
class SoundController(
    context: Context,
    initialVolumeStateIndex: Int = 3,
) {
    private val appContext = context.applicationContext

    private val soundPool: SoundPool
    private val flapId: Int
    private val pointId: Int
    private val hitId: Int
    private val deathId: Int
    private val swooshId: Int
    private val warningId: Int

    private var bgmPlayer: MediaPlayer? = null
    private var isAppInForeground = true
    private var released = false

    var volumeStateIndex: Int = initialVolumeStateIndex.coerceIn(0, 3)
        private set

    val volumeLevel: Float
        get() = VOLUME_LEVELS[volumeStateIndex]

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(audioAttributes)
            .build()

        flapId = soundPool.load(appContext, R.raw.sfx_flap, 1)
        pointId = soundPool.load(appContext, R.raw.sfx_point, 1)
        hitId = soundPool.load(appContext, R.raw.sfx_hit, 1)
        deathId = soundPool.load(appContext, R.raw.sfx_death, 1)
        swooshId = soundPool.load(appContext, R.raw.sfx_swooshing, 1)
        warningId = soundPool.load(appContext, R.raw.sfx_warning, 1)

        initBackgroundMusic()
    }

    private fun initBackgroundMusic() {
        try {
            val player = MediaPlayer.create(appContext, R.raw.bgm_background)
            if (player != null) {
                player.isLooping = true
                player.setVolume(volumeLevel, volumeLevel)
                bgmPlayer = player
                if (isAppInForeground && volumeLevel > 0f) {
                    player.start()
                }
            }
        } catch (_: Exception) {
            bgmPlayer = null
        }
    }

    fun cycleVolumeState(): Int {
        volumeStateIndex = (volumeStateIndex + 1) % VOLUME_LEVELS.size
        applyVolume()
        return volumeStateIndex
    }

    private fun applyVolume() {
        val vol = volumeLevel
        bgmPlayer?.let { player ->
            try {
                player.setVolume(vol, vol)
                if (vol <= 0f) {
                    if (player.isPlaying) player.pause()
                } else if (isAppInForeground && !player.isPlaying) {
                    player.start()
                }
            } catch (_: IllegalStateException) {
                // Ignore if player is already released
            }
        }
    }

    fun playFlap() = playSfx(flapId)
    fun playPoint() = playSfx(pointId)
    fun playHit() = playSfx(hitId)
    fun playDeath() = playSfx(deathId)
    fun playSwoosh() = playSfx(swooshId)
    fun playWarning() = playSfx(warningId)

    private fun playSfx(soundId: Int) {
        if (released || volumeLevel <= 0f || soundId == 0) return
        soundPool.play(soundId, volumeLevel, volumeLevel, 1, 0, 1.0f)
    }

    fun onForeground() {
        isAppInForeground = true
        if (released) return
        bgmPlayer?.let { player ->
            try {
                if (volumeLevel > 0f && !player.isPlaying) {
                    player.start()
                }
            } catch (_: IllegalStateException) {
                // Ignore
            }
        }
    }

    fun onBackground() {
        isAppInForeground = false
        bgmPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.pause()
                }
            } catch (_: IllegalStateException) {
                // Ignore
            }
        }
    }

    fun release() {
        if (released) return
        released = true
        soundPool.release()
        bgmPlayer?.let { player ->
            try {
                if (player.isPlaying) player.stop()
                player.release()
            } catch (_: Exception) {
                // Ignore
            }
        }
        bgmPlayer = null
    }

    companion object {
        // Exact volume levels from volumeScript.cs: Mute, Low, Medium, High
        private val VOLUME_LEVELS = floatArrayOf(0.0f, 0.33f, 0.66f, 1.0f)
    }
}
