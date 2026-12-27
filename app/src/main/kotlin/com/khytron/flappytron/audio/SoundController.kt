package com.khytron.flappytron.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.khytron.flappytron.R
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Manages 26 unique chill biome BGM tracks (with smooth off-UI-thread crossfading)
 * and low-latency overhauled game SFX (SoundPool). Score ding sound has been removed.
 */
class SoundController(
    context: Context,
    initialSfxVolumeStateIndex: Int = 3,
    initialMusicVolumeStateIndex: Int = 3,
) {
    private val appContext = context.applicationContext

    private val soundPool: SoundPool
    private val flapId: Int
    private val hitId: Int
    private val deathId: Int
    private val quizCorrectId: Int
    private val swooshId: Int
    private val warningId: Int

    private val audioExecutor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()
    private val transitionGen = AtomicInteger(0)

    @Volatile
    private var currentBiomeIndex: Int = 0
    private var activePlayer: MediaPlayer? = null
    private var fadingOutPlayer: MediaPlayer? = null
    private var activeFadeFactor: Float = 1.0f
    private var fadingOutFactor: Float = 0.0f

    @Volatile
    private var isAppInForeground = true
    @Volatile
    private var released = false

    @Volatile
    var sfxVolumeStateIndex: Int = initialSfxVolumeStateIndex.coerceIn(0, 3)
        private set

    @Volatile
    var musicVolumeStateIndex: Int = initialMusicVolumeStateIndex.coerceIn(0, 3)
        private set

    val sfxVolumeLevel: Float
        get() = VOLUME_LEVELS[sfxVolumeStateIndex]

    val musicVolumeLevel: Float
        get() = VOLUME_LEVELS[musicVolumeStateIndex]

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
        hitId = soundPool.load(appContext, R.raw.sfx_hit, 1)
        deathId = soundPool.load(appContext, R.raw.sfx_death, 1)
        quizCorrectId = soundPool.load(appContext, R.raw.sfx_quiz_correct, 1)
        swooshId = soundPool.load(appContext, R.raw.sfx_swooshing, 1)
        warningId = soundPool.load(appContext, R.raw.sfx_warning, 1)

        audioExecutor.execute {
            startInitialBiome(0)
        }
    }

    private fun bgmVolume(fadeFactor: Float): Float =
        (musicVolumeLevel * BGM_VOLUME_SCALE * fadeFactor).coerceIn(0f, 1f)

    private fun startInitialBiome(biomeIndex: Int) {
        if (released) return
        val clamped = biomeIndex.coerceIn(0, BIOME_BGM_RES_IDS.lastIndex)
        currentBiomeIndex = clamped
        val player = createLoopingPlayer(BIOME_BGM_RES_IDS[clamped]) ?: return
        activeFadeFactor = 1.0f
        safeSetVolume(player, bgmVolume(1.0f))
        activePlayer = player
        if (isAppInForeground && musicVolumeLevel > 0f) {
            safeStart(player)
        }
    }

    fun setBiome(biomeIndex: Int) {
        val clamped = biomeIndex.coerceIn(0, BIOME_BGM_RES_IDS.lastIndex)
        if (released || clamped == currentBiomeIndex) return
        val gen = transitionGen.incrementAndGet()
        currentBiomeIndex = clamped

        audioExecutor.execute {
            if (released || gen != transitionGen.get()) return@execute

            // Clean up any stale fading-out player immediately
            releasePlayer(fadingOutPlayer)
            fadingOutPlayer = activePlayer
            fadingOutFactor = activeFadeFactor

            val nextPlayer = createLoopingPlayer(BIOME_BGM_RES_IDS[clamped])
            if (nextPlayer == null) {
                activePlayer = null
                return@execute
            }

            activeFadeFactor = 0.0f
            safeSetVolume(nextPlayer, 0f)
            activePlayer = nextPlayer
            if (isAppInForeground && musicVolumeLevel > 0f) {
                safeStart(nextPlayer)
            }

            scheduleCrossfadeStep(gen, step = 1)
        }
    }

    private fun scheduleCrossfadeStep(gen: Int, step: Int) {
        if (released || gen != transitionGen.get()) return
        audioExecutor.schedule({
            if (released || gen != transitionGen.get()) return@schedule

            val progress = (step.toFloat() / CROSSFADE_STEPS.toFloat()).coerceIn(0f, 1f)
            activeFadeFactor = progress
            fadingOutFactor = 1.0f - progress

            activePlayer?.let { p ->
                safeSetVolume(p, bgmVolume(activeFadeFactor))
                if (isAppInForeground && musicVolumeLevel > 0f && !safeIsPlaying(p)) {
                    safeStart(p)
                }
            }
            fadingOutPlayer?.let { old ->
                safeSetVolume(old, bgmVolume(fadingOutFactor))
            }

            if (step >= CROSSFADE_STEPS) {
                releasePlayer(fadingOutPlayer)
                fadingOutPlayer = null
                fadingOutFactor = 0.0f
                activeFadeFactor = 1.0f
            } else {
                scheduleCrossfadeStep(gen, step + 1)
            }
        }, CROSSFADE_STEP_MS, TimeUnit.MILLISECONDS)
    }

    private fun createLoopingPlayer(resId: Int): MediaPlayer? {
        return try {
            MediaPlayer.create(appContext, resId)?.apply {
                isLooping = true
            }
        } catch (_: Exception) {
            null
        }
    }

    fun cycleSfxVolumeState(): Int {
        sfxVolumeStateIndex = (sfxVolumeStateIndex + 1) % VOLUME_LEVELS.size
        return sfxVolumeStateIndex
    }

    fun cycleMusicVolumeState(): Int {
        musicVolumeStateIndex = (musicVolumeStateIndex + 1) % VOLUME_LEVELS.size
        audioExecutor.execute { applyMusicVolume() }
        return musicVolumeStateIndex
    }

    private fun applyMusicVolume() {
        if (released) return
        val vol = musicVolumeLevel
        activePlayer?.let { player ->
            safeSetVolume(player, bgmVolume(activeFadeFactor))
            if (vol <= 0f) {
                safePause(player)
            } else if (isAppInForeground && !safeIsPlaying(player)) {
                safeStart(player)
            }
        }
        fadingOutPlayer?.let { player ->
            safeSetVolume(player, bgmVolume(fadingOutFactor))
            if (vol <= 0f) {
                safePause(player)
            } else if (isAppInForeground && !safeIsPlaying(player)) {
                safeStart(player)
            }
        }
    }

    fun playFlap() = playSfx(flapId, gainScale = 0.85f)
    fun playHit() = playSfx(hitId, gainScale = 1.0f)
    fun playDeath() = playSfx(deathId, gainScale = 1.0f)
    fun playQuizCorrect() = playSfx(quizCorrectId, gainScale = 0.95f)
    fun playSwoosh() = playSfx(swooshId, gainScale = 0.9f)
    fun playWarning() = playSfx(warningId, gainScale = 0.95f)

    private fun playSfx(soundId: Int, gainScale: Float = 1.0f) {
        if (released || sfxVolumeLevel <= 0f || soundId == 0) return
        val vol = (sfxVolumeLevel * gainScale).coerceIn(0f, 1f)
        soundPool.play(soundId, vol, vol, 1, 0, 1.0f)
    }

    fun onForeground() {
        isAppInForeground = true
        if (released) return
        audioExecutor.execute {
            if (released || !isAppInForeground || musicVolumeLevel <= 0f) return@execute
            activePlayer?.let { p ->
                safeSetVolume(p, bgmVolume(activeFadeFactor))
                if (!safeIsPlaying(p)) safeStart(p)
            }
            fadingOutPlayer?.let { p ->
                safeSetVolume(p, bgmVolume(fadingOutFactor))
                if (!safeIsPlaying(p)) safeStart(p)
            }
        }
    }

    fun onBackground() {
        isAppInForeground = false
        audioExecutor.execute {
            activePlayer?.let { safePause(it) }
            fadingOutPlayer?.let { safePause(it) }
        }
    }

    fun release() {
        if (released) return
        released = true
        transitionGen.incrementAndGet()
        soundPool.release()
        audioExecutor.execute {
            releasePlayer(activePlayer)
            activePlayer = null
            releasePlayer(fadingOutPlayer)
            fadingOutPlayer = null
        }
        audioExecutor.shutdown()
    }

    private fun releasePlayer(player: MediaPlayer?) {
        if (player == null) return
        try {
            if (player.isPlaying) player.stop()
        } catch (_: Exception) {
        }
        try {
            player.release()
        } catch (_: Exception) {
        }
    }

    private fun safeStart(player: MediaPlayer) {
        try {
            player.start()
        } catch (_: IllegalStateException) {
        }
    }

    private fun safePause(player: MediaPlayer) {
        try {
            if (player.isPlaying) player.pause()
        } catch (_: IllegalStateException) {
        }
    }

    private fun safeIsPlaying(player: MediaPlayer): Boolean = try {
        player.isPlaying
    } catch (_: IllegalStateException) {
        false
    }

    private fun safeSetVolume(player: MediaPlayer, vol: Float) {
        try {
            player.setVolume(vol, vol)
        } catch (_: IllegalStateException) {
        }
    }

    companion object {
        // Exact volume levels from volumeScript.cs: Mute, Low, Medium, High
        private val VOLUME_LEVELS = floatArrayOf(0.0f, 0.33f, 0.66f, 1.0f)
        // Gentle BGM mix ceiling so music stays chill and never distracts from gameplay/SFX
        private const val BGM_VOLUME_SCALE = 0.55f
        private const val CROSSFADE_STEPS = 14
        private const val CROSSFADE_STEP_MS = 100L

        private val BIOME_BGM_RES_IDS = intArrayOf(
            R.raw.bgm_biome_0,
            R.raw.bgm_biome_1,
            R.raw.bgm_biome_2,
            R.raw.bgm_biome_3,
            R.raw.bgm_biome_4,
            R.raw.bgm_biome_5,
            R.raw.bgm_biome_6,
            R.raw.bgm_biome_7,
            R.raw.bgm_biome_8,
            R.raw.bgm_biome_9,
            R.raw.bgm_biome_10,
            R.raw.bgm_biome_11,
            R.raw.bgm_biome_12,
            R.raw.bgm_biome_13,
            R.raw.bgm_biome_14,
            R.raw.bgm_biome_15,
            R.raw.bgm_biome_16,
            R.raw.bgm_biome_17,
            R.raw.bgm_biome_18,
            R.raw.bgm_biome_19,
            R.raw.bgm_biome_20,
            R.raw.bgm_biome_21,
            R.raw.bgm_biome_22,
            R.raw.bgm_biome_23,
            R.raw.bgm_biome_24,
            R.raw.bgm_biome_25,
        )
    }
}
