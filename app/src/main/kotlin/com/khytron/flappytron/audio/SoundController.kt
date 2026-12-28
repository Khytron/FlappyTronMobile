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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Manages 26 unique chill biome BGM tracks with:
 * - Separate Music & SFX volume levels (0..3 steps)
 * - Equal-power dual-player overlap looping that completely eliminates Android AAC
 *   priming/padding gaps and seam dips on EVERY biome track
 * - Off-UI-thread equal-power biome crossfading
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
    private val groundHitId: Int
    private val deathId: Int
    private val quizCorrectId: Int
    private val swooshId: Int
    private val warningId: Int
    private val eggCrackId: Int
    private val eggHatchId: Int

    private val audioExecutor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()
    private val transitionGen = AtomicInteger(0)

    @Volatile
    private var currentBiomeIndex: Int = 0
    private var activePlayer: MediaPlayer? = null
    private var fadingOutPlayer: MediaPlayer? = null
    private var standbyLoopPlayer: MediaPlayer? = null
    private var standbyBiomeIndex: Int = -1
    private var activeFadeFactor: Float = 1.0f
    private var fadingOutFactor: Float = 0.0f
    private var isCrossfading: Boolean = false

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
        groundHitId = soundPool.load(appContext, R.raw.sfx_ground_hit, 1)
        deathId = soundPool.load(appContext, R.raw.sfx_death, 1)
        quizCorrectId = soundPool.load(appContext, R.raw.sfx_quiz_correct, 1)
        swooshId = soundPool.load(appContext, R.raw.sfx_swooshing, 1)
        warningId = soundPool.load(appContext, R.raw.sfx_warning, 1)
        eggCrackId = soundPool.load(appContext, R.raw.sfx_egg_crack, 1)
        eggHatchId = soundPool.load(appContext, R.raw.sfx_egg_hatch, 1)

        audioExecutor.execute {
            startInitialBiome(0)
        }
        audioExecutor.scheduleWithFixedDelay(
            { monitorSeamlessLoop() },
            LOOP_MONITOR_MS,
            LOOP_MONITOR_MS,
            TimeUnit.MILLISECONDS,
        )
    }

    private fun bgmVolume(fadeFactor: Float): Float =
        (musicVolumeLevel * BGM_VOLUME_SCALE * fadeFactor).coerceIn(0f, 1f)

    private fun startInitialBiome(biomeIndex: Int) {
        if (released) return
        val clamped = biomeIndex.coerceIn(0, BIOME_BGM_RES_IDS.lastIndex)
        currentBiomeIndex = clamped
        val player = createPlayer(BIOME_BGM_RES_IDS[clamped]) ?: return
        activeFadeFactor = 1.0f
        safeSetVolume(player, bgmVolume(1.0f))
        activePlayer = player
        if (isAppInForeground && musicVolumeLevel > 0f) {
            safeStart(player)
        }
    }

    private fun monitorSeamlessLoop() {
        if (released || !isAppInForeground || musicVolumeLevel <= 0f || isCrossfading) return
        val player = activePlayer ?: return
        val biomeIdx = currentBiomeIndex.coerceIn(0, BIOME_LOOP_MS.lastIndex)
        val loopMs = BIOME_LOOP_MS[biomeIdx]
        val pos = safeCurrentPosition(player)
        if (pos < 0) return

        // Pre-prepare next loop instance ~1.8s ahead so handoff starts with zero decode delay
        if (pos >= loopMs - LOOP_PRELOAD_LEAD_MS &&
            (standbyLoopPlayer == null || standbyBiomeIndex != biomeIdx)
        ) {
            releasePlayer(standbyLoopPlayer)
            standbyLoopPlayer = createPlayer(BIOME_BGM_RES_IDS[biomeIdx])
            standbyBiomeIndex = biomeIdx
        }

        // Trigger 450ms equal-power overlap crossfade into the pre-buffered next loop
        if (pos >= loopMs - LOOP_TRIGGER_LEAD_MS) {
            val next = if (standbyBiomeIndex == biomeIdx && standbyLoopPlayer != null) {
                val p = standbyLoopPlayer
                standbyLoopPlayer = null
                standbyBiomeIndex = -1
                p
            } else {
                createPlayer(BIOME_BGM_RES_IDS[biomeIdx])
            } ?: return

            startEqualPowerCrossfade(
                incoming = next,
                steps = LOOP_CROSSFADE_STEPS,
                stepMs = LOOP_CROSSFADE_STEP_MS,
            )
        }
    }

    fun setBiome(biomeIndex: Int) {
        val clamped = biomeIndex.coerceIn(0, BIOME_BGM_RES_IDS.lastIndex)
        if (released || clamped == currentBiomeIndex) return
        currentBiomeIndex = clamped
        val gen = transitionGen.incrementAndGet()

        audioExecutor.execute {
            if (released || gen != transitionGen.get()) return@execute

            releasePlayer(standbyLoopPlayer)
            standbyLoopPlayer = null
            standbyBiomeIndex = -1

            val nextPlayer = createPlayer(BIOME_BGM_RES_IDS[clamped])
            if (nextPlayer == null) {
                releasePlayer(fadingOutPlayer)
                fadingOutPlayer = null
                fadingOutFactor = 0.0f
                isCrossfading = false
                return@execute
            }
            startEqualPowerCrossfade(
                incoming = nextPlayer,
                steps = BIOME_CROSSFADE_STEPS,
                stepMs = BIOME_CROSSFADE_STEP_MS,
                forcedGen = gen,
            )
        }
    }

    private fun startEqualPowerCrossfade(
        incoming: MediaPlayer,
        steps: Int,
        stepMs: Long,
        forcedGen: Int? = null,
    ) {
        val gen = forcedGen ?: transitionGen.incrementAndGet()
        isCrossfading = true

        releasePlayer(fadingOutPlayer)
        fadingOutPlayer = activePlayer
        fadingOutFactor = activeFadeFactor

        activeFadeFactor = 0.0f
        safeSetVolume(incoming, 0f)
        activePlayer = incoming
        if (isAppInForeground && musicVolumeLevel > 0f) {
            safeStart(incoming)
        }

        scheduleCrossfadeStep(gen, step = 1, totalSteps = steps, stepMs = stepMs)
    }

    private fun scheduleCrossfadeStep(gen: Int, step: Int, totalSteps: Int, stepMs: Long) {
        if (released || gen != transitionGen.get()) return
        audioExecutor.schedule({
            if (released || gen != transitionGen.get()) return@schedule

            val progress = (step.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
            // Equal-power curves keep perceived volume 100% constant across every loop & biome transition
            val theta = progress * (PI.toFloat() * 0.5f)
            activeFadeFactor = sin(theta)
            fadingOutFactor = cos(theta)

            activePlayer?.let { p ->
                safeSetVolume(p, bgmVolume(activeFadeFactor))
                if (isAppInForeground && musicVolumeLevel > 0f && !safeIsPlaying(p)) {
                    safeStart(p)
                }
            }
            fadingOutPlayer?.let { old ->
                safeSetVolume(old, bgmVolume(fadingOutFactor))
            }

            if (step >= totalSteps) {
                releasePlayer(fadingOutPlayer)
                fadingOutPlayer = null
                fadingOutFactor = 0.0f
                activeFadeFactor = 1.0f
                isCrossfading = false
            } else {
                scheduleCrossfadeStep(gen, step + 1, totalSteps, stepMs)
            }
        }, stepMs, TimeUnit.MILLISECONDS)
    }

    private fun createPlayer(resId: Int): MediaPlayer? {
        return try {
            MediaPlayer.create(appContext, resId)?.apply {
                isLooping = true // Safety fallback; normal loops hand off early via dual-player crossfade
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
    fun playGroundHit() = playSfx(groundHitId, gainScale = 0.78f)
    fun playDeath() = playSfx(deathId, gainScale = 1.0f)
    fun playQuizCorrect() = playSfx(quizCorrectId, gainScale = 0.95f)
    fun playSwoosh() = playSfx(swooshId, gainScale = 0.9f)
    fun playWarning() = playSfx(warningId, gainScale = 0.95f)
    fun playEggCrack(pitchRate: Float = 1.0f) {
        if (released || sfxVolumeLevel <= 0f || eggCrackId == 0) return
        val vol = (sfxVolumeLevel * 0.95f).coerceIn(0f, 1f)
        soundPool.play(eggCrackId, vol, vol, 1, 0, pitchRate.coerceIn(0.75f, 1.5f))
    }
    fun playEggHatch() = playSfx(eggHatchId, gainScale = 1.0f)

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
            releasePlayer(standbyLoopPlayer)
            standbyLoopPlayer = null
            standbyBiomeIndex = -1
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

    private fun safeCurrentPosition(player: MediaPlayer): Int = try {
        player.currentPosition
    } catch (_: IllegalStateException) {
        -1
    }

    private fun safeSetVolume(player: MediaPlayer, vol: Float) {
        try {
            player.setVolume(vol, vol)
        } catch (_: IllegalStateException) {
        }
    }

    companion object {
        // Exact volume levels: Mute, Low, Medium, High
        private val VOLUME_LEVELS = floatArrayOf(0.0f, 0.33f, 0.66f, 1.0f)
        // Gentle BGM mix ceiling so music stays chill and never distracts from gameplay/SFX
        private const val BGM_VOLUME_SCALE = 0.55f

        private const val LOOP_MONITOR_MS = 120L
        private const val LOOP_PRELOAD_LEAD_MS = 1800
        private const val LOOP_TRIGGER_LEAD_MS = 300
        private const val LOOP_CROSSFADE_STEPS = 10
        private const val LOOP_CROSSFADE_STEP_MS = 45L

        private const val BIOME_CROSSFADE_STEPS = 14
        private const val BIOME_CROSSFADE_STEP_MS = 100L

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

        // Exact loop body length in ms for each biome track (each .m4a includes a +1400ms continuation tail)
        private val BIOME_LOOP_MS = intArrayOf(
            21818, 13333, 14545, 15000, 14118, 13714, 14545, 13333,
            12308, 15484, 11707, 15000, 8571, 11707, 10909, 14118,
            15000, 13714, 14118, 11429, 13333, 14545, 12973, 12308,
            16000, 20571,
        )
    }
}
