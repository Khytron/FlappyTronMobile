package com.khytron.flappytron.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FlappyGameEngineTest {

    private fun autopilotToPipes(engine: FlappyGameEngine, targetPipes: Int, maxSteps: Int = 18000) {
        var steps = 0
        while (engine.pipesCleared < targetPipes && steps < maxSteps) {
            if (engine.phase == GamePhase.PLAYING) {
                val targetY = engine.pipes.firstOrNull { !it.scored }?.y ?: 0f
                if (engine.birdY < targetY - 0.12f && engine.birdVelocityY < 0.6f) {
                    engine.flap()
                }
                engine.update(0.025f)
            } else if (engine.phase == GamePhase.QUIZ) {
                engine.submitQuizAnswer("yaya")
            } else if (engine.phase == GamePhase.COUNTDOWN) {
                engine.update(0.05f)
            }
            steps++
        }
    }

    @Test
    fun startsInMenuAndTransitionsToPlayingOnStart() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(initialHighScore = 5, random = Random(1)) { events += it }

        assertEquals(GamePhase.MENU, engine.phase)
        assertEquals(5, engine.highScore)
        assertEquals(1, engine.pipes.size) // Decorative start pipe

        engine.startGame(withInitialFlap = true)

        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(0, engine.score)
        assertEquals(FlappyGameEngine.BASE_FLAP_VELOCITY, engine.birdVelocityY, 0.001f)
        assertTrue(events.contains(GameEvent.Swoosh))
        assertTrue(engine.pipes.isEmpty())
    }

    @Test
    fun returnToMenuResetsGameToBootState() {
        val engine = FlappyGameEngine(initialHighScore = 3, random = Random(9))
        engine.startGame()
        engine.update(0.05f)

        engine.returnToMenu()

        assertEquals(GamePhase.MENU, engine.phase)
        assertEquals(0, engine.score)
        assertEquals(1.0f, engine.speedMultiplier, 0.001f)
        assertEquals(GameModifier.NONE, engine.activeModifier)
        assertEquals(1, engine.pipes.size)
    }

    @Test
    fun flapAppliesUpwardVelocityAndGravityPullsDown() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(random = Random(2)) { events += it }
        engine.startGame(withInitialFlap = false)

        engine.flap()
        assertEquals(FlappyGameEngine.BASE_FLAP_VELOCITY, engine.birdVelocityY, 0.001f)
        assertTrue(events.contains(GameEvent.Flap))

        val yBefore = engine.birdY
        engine.update(0.05f)
        assertTrue(engine.birdY > yBefore)
        assertTrue(engine.birdVelocityY < FlappyGameEngine.BASE_FLAP_VELOCITY)
    }

    @Test
    fun groundCollisionOpensQuizAndCorrectAnswerRevivesWithCountdownAndImmunity() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(random = Random(3)) { events += it }
        engine.startGame(withInitialFlap = false)

        repeat(60) {
            if (engine.phase == GamePhase.PLAYING) {
                engine.update(0.05f)
            }
        }

        assertEquals(GamePhase.QUIZ, engine.phase)
        assertNotNull(engine.currentQuestion)
        assertTrue(events.contains(GameEvent.Hit))

        val answer = engine.currentQuestion!!.primaryAnswer
        assertTrue(engine.submitQuizAnswer(answer))
        assertEquals(GamePhase.COUNTDOWN, engine.phase)
        assertEquals(3, engine.countdownDigit)

        var ticks = 0
        while (engine.phase == GamePhase.COUNTDOWN && ticks < 100) {
            engine.update(0.05f)
            ticks++
        }

        assertEquals(GamePhase.PLAYING, engine.phase)
        assertTrue(engine.immune)
        assertEquals(0f, engine.birdY, 0.001f)
        assertEquals(0f, engine.birdVelocityY, 0.001f)
    }

    @Test
    fun speedBuffTriggersEveryTenPipesByOnePointOneSevenAndCapsAtOnePointSixX() {
        val engine = FlappyGameEngine(random = Random(42))
        engine.startGame(withInitialFlap = false)
        assertEquals(1.0f, engine.speedMultiplier, 0.001f)

        autopilotToPipes(engine, 10)
        assertEquals(10, engine.pipesCleared)
        assertEquals(1.17f, engine.speedMultiplier, 0.005f)
        assertEquals(GameModifier.NONE, engine.activeModifier)

        autopilotToPipes(engine, 20)
        assertEquals(20, engine.pipesCleared)
        assertEquals(1.17f * 1.17f, engine.speedMultiplier, 0.01f)

        // Pipe 30 hits 1.17^3 = 1.6016 -> capped cleanly at 1.60x!
        autopilotToPipes(engine, 30)
        assertEquals(30, engine.pipesCleared)
        assertEquals(1.6f, engine.speedMultiplier, 0.001f)
    }

    @Test
    fun biomeTransitionBuildsEveryFortyPipesAndStaysAtFinalBiomeAfterOneSixty() {
        val engine = FlappyGameEngine(random = Random(123))
        engine.startGame(withInitialFlap = false)

        autopilotToPipes(engine, 29)
        assertEquals(0.0f, engine.targetBiomePosition, 0.001f)

        autopilotToPipes(engine, 35)
        assertEquals(0.5f, engine.targetBiomePosition, 0.001f)

        autopilotToPipes(engine, 40)
        assertEquals(1.0f, engine.targetBiomePosition, 0.001f)

        // Reach biome 5 (index 4) at 160 pipes, and verify it stays at 4.0 past 170!
        autopilotToPipes(engine, 170, maxSteps = 55000)
        assertEquals(170, engine.pipesCleared)
        assertEquals(4.0f, engine.targetBiomePosition, 0.001f)
    }

    @Test
    fun hintsStartAtThreePerRunAndReopenFreelyOnSameQuestion() {
        val engine = FlappyGameEngine(random = Random(11))
        engine.startGame(withInitialFlap = false)
        assertEquals(3, engine.hintsRemaining)

        // Fall into ground to open quiz
        repeat(60) {
            if (engine.phase == GamePhase.PLAYING) engine.update(0.05f)
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        assertFalse(engine.isCurrentQuestionHintUnlocked)

        // First open spends 1 hint
        assertTrue(engine.useOrOpenHint())
        assertEquals(2, engine.hintsRemaining)
        assertTrue(engine.isCurrentQuestionHintUnlocked)

        // Re-opening on the SAME question does NOT spend another hint
        assertTrue(engine.useOrOpenHint())
        assertTrue(engine.useOrOpenHint())
        assertEquals(2, engine.hintsRemaining)
    }

    @Test
    fun randomModifierWarnsFirstThenActivatesAndClearsWithinFiveToTenPipes() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(random = Random(77)) { events += it }
        engine.startGame(withInitialFlap = false)

        autopilotToPipes(engine, 15)
        assertEquals(15, engine.pipesCleared)
        assertTrue(engine.isWarningActive)
        assertNotEquals(GameModifier.NONE, engine.pendingModifier)
        assertEquals(GameModifier.NONE, engine.activeModifier)
        assertTrue(events.contains(GameEvent.Warning))

        var warningTicks = 0
        while (engine.isWarningActive && warningTicks < 100) {
            if (engine.phase == GamePhase.PLAYING) {
                val targetY = engine.pipes.firstOrNull { !it.scored }?.y ?: 0f
                if (engine.birdY < targetY - 0.12f && engine.birdVelocityY < 0.6f) {
                    engine.flap()
                }
                engine.update(0.025f)
            }
            warningTicks++
        }

        assertFalse(engine.isWarningActive)
        assertNotEquals(GameModifier.NONE, engine.activeModifier)
        val pipesAtActivation = engine.pipesCleared
        val duration = engine.modifierPipesRemaining
        assertTrue("Expected duration in 5..10 but was $duration", duration in 5..10)

        autopilotToPipes(engine, pipesAtActivation + duration)
        assertEquals(GameModifier.NONE, engine.activeModifier)
        assertEquals(0, engine.modifierPipesRemaining)
    }

    @Test
    fun wrongQuizAnswerTriggersGameOverAndRevealsAnswer() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(random = Random(4)) { events += it }
        engine.startGame(withInitialFlap = false)

        repeat(60) {
            if (engine.phase == GamePhase.PLAYING) engine.update(0.05f)
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        val expectedAnswer = engine.currentQuestion!!.primaryAnswer

        assertFalse(engine.submitQuizAnswer("definitely wrong answer 12345"))
        assertEquals(GamePhase.GAME_OVER, engine.phase)
        assertEquals(expectedAnswer, engine.lastRevealedAnswer)
        assertTrue(events.contains(GameEvent.Death))
    }

    @Test
    fun pauseAndResumeFreezeAndRestoreSimulation() {
        val engine = FlappyGameEngine(random = Random(5))
        engine.startGame()
        engine.update(0.05f)

        engine.pauseGame()
        assertEquals(GamePhase.PAUSED, engine.phase)
        val frozenY = engine.birdY
        engine.update(0.05f)
        engine.update(0.05f)
        assertEquals(frozenY, engine.birdY, 0.0001f)

        engine.resumeGame()
        assertEquals(GamePhase.PLAYING, engine.phase)
        engine.update(0.05f)
        assertTrue(engine.birdY != frozenY)
    }
}
