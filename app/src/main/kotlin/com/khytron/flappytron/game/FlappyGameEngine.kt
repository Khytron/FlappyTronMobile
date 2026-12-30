package com.khytron.flappytron.game

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class GamePhase {
    MENU,
    PLAYING,
    PAUSED,
    QUIZ,
    COUNTDOWN,
    GAME_OVER,
}

enum class GameModifier(
    val displayName: String,
    val bannerText: String,
) {
    NONE("", ""),
    MOVING_PIPES("MOVING PIPES", "MOVING PIPES!"),
    VARIABLE_SPACING("WILD SPACING", "WILD SPACING!"),
    STRONG_GRAVITY("HEAVY GRAVITY", "HEAVY GRAVITY!"),
    LOW_GRAVITY("MOON GRAVITY", "MOON GRAVITY!"),
    TINY_BIRD("TINY BIRD", "TINY BIRD!"),
    GIANT_BIRD("GIANT BIRD", "GIANT BIRD!"),
    TURBO_RUSH("TURBO RUSH", "TURBO RUSH!"),
    WIND_GUST("WIND GUST", "WIND GUST!"),
    GHOST_PIPES("GHOST PIPES", "GHOST PIPES!"),
    DOUBLE_POINTS("2X SCORE", "DOUBLE SCORE!"),
    TIGHT_SQUEEZE("TIGHT SQUEEZE", "TIGHT SQUEEZE!"),
    HYPER_FLAP("HYPER FLAP", "HYPER FLAP!"),
    STAIRCASE("STAIRCASE", "STAIRCASE!"),
    PULSE_GAPS("BREATHING PIPES", "BREATHING PIPES!"),
    SLOW_MOTION("TIME WARP", "TIME WARP!"),
}

sealed interface GameEvent {
    data object Flap : GameEvent
    data object Score : GameEvent
    data object Hit : GameEvent
    data object GroundHit : GameEvent
    data object Death : GameEvent
    data object QuizCorrect : GameEvent
    data object Swoosh : GameEvent
    data object Warning : GameEvent
    data class BiomeChanged(val biomeIndex: Int) : GameEvent
    data class HighScoreUpdated(val highScore: Int, val isHardMode: Boolean = false) : GameEvent
    data class EligibleScoreRecorded(val score: Int, val isHardMode: Boolean) : GameEvent
}

data class BiomeRenderBlend(
    val primaryBiomeIndex: Int,
    val secondaryBiomeIndex: Int,
    val blendAlpha: Int,
    val isBlending: Boolean,
)

data class PipePair(
    val id: Long,
    var x: Float,
    var y: Float,
    var gapClearance: Float,
    val baseGapClearance: Float = gapClearance,
    var scored: Boolean = false,
    var verticalVelocity: Float = 0f,
    var targetVerticalDir: Float = 0f,
    val maxVerticalSpeed: Float = 0f,
    val verticalAccel: Float = 2.8f,
    val minBounceY: Float = -1.2f,
    val maxBounceY: Float = 1.2f,
    val ghostPhase: Float = 0f,
) {
    val halfGap: Float get() = gapClearance / 2f
    val topPipeBottomY: Float get() = y + halfGap
    val bottomPipeTopY: Float get() = y - halfGap
}

/**
 * Pure Kotlin game engine for FlappyTron:
 * - Zero per-frame allocations inside update()
 * - Speed increments by +0.1x every 10 pipes up to 1.7x cap (1.1 -> 1.2 -> ... -> 1.7)
 * - 26 bespoke biomes progressing every 30 pipes up to pipe 750 (smooth 10-pipe transitions
 *   20->30, 50->60, ..., 740->750, locking permanently onto Ascended Prismatic Infinity at 750+!)
 * - 15 sensible, fun, fair random game modes every 15 pipes (lasts 5..10 pipes) with 1.1s warning
 * - Car-like braking & acceleration momentum on Moving Pipes
 * - 3 reusable-per-question quiz hints per run across 400 science & CS questions
 */
class FlappyGameEngine(
    initialHighScore: Int = 0,
    initialHardHighScore: Int = 0,
    private val devUnlockAll: Boolean = false,
    private val random: Random = Random.Default,
    private val onEvent: (GameEvent) -> Unit = {},
) {
    companion object {
        const val PLAYABLE_WORLD_HEIGHT = 10f
        const val MIN_WORLD_WIDTH = 6.0f
        const val GROUND_TOP_Y = -3.5f
        const val CEILING_DEATH_Y = 8.0f

        const val BASE_GRAVITY = -12f
        const val BASE_FLAP_VELOCITY = 5f
        const val BIRD_WIDTH = 17f / 24f     // 0.7083 world units
        const val BIRD_HEIGHT = 12f / 24f    // 0.5000 world units
        const val BIRD_COLLIDER_RADIUS = 0.22f
        const val TINY_BIRD_SCALE = 0.62f
        const val GIANT_BIRD_SCALE = 1.40f
        const val WING_FRAME_INTERVAL = 0.15f

        const val PIPE_WIDTH = 26f / 24f          // 1.0833 world units
        const val PIPE_SPRITE_HEIGHT = 160f / 24f // 6.6667 world units
        const val INITIAL_GAP_CLEARANCE = 2.3333f
        const val PIPE_SPAWN_MIN_Y = -1.0f
        const val PIPE_SPAWN_MAX_Y = 1.0f
        const val MOVING_PIPE_BRAKE_MARGIN = 0.42f

        // Progression rules
        const val PIPES_PER_SPEED_BUFF = 10
        const val SPEED_MULTIPLIER_STEP = 0.1f
        const val MAX_SPEED_MULTIPLIER = 1.7f
        const val PIPES_PER_MODIFIER = 15
        const val MODIFIER_MIN_DURATION_PIPES = 5
        const val MODIFIER_MAX_DURATION_PIPES = 10

        // 26 bespoke biomes: every 30 pipes from 0 to 750 (locks permanently at Biome 25 on 750+)
        const val PIPES_PER_BIOME = 30
        const val BIOME_TRANSITION_START_OFFSET = 20
        const val BIOME_COUNT = 26
        const val MAX_BIOME_INDEX = BIOME_COUNT - 1

        const val MAX_HINTS_PER_RUN = 3

        // Optional Hard Mode tuning (unlocked at PB 100+)
        const val HARD_MODE_UNLOCK_PB = 100
        const val HARD_START_SPEED_MULTIPLIER = 1.0f
        const val HARD_SPEED_MULTIPLIER_STEP = 0.2f
        const val HARD_MAX_SPEED_MULTIPLIER = 2.4f
        const val HARD_PIPES_PER_SPEED_BUFF = 10
        const val HARD_PIPES_PER_MODIFIER = 10
        const val HARD_MODIFIER_MIN_DURATION_PIPES = 6
        const val HARD_MODIFIER_MAX_DURATION_PIPES = 11
        const val HARD_GAP_PENALTY = 0.22f
        const val HARD_MAX_HINTS_PER_RUN = 1

        // Timings
        const val IMMUNE_DURATION = 0.6f
        const val COUNTDOWN_TOTAL_SECONDS = 3.0f
        const val BACKGROUND_SCROLL_SPEED = 0.05f
        const val STATUS_BANNER_DURATION = 1.15f
        const val MODIFIER_WARNING_DURATION = 1.1f
        const val MAX_DELTA_TIME = 0.033f

        // Dev-only debug speed bounds
        const val DEV_MIN_SPEED_MULTIPLIER = 0.5f
        const val DEV_MAX_SPEED_MULTIPLIER = 3.5f

        // Ghost Pipes timing: solid hold -> gradual fade-out -> fully invisible -> fade-in
        const val GHOST_SOLID_DURATION = 0.8f
        const val GHOST_FADE_OUT_DURATION = 1.0f
        const val GHOST_INVISIBLE_DURATION = 0.3f
        const val GHOST_FADE_IN_DURATION = 0.7f
        const val GHOST_CYCLE_DURATION =
            GHOST_SOLID_DURATION + GHOST_FADE_OUT_DURATION + GHOST_INVISIBLE_DURATION + GHOST_FADE_IN_DURATION

        const val HARD_GHOST_SOLID_DURATION = 0.36f
        const val HARD_GHOST_FADE_OUT_DURATION = 0.34f
        const val HARD_GHOST_INVISIBLE_DURATION = 0.22f
        const val HARD_GHOST_FADE_IN_DURATION = 0.28f
        const val HARD_GHOST_CYCLE_DURATION =
            HARD_GHOST_SOLID_DURATION + HARD_GHOST_FADE_OUT_DURATION + HARD_GHOST_INVISIBLE_DURATION + HARD_GHOST_FADE_IN_DURATION

        fun computeGhostPipeAlpha(
            clockSeconds: Float,
            phaseOffset: Float,
            hardMode: Boolean = false,
        ): Int {
            val solid = if (hardMode) HARD_GHOST_SOLID_DURATION else GHOST_SOLID_DURATION
            val fadeOut = if (hardMode) HARD_GHOST_FADE_OUT_DURATION else GHOST_FADE_OUT_DURATION
            val invisible = if (hardMode) HARD_GHOST_INVISIBLE_DURATION else GHOST_INVISIBLE_DURATION
            val fadeIn = if (hardMode) HARD_GHOST_FADE_IN_DURATION else GHOST_FADE_IN_DURATION
            val cycle = if (hardMode) HARD_GHOST_CYCLE_DURATION else GHOST_CYCLE_DURATION

            val raw = (clockSeconds + phaseOffset) % cycle
            val t = (raw + cycle) % cycle
            val fadeInStart = solid + fadeOut + invisible
            val norm = when {
                t < solid -> 1f
                t < solid + fadeOut ->
                    1f - (t - solid) / fadeOut
                t < fadeInStart -> 0f
                else -> (t - fadeInStart) / fadeIn
            }
            return (norm.coerceIn(0f, 1f) * 255f).toInt()
        }

        fun resolveBiomeRenderBlend(
            rawCurrentIndex: Int,
            nextIndex: Int,
            blendFraction: Float,
            snapForLowQuality: Boolean = false,
        ): BiomeRenderBlend {
            if (rawCurrentIndex == nextIndex) {
                return BiomeRenderBlend(
                    primaryBiomeIndex = rawCurrentIndex,
                    secondaryBiomeIndex = rawCurrentIndex,
                    blendAlpha = 0,
                    isBlending = false,
                )
            }
            val rawAlpha = (blendFraction * 255f).roundToInt().coerceIn(0, 255)
            val alpha = when {
                snapForLowQuality && rawAlpha < 24 -> 0
                snapForLowQuality && rawAlpha > 231 -> 255
                else -> rawAlpha
            }
            return when {
                alpha <= 0 -> BiomeRenderBlend(rawCurrentIndex, nextIndex, 0, false)
                alpha >= 255 -> BiomeRenderBlend(nextIndex, nextIndex, 0, false)
                else -> BiomeRenderBlend(rawCurrentIndex, nextIndex, alpha, true)
            }
        }

        val PLAYABLE_MODIFIERS: List<GameModifier> = listOf(
            GameModifier.MOVING_PIPES,
            GameModifier.VARIABLE_SPACING,
            GameModifier.STRONG_GRAVITY,
            GameModifier.LOW_GRAVITY,
            GameModifier.TINY_BIRD,
            GameModifier.GIANT_BIRD,
            GameModifier.TURBO_RUSH,
            GameModifier.WIND_GUST,
            GameModifier.GHOST_PIPES,
            GameModifier.DOUBLE_POINTS,
            GameModifier.TIGHT_SQUEEZE,
            GameModifier.HYPER_FLAP,
            GameModifier.STAIRCASE,
            GameModifier.PULSE_GAPS,
            GameModifier.SLOW_MOTION,
        )
    }

    var phase: GamePhase = GamePhase.MENU
        private set

    var worldWidth: Float = MIN_WORLD_WIDTH
        private set
    var worldHeight: Float = PLAYABLE_WORLD_HEIGHT
        private set

    // Bird state
    var birdX: Float = 0f
        private set
    var birdY: Float = 0f
        private set
    var birdVelocityY: Float = 0f
        private set
    var wingFrameIndex: Int = 0
        private set
    var flapEventId: Long = 0L
        private set
    var hitEventId: Long = 0L
        private set
    var groundHitEventId: Long = 0L
        private set
    var hardMode: Boolean = false
        private set
    val isHardModeUnlocked: Boolean
        get() = devUnlockAll || normalHighScore >= HARD_MODE_UNLOCK_PB
    val currentStartSpeedMultiplier: Float
        get() = if (hardMode) HARD_START_SPEED_MULTIPLIER else 1.0f
    val currentMaxSpeedMultiplier: Float
        get() = if (hardMode) HARD_MAX_SPEED_MULTIPLIER else MAX_SPEED_MULTIPLIER
    val currentMaxHintsPerRun: Int
        get() = if (hardMode) HARD_MAX_HINTS_PER_RUN else MAX_HINTS_PER_RUN

    fun setHardMode(enabled: Boolean): Boolean {
        if (enabled && !isHardModeUnlocked) {
            hardMode = false
            return false
        }
        hardMode = enabled
        if (phase == GamePhase.MENU) {
            speedMultiplier = currentStartSpeedMultiplier
            hintsRemaining = currentMaxHintsPerRun
        }
        return true
    }
    private var wingAnimTimer: Float = 0f

    // Scoring & progression (separate PBs for Normal Mode and Hard Mode)
    var score: Int = 0
        private set
    var pipesCleared: Int = 0
        private set
    var normalHighScore: Int = initialHighScore
        private set
    var hardHighScore: Int = initialHardHighScore
        private set
    val highScore: Int
        get() = if (hardMode) hardHighScore else normalHighScore
    var isNewHighScore: Boolean = false
        private set
    var usedCheatThisRun: Boolean = false
        private set

    // Smooth visual biome progression (clamps permanently at MAX_BIOME_INDEX = 25 at pipe 1000+)
    var visualBiomePosition: Float = 0f
        private set
    private var lastNotifiedBiomeIndex: Int = 0
    val targetBiomePosition: Float
        get() {
            val completedBiomes = pipesCleared / PIPES_PER_BIOME
            if (completedBiomes >= MAX_BIOME_INDEX) return MAX_BIOME_INDEX.toFloat()
            val posInCycle = pipesCleared % PIPES_PER_BIOME
            val fraction = if (posInCycle >= BIOME_TRANSITION_START_OFFSET) {
                (posInCycle - BIOME_TRANSITION_START_OFFSET).toFloat() /
                    (PIPES_PER_BIOME - BIOME_TRANSITION_START_OFFSET).toFloat()
            } else {
                0f
            }
            return (completedBiomes.toFloat() + fraction).coerceAtMost(MAX_BIOME_INDEX.toFloat())
        }
    val currentBiomeIndex: Int
        get() = floor(visualBiomePosition).toInt().coerceIn(0, MAX_BIOME_INDEX)
    val nextBiomeIndex: Int
        get() = min(MAX_BIOME_INDEX, currentBiomeIndex + 1)
    val biomeBlendFraction: Float
        get() = if (currentBiomeIndex >= MAX_BIOME_INDEX) {
            0f
        } else {
            (visualBiomePosition - floor(visualBiomePosition)).coerceIn(0f, 1f)
        }

    // Speed progression (+0.1x every 10 pipes up to 1.7x cap)
    var speedMultiplier: Float = 1.0f
        private set
    var devSpeedLocked: Boolean = false
        private set
    var devModifierLocked: Boolean = false
        private set
    val basePipeSpeed: Float
        get() = if (worldWidth >= 10f) 5.0f else 3.8f
    val effectiveSpeedMultiplier: Float
        get() = when (activeModifier) {
            GameModifier.TURBO_RUSH -> {
                val boost = if (hardMode) 0.35f else 0.25f
                if (devSpeedLocked) {
                    speedMultiplier + boost
                } else {
                    val cap = if (hardMode) 2.75f else 1.95f
                    min(cap, speedMultiplier + boost)
                }
            }
            GameModifier.TIGHT_SQUEEZE -> if (hardMode) {
                speedMultiplier
            } else {
                max(1.0f, speedMultiplier * 0.90f)
            }
            GameModifier.SLOW_MOTION -> if (hardMode) {
                max(0.85f, speedMultiplier * 0.80f)
            } else {
                max(0.75f, speedMultiplier * 0.72f)
            }
            GameModifier.DOUBLE_POINTS -> if (hardMode) {
                if (devSpeedLocked) {
                    speedMultiplier + 0.15f
                } else {
                    min(2.60f, speedMultiplier + 0.15f)
                }
            } else {
                speedMultiplier
            }
            else -> speedMultiplier
        }
    val currentPipeSpeed: Float
        get() = basePipeSpeed * effectiveSpeedMultiplier

    // Random special game mode state (triggers every 15 pipes, lasts randomly 5..10 pipes)
    var activeModifier: GameModifier = GameModifier.NONE
        private set
    var pendingModifier: GameModifier = GameModifier.NONE
        private set
    var modifierWarningTimer: Float = 0f
        private set
    private var pendingModifierDuration: Int = 0
    private var modifierEndPipes: Int = 0
    val isWarningActive: Boolean
        get() = pendingModifier != GameModifier.NONE && modifierWarningTimer > 0f
    val modifierPipesRemaining: Int
        get() = if (activeModifier == GameModifier.NONE) 0 else max(0, modifierEndPipes - pipesCleared)

    var modeClockSeconds: Float = 0f
        private set

    val pulseGapFrequency: Float
        get() = if (hardMode) 3.1f else 2.3f

    val currentWindForce: Float
        get() = if (activeModifier == GameModifier.WIND_GUST) {
            if (hardMode) {
                sin(modeClockSeconds * 2.5f) * 5.6f
            } else {
                sin(modeClockSeconds * 1.9f) * 3.8f
            }
        } else {
            0f
        }

    var statusBannerText: String? = null
        private set
    var statusBannerId: Long = 0L
        private set
    private var statusBannerTimer: Float = 0f

    var immune: Boolean = false
        private set
    var immuneTimer: Float = 0f
        private set

    // Active pipes & anti-sync trackers
    private val _pipes = mutableListOf<PipePair>()
    val pipes: List<PipePair> get() = _pipes
    private var spawnTimer: Float = 0f
    private var nextSpawnInterval: Float = 1.32f
    private var nextPipeId: Long = 1L
    private var lastMovingPipeDir: Float = 1f
    private var lastMovingPipeFast: Boolean = false
    private var staircaseY: Float = 0f
    private var staircaseDir: Float = 1f

    // Parallax UV offsets [0, 1)
    var backgroundScrollOffset: Float = 0f
        private set
    var groundScrollOffset: Float = 0f
        private set

    // Quiz, Hints & Countdown state
    private var activeQuizPool: List<QuizQuestion> = QuizRepository.questions
    var isUsingDefaultDeck: Boolean = true
        private set
    private val runQuestionDeck = mutableListOf<QuizQuestion>()
    var currentQuestion: QuizQuestion? = null
        private set

    fun setQuizQuestions(questions: List<QuizQuestion>, isDefaultDeck: Boolean = true) {
        activeQuizPool = if (questions.isNotEmpty()) questions.toList() else QuizRepository.questions
        isUsingDefaultDeck = isDefaultDeck
        runQuestionDeck.clear()
    }
    var hintsRemaining: Int = MAX_HINTS_PER_RUN
        private set
    var isCurrentQuestionHintUnlocked: Boolean = false
        private set
    var lastRevealedAnswer: String = ""
        private set
    var countdownRemainingSeconds: Float = COUNTDOWN_TOTAL_SECONDS
        private set
    val countdownDigit: Int
        get() = max(1, min(3, kotlin.math.ceil(countdownRemainingSeconds.toDouble()).toInt()))

    val effectiveBirdScale: Float
        get() = when (activeModifier) {
            GameModifier.TINY_BIRD -> if (hardMode) 0.54f else TINY_BIRD_SCALE
            GameModifier.GIANT_BIRD -> if (hardMode) 1.54f else GIANT_BIRD_SCALE
            else -> 1.0f
        }

    val effectiveBirdColliderRadius: Float
        get() = BIRD_COLLIDER_RADIUS * effectiveBirdScale

    val effectiveGravity: Float
        get() = when (activeModifier) {
            GameModifier.STRONG_GRAVITY -> if (hardMode) BASE_GRAVITY * 1.92f else BASE_GRAVITY * 1.60f
            GameModifier.LOW_GRAVITY -> if (hardMode) BASE_GRAVITY * 0.48f else BASE_GRAVITY * 0.65f
            GameModifier.HYPER_FLAP -> if (hardMode) BASE_GRAVITY * 1.58f else BASE_GRAVITY * 1.32f
            GameModifier.SLOW_MOTION -> if (hardMode) BASE_GRAVITY * 0.84f else BASE_GRAVITY * 0.78f
            else -> BASE_GRAVITY
        }

    val effectiveFlapVelocity: Float
        get() = when (activeModifier) {
            GameModifier.STRONG_GRAVITY -> if (hardMode) BASE_FLAP_VELOCITY * 1.42f else BASE_FLAP_VELOCITY * 1.28f
            GameModifier.LOW_GRAVITY -> if (hardMode) BASE_FLAP_VELOCITY * 0.72f else BASE_FLAP_VELOCITY * 0.80f
            GameModifier.HYPER_FLAP -> if (hardMode) BASE_FLAP_VELOCITY * 1.52f else BASE_FLAP_VELOCITY * 1.34f
            GameModifier.SLOW_MOTION -> if (hardMode) BASE_FLAP_VELOCITY * 0.90f else BASE_FLAP_VELOCITY * 0.88f
            else -> BASE_FLAP_VELOCITY
        }

    private fun computeBaseSpawnInterval(): Float {
        val baseInterval = if (worldWidth >= 10f) 1.0f else 1.32f
        val minInterval = if (worldWidth >= 10f) 0.74f else 0.92f
        return (baseInterval / (1f + (effectiveSpeedMultiplier - 1f) * 0.55f)).coerceAtLeast(minInterval)
    }

    private fun rollNextSpawnInterval(): Float {
        val base = computeBaseSpawnInterval()
        return if (activeModifier == GameModifier.VARIABLE_SPACING) {
            if (hardMode) {
                val factor = 0.64f + random.nextFloat() * 0.88f
                (base * factor).coerceAtLeast(0.62f)
            } else {
                val factor = 0.78f + random.nextFloat() * 0.68f
                base * factor
            }
        } else {
            base
        }
    }

    init {
        returnToMenu()
    }

    fun updateViewport(aspectWidthOverHeight: Float) {
        if (aspectWidthOverHeight <= 0f) return
        val newW: Float
        val newH: Float
        if (aspectWidthOverHeight < MIN_WORLD_WIDTH / PLAYABLE_WORLD_HEIGHT) {
            newW = MIN_WORLD_WIDTH
            newH = MIN_WORLD_WIDTH / aspectWidthOverHeight
        } else {
            newH = PLAYABLE_WORLD_HEIGHT
            newW = PLAYABLE_WORLD_HEIGHT * aspectWidthOverHeight
        }
        if (abs(newW - worldWidth) > 0.001f || abs(newH - worldHeight) > 0.001f) {
            worldWidth = newW
            worldHeight = newH
            birdX = if (phase == GamePhase.MENU) 0f else targetPlayingBirdX()
        }
    }

    private fun targetPlayingBirdX(): Float {
        return if (worldWidth < 9f) -worldWidth * 0.16f else 0f
    }

    fun returnToMenu() {
        phase = GamePhase.MENU
        birdX = 0f
        birdY = 0f
        birdVelocityY = 0f
        score = 0
        pipesCleared = 0
        visualBiomePosition = 0f
        notifyBiomeIfChanged(0)
        isNewHighScore = false
        usedCheatThisRun = false
        runQuestionDeck.clear()
        hintsRemaining = currentMaxHintsPerRun
        isCurrentQuestionHintUnlocked = false
        immune = false
        immuneTimer = 0f
        lastRevealedAnswer = ""
        resetDifficulty()
        _pipes.clear()
        _pipes.add(
            PipePair(
                id = nextPipeId++,
                x = 0f,
                y = 0f,
                gapClearance = INITIAL_GAP_CLEARANCE,
                scored = true,
            )
        )
    }

    private fun resetDifficulty() {
        speedMultiplier = currentStartSpeedMultiplier
        devSpeedLocked = false
        devModifierLocked = false
        activeModifier = GameModifier.NONE
        pendingModifier = GameModifier.NONE
        modifierWarningTimer = 0f
        pendingModifierDuration = 0
        modifierEndPipes = 0
        modeClockSeconds = 0f
        staircaseY = 0f
        staircaseDir = 1f
        spawnTimer = 0f
        nextSpawnInterval = computeBaseSpawnInterval()
        statusBannerText = null
        statusBannerTimer = 0f
    }

    fun startGame(withInitialFlap: Boolean = true) {
        onEvent(GameEvent.Swoosh)
        score = 0
        pipesCleared = 0
        visualBiomePosition = 0f
        notifyBiomeIfChanged(0)
        isNewHighScore = false
        usedCheatThisRun = false
        runQuestionDeck.clear()
        hintsRemaining = currentMaxHintsPerRun
        isCurrentQuestionHintUnlocked = false
        birdX = targetPlayingBirdX()
        birdY = 0f
        birdVelocityY = if (withInitialFlap) effectiveFlapVelocity else 0f
        if (withInitialFlap) {
            flapEventId++
        }
        immune = false
        immuneTimer = 0f
        lastRevealedAnswer = ""
        resetDifficulty()
        _pipes.clear()
        nextSpawnInterval = rollNextSpawnInterval()
        spawnTimer = nextSpawnInterval * 0.65f
        phase = GamePhase.PLAYING
    }

    fun flap() {
        if (phase != GamePhase.PLAYING) return
        birdVelocityY = effectiveFlapVelocity
        flapEventId++
        onEvent(GameEvent.Flap)
    }

    fun pauseGame() {
        if (phase == GamePhase.PLAYING) {
            phase = GamePhase.PAUSED
        }
    }

    fun resumeGame() {
        if (phase == GamePhase.PAUSED) {
            phase = GamePhase.PLAYING
        }
    }

    fun useOrOpenHint(): Boolean {
        val question = currentQuestion ?: return false
        if (phase != GamePhase.QUIZ) return false
        if (question.hint.isBlank()) return false
        if (isCurrentQuestionHintUnlocked) return true
        if (hintsRemaining <= 0) return false
        hintsRemaining--
        isCurrentQuestionHintUnlocked = true
        return true
    }

    fun submitQuizAnswer(userAnswer: String): Boolean {
        if (phase != GamePhase.QUIZ) return false
        val question = currentQuestion ?: return false
        val isCorrect = QuizRepository.isAnswerCorrect(userAnswer, question)
        if (isCorrect) {
            if (QuizRepository.isCheatAnswer(userAnswer)) {
                usedCheatThisRun = true
            }
            onEvent(GameEvent.QuizCorrect)
            countdownRemainingSeconds = COUNTDOWN_TOTAL_SECONDS
            phase = GamePhase.COUNTDOWN
        } else {
            updateHighScoreIfNeeded()
            if (isUsingDefaultDeck && !usedCheatThisRun && score > 0) {
                onEvent(GameEvent.EligibleScoreRecorded(score, isHardMode = hardMode))
            }
            resetDifficulty()
            lastRevealedAnswer = question.primaryAnswer
            phase = GamePhase.GAME_OVER
            onEvent(GameEvent.Death)
        }
        return isCorrect
    }

    private fun updateHighScoreIfNeeded() {
        if (!isUsingDefaultDeck || usedCheatThisRun) return
        if (hardMode) {
            if (score > hardHighScore) {
                hardHighScore = score
                isNewHighScore = true
                onEvent(GameEvent.HighScoreUpdated(hardHighScore, isHardMode = true))
            }
        } else {
            if (score > normalHighScore) {
                normalHighScore = score
                isNewHighScore = true
                onEvent(GameEvent.HighScoreUpdated(normalHighScore, isHardMode = false))
            }
        }
    }

    private fun showStatusBanner(message: String) {
        statusBannerText = message
        statusBannerId++
        statusBannerTimer = STATUS_BANNER_DURATION
    }

    fun update(rawDeltaSeconds: Float) {
        val dt = rawDeltaSeconds.coerceIn(0f, MAX_DELTA_TIME)
        if (dt <= 0f) return

        when (phase) {
            GamePhase.MENU -> {
                advanceWingAnimation(dt)
            }

            GamePhase.PLAYING -> {
                modeClockSeconds += dt
                updateBiomeTransition(dt)
                advanceWingAnimation(dt)
                updateImmunity(dt)
                updateModifierWarning(dt)
                updateStatusBanner(dt)
                updateParallax(dt)
                updateBirdPhysics(dt)
                updatePipes(dt)
                checkCollisions()
            }

            GamePhase.COUNTDOWN -> {
                advanceWingAnimation(dt)
                countdownRemainingSeconds -= dt
                if (countdownRemainingSeconds <= 0f) {
                    finishReviveCountdown()
                }
            }

            GamePhase.PAUSED,
            GamePhase.QUIZ,
            GamePhase.GAME_OVER -> Unit
        }
    }

    private fun advanceWingAnimation(dt: Float) {
        wingAnimTimer += dt
        while (wingAnimTimer >= WING_FRAME_INTERVAL) {
            wingAnimTimer -= WING_FRAME_INTERVAL
            wingFrameIndex = (wingFrameIndex + 1) % 3
        }
    }

    private fun updateImmunity(dt: Float) {
        if (immuneTimer > 0f) {
            immuneTimer -= dt
            if (immuneTimer <= 0f) {
                immuneTimer = 0f
                immune = false
            }
        }
    }

    private fun updateStatusBanner(dt: Float) {
        if (statusBannerTimer > 0f) {
            statusBannerTimer -= dt
            if (statusBannerTimer <= 0f) {
                statusBannerTimer = 0f
                statusBannerText = null
            }
        }
    }

    private fun notifyBiomeIfChanged(biomeIndex: Int) {
        if (biomeIndex != lastNotifiedBiomeIndex) {
            lastNotifiedBiomeIndex = biomeIndex
            onEvent(GameEvent.BiomeChanged(biomeIndex))
        }
    }

    private fun updateBiomeTransition(dt: Float) {
        val target = targetBiomePosition
        if (abs(target - visualBiomePosition) > 0.0005f) {
            visualBiomePosition += (target - visualBiomePosition) * (dt * 3.5f).coerceAtMost(1f)
        } else {
            visualBiomePosition = target
        }
        notifyBiomeIfChanged(currentBiomeIndex)
    }

    private fun updateModifierWarning(dt: Float) {
        if (modifierWarningTimer > 0f && pendingModifier != GameModifier.NONE) {
            modifierWarningTimer -= dt
            if (modifierWarningTimer <= 0f) {
                modifierWarningTimer = 0f
                activeModifier = pendingModifier
                modifierEndPipes = pipesCleared + pendingModifierDuration
                if (activeModifier == GameModifier.STAIRCASE) {
                    staircaseY = 0f
                    staircaseDir = if (random.nextBoolean()) 1f else -1f
                }
                pendingModifier = GameModifier.NONE
                pendingModifierDuration = 0
                showStatusBanner(activeModifier.bannerText)
            }
        }
    }

    private fun updateParallax(dt: Float) {
        backgroundScrollOffset = (backgroundScrollOffset + BACKGROUND_SCROLL_SPEED * dt) % 1f
        val groundTileWorldWidth = 168f / 24f
        groundScrollOffset = (groundScrollOffset + (currentPipeSpeed / groundTileWorldWidth) * dt) % 1f
    }

    private fun updateBirdPhysics(dt: Float) {
        birdVelocityY += (effectiveGravity + currentWindForce) * dt
        birdY += birdVelocityY * dt
    }

    private fun updatePipes(dt: Float) {
        spawnTimer += dt
        if (spawnTimer >= nextSpawnInterval) {
            spawnTimer -= nextSpawnInterval
            spawnPipe()
            nextSpawnInterval = rollNextSpawnInterval()
        }

        val despawnLeftX = -(worldWidth / 2f) - PIPE_WIDTH * 1.5f
        val movePipes = activeModifier == GameModifier.MOVING_PIPES
        val pulseGaps = activeModifier == GameModifier.PULSE_GAPS

        for (i in _pipes.lastIndex downTo 0) {
            val pipe = _pipes[i]
            pipe.x -= currentPipeSpeed * dt

            // Car-like braking & re-acceleration momentum for Moving Pipes!
            if (movePipes && pipe.maxVerticalSpeed > 0f) {
                if (pipe.targetVerticalDir > 0f && pipe.y >= pipe.maxBounceY - MOVING_PIPE_BRAKE_MARGIN) {
                    pipe.targetVerticalDir = -1f
                } else if (pipe.targetVerticalDir < 0f && pipe.y <= pipe.minBounceY + MOVING_PIPE_BRAKE_MARGIN) {
                    pipe.targetVerticalDir = 1f
                }

                val desiredVel = pipe.targetVerticalDir * pipe.maxVerticalSpeed
                val diff = desiredVel - pipe.verticalVelocity
                val maxDelta = pipe.verticalAccel * dt
                pipe.verticalVelocity += diff.coerceIn(-maxDelta, maxDelta)
                pipe.y += pipe.verticalVelocity * dt

                // Soft outer safety clamp (never clips into ground or sky top)
                val hardMin = pipe.minBounceY - 0.15f
                val hardMax = pipe.maxBounceY + 0.15f
                if (pipe.y < hardMin) {
                    pipe.y = hardMin
                    if (pipe.verticalVelocity < 0f) pipe.verticalVelocity = 0f
                    pipe.targetVerticalDir = 1f
                } else if (pipe.y > hardMax) {
                    pipe.y = hardMax
                    if (pipe.verticalVelocity > 0f) pipe.verticalVelocity = 0f
                    pipe.targetVerticalDir = -1f
                }
            }

            // Smooth breathing gaps during PULSE_GAPS (expands & contracts symmetrically)
            if (pulseGaps) {
                val breath = sin(modeClockSeconds * pulseGapFrequency + pipe.ghostPhase)
                pipe.gapClearance = if (hardMode) {
                    (pipe.baseGapClearance + breath * 0.56f).coerceIn(1.78f, 2.90f)
                } else {
                    (pipe.baseGapClearance + breath * 0.42f).coerceIn(2.05f, 3.05f)
                }
            }

            if (!pipe.scored && pipe.x <= birdX) {
                pipe.scored = true
                pipesCleared++
                score += if (activeModifier == GameModifier.DOUBLE_POINTS) 2 else 1
                onEvent(GameEvent.Score)
                onPipeClearedMilestone(pipesCleared)
            }

            if (pipe.x < despawnLeftX) {
                _pipes.removeAt(i)
            }
        }
    }

    private fun onPipeClearedMilestone(totalPipes: Int) {
        var speedIncreased = false
        val speedStepPipes = if (hardMode) HARD_PIPES_PER_SPEED_BUFF else PIPES_PER_SPEED_BUFF
        val maxSpeed = currentMaxSpeedMultiplier
        val modifierEveryPipes = if (hardMode) HARD_PIPES_PER_MODIFIER else PIPES_PER_MODIFIER
        val modMinDur = if (hardMode) HARD_MODIFIER_MIN_DURATION_PIPES else MODIFIER_MIN_DURATION_PIPES
        val modMaxDur = if (hardMode) HARD_MODIFIER_MAX_DURATION_PIPES else MODIFIER_MAX_DURATION_PIPES

        // 1. Speed increments every 10 pipes (+0.1x up to 1.7x; Hard Mode +0.2x up to 2.4x)
        val speedStep = if (hardMode) HARD_SPEED_MULTIPLIER_STEP else SPEED_MULTIPLIER_STEP
        if (!devSpeedLocked && totalPipes % speedStepPipes == 0 && speedMultiplier < maxSpeed - 0.001f) {
            speedMultiplier = min(maxSpeed, round((speedMultiplier + speedStep) * 10f) / 10f)
            speedIncreased = true
        }

        if (devModifierLocked) {
            if (speedIncreased) {
                showStatusBanner("SPEED UP!")
            }
            return
        }

        // 2. Clear active modifier once its random pipe duration finishes
        if (activeModifier != GameModifier.NONE && totalPipes >= modifierEndPipes) {
            activeModifier = GameModifier.NONE
            modifierEndPipes = 0
            if (totalPipes % modifierEveryPipes != 0) {
                showStatusBanner(if (speedIncreased) "SPEED UP!" else "NORMAL MODE!")
                return
            }
        }

        // 3. Trigger a 1.1s flashing warning before activating a random mode (pure random)
        if (totalPipes % modifierEveryPipes == 0) {
            val chosen = drawNextModifier()
            val durationPipes = random.nextInt(modMinDur, modMaxDur + 1)
            pendingModifier = chosen
            pendingModifierDuration = durationPipes
            modifierWarningTimer = MODIFIER_WARNING_DURATION
            onEvent(GameEvent.Warning)
            return
        }

        if (speedIncreased) {
            showStatusBanner("SPEED UP!")
        }
    }

    private fun drawNextModifier(): GameModifier {
        return PLAYABLE_MODIFIERS[random.nextInt(PLAYABLE_MODIFIERS.size)]
    }

    private fun spawnPipe() {
        val spawnX = (worldWidth / 2f) + PIPE_WIDTH * 1.2f

        val baseGap = when (activeModifier) {
            GameModifier.MOVING_PIPES -> INITIAL_GAP_CLEARANCE + if (hardMode) 0.12f else 0.24f
            GameModifier.GIANT_BIRD -> INITIAL_GAP_CLEARANCE + if (hardMode) 0.30f else 0.38f
            GameModifier.TINY_BIRD -> INITIAL_GAP_CLEARANCE + if (hardMode) -0.28f else 0f
            GameModifier.TURBO_RUSH -> INITIAL_GAP_CLEARANCE + if (hardMode) 0.10f else 0.22f
            GameModifier.WIND_GUST -> INITIAL_GAP_CLEARANCE + if (hardMode) 0.08f else 0.16f
            GameModifier.HYPER_FLAP -> INITIAL_GAP_CLEARANCE + if (hardMode) 0.10f else 0.20f
            GameModifier.PULSE_GAPS -> INITIAL_GAP_CLEARANCE + if (hardMode) 0.14f else 0.22f
            GameModifier.TIGHT_SQUEEZE -> INITIAL_GAP_CLEARANCE + if (hardMode) -0.34f else -0.26f
            GameModifier.DOUBLE_POINTS -> INITIAL_GAP_CLEARANCE + if (hardMode) -0.12f else 0f
            GameModifier.SLOW_MOTION -> INITIAL_GAP_CLEARANCE + if (hardMode) -0.18f else 0f
            else -> INITIAL_GAP_CLEARANCE
        }
        val minHardGap = when (activeModifier) {
            GameModifier.TINY_BIRD -> 1.62f
            GameModifier.TIGHT_SQUEEZE -> 1.72f
            GameModifier.SLOW_MOTION -> 1.78f
            GameModifier.GIANT_BIRD -> 2.15f
            else -> 1.88f
        }
        val gap = if (hardMode) (baseGap - HARD_GAP_PENALTY).coerceAtLeast(minHardGap) else baseGap

        val safeMinY = GROUND_TOP_Y + gap / 2f + 0.65f
        val safeMaxY = 2.75f

        val startY: Float
        var initVel = 0f
        var targetDir = 0f
        var maxSpd = 0f
        var accel = 2.8f
        val minBounce: Float
        val maxBounce: Float

        when (activeModifier) {
            GameModifier.MOVING_PIPES -> {
                val dir = -lastMovingPipeDir
                lastMovingPipeDir = dir
                val fastBand = !lastMovingPipeFast
                lastMovingPipeFast = fastBand

                maxSpd = if (hardMode) {
                    if (fastBand) {
                        1.90f + random.nextFloat() * 0.65f // 1.90 .. 2.55 units/s
                    } else {
                        1.15f + random.nextFloat() * 0.50f // 1.15 .. 1.65 units/s
                    }
                } else {
                    if (fastBand) {
                        1.50f + random.nextFloat() * 0.55f // 1.50 .. 2.05 units/s
                    } else {
                        0.85f + random.nextFloat() * 0.45f // 0.85 .. 1.30 units/s
                    }
                }
                accel = maxSpd * ((if (hardMode) 2.7f else 2.2f) + random.nextFloat() * 0.6f)
                val span = if (hardMode) {
                    1.45f + random.nextFloat() * 1.20f
                } else {
                    1.2f + random.nextFloat() * 1.3f
                }
                val center = -0.7f + random.nextFloat() * 1.6f
                minBounce = (center - span / 2f).coerceIn(safeMinY, safeMaxY - 0.9f)
                maxBounce = (minBounce + span).coerceIn(minBounce + 0.9f, safeMaxY)
                startY = minBounce + random.nextFloat() * (maxBounce - minBounce)
                targetDir = dir
                initVel = maxSpd * dir * 0.6f
            }

            GameModifier.STAIRCASE -> {
                val step = if (hardMode) 0.95f else 0.68f
                val upperBound = if (hardMode) 1.95f else 1.55f
                val lowerBound = if (hardMode) -1.55f else -1.25f
                staircaseY += step * staircaseDir
                if (staircaseY >= upperBound) {
                    staircaseY = upperBound
                    staircaseDir = -1f
                } else if (staircaseY <= lowerBound) {
                    staircaseY = lowerBound
                    staircaseDir = 1f
                }
                startY = staircaseY.coerceIn(safeMinY, safeMaxY)
                minBounce = startY
                maxBounce = startY
            }

            GameModifier.VARIABLE_SPACING -> {
                val minY = if (hardMode) -1.35f else PIPE_SPAWN_MIN_Y
                val maxY = if (hardMode) 1.45f else PIPE_SPAWN_MAX_Y
                startY = (minY + random.nextFloat() * (maxY - minY)).coerceIn(safeMinY, safeMaxY)
                minBounce = startY
                maxBounce = startY
            }

            else -> {
                startY = (PIPE_SPAWN_MIN_Y + random.nextFloat() * (PIPE_SPAWN_MAX_Y - PIPE_SPAWN_MIN_Y))
                    .coerceIn(safeMinY, safeMaxY)
                minBounce = startY
                maxBounce = startY
            }
        }

        _pipes.add(
            PipePair(
                id = nextPipeId++,
                x = spawnX,
                y = startY,
                gapClearance = gap,
                baseGapClearance = gap,
                scored = false,
                verticalVelocity = initVel,
                targetVerticalDir = targetDir,
                maxVerticalSpeed = maxSpd,
                verticalAccel = accel,
                minBounceY = minBounce,
                maxBounceY = maxBounce,
                ghostPhase = if (activeModifier == GameModifier.GHOST_PIPES) {
                    (0.35f + random.nextFloat() * 0.95f) - modeClockSeconds
                } else {
                    random.nextFloat() * 6.283f
                },
            )
        )
    }

    private fun checkCollisions() {
        if (immune) return

        val radius = effectiveBirdColliderRadius

        if (birdY > CEILING_DEATH_Y) {
            triggerCollision(isGroundImpact = false)
            return
        }

        if (birdY - radius <= GROUND_TOP_Y) {
            birdY = GROUND_TOP_Y + radius
            triggerCollision(isGroundImpact = true)
            return
        }

        val halfPipeW = PIPE_WIDTH / 2f
        for (i in 0 until _pipes.size) {
            val pipe = _pipes[i]
            if (abs(birdX - pipe.x) > halfPipeW + radius) continue

            val pipeLeft = pipe.x - halfPipeW
            val pipeRight = pipe.x + halfPipeW

            val hitsTopPipe = circleIntersectsRect(
                cx = birdX,
                cy = birdY,
                r = radius,
                left = pipeLeft,
                bottom = pipe.topPipeBottomY,
                right = pipeRight,
                top = CEILING_DEATH_Y + 5f,
            )

            val hitsBottomPipe = circleIntersectsRect(
                cx = birdX,
                cy = birdY,
                r = radius,
                left = pipeLeft,
                bottom = GROUND_TOP_Y - 5f,
                right = pipeRight,
                top = pipe.bottomPipeTopY,
            )

            if (hitsTopPipe || hitsBottomPipe) {
                triggerCollision(isGroundImpact = false)
                return
            }
        }
    }

    private fun circleIntersectsRect(
        cx: Float,
        cy: Float,
        r: Float,
        left: Float,
        bottom: Float,
        right: Float,
        top: Float,
    ): Boolean {
        val closestX = cx.coerceIn(left, right)
        val closestY = cy.coerceIn(bottom, top)
        val dx = cx - closestX
        val dy = cy - closestY
        return (dx * dx + dy * dy) < (r * r)
    }

    private fun drawNextRunQuestion(): QuizQuestion {
        if (runQuestionDeck.isEmpty()) {
            runQuestionDeck.addAll(activeQuizPool.ifEmpty { QuizRepository.questions })
            runQuestionDeck.shuffle(random)
            val prev = currentQuestion
            if (prev != null && runQuestionDeck.size > 1 && runQuestionDeck.last().prompt == prev.prompt) {
                val tmp = runQuestionDeck[0]
                runQuestionDeck[0] = runQuestionDeck[runQuestionDeck.lastIndex]
                runQuestionDeck[runQuestionDeck.lastIndex] = tmp
            }
        }
        return runQuestionDeck.removeAt(runQuestionDeck.lastIndex)
    }

    private fun triggerCollision(isGroundImpact: Boolean) {
        hitEventId++
        if (isGroundImpact) {
            groundHitEventId++
            onEvent(GameEvent.GroundHit)
        } else {
            onEvent(GameEvent.Hit)
        }
        currentQuestion = drawNextRunQuestion()
        isCurrentQuestionHintUnlocked = false
        phase = GamePhase.QUIZ
    }

    fun devSetSpeed(multiplier: Float, lock: Boolean = true) {
        if (!devUnlockAll) return
        val rounded = round(multiplier * 10f) / 10f
        speedMultiplier = rounded.coerceIn(DEV_MIN_SPEED_MULTIPLIER, DEV_MAX_SPEED_MULTIPLIER)
        devSpeedLocked = lock
        nextSpawnInterval = rollNextSpawnInterval()
    }

    fun devSetSpeedLocked(locked: Boolean) {
        if (!devUnlockAll) return
        devSpeedLocked = locked
    }

    fun devSetModifier(modifier: GameModifier, lock: Boolean = true) {
        if (!devUnlockAll) return
        pendingModifier = GameModifier.NONE
        modifierWarningTimer = 0f
        pendingModifierDuration = 0
        activeModifier = modifier
        devModifierLocked = lock
        if (modifier == GameModifier.NONE) {
            modifierEndPipes = 0
        } else {
            if (modifier == GameModifier.STAIRCASE) {
                staircaseY = 0f
                staircaseDir = if (random.nextBoolean()) 1f else -1f
            }
            modifierEndPipes = if (lock) {
                Int.MAX_VALUE
            } else {
                pipesCleared + if (hardMode) HARD_MODIFIER_MAX_DURATION_PIPES else MODIFIER_MAX_DURATION_PIPES
            }
        }
        nextSpawnInterval = rollNextSpawnInterval()
    }

    fun devSetModifierLocked(locked: Boolean) {
        if (!devUnlockAll) return
        devModifierLocked = locked
        if (activeModifier != GameModifier.NONE) {
            modifierEndPipes = if (locked) {
                Int.MAX_VALUE
            } else {
                pipesCleared + if (hardMode) HARD_MODIFIER_MAX_DURATION_PIPES else MODIFIER_MAX_DURATION_PIPES
            }
        }
    }

    fun devJumpBiome(deltaBiomes: Int) {
        if (!devUnlockAll) return
        val targetBiome = (currentBiomeIndex + deltaBiomes).coerceIn(0, MAX_BIOME_INDEX)
        pipesCleared = targetBiome * PIPES_PER_BIOME
        visualBiomePosition = targetBiome.toFloat()
        notifyBiomeIfChanged(targetBiome)
        if (activeModifier != GameModifier.NONE && !devModifierLocked && modifierEndPipes <= pipesCleared) {
            modifierEndPipes = pipesCleared + MODIFIER_MAX_DURATION_PIPES
        }
    }

    internal fun setActiveModifierForTest(modifier: GameModifier) {
        activeModifier = modifier
    }

    internal fun setSpeedMultiplierForTest(multiplier: Float) {
        speedMultiplier = multiplier
    }

    private fun finishReviveCountdown() {
        countdownRemainingSeconds = COUNTDOWN_TOTAL_SECONDS
        birdY = 0f
        birdVelocityY = 0f
        immune = true
        immuneTimer = IMMUNE_DURATION
        phase = GamePhase.PLAYING
    }
}
