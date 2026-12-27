package com.khytron.flappytron.game

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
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
    CLASSIC_TIGHT("CLASSIC MODE", "CLASSIC FLAPPY!"),
    TINY_BIRD("TINY BIRD", "TINY BIRD!"),
    TURBO_RUSH("TURBO RUSH", "TURBO RUSH!"),
    NIGHT_MODE("NIGHT FLIGHT", "NIGHT FLIGHT!"),
}

sealed interface GameEvent {
    data object Flap : GameEvent
    data object Score : GameEvent
    data object Hit : GameEvent
    data object Death : GameEvent
    data object Swoosh : GameEvent
    data object Warning : GameEvent
    data class HighScoreUpdated(val highScore: Int) : GameEvent
}

data class PipePair(
    val id: Long,
    var x: Float,
    val initialY: Float,
    var y: Float,
    val gapClearance: Float,
    var scored: Boolean = false,
    var timeMoved: Float = 0f,
    val randomSpeed: Float,
    val randomDir: Float,
    val randomAmplitude: Float = 1.0f,
    val phaseOffset: Float = 0f,
) {
    val halfGap: Float get() = gapClearance / 2f
    val topPipeBottomY: Float get() = y + halfGap
    val bottomPipeTopY: Float get() = y - halfGap
}

/**
 * Pure Kotlin game engine for FlappyTron:
 * - Tap-to-flap physics, pipes, and second-chance science quiz + 3-2-1 revive countdown
 * - Speed buff every 10 pipes capped at 1.5x base speed
 * - Random playable special game modes every 15 pipes lasting randomly 5 to 10 pipes
 */
class FlappyGameEngine(
    initialHighScore: Int = 0,
    private val random: Random = Random.Default,
    private val onEvent: (GameEvent) -> Unit = {},
) {
    companion object {
        // World coordinate space matching Unity's Camera orthographicSize = 5 ([-5, +5])
        const val PLAYABLE_WORLD_HEIGHT = 10f
        const val MIN_WORLD_WIDTH = 6.0f
        const val GROUND_TOP_Y = -3.5f
        const val CEILING_DEATH_Y = 8.0f

        // Base Player.cs physics
        const val BASE_GRAVITY = -12f
        const val BASE_FLAP_VELOCITY = 5f
        const val BIRD_WIDTH = 17f / 24f     // 0.7083 world units
        const val BIRD_HEIGHT = 12f / 24f    // 0.5000 world units
        const val BIRD_COLLIDER_RADIUS = 0.22f
        const val TINY_BIRD_SCALE = 0.62f
        const val WING_FRAME_INTERVAL = 0.15f

        // Pipes dimensions & lively random movement
        const val PIPE_WIDTH = 26f / 24f          // 1.0833 world units
        const val PIPE_SPRITE_HEIGHT = 160f / 24f // 6.6667 world units
        const val INITIAL_GAP_CLEARANCE = 2.3333f
        const val PIPE_SPAWN_MIN_Y = -1.0f
        const val PIPE_SPAWN_MAX_Y = 1.0f
        const val MOVING_PIPE_FREQUENCY = 2.1f

        // Progression rules
        const val PIPES_PER_SPEED_BUFF = 10
        const val SPEED_MULTIPLIER_STEP = 0.2f
        const val MAX_SPEED_MULTIPLIER = 2.0f
        const val PIPES_PER_MODIFIER = 15
        const val MODIFIER_MIN_DURATION_PIPES = 5
        const val MODIFIER_MAX_DURATION_PIPES = 10
        const val MAX_HINTS_PER_RUN = 3

        // Revive & UI timings
        const val IMMUNE_DURATION = 0.6f
        const val COUNTDOWN_TOTAL_SECONDS = 3.0f
        const val BACKGROUND_SCROLL_SPEED = 0.05f
        const val STATUS_BANNER_DURATION = 1.15f
        const val MODIFIER_WARNING_DURATION = 1.1f
        const val MAX_DELTA_TIME = 0.05f

        val PLAYABLE_MODIFIERS: List<GameModifier> = listOf(
            GameModifier.MOVING_PIPES,
            GameModifier.VARIABLE_SPACING,
            GameModifier.STRONG_GRAVITY,
            GameModifier.LOW_GRAVITY,
            GameModifier.CLASSIC_TIGHT,
            GameModifier.TINY_BIRD,
            GameModifier.TURBO_RUSH,
            GameModifier.NIGHT_MODE,
        )
    }

    var phase: GamePhase = GamePhase.MENU
        private set

    // Dynamic viewport metrics in world units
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
    private var wingAnimTimer: Float = 0f

    // Scoring & progression
    var score: Int = 0
        private set
    var highScore: Int = initialHighScore
        private set
    var isNewHighScore: Boolean = false
        private set

    // Speed progression (base speed buff capped at 2.0x; Turbo Rush adds a brief burst)
    var speedMultiplier: Float = 1.0f
        private set
    val basePipeSpeed: Float
        get() = if (worldWidth >= 10f) 5.0f else 3.8f
    val effectiveSpeedMultiplier: Float
        get() = if (activeModifier == GameModifier.TURBO_RUSH) {
            min(2.25f, speedMultiplier + 0.25f)
        } else {
            speedMultiplier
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
    private var lastModifier: GameModifier = GameModifier.NONE
    private var modifierEndScore: Int = 0
    val isWarningActive: Boolean
        get() = pendingModifier != GameModifier.NONE && modifierWarningTimer > 0f
    val modifierPipesRemaining: Int
        get() = if (activeModifier == GameModifier.NONE) 0 else max(0, modifierEndScore - score)

    // Brief non-intrusive center-screen notification
    var statusBannerText: String? = null
        private set
    var statusBannerId: Long = 0L
        private set
    private var statusBannerTimer: Float = 0f

    // Immunity after quiz revive
    var immune: Boolean = false
        private set
    var immuneTimer: Float = 0f
        private set

    // Active pipes
    private val _pipes = mutableListOf<PipePair>()
    val pipes: List<PipePair> get() = _pipes
    private var spawnTimer: Float = 0f
    private var nextSpawnInterval: Float = 1.32f
    private var nextPipeId: Long = 1L

    // Parallax UV offsets [0, 1)
    var backgroundScrollOffset: Float = 0f
        private set
    var groundScrollOffset: Float = 0f
        private set

    // Quiz, Hints & Countdown state
    var currentQuestion: QuizQuestion? = null
        private set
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

    // Effective physics & bird scale under current modifier (all tuned to stay fair and playable)
    val effectiveBirdScale: Float
        get() = if (activeModifier == GameModifier.TINY_BIRD) TINY_BIRD_SCALE else 1.0f

    val effectiveBirdColliderRadius: Float
        get() = BIRD_COLLIDER_RADIUS * effectiveBirdScale

    val effectiveGravity: Float
        get() = when (activeModifier) {
            GameModifier.STRONG_GRAVITY -> BASE_GRAVITY * 1.60f // -19.2 (punchy heavy drop!)
            GameModifier.LOW_GRAVITY -> BASE_GRAVITY * 0.65f    // -7.8 (floaty moon)
            else -> BASE_GRAVITY
        }

    val effectiveFlapVelocity: Float
        get() = when (activeModifier) {
            GameModifier.STRONG_GRAVITY -> BASE_FLAP_VELOCITY * 1.28f // +6.4 (snappy recovery)
            GameModifier.LOW_GRAVITY -> BASE_FLAP_VELOCITY * 0.80f    // +4.0
            else -> BASE_FLAP_VELOCITY
        }

    private fun computeBaseSpawnInterval(): Float {
        val baseInterval = if (worldWidth >= 10f) 1.0f else 1.32f
        val minInterval = if (worldWidth >= 10f) 0.72f else 0.90f
        return (baseInterval / (1f + (effectiveSpeedMultiplier - 1f) * 0.55f)).coerceAtLeast(minInterval)
    }

    private fun rollNextSpawnInterval(): Float {
        val base = computeBaseSpawnInterval()
        return if (activeModifier == GameModifier.VARIABLE_SPACING) {
            val factor = 0.80f + random.nextFloat() * 0.62f
            base * factor
        } else {
            base
        }
    }

    init {
        returnToMenu()
    }

    fun updateViewport(aspectWidthOverHeight: Float) {
        if (aspectWidthOverHeight <= 0f) return
        if (aspectWidthOverHeight < MIN_WORLD_WIDTH / PLAYABLE_WORLD_HEIGHT) {
            worldWidth = MIN_WORLD_WIDTH
            worldHeight = MIN_WORLD_WIDTH / aspectWidthOverHeight
        } else {
            worldHeight = PLAYABLE_WORLD_HEIGHT
            worldWidth = PLAYABLE_WORLD_HEIGHT * aspectWidthOverHeight
        }
        birdX = if (phase == GamePhase.MENU) 0f else targetPlayingBirdX()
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
        isNewHighScore = false
        hintsRemaining = MAX_HINTS_PER_RUN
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
                initialY = 0f,
                y = 0f,
                gapClearance = INITIAL_GAP_CLEARANCE,
                scored = true,
                randomSpeed = 0.5f,
                randomDir = 1f,
            )
        )
    }

    private fun resetDifficulty() {
        speedMultiplier = 1.0f
        activeModifier = GameModifier.NONE
        pendingModifier = GameModifier.NONE
        modifierWarningTimer = 0f
        pendingModifierDuration = 0
        lastModifier = GameModifier.NONE
        modifierEndScore = 0
        spawnTimer = 0f
        nextSpawnInterval = computeBaseSpawnInterval()
        statusBannerText = null
        statusBannerTimer = 0f
    }

    fun startGame(withInitialFlap: Boolean = true) {
        onEvent(GameEvent.Swoosh)
        score = 0
        isNewHighScore = false
        birdX = targetPlayingBirdX()
        birdY = 0f
        birdVelocityY = if (withInitialFlap) effectiveFlapVelocity else 0f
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

    /**
     * Opens the hint for the current quiz question. Spends 1 hint only the first time
     * it is opened for a given question; re-opening on the same question is free.
     */
    fun useOrOpenHint(): Boolean {
        if (phase != GamePhase.QUIZ || currentQuestion == null) return false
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
            countdownRemainingSeconds = COUNTDOWN_TOTAL_SECONDS
            phase = GamePhase.COUNTDOWN
        } else {
            updateHighScoreIfNeeded()
            resetDifficulty()
            lastRevealedAnswer = question.primaryAnswer
            phase = GamePhase.GAME_OVER
            onEvent(GameEvent.Death)
        }
        return isCorrect
    }

    private fun updateHighScoreIfNeeded() {
        if (score > highScore) {
            highScore = score
            isNewHighScore = true
            onEvent(GameEvent.HighScoreUpdated(highScore))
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

    private fun updateModifierWarning(dt: Float) {
        if (modifierWarningTimer > 0f && pendingModifier != GameModifier.NONE) {
            modifierWarningTimer -= dt
            if (modifierWarningTimer <= 0f) {
                modifierWarningTimer = 0f
                activeModifier = pendingModifier
                modifierEndScore = score + pendingModifierDuration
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
        birdVelocityY += effectiveGravity * dt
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
        val iterator = _pipes.iterator()
        while (iterator.hasNext()) {
            val pipe = iterator.next()
            pipe.x -= currentPipeSpeed * dt

            if (activeModifier == GameModifier.MOVING_PIPES) {
                pipe.timeMoved += dt
                val rawY = pipe.initialY +
                    sin(pipe.phaseOffset + pipe.timeMoved * MOVING_PIPE_FREQUENCY * pipe.randomSpeed) *
                    pipe.randomAmplitude * pipe.randomDir
                pipe.y = rawY.coerceIn(GROUND_TOP_Y + pipe.halfGap + 0.55f, 2.95f)
            }

            if (!pipe.scored && pipe.x <= birdX) {
                pipe.scored = true
                score++
                onEvent(GameEvent.Score)
                onScoreMilestone(score)
            }

            if (pipe.x < despawnLeftX) {
                iterator.remove()
            }
        }
    }

    private fun onScoreMilestone(newScore: Int) {
        var speedIncreased = false

        // 1. Speed buff every 10 pipes, capped cleanly at 1.5x
        if (newScore % PIPES_PER_SPEED_BUFF == 0 && speedMultiplier < MAX_SPEED_MULTIPLIER) {
            speedMultiplier = min(MAX_SPEED_MULTIPLIER, speedMultiplier + SPEED_MULTIPLIER_STEP)
            speedIncreased = true
        }

        // 2. Clear active modifier once its random 5..10 pipe duration finishes
        if (activeModifier != GameModifier.NONE && newScore >= modifierEndScore) {
            activeModifier = GameModifier.NONE
            modifierEndScore = 0
            if (newScore % PIPES_PER_MODIFIER != 0) {
                showStatusBanner(if (speedIncreased) "SPEED UP!" else "NORMAL MODE!")
                return
            }
        }

        // 3. Trigger a 1.1s flashing warning before activating a random mode every 15 pipes
        if (newScore % PIPES_PER_MODIFIER == 0) {
            val candidates = PLAYABLE_MODIFIERS.filter { it != lastModifier }
            val chosen = candidates[random.nextInt(candidates.size)]
            val durationPipes = random.nextInt(
                MODIFIER_MIN_DURATION_PIPES,
                MODIFIER_MAX_DURATION_PIPES + 1,
            )
            pendingModifier = chosen
            pendingModifierDuration = durationPipes
            modifierWarningTimer = MODIFIER_WARNING_DURATION
            lastModifier = chosen
            onEvent(GameEvent.Warning)
            return
        }

        if (speedIncreased) {
            showStatusBanner("SPEED UP!")
        }
    }

    private fun spawnPipe() {
        val spawnX = (worldWidth / 2f) + PIPE_WIDTH * 1.2f

        val (minY, maxY, gap) = when (activeModifier) {
            GameModifier.MOVING_PIPES -> Triple(-1.05f, 1.05f, INITIAL_GAP_CLEARANCE + 0.22f)
            GameModifier.TURBO_RUSH -> Triple(-0.85f, 0.85f, INITIAL_GAP_CLEARANCE + 0.22f)
            GameModifier.CLASSIC_TIGHT -> Triple(-1.45f, 1.45f, INITIAL_GAP_CLEARANCE - 0.22f)
            else -> Triple(PIPE_SPAWN_MIN_Y, PIPE_SPAWN_MAX_Y, INITIAL_GAP_CLEARANCE)
        }

        val randomY = minY + random.nextFloat() * (maxY - minY)
        val randomSpeed = 0.65f + random.nextFloat() * 0.90f
        val randomDir = if (random.nextBoolean()) 1f else -1f
        val randomAmplitude = 0.75f + random.nextFloat() * 0.80f
        val phaseOffset = random.nextFloat() * (2f * kotlin.math.PI.toFloat())
        val startY = if (activeModifier == GameModifier.MOVING_PIPES) {
            (randomY + sin(phaseOffset) * randomAmplitude * randomDir)
                .coerceIn(GROUND_TOP_Y + gap / 2f + 0.55f, 2.95f)
        } else {
            randomY
        }

        _pipes.add(
            PipePair(
                id = nextPipeId++,
                x = spawnX,
                initialY = randomY,
                y = startY,
                gapClearance = gap,
                scored = false,
                randomSpeed = randomSpeed,
                randomDir = randomDir,
                randomAmplitude = randomAmplitude,
                phaseOffset = phaseOffset,
            )
        )
    }

    private fun checkCollisions() {
        if (immune) return

        val radius = effectiveBirdColliderRadius

        if (birdY > CEILING_DEATH_Y) {
            triggerCollision()
            return
        }

        if (birdY - radius <= GROUND_TOP_Y) {
            birdY = GROUND_TOP_Y + radius
            triggerCollision()
            return
        }

        val halfPipeW = PIPE_WIDTH / 2f
        for (pipe in _pipes) {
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
                triggerCollision()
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

    private fun triggerCollision() {
        onEvent(GameEvent.Hit)
        currentQuestion = QuizRepository.nextQuestion(currentQuestion, random)
        isCurrentQuestionHintUnlocked = false
        phase = GamePhase.QUIZ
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
