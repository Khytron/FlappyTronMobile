package com.khytron.flappytron.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizRepositoryTest {

    @Test
    fun hasOneHundredScienceQuestions() {
        assertEquals(100, QuizRepository.questions.size)
        assertTrue(QuizRepository.questions.all { it.prompt.isNotBlank() && it.acceptedAnswers.isNotEmpty() })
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
