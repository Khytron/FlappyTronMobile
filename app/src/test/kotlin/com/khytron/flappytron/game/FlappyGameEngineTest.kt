package com.khytron.flappytron.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FlappyGameEngineTest {

    @Test
    fun startsInMenuAndTransitionsToPlayingOnStart() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(initialHighScore = 5, random = Random(1)) { events += it }

        assertEquals(GamePhase.MENU, engine.phase)
        assertEquals(5, engine.highScore)
        assertEquals(1, engine.pipes.size) // Decorative start pipe

        engine.startGame()

        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(0, engine.score)
        assertTrue(events.contains(GameEvent.Swoosh))
        assertTrue(engine.pipes.isEmpty())
    }

    @Test
    fun flapAppliesUpwardVelocityAndGravityPullsDown() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(random = Random(2)) { events += it }
        engine.startGame()

        engine.flap()
        assertEquals(FlappyGameEngine.FLAP_VELOCITY, engine.birdVelocityY, 0.001f)
        assertTrue(events.contains(GameEvent.Flap))

        val yBefore = engine.birdY
        engine.update(0.05f)
        assertTrue(engine.birdY > yBefore)
        assertTrue(engine.birdVelocityY < FlappyGameEngine.FLAP_VELOCITY)
    }

    @Test
    fun groundCollisionOpensQuizAndCorrectAnswerRevivesWithCountdownAndImmunity() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(random = Random(3)) { events += it }
        engine.startGame()

        // Let bird fall to the ground
        repeat(60) {
            if (engine.phase == GamePhase.PLAYING) {
                engine.update(0.05f)
            }
        }

        assertEquals(GamePhase.QUIZ, engine.phase)
        assertNotNull(engine.currentQuestion)
        assertTrue(events.contains(GameEvent.Hit))

        // Submit correct answer -> countdown 3..2..1
        val answer = engine.currentQuestion!!.primaryAnswer
        assertTrue(engine.submitQuizAnswer(answer))
        assertEquals(GamePhase.COUNTDOWN, engine.phase)
        assertEquals(3, engine.countdownDigit)

        // Advance frame-by-frame until countdown finishes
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
    fun passingPipeIncrementsScoreAndEmitsScoreEvent() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(random = Random(10)) { events += it }
        engine.startGame()

        // Steer bird smoothly toward the upcoming pipe gap until it scores
        repeat(150) {
            if (engine.phase == GamePhase.PLAYING) {
                val targetY = engine.pipes.firstOrNull { !it.scored }?.y ?: 0f
                if (engine.birdY < targetY - 0.15f && engine.birdVelocityY < 0.5f) {
                    engine.flap()
                }
                engine.update(0.03f)
            }
        }

        assertTrue("Expected score >= 1 after passing first pipe", engine.score >= 1)
        assertTrue(events.contains(GameEvent.Score))
    }

    @Test
    fun speedIncreasesEveryFivePointsAndResetsOnNewRun() {
        val engine = FlappyGameEngine(random = Random(42))
        engine.startGame()
        val initialSpeed = engine.currentPipeSpeed

        var steps = 0
        while (engine.score < 5 && steps < 900) {
            if (engine.phase == GamePhase.PLAYING) {
                val targetY = engine.pipes.firstOrNull { !it.scored }?.y ?: 0f
                if (engine.birdY < targetY - 0.15f && engine.birdVelocityY < 0.5f) {
                    engine.flap()
                }
                engine.update(0.03f)
            }
            steps++
        }

        assertEquals(5, engine.score)
        assertTrue(
            "Expected speed (${engine.currentPipeSpeed}) to exceed initialSpeed ($initialSpeed)",
            engine.currentPipeSpeed > initialSpeed,
        )
        assertEquals("SPEED UP!", engine.statusBannerText)

        engine.startGame()
        assertEquals(initialSpeed, engine.currentPipeSpeed, 0.001f)
    }

    @Test
    fun wrongQuizAnswerTriggersGameOverAndRevealsAnswer() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(random = Random(4)) { events += it }
        engine.startGame()

        // Fall into ground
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
        engine.flap()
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
