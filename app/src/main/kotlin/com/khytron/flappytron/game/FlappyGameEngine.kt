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

sealed interface GameEvent {
    data object Flap : GameEvent
    data object Score : GameEvent
    data object Hit : GameEvent
    data object Death : GameEvent
    data object Swoosh : GameEvent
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
) {
    val halfGap: Float get() = gapClearance / 2f
    val topPipeBottomY: Float get() = y + halfGap
    val bottomPipeTopY: Float get() = y - halfGap
}

/**
 * Pure Kotlin game engine faithfully recreating Flappytron's original Unity mechanics
 * (gravity, flap impulse, pipe difficulty curve, moving pipes, second-chance trivia quiz,
 * 3-2-1 revive countdown, and post-revive immunity), adapted cleanly for mobile viewports.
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

        // Original Player.cs physics
        const val GRAVITY = -12f
        const val FLAP_VELOCITY = 5f
        const val BIRD_WIDTH = 17f / 24f     // 0.7083 world units
        const val BIRD_HEIGHT = 12f / 24f    // 0.5000 world units
        const val BIRD_COLLIDER_RADIUS = 0.22f
        const val WING_FRAME_INTERVAL = 0.15f

        // Original Pipes.prefab / Pipes.cs dimensions & dynamics
        const val PIPE_WIDTH = 26f / 24f     // 1.0833 world units
        const val PIPE_SPRITE_HEIGHT = 160f / 24f // 6.6667 world units
        const val INITIAL_GAP_CLEARANCE = 2.3333f
        const val PIPE_SPAWN_MIN_Y = -1.0f
        const val PIPE_SPAWN_MAX_Y = 1.0f
        const val PIPE_VERTICAL_AMPLITUDE = 1.6f
        const val PIPE_VERTICAL_FREQUENCY = 3.0f
        const val PIPES_PER_SPEED_STEP = 5
        const val PIPES_PER_MOVABLE_TOGGLE = 15
        const val STATUS_BANNER_DURATION = 1.6f

        // Original GameManager.cs revive & countdown timings
        const val IMMUNE_DURATION = 0.6f
        const val COUNTDOWN_TOTAL_SECONDS = 3.0f
        const val BACKGROUND_SCROLL_SPEED = 0.05f
        const val MAX_DELTA_TIME = 0.05f
    }

    var phase: GamePhase = GamePhase.MENU
        private set

    // Dynamic viewport metrics in world units (updated whenever screen size changes)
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

    // Brief on-screen arcade milestone banner (e.g. "SPEED UP!", "MOVING PIPES!")
    var statusBannerText: String? = null
        private set
    private var statusBannerTimer: Float = 0f

    // Immunity after quiz revive
    var immune: Boolean = false
        private set
    var immuneTimer: Float = 0f
        private set

    // Pipe spawning & difficulty state (mirrors Pipes.cs)
    private val _pipes = mutableListOf<PipePair>()
    val pipes: List<PipePair> get() = _pipes

    var currentPipeSpeed: Float = 3.8f
        private set
    private var increasingSpeed: Boolean = true
    private var pipesPassedOffscreen: Int = 0
    var isPipesMovable: Boolean = false
        private set
    private var spawnTimer: Float = 0f
    private var nextPipeId: Long = 1L

    // Parallax UV offsets [0, 1)
    var backgroundScrollOffset: Float = 0f
        private set
    var groundScrollOffset: Float = 0f
        private set

    // Quiz & Countdown state
    var currentQuestion: QuizQuestion? = null
        private set
    var lastRevealedAnswer: String = ""
        private set
    var countdownRemainingSeconds: Float = COUNTDOWN_TOTAL_SECONDS
        private set
    val countdownDigit: Int
        get() = max(1, min(3, kotlin.math.ceil(countdownRemainingSeconds.toDouble()).toInt()))

    // Adaptive horizontal speed & spawn cadence so portrait mobile matches desktop rhythm
    val basePipeSpeed: Float
        get() = if (worldWidth >= 10f) 5.0f else 3.8f
    private val maxPipeSpeed: Float
        get() = if (worldWidth >= 10f) 10.5f else 7.8f
    private val speedStep: Float
        get() = if (worldWidth >= 10f) 0.75f else 0.5f
    val speedMultiplier: Float
        get() = (currentPipeSpeed / basePipeSpeed).coerceAtLeast(1f)
    private val pipeSpawnInterval: Float
        get() {
            // Keep pipe spacing lively as speed ramps up without becoming impossible
            val baseInterval = if (worldWidth >= 10f) 1.0f else 1.32f
            val minInterval = if (worldWidth >= 10f) 0.68f else 0.88f
            val speedRatio = (currentPipeSpeed / basePipeSpeed).coerceAtLeast(1f)
            return (baseInterval / (1f + (speedRatio - 1f) * 0.55f)).coerceAtLeast(minInterval)
        }

    init {
        resetToMenuState()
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
        if (phase == GamePhase.MENU) {
            currentPipeSpeed = basePipeSpeed
        }
    }

    private fun targetPlayingBirdX(): Float {
        // Place bird slightly left of center on narrow portrait phones for fair sightlines,
        // matching center-ish feel on wider/landscape screens.
        return if (worldWidth < 9f) -worldWidth * 0.16f else 0f
    }

    private fun resetToMenuState() {
        phase = GamePhase.MENU
        birdX = 0f
        birdY = 0f
        birdVelocityY = 0f
        score = 0
        immune = false
        immuneTimer = 0f
        resetDifficulty()
        _pipes.clear()
        // Decorative centered pipe on the start menu, just like the original Flappytron scene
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
        currentPipeSpeed = basePipeSpeed
        increasingSpeed = true
        pipesPassedOffscreen = 0
        isPipesMovable = false
        spawnTimer = 0f
        statusBannerText = null
        statusBannerTimer = 0f
    }

    fun startGame() {
        onEvent(GameEvent.Swoosh)
        score = 0
        isNewHighScore = false
        birdX = targetPlayingBirdX()
        birdY = 0f
        birdVelocityY = 0f
        immune = false
        immuneTimer = 0f
        lastRevealedAnswer = ""
        resetDifficulty()
        _pipes.clear()
        // Spawn first pipe shortly so gameplay feels lively right away
        spawnTimer = pipeSpawnInterval * 0.65f
        phase = GamePhase.PLAYING
    }

    fun flap() {
        if (phase != GamePhase.PLAYING) return
        birdVelocityY = FLAP_VELOCITY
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

    fun submitQuizAnswer(userAnswer: String): Boolean {
        if (phase != GamePhase.QUIZ) return false
        val question = currentQuestion ?: return false
        val isCorrect = QuizRepository.isAnswerCorrect(userAnswer, question)
        if (isCorrect) {
            // Correct answer: start 3-2-1 revive countdown!
            countdownRemainingSeconds = COUNTDOWN_TOTAL_SECONDS
            phase = GamePhase.COUNTDOWN
        } else {
            // Wrong answer: true Game Over, save high score, reveal answer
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
            GamePhase.GAME_OVER -> {
                // Frozen world while paused, quizzing, or on Game Over screen
            }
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

    private fun updateParallax(dt: Float) {
        backgroundScrollOffset = (backgroundScrollOffset + BACKGROUND_SCROLL_SPEED * dt) % 1f
        // Ground texture width is 168px / 24ppu = 7.0 world units
        val groundTileWorldWidth = 168f / 24f
        groundScrollOffset = (groundScrollOffset + (currentPipeSpeed / groundTileWorldWidth) * dt) % 1f
    }

    private fun updateBirdPhysics(dt: Float) {
        birdVelocityY += GRAVITY * dt
        birdY += birdVelocityY * dt
    }

    private fun updatePipes(dt: Float) {
        spawnTimer += dt
        if (spawnTimer >= pipeSpawnInterval) {
            spawnTimer -= pipeSpawnInterval
            spawnPipe()
        }

        val despawnLeftX = -(worldWidth / 2f) - PIPE_WIDTH * 1.5f
        val iterator = _pipes.iterator()
        while (iterator.hasNext()) {
            val pipe = iterator.next()
            pipe.x -= currentPipeSpeed * dt

            if (isPipesMovable) {
                pipe.timeMoved += dt
                val rawY = pipe.initialY +
                    sin(pipe.timeMoved * PIPE_VERTICAL_FREQUENCY * pipe.randomSpeed) *
                    PIPE_VERTICAL_AMPLITUDE * pipe.randomDir
                // Keep gap comfortably above ground and inside playable sky
                pipe.y = rawY.coerceIn(GROUND_TOP_Y + pipe.halfGap + 0.55f, 3.2f)
            }

            // Score when bird center crosses pipe center
            if (!pipe.scored && pipe.x <= birdX) {
                pipe.scored = true
                score++
                onEvent(GameEvent.Score)
                onScoreMilestone(score)
            }

            // Remove offscreen pipe
            if (pipe.x < despawnLeftX) {
                iterator.remove()
                pipesPassedOffscreen++
            }
        }
    }

    private fun onScoreMilestone(newScore: Int) {
        // Increase pipe speed every 5 points up to maxSpeed so progression is clearly felt
        if (newScore % PIPES_PER_SPEED_STEP == 0) {
            if (currentPipeSpeed < maxPipeSpeed) {
                currentPipeSpeed = min(maxPipeSpeed, currentPipeSpeed + speedStep)
                showStatusBanner("SPEED UP!")
            }
        }

        // Toggle moving vertical pipes every 15 points (from original Pipes.cs)
        if (newScore % PIPES_PER_MOVABLE_TOGGLE == 0) {
            isPipesMovable = !isPipesMovable
            showStatusBanner(if (isPipesMovable) "MOVING PIPES!" else "STEADY PIPES!")
        }
    }

    private fun spawnPipe() {
        val spawnX = (worldWidth / 2f) + PIPE_WIDTH * 1.2f
        val randomY = PIPE_SPAWN_MIN_Y + random.nextFloat() * (PIPE_SPAWN_MAX_Y - PIPE_SPAWN_MIN_Y)
        val randomSpeed = (0.3f + random.nextFloat() * 0.4f).coerceIn(0.3f, 0.7f)
        val randomDir = if (random.nextBoolean()) 1f else -1f

        _pipes.add(
            PipePair(
                id = nextPipeId++,
                x = spawnX,
                initialY = randomY,
                y = randomY,
                gapClearance = INITIAL_GAP_CLEARANCE,
                scored = false,
                randomSpeed = randomSpeed,
                randomDir = randomDir,
            )
        )
    }

    private fun checkCollisions() {
        if (immune) return

        // Ceiling death (GameManager.cs: player.transform.position.y > 8.0f)
        if (birdY > CEILING_DEATH_Y) {
            triggerCollision()
            return
        }

        // Ground collision
        if (birdY - BIRD_COLLIDER_RADIUS <= GROUND_TOP_Y) {
            birdY = GROUND_TOP_Y + BIRD_COLLIDER_RADIUS
            triggerCollision()
            return
        }

        // Pipe AABB vs bird circle collision
        val halfPipeW = PIPE_WIDTH / 2f
        for (pipe in _pipes) {
            if (abs(birdX - pipe.x) > halfPipeW + BIRD_COLLIDER_RADIUS) continue

            val pipeLeft = pipe.x - halfPipeW
            val pipeRight = pipe.x + halfPipeW

            // Top pipe extends well above ceiling so player cannot fly over it
            val hitsTopPipe = circleIntersectsRect(
                cx = birdX,
                cy = birdY,
                r = BIRD_COLLIDER_RADIUS,
                left = pipeLeft,
                bottom = pipe.topPipeBottomY,
                right = pipeRight,
                top = CEILING_DEATH_Y + 5f,
            )

            // Bottom pipe extends down into ground
            val hitsBottomPipe = circleIntersectsRect(
                cx = birdX,
                cy = birdY,
                r = BIRD_COLLIDER_RADIUS,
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
