package com.khytron.flappytron.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizRepositoryTest {

    @Test
    fun hasFourHundredScienceQuestionsWithNonSpoilerHints() {
        assertEquals(400, QuizRepository.questions.size)
        for (q in QuizRepository.questions) {
            assertTrue("Blank prompt", q.prompt.isNotBlank())
            assertTrue("No accepted answers for ${q.prompt}", q.acceptedAnswers.isNotEmpty())
            assertTrue("Blank hint for ${q.prompt}", q.hint.isNotBlank())

            // Verify hint does not directly contain the primary answer as a standalone word
            val primary = q.primaryAnswer.trim()
            if (primary.length >= 3) {
                val pattern = Regex("\\b${Regex.escape(primary)}\\b", RegexOption.IGNORE_CASE)
                assertFalse(
                    "Hint for '${q.prompt}' directly contains primary answer '$primary': ${q.hint}",
                    pattern.containsMatchIn(q.hint),
                )
            }
        }
    }

    @Test
    fun acceptsCaseInsensitiveAndTrimmedMultipleAnswers() {
        val galaxyQuestion = QuizRepository.questions.first { it.prompt.contains("our galaxy") }
        assertTrue(QuizRepository.isAnswerCorrect("milky way", galaxyQuestion))
        assertTrue(QuizRepository.isAnswerCorrect("  MILKY WAY GALAXY  ", galaxyQuestion))
        assertFalse(QuizRepository.isAnswerCorrect("Andromeda", galaxyQuestion))
        assertFalse(QuizRepository.isAnswerCorrect("   ", galaxyQuestion))
    }

    @Test
    fun acceptsOriginalDeveloperNamesAndCheatCode() {
        val devQuestion = QuizRepository.questions.first { it.prompt.contains("developers of this game") }
        assertTrue(QuizRepository.isAnswerCorrect("Khytron", devQuestion))
        assertTrue(QuizRepository.isAnswerCorrect("ikhmal", devQuestion))
        assertTrue(QuizRepository.isAnswerCorrect("Kas", devQuestion))
        assertTrue(QuizRepository.isAnswerCorrect("yaya", QuizRepository.questions.first()))
        assertTrue(QuizRepository.isCheatAnswer("yaya"))
        assertTrue(QuizRepository.isCheatAnswer("  YaYa "))
        assertFalse(QuizRepository.isCheatAnswer("Khytron"))
    }

    @Test
    fun nextQuestionDoesNotRepeatImmediately() {
        val rng = Random(42)
        var prev = QuizRepository.nextQuestion(null, rng)
        repeat(100) {
            val next = QuizRepository.nextQuestion(prev, rng)
            assertNotEquals(prev.primaryAnswer.lowercase(), next.primaryAnswer.lowercase())
            prev = next
        }
    }

    @Test
    fun acceptsVoyagerAndLogicalVariationsAcrossQuestions() {
        val voyagerQ = QuizRepository.questions.first { it.prompt.contains("farthest human-made spacecraft") }
        assertTrue(QuizRepository.isAnswerCorrect("Voyager 1", voyagerQ))
        assertTrue(QuizRepository.isAnswerCorrect("Voyager", voyagerQ))
        assertTrue(QuizRepository.isAnswerCorrect("NASA Voyager 1", voyagerQ))
        assertTrue(QuizRepository.isAnswerCorrect("NASA Voyager", voyagerQ))
        assertTrue(QuizRepository.isAnswerCorrect("nasa voyager one", voyagerQ))
        assertTrue(QuizRepository.isAnswerCorrect("Voyager I", voyagerQ))
        assertTrue(QuizRepository.isAnswerCorrect("the NASA Voyager 1 probe", voyagerQ))
        assertFalse(QuizRepository.isAnswerCorrect("not Voyager 1", voyagerQ))
        assertFalse(QuizRepository.isAnswerCorrect("Mars Venus Earth Jupiter Voyager 1 Saturn", voyagerQ))

        // Spelling, hyphens, diacritics, punctuation, articles, plurals, qualifiers
        val jamesWebbQ = QuizRepository.questions.first { it.prompt.contains("Christmas Day 2021") }
        assertTrue(QuizRepository.isAnswerCorrect("NASA James Webb", jamesWebbQ))
        assertTrue(QuizRepository.isAnswerCorrect("NASA JWST", jamesWebbQ))

        val dinoQ = QuizRepository.questions.first { it.prompt.contains("dinosaur game built into Google Chrome") }
        assertTrue(QuizRepository.isAnswerCorrect("Google Chrome Dino", dinoQ))
        assertTrue(QuizRepository.isAnswerCorrect("t-rex runner", dinoQ))

        val pacmanQ = QuizRepository.questions.first { it.prompt.contains("missing slice from a pizza") }
        assertTrue(QuizRepository.isAnswerCorrect("pacman", pacmanQ))
        assertTrue(QuizRepository.isAnswerCorrect("pac man", pacmanQ))

        val elNinoQ = QuizRepository.questions.first { it.prompt.contains("warm-water weather pattern") }
        assertTrue(QuizRepository.isAnswerCorrect("el niño", elNinoQ))
        assertTrue(QuizRepository.isAnswerCorrect("el nino", elNinoQ))

        val mobiusQ = QuizRepository.questions.first { it.prompt.contains("one-sided twisted paper loop") }
        assertTrue(QuizRepository.isAnswerCorrect("möbius strip", mobiusQ))
        assertTrue(QuizRepository.isAnswerCorrect("moebius strip", mobiusQ))

        val epicenterQ = QuizRepository.questions.first { it.prompt.contains("directly above where an earthquake starts") }
        assertTrue(QuizRepository.isAnswerCorrect("epicentre", epicenterQ))
        assertTrue(QuizRepository.isAnswerCorrect("epicenter", epicenterQ))

        val sulfurQ = QuizRepository.questions.first { it.prompt.contains("rotten eggs") }
        assertTrue(QuizRepository.isAnswerCorrect("hydrogen sulphide", sulfurQ))

        val boilingQ = QuizRepository.questions.first { it.prompt.contains("boiling point of water at sea level") }
        assertTrue(QuizRepository.isAnswerCorrect("100°C", boilingQ))
        assertTrue(QuizRepository.isAnswerCorrect("one hundred degrees celsius", boilingQ))

        val ctrlZQ = QuizRepository.questions.first { it.prompt.contains("instantly undoes") }
        assertTrue(QuizRepository.isAnswerCorrect("Ctrl+Z", ctrlZQ))
        assertTrue(QuizRepository.isAnswerCorrect("ctrl - z", ctrlZQ))

        val saturnQ = QuizRepository.questions.first { it.prompt.contains("most famous ring system") }
        assertTrue(QuizRepository.isAnswerCorrect("the planet saturn", saturnQ))
        assertTrue(QuizRepository.isAnswerCorrect("saturn", saturnQ))
    }

    @Test
    fun rejectsUnrelatedWordsAndShortSymbolCollisions() {
        val hydrogenQ = QuizRepository.questions.first { it.prompt.contains("lightest and most abundant") }
        assertFalse(QuizRepository.isAnswerCorrect("home", hydrogenQ))
        assertFalse(QuizRepository.isAnswerCorrect("hello", hydrogenQ))
        assertTrue(QuizRepository.isAnswerCorrect("H", hydrogenQ))

        val oxygenSymQ = QuizRepository.questions.first { it.prompt.contains("chemical symbol for oxygen") }
        assertFalse(QuizRepository.isAnswerCorrect("orange", oxygenSymQ))
        assertTrue(QuizRepository.isAnswerCorrect("O", oxygenSymQ))

        val ironSymQ = QuizRepository.questions.first { it.prompt.contains("chemical symbol for iron") }
        assertFalse(QuizRepository.isAnswerCorrect("feel", ironSymQ))
        assertTrue(QuizRepository.isAnswerCorrect("Fe", ironSymQ))

        val planetsQ = QuizRepository.questions.first { it.prompt.contains("How many planets are in our solar system") }
        assertFalse(QuizRepository.isAnswerCorrect("80", planetsQ))
        assertTrue(QuizRepository.isAnswerCorrect("eight", planetsQ))
    }
}
