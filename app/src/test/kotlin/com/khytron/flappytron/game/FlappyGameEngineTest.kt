package com.khytron.flappytron.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FlappyGameEngineTest {

    private fun autopilotToScore(engine: FlappyGameEngine, targetScore: Int, maxSteps: Int = 15000) {
        var steps = 0
        while (engine.score < targetScore && steps < maxSteps) {
            if (engine.phase == GamePhase.PLAYING) {
                val targetY = engine.pipes.firstOrNull { !it.scored }?.y ?: 0f
                if (engine.birdY < targetY - 0.12f && engine.birdVelocityY < 0.6f) {
                    engine.flap()
                }
                engine.update(0.025f)
            } else if (engine.phase == GamePhase.QUIZ) {
                // Should rarely happen with autopilot, but revive if needed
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
    fun speedBuffTriggersEveryTenPipesAndCapsAtOnePointSixX() {
        val engine = FlappyGameEngine(random = Random(42))
        engine.startGame(withInitialFlap = false)
        assertEquals(1.0f, engine.speedMultiplier, 0.001f)

        autopilotToScore(engine, 10)
        assertEquals(10, engine.score)
        assertEquals(1.15f, engine.speedMultiplier, 0.001f)
        assertEquals(GameModifier.NONE, engine.activeModifier)

        // Reach 50 pipes -> speed must be capped cleanly at 1.6x
        autopilotToScore(engine, 50)
        assertEquals(50, engine.score)
        assertEquals(1.6f, engine.speedMultiplier, 0.001f)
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

        autopilotToScore(engine, 15)
        assertEquals(15, engine.score)
        // Immediately enters 1.1s warning state before effect activates
        assertTrue(engine.isWarningActive)
        assertNotEquals(GameModifier.NONE, engine.pendingModifier)
        assertEquals(GameModifier.NONE, engine.activeModifier)
        assertTrue(events.contains(GameEvent.Warning))

        // Tick through the 1.1s warning while keeping bird alive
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
        val scoreAtActivation = engine.score
        val duration = engine.modifierPipesRemaining
        assertTrue("Expected duration in 5..10 but was $duration", duration in 5..10)

        // Clears once its random duration finishes
        autopilotToScore(engine, scoreAtActivation + duration)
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
