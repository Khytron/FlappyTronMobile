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
}
