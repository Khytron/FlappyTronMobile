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
                engine.submitQuizAnswer(engine.currentQuestion!!.primaryAnswer)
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
        assertTrue(events.contains(GameEvent.GroundHit))

        val answer = engine.currentQuestion!!.primaryAnswer
        assertTrue(engine.submitQuizAnswer(answer))
        assertTrue(events.contains(GameEvent.QuizCorrect))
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
    fun speedBuffIncrementsByZeroPointOneEveryTenPipesUpToOnePointSevenX() {
        val engine = FlappyGameEngine(random = Random(42))
        engine.startGame(withInitialFlap = false)
        assertEquals(1.0f, engine.speedMultiplier, 0.001f)

        autopilotToPipes(engine, 10)
        assertEquals(1.1f, engine.speedMultiplier, 0.001f)

        autopilotToPipes(engine, 20)
        assertEquals(1.2f, engine.speedMultiplier, 0.001f)

        autopilotToPipes(engine, 30)
        assertEquals(1.3f, engine.speedMultiplier, 0.001f)

        // Pipe 70 reaches 1.7x cap and pipe 80 stays capped at 1.7x
        autopilotToPipes(engine, 80, maxSteps = 25000)
        assertEquals(1.7f, engine.speedMultiplier, 0.001f)
    }

    @Test
    fun biomeTransitionBuildsEveryThirtyPipesUpToSevenFiftyThenLocks() {
        val engine = FlappyGameEngine(random = Random(123))
        engine.startGame(withInitialFlap = false)

        autopilotToPipes(engine, 19)
        assertEquals(0.0f, engine.targetBiomePosition, 0.001f)

        autopilotToPipes(engine, 25)
        assertEquals(0.5f, engine.targetBiomePosition, 0.001f)

        autopilotToPipes(engine, 30)
        assertEquals(1.0f, engine.targetBiomePosition, 0.001f)

        // Pipe 150 enters Biome 5 (Sakura Spring)
        autopilotToPipes(engine, 150, maxSteps = 60000)
        assertEquals(150, engine.pipesCleared)
        assertEquals(5.0f, engine.targetBiomePosition, 0.001f)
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

    @Test
    fun ghostPipeFadesGraduallyOverOneSecondAndStaysInvisibleForPointThreeSeconds() {
        // Solid hold (0.0s .. 0.8s)
        assertEquals(255, FlappyGameEngine.computeGhostPipeAlpha(0.0f, 0f))
        assertEquals(255, FlappyGameEngine.computeGhostPipeAlpha(0.79f, 0f))

        // Gradual 1.0s fade-out (0.8s .. 1.8s)
        val fadeSamples = listOf(0.8f, 1.0f, 1.3f, 1.6f, 1.79f).map {
            FlappyGameEngine.computeGhostPipeAlpha(it, 0f)
        }
        for (i in 0 until fadeSamples.lastIndex) {
            assertTrue("Expected fade to decrease strictly: $fadeSamples", fadeSamples[i] > fadeSamples[i + 1])
        }
        val midAlpha = FlappyGameEngine.computeGhostPipeAlpha(1.3f, 0f)
        assertTrue("Expected mid fade alpha near 127, got $midAlpha", midAlpha in 120..135)

        // 0.3s fully invisible (1.8s .. 2.1s)
        assertEquals(0, FlappyGameEngine.computeGhostPipeAlpha(1.80f, 0f))
        assertEquals(0, FlappyGameEngine.computeGhostPipeAlpha(1.95f, 0f))
        assertEquals(0, FlappyGameEngine.computeGhostPipeAlpha(2.09f, 0f))

        // Smooth fade-in (2.1s .. 2.8s)
        assertTrue(FlappyGameEngine.computeGhostPipeAlpha(2.15f, 0f) > 0)
        assertTrue(FlappyGameEngine.computeGhostPipeAlpha(2.79f, 0f) > 240)
    }

    @Test
    fun questionsNeverRepeatWithinSameRun() {
        val engine = FlappyGameEngine(random = Random(123))
        engine.startGame(withInitialFlap = false)
        val totalQuestions = QuizRepository.questions.size
        val seenPrompts = mutableSetOf<String>()

        repeat(totalQuestions) { iteration ->
            var ticks = 0
            while (engine.phase == GamePhase.PLAYING && ticks < 200) {
                engine.update(0.03f)
                ticks++
            }
            assertEquals("Expected QUIZ on iteration $iteration", GamePhase.QUIZ, engine.phase)
            val question = engine.currentQuestion!!
            assertTrue("Duplicate question prompt in same run: ${question.prompt}", seenPrompts.add(question.prompt))

            assertTrue(engine.submitQuizAnswer(question.primaryAnswer))
            assertEquals(GamePhase.COUNTDOWN, engine.phase)
            while (engine.phase == GamePhase.COUNTDOWN) {
                engine.update(0.03f)
            }
            assertEquals(GamePhase.PLAYING, engine.phase)
            while (engine.immune && engine.phase == GamePhase.PLAYING) {
                engine.update(0.03f)
            }
        }

        assertEquals(totalQuestions, seenPrompts.size)
    }

    @Test
    fun modifierSelectionIsTrulyRandomAllowsRepeatsAndReachesAllFifteenModes() {
        val modeCount = FlappyGameEngine.PLAYABLE_MODIFIERS.size
        assertEquals(15, modeCount)

        val engine = FlappyGameEngine(random = Random(2026))
        val draws = mutableListOf<GameModifier>()
        repeat(120) {
            engine.startGame(withInitialFlap = false)
            autopilotToPipes(engine, FlappyGameEngine.PIPES_PER_MODIFIER)
            assertEquals(FlappyGameEngine.PIPES_PER_MODIFIER, engine.pipesCleared)
            assertTrue("Expected warning active at pipe ${engine.pipesCleared}", engine.isWarningActive)
            val mode = engine.pendingModifier
            assertTrue("Unexpected modifier: $mode", mode in FlappyGameEngine.PLAYABLE_MODIFIERS)
            draws += mode
        }

        assertEquals(
            "Expected all 15 modes to appear across 120 pure random draws",
            FlappyGameEngine.PLAYABLE_MODIFIERS.toSet(),
            draws.toSet(),
        )

        val hasConsecutiveRepeat = (1 until draws.size).any { draws[it] == draws[it - 1] }
        assertTrue(
            "Expected at least one back-to-back repeat under pure independent random selection",
            hasConsecutiveRepeat,
        )
    }

    @Test
    fun customFlashcardDeckSuppliesQuizQuestionsAndSkipsBlankHints() {
        val customPool = listOf(
            QuizQuestion("Custom Q1?", listOf("A1"), ""),
            QuizQuestion("Custom Q2?", listOf("A2"), "Helpful clue"),
            QuizQuestion("Custom Q3?", listOf("A3"), "   "),
        )
        val engine = FlappyGameEngine(random = Random(7))
        engine.setQuizQuestions(customPool)
        engine.startGame(withInitialFlap = false)

        val seen = mutableSetOf<String>()
        repeat(customPool.size) {
            var ticks = 0
            while (engine.phase == GamePhase.PLAYING && ticks < 200) {
                engine.update(0.03f)
                ticks++
            }
            assertEquals(GamePhase.QUIZ, engine.phase)
            val q = engine.currentQuestion!!
            assertTrue("Expected unique custom question, got duplicate: ${q.prompt}", seen.add(q.prompt))

            val hintsBefore = engine.hintsRemaining
            if (q.hint.isBlank()) {
                assertFalse(engine.useOrOpenHint())
                assertEquals(hintsBefore, engine.hintsRemaining)
            } else {
                assertTrue(engine.useOrOpenHint())
                assertEquals(hintsBefore - 1, engine.hintsRemaining)
            }

            assertTrue(engine.submitQuizAnswer(q.primaryAnswer))
            while (engine.phase == GamePhase.COUNTDOWN) {
                engine.update(0.03f)
            }
            while (engine.immune && engine.phase == GamePhase.PLAYING) {
                engine.update(0.03f)
            }
        }

        assertEquals(customPool.map { it.prompt }.toSet(), seen)
    }

    @Test
    fun biomeChangeEmitsBiomeChangedEventForMusicTransition() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(random = Random(31)) { events += it }
        engine.startGame(withInitialFlap = false)

        autopilotToPipes(engine, 45, maxSteps = 20000)
        // Step a few ticks so visualBiomePosition finishes easing across 1.0
        repeat(60) {
            if (engine.phase == GamePhase.PLAYING) {
                val targetY = engine.pipes.firstOrNull { !it.scored }?.y ?: 0f
                if (engine.birdY < targetY - 0.12f && engine.birdVelocityY < 0.6f) engine.flap()
                engine.update(0.025f)
            }
        }

        assertTrue(
            "Expected BiomeChanged(1) event, saw: ${events.filterIsInstance<GameEvent.BiomeChanged>()}",
            events.contains(GameEvent.BiomeChanged(1)),
        )

        events.clear()
        engine.returnToMenu()
        assertTrue(events.contains(GameEvent.BiomeChanged(0)))
    }

    @Test
    fun customDeckDoesNotUpdatePersonalBestOrEmitHighScore() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(initialHighScore = 2, random = Random(17)) { events += it }
        engine.setQuizQuestions(
            questions = listOf(QuizQuestion("Custom?", listOf("Yes"), "Hint")),
            isDefaultDeck = false,
        )
        engine.startGame(withInitialFlap = false)
        assertFalse(engine.isUsingDefaultDeck)

        // Score 4 pipes (> initialHighScore of 2) then answer quiz wrong to reach GAME_OVER
        autopilotToPipes(engine, 4)
        var ticks = 0
        while (engine.phase == GamePhase.PLAYING && ticks < 200) {
            engine.update(0.03f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        assertFalse(engine.submitQuizAnswer("wrong answer"))
        assertEquals(GamePhase.GAME_OVER, engine.phase)
        assertEquals(2, engine.highScore)
        assertFalse(engine.isNewHighScore)
        assertTrue(events.none { it is GameEvent.HighScoreUpdated })

        // Switching back to Default deck re-enables PB tracking
        engine.setQuizQuestions(QuizRepository.questions, isDefaultDeck = true)
        assertTrue(engine.isUsingDefaultDeck)
        engine.startGame(withInitialFlap = false)
        autopilotToPipes(engine, 4)
        ticks = 0
        while (engine.phase == GamePhase.PLAYING && ticks < 200) {
            engine.update(0.03f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        assertFalse(engine.submitQuizAnswer("wrong answer"))
        assertEquals(GamePhase.GAME_OVER, engine.phase)
        assertTrue(engine.highScore >= 4)
        assertTrue(engine.isNewHighScore)
        assertTrue(events.any { it is GameEvent.HighScoreUpdated })
    }

    @Test
    fun birdJuiceEventCountersIncrementOnFlapAndHit() {
        val engine = FlappyGameEngine(random = Random(29))
        val initialFlap = engine.flapEventId
        val initialHit = engine.hitEventId

        engine.startGame(withInitialFlap = true)
        assertEquals(initialFlap + 1, engine.flapEventId)

        engine.flap()
        assertEquals(initialFlap + 2, engine.flapEventId)

        var ticks = 0
        while (engine.phase == GamePhase.PLAYING && ticks < 200) {
            engine.update(0.03f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        assertEquals(initialHit + 1, engine.hitEventId)
    }

    @Test
    fun hardModeRulesApplyFasterSpeedTighterGapAndOneHintAndGroundHitIncrements() {
        val engine = FlappyGameEngine(initialHighScore = 100, random = Random(33))
        assertTrue(engine.setHardMode(true))
        assertTrue(engine.hardMode)
        assertEquals(FlappyGameEngine.HARD_START_SPEED_MULTIPLIER, engine.speedMultiplier, 0.001f)
        assertEquals(FlappyGameEngine.HARD_MAX_SPEED_MULTIPLIER, engine.currentMaxSpeedMultiplier, 0.001f)
        assertEquals(FlappyGameEngine.HARD_MAX_HINTS_PER_RUN, engine.hintsRemaining)

        engine.startGame(withInitialFlap = false)
        assertEquals(1.0f, engine.speedMultiplier, 0.001f)
        assertEquals(1, engine.hintsRemaining)

        // Advance until first pipe spawns and verify tighter gap
        var spawnTicks = 0
        while (engine.pipes.isEmpty() && spawnTicks < 100) {
            if (engine.birdY < 0f && engine.birdVelocityY < 0.5f) engine.flap()
            engine.update(0.025f)
            spawnTicks++
        }
        assertTrue(engine.pipes.isNotEmpty())
        assertTrue(
            "Expected tighter hard-mode gap < INITIAL_GAP_CLEARANCE, got ${engine.pipes.first().gapClearance}",
            engine.pipes.first().gapClearance < FlappyGameEngine.INITIAL_GAP_CLEARANCE,
        )

        // Let bird fall to ground and verify groundHitEventId increments
        val beforeGroundHit = engine.groundHitEventId
        var fallTicks = 0
        while (engine.phase == GamePhase.PLAYING && fallTicks < 200) {
            engine.update(0.03f)
            fallTicks++
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        assertEquals(beforeGroundHit + 1, engine.groundHitEventId)
    }

    @Test
    fun hardModeRemainsLockedUntilPersonalBestReachesOneHundred() {
        val lockedEngine = FlappyGameEngine(initialHighScore = 99, random = Random(44))
        assertFalse(lockedEngine.isHardModeUnlocked)
        assertFalse(lockedEngine.setHardMode(true))
        assertFalse(lockedEngine.hardMode)

        val unlockedEngine = FlappyGameEngine(initialHighScore = 100, random = Random(44))
        assertTrue(unlockedEngine.isHardModeUnlocked)
        assertTrue(unlockedEngine.setHardMode(true))
        assertTrue(unlockedEngine.hardMode)
    }

    @Test
    fun normalAndHardModeMaintainSeparatePersonalBests() {
        val events = mutableListOf<GameEvent>()
        val engine = FlappyGameEngine(
            initialHighScore = 120,
            initialHardHighScore = 2,
            random = Random(55),
        ) { events += it }

        // Starts in Normal Mode
        assertEquals(120, engine.highScore)
        assertEquals(120, engine.normalHighScore)
        assertEquals(2, engine.hardHighScore)
        assertTrue(engine.isHardModeUnlocked)

        // Switching to Hard Mode swaps active PB to Hard PB while staying unlocked!
        assertTrue(engine.setHardMode(true))
        assertEquals(2, engine.highScore)
        assertTrue(engine.isHardModeUnlocked)

        // Beat Hard Mode PB (score 4 > 2) and end run
        engine.startGame(withInitialFlap = false)
        autopilotToPipes(engine, 4)
        var ticks = 0
        while (engine.phase == GamePhase.PLAYING && ticks < 200) {
            engine.update(0.03f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        assertFalse(engine.submitQuizAnswer("wrong answer"))
        assertEquals(GamePhase.GAME_OVER, engine.phase)
        assertTrue(engine.hardHighScore >= 4)
        assertEquals(120, engine.normalHighScore)
        assertTrue(events.any { it is GameEvent.HighScoreUpdated && it.isHardMode })

        // Switching back to Normal Mode restores Normal PB cleanly
        assertTrue(engine.setHardMode(false))
        assertEquals(120, engine.highScore)
    }

    @Test
    fun usingYayaCheatFlagsRunAsIneligibleForLeaderboardAndResetsOnNewRun() {
        val engine = FlappyGameEngine(random = Random(66))
        engine.startGame(withInitialFlap = false)
        assertFalse(engine.usedCheatThisRun)

        // Fall into ground and revive using cheat code "yaya"
        var ticks = 0
        while (engine.phase == GamePhase.PLAYING && ticks < 200) {
            engine.update(0.03f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        assertTrue(engine.submitQuizAnswer("  YaYa "))
        assertTrue(engine.usedCheatThisRun)
        assertEquals(GamePhase.COUNTDOWN, engine.phase)

        // Complete countdown & answer next question legitimately — flag MUST remain true for the run!
        while (engine.phase == GamePhase.COUNTDOWN) engine.update(0.03f)
        while (engine.immune && engine.phase == GamePhase.PLAYING) engine.update(0.03f)
        ticks = 0
        while (engine.phase == GamePhase.PLAYING && ticks < 200) {
            engine.update(0.03f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        assertTrue(engine.submitQuizAnswer(engine.currentQuestion!!.primaryAnswer))
        assertTrue(engine.usedCheatThisRun)

        // Starting a new run resets the flag cleanly
        engine.startGame(withInitialFlap = false)
        assertFalse(engine.usedCheatThisRun)

        // Returning to menu also resets the flag cleanly
        ticks = 0
        while (engine.phase == GamePhase.PLAYING && ticks < 200) {
            engine.update(0.03f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, engine.phase)
        assertTrue(engine.submitQuizAnswer("yaya"))
        assertTrue(engine.usedCheatThisRun)
        engine.returnToMenu()
        assertFalse(engine.usedCheatThisRun)
    }

    @Test
    fun hardModeSpeedCurveStartsAtOneAndIncrementsByZeroPointTwoEveryTenPipesUpToTwoPointFour() {
        val engine = FlappyGameEngine(initialHighScore = 100, random = Random(101))
        assertTrue(engine.setHardMode(true))
        engine.startGame(withInitialFlap = false)
        assertEquals(1.0f, engine.speedMultiplier, 0.001f)

        autopilotToPipes(engine, 10)
        assertEquals(1.2f, engine.speedMultiplier, 0.001f)

        autopilotToPipes(engine, 20)
        assertEquals(1.4f, engine.speedMultiplier, 0.001f)

        autopilotToPipes(engine, 30)
        assertEquals(1.6f, engine.speedMultiplier, 0.001f)

        autopilotToPipes(engine, 70, maxSteps = 30000)
        assertEquals(2.4f, engine.speedMultiplier, 0.001f)

        autopilotToPipes(engine, 80, maxSteps = 35000)
        assertEquals(2.4f, engine.speedMultiplier, 0.001f)
    }

    @Test
    fun hardModeGhostPipesCycleFasterForTwoPointFourXSpeed() {
        // Normal mode: invisible window is 1.80s .. 2.10s (0.30s) inside a 2.80s cycle
        assertEquals(0, FlappyGameEngine.computeGhostPipeAlpha(1.85f, 0f, hardMode = false))
        assertTrue(FlappyGameEngine.computeGhostPipeAlpha(2.15f, 0f, hardMode = false) > 0)

        // Hard mode: faster 1.20s cycle with brief 0.70s .. 0.92s (0.22s) invisible window
        // so pipes still blink fully invisible yet reappear in time at 2.4x speed
        assertEquals(0, FlappyGameEngine.computeGhostPipeAlpha(0.75f, 0f, hardMode = true))
        assertEquals(0, FlappyGameEngine.computeGhostPipeAlpha(0.88f, 0f, hardMode = true))
        assertTrue(FlappyGameEngine.computeGhostPipeAlpha(0.96f, 0f, hardMode = true) > 0)
        assertEquals(255, FlappyGameEngine.computeGhostPipeAlpha(1.22f, 0f, hardMode = true))
    }

    @Test
    fun hardModeIntensifiesGameModifiersAndTurboRushNeverSlowsDown() {
        val normalEngine = FlappyGameEngine(initialHighScore = 100, random = Random(202))
        val hardEngine = FlappyGameEngine(initialHighScore = 100, random = Random(202))
        assertTrue(hardEngine.setHardMode(true))

        normalEngine.startGame(withInitialFlap = false)
        hardEngine.startGame(withInitialFlap = false)

        // STRONG_GRAVITY
        normalEngine.setActiveModifierForTest(GameModifier.STRONG_GRAVITY)
        hardEngine.setActiveModifierForTest(GameModifier.STRONG_GRAVITY)
        assertTrue(hardEngine.effectiveGravity < normalEngine.effectiveGravity)
        assertTrue(hardEngine.effectiveFlapVelocity > normalEngine.effectiveFlapVelocity)

        // LOW_GRAVITY (even floatier in Hard Mode)
        normalEngine.setActiveModifierForTest(GameModifier.LOW_GRAVITY)
        hardEngine.setActiveModifierForTest(GameModifier.LOW_GRAVITY)
        assertTrue(hardEngine.effectiveGravity > normalEngine.effectiveGravity)

        // TINY_BIRD & GIANT_BIRD
        normalEngine.setActiveModifierForTest(GameModifier.TINY_BIRD)
        hardEngine.setActiveModifierForTest(GameModifier.TINY_BIRD)
        assertTrue(hardEngine.effectiveBirdScale < normalEngine.effectiveBirdScale)

        normalEngine.setActiveModifierForTest(GameModifier.GIANT_BIRD)
        hardEngine.setActiveModifierForTest(GameModifier.GIANT_BIRD)
        assertTrue(hardEngine.effectiveBirdScale > normalEngine.effectiveBirdScale)

        // HYPER_FLAP
        normalEngine.setActiveModifierForTest(GameModifier.HYPER_FLAP)
        hardEngine.setActiveModifierForTest(GameModifier.HYPER_FLAP)
        assertTrue(hardEngine.effectiveGravity < normalEngine.effectiveGravity)
        assertTrue(hardEngine.effectiveFlapVelocity > normalEngine.effectiveFlapVelocity)

        // TURBO_RUSH at max base speed (2.4x) must speed UP, never slow down
        hardEngine.setSpeedMultiplierForTest(2.4f)
        hardEngine.setActiveModifierForTest(GameModifier.TURBO_RUSH)
        assertTrue(hardEngine.effectiveSpeedMultiplier > 2.4f)

        // DOUBLE_POINTS adds golden greed speed-up in Hard Mode
        normalEngine.setSpeedMultiplierForTest(1.0f)
        hardEngine.setSpeedMultiplierForTest(1.0f)
        normalEngine.setActiveModifierForTest(GameModifier.DOUBLE_POINTS)
        hardEngine.setActiveModifierForTest(GameModifier.DOUBLE_POINTS)
        assertTrue(hardEngine.effectiveSpeedMultiplier > normalEngine.effectiveSpeedMultiplier)

        // TIGHT_SQUEEZE gives no slowdown relief in Hard Mode
        normalEngine.setSpeedMultiplierForTest(1.6f)
        hardEngine.setSpeedMultiplierForTest(1.6f)
        normalEngine.setActiveModifierForTest(GameModifier.TIGHT_SQUEEZE)
        hardEngine.setActiveModifierForTest(GameModifier.TIGHT_SQUEEZE)
        assertEquals(1.6f, hardEngine.effectiveSpeedMultiplier, 0.001f)
        assertTrue(hardEngine.effectiveSpeedMultiplier > normalEngine.effectiveSpeedMultiplier)

        // PULSE_GAPS breathes faster in Hard Mode
        assertTrue(hardEngine.pulseGapFrequency > normalEngine.pulseGapFrequency)
    }

    @Test
    fun eligibleScoreRecordedFiresOnlyForCleanDefaultDeckRuns() {
        // 1. Clean default-deck run emits EligibleScoreRecorded
        val cleanEvents = mutableListOf<GameEvent>()
        val cleanEngine = FlappyGameEngine(random = Random(7)) { cleanEvents += it }
        cleanEngine.startGame(withInitialFlap = false)
        autopilotToPipes(cleanEngine, 1)
        // Wait for quiz via ground drop without using cheat
        var steps = 0
        while (cleanEngine.phase == GamePhase.PLAYING && steps < 400) {
            cleanEngine.update(0.05f)
            steps++
        }
        assertEquals(GamePhase.QUIZ, cleanEngine.phase)
        assertTrue(cleanEngine.score > 0)
        val recordedScore = cleanEngine.score
        assertFalse(cleanEngine.submitQuizAnswer("__definitely_wrong_answer__"))
        assertEquals(GamePhase.GAME_OVER, cleanEngine.phase)
        assertTrue(cleanEvents.contains(GameEvent.EligibleScoreRecorded(recordedScore, isHardMode = false)))

        // 2. Cheated ("yaya") run does NOT emit EligibleScoreRecorded
        val cheatEvents = mutableListOf<GameEvent>()
        val cheatEngine = FlappyGameEngine(random = Random(7)) { cheatEvents += it }
        cheatEngine.startGame(withInitialFlap = false)
        autopilotToPipes(cheatEngine, 1)
        steps = 0
        while (cheatEngine.phase == GamePhase.PLAYING && steps < 400) {
            cheatEngine.update(0.05f)
            steps++
        }
        assertEquals(GamePhase.QUIZ, cheatEngine.phase)
        assertTrue(cheatEngine.submitQuizAnswer("yaya"))
        steps = 0
        while (cheatEngine.phase != GamePhase.QUIZ && steps < 500) {
            cheatEngine.update(0.05f)
            steps++
        }
        assertEquals(GamePhase.QUIZ, cheatEngine.phase)
        assertFalse(cheatEngine.submitQuizAnswer("__definitely_wrong_answer__"))
        assertEquals(GamePhase.GAME_OVER, cheatEngine.phase)
        assertTrue(cheatEvents.none { it is GameEvent.EligibleScoreRecorded })

        // 3. Custom deck run does NOT emit EligibleScoreRecorded
        val customEvents = mutableListOf<GameEvent>()
        val customEngine = FlappyGameEngine(random = Random(7)) { customEvents += it }
        customEngine.setQuizQuestions(
            questions = listOf(QuizQuestion("2+2?", listOf("4"), "Even")),
            isDefaultDeck = false,
        )
        customEngine.startGame(withInitialFlap = false)
        autopilotToPipes(customEngine, 1)
        steps = 0
        while (customEngine.phase == GamePhase.PLAYING && steps < 400) {
            customEngine.update(0.05f)
            steps++
        }
        assertEquals(GamePhase.QUIZ, customEngine.phase)
        assertFalse(customEngine.submitQuizAnswer("__definitely_wrong_answer__"))
        assertEquals(GamePhase.GAME_OVER, customEngine.phase)
        assertTrue(customEvents.none { it is GameEvent.EligibleScoreRecorded })
    }

    @Test
    fun hardModeGhostPipesCycleFasterWhileHittingFullInvisibleAndSolid() {
        assertTrue(FlappyGameEngine.HARD_GHOST_CYCLE_DURATION < FlappyGameEngine.GHOST_CYCLE_DURATION)
        assertTrue(FlappyGameEngine.HARD_GHOST_INVISIBLE_DURATION <= 0.25f)

        // Solid at t=0
        assertEquals(255, FlappyGameEngine.computeGhostPipeAlpha(0.10f, 0f, hardMode = true))
        // 100% invisible inside the invisible window
        val midInvisible = FlappyGameEngine.HARD_GHOST_SOLID_DURATION +
            FlappyGameEngine.HARD_GHOST_FADE_OUT_DURATION +
            FlappyGameEngine.HARD_GHOST_INVISIBLE_DURATION * 0.5f
        assertEquals(0, FlappyGameEngine.computeGhostPipeAlpha(midInvisible, 0f, hardMode = true))
        // Smoothly reappearing mid fade-in
        val midFadeIn = FlappyGameEngine.HARD_GHOST_SOLID_DURATION +
            FlappyGameEngine.HARD_GHOST_FADE_OUT_DURATION +
            FlappyGameEngine.HARD_GHOST_INVISIBLE_DURATION +
            FlappyGameEngine.HARD_GHOST_FADE_IN_DURATION * 0.5f
        val fadeInAlpha = FlappyGameEngine.computeGhostPipeAlpha(midFadeIn, 0f, hardMode = true)
        assertTrue(fadeInAlpha in 80..180)
    }

    @Test
    fun usingYayaCheatDoesNotUpdatePersonalBestInNormalOrHardMode() {
        // 1. Normal mode: score > initial PB (1), use "yaya", die -> PB stays 1
        val normalEvents = mutableListOf<GameEvent>()
        val normalEngine = FlappyGameEngine(initialHighScore = 1, random = Random(303)) { normalEvents += it }
        normalEngine.startGame(withInitialFlap = false)
        autopilotToPipes(normalEngine, 2)
        assertTrue(normalEngine.score >= 2)
        var ticks = 0
        while (normalEngine.phase == GamePhase.PLAYING && ticks < 400) {
            normalEngine.update(0.05f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, normalEngine.phase)
        assertTrue(normalEngine.submitQuizAnswer("yaya"))
        assertTrue(normalEngine.usedCheatThisRun)
        ticks = 0
        while (normalEngine.phase != GamePhase.QUIZ && ticks < 600) {
            normalEngine.update(0.05f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, normalEngine.phase)
        assertFalse(normalEngine.submitQuizAnswer("__wrong_answer__"))
        assertEquals(GamePhase.GAME_OVER, normalEngine.phase)
        assertEquals(1, normalEngine.normalHighScore)
        assertEquals(1, normalEngine.highScore)
        assertFalse(normalEngine.isNewHighScore)
        assertTrue(normalEvents.none { it is GameEvent.HighScoreUpdated })
        assertTrue(normalEvents.none { it is GameEvent.EligibleScoreRecorded })

        // 2. Hard mode: score > initial Hard PB (1), use "yaya", die -> Hard PB stays 1
        val hardEvents = mutableListOf<GameEvent>()
        val hardEngine = FlappyGameEngine(
            initialHighScore = 100,
            initialHardHighScore = 1,
            random = Random(304),
        ) { hardEvents += it }
        assertTrue(hardEngine.setHardMode(true))
        hardEngine.startGame(withInitialFlap = false)
        autopilotToPipes(hardEngine, 2)
        assertTrue(hardEngine.score >= 2)
        ticks = 0
        while (hardEngine.phase == GamePhase.PLAYING && ticks < 400) {
            hardEngine.update(0.05f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, hardEngine.phase)
        assertTrue(hardEngine.submitQuizAnswer("yaya"))
        assertTrue(hardEngine.usedCheatThisRun)
        ticks = 0
        while (hardEngine.phase != GamePhase.QUIZ && ticks < 600) {
            hardEngine.update(0.05f)
            ticks++
        }
        assertEquals(GamePhase.QUIZ, hardEngine.phase)
        assertFalse(hardEngine.submitQuizAnswer("__wrong_answer__"))
        assertEquals(GamePhase.GAME_OVER, hardEngine.phase)
        assertEquals(1, hardEngine.hardHighScore)
        assertEquals(1, hardEngine.highScore)
        assertFalse(hardEngine.isNewHighScore)
        assertTrue(hardEvents.none { it is GameEvent.HighScoreUpdated })
        assertTrue(hardEvents.none { it is GameEvent.EligibleScoreRecorded })
    }

    @Test
    fun devDebugControlsWorkOnlyInDevBuildAndLockSpeedAndModifiersAcrossMilestones() {
        // Release build (devUnlockAll = false): all dev controls are strict no-ops
        val releaseEngine = FlappyGameEngine(devUnlockAll = false, random = Random(401))
        releaseEngine.startGame(withInitialFlap = false)
        releaseEngine.devSetSpeed(2.5f, lock = true)
        releaseEngine.devSetModifier(GameModifier.GHOST_PIPES, lock = true)
        releaseEngine.devJumpBiome(3)
        assertEquals(1.0f, releaseEngine.speedMultiplier, 0.001f)
        assertFalse(releaseEngine.devSpeedLocked)
        assertEquals(GameModifier.NONE, releaseEngine.activeModifier)
        assertFalse(releaseEngine.devModifierLocked)
        assertEquals(0, releaseEngine.currentBiomeIndex)

        // Dev build (devUnlockAll = true): speed, mode lock, OFF lock, and biome jump work cleanly
        val devEvents = mutableListOf<GameEvent>()
        val devEngine = FlappyGameEngine(devUnlockAll = true, random = Random(402)) { devEvents += it }
        devEngine.startGame(withInitialFlap = false)

        // Lock speed at 2.2x and lock modifier to NONE past pipe 15
        devEngine.devSetSpeed(2.2f, lock = true)
        devEngine.devSetModifier(GameModifier.NONE, lock = true)
        assertEquals(2.2f, devEngine.speedMultiplier, 0.001f)
        assertTrue(devEngine.devSpeedLocked)
        assertTrue(devEngine.devModifierLocked)
        assertEquals(GameModifier.NONE, devEngine.activeModifier)

        autopilotToPipes(devEngine, 16)
        assertEquals(2.2f, devEngine.speedMultiplier, 0.001f)
        assertEquals(GameModifier.NONE, devEngine.activeModifier)
        assertFalse(devEngine.isWarningActive)

        // Lock GHOST_PIPES immediately and verify it stays active past pipe 30
        devEngine.devSetModifier(GameModifier.GHOST_PIPES, lock = true)
        assertEquals(GameModifier.GHOST_PIPES, devEngine.activeModifier)
        assertTrue(devEngine.devModifierLocked)
        autopilotToPipes(devEngine, 32)
        assertEquals(GameModifier.GHOST_PIPES, devEngine.activeModifier)
        assertFalse(devEngine.isWarningActive)

        // Biome jump updates index & emits BiomeChanged
        val beforeBiome = devEngine.currentBiomeIndex
        devEvents.clear()
        devEngine.devJumpBiome(2)
        assertEquals((beforeBiome + 2).coerceAtMost(FlappyGameEngine.MAX_BIOME_INDEX), devEngine.currentBiomeIndex)
        assertTrue(devEvents.contains(GameEvent.BiomeChanged(devEngine.currentBiomeIndex)))

        // Starting a fresh run resets dev locks cleanly
        devEngine.startGame(withInitialFlap = false)
        assertFalse(devEngine.devSpeedLocked)
        assertFalse(devEngine.devModifierLocked)
        assertEquals(1.0f, devEngine.speedMultiplier, 0.001f)
        assertEquals(GameModifier.NONE, devEngine.activeModifier)
    }

    @Test
    fun biomeRenderBlendAdvancesCleanlyAtFullAlphaWithoutSnappingBack() {
        val start = FlappyGameEngine.resolveBiomeRenderBlend(0, 1, 0.0f)
        assertEquals(0, start.primaryBiomeIndex)
        assertFalse(start.isBlending)

        val mid = FlappyGameEngine.resolveBiomeRenderBlend(0, 1, 0.5f)
        assertEquals(0, mid.primaryBiomeIndex)
        assertEquals(1, mid.secondaryBiomeIndex)
        assertTrue(mid.blendAlpha in 126..129)
        assertTrue(mid.isBlending)

        // Exact flicker window where rawAlpha rounded to 255 while rawCurrentIndex was still 0
        val nearEnd = FlappyGameEngine.resolveBiomeRenderBlend(0, 1, 0.9985f, snapForLowQuality = false)
        assertEquals(1, nearEnd.primaryBiomeIndex)
        assertFalse(nearEnd.isBlending)

        val lowSnapEnd = FlappyGameEngine.resolveBiomeRenderBlend(0, 1, 0.95f, snapForLowQuality = true)
        assertEquals(1, lowSnapEnd.primaryBiomeIndex)
        assertFalse(lowSnapEnd.isBlending)

        val locked = FlappyGameEngine.resolveBiomeRenderBlend(25, 25, 0.0f)
        assertEquals(25, locked.primaryBiomeIndex)
        assertFalse(locked.isBlending)
    }
}
