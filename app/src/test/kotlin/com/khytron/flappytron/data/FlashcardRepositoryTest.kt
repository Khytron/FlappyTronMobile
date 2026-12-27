package com.khytron.flappytron.data

import com.khytron.flappytron.game.QuizRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashcardRepositoryTest {

    private class InMemoryFlashcardStore(
        override var customDecksSerialized: String = "",
        override var activeDeckId: String = FlashcardRepository.DEFAULT_DECK_ID,
    ) : FlashcardStore

    @Test
    fun defaultDeckHasFourHundredQuestionsIsActiveAndCannotBeDeleted() {
        val repo = FlashcardRepository(InMemoryFlashcardStore())
        val defaultDeck = repo.getDefaultDeck()

        assertEquals(FlashcardRepository.DEFAULT_DECK_ID, defaultDeck.id)
        assertTrue(defaultDeck.isDefault)
        assertEquals(400, defaultDeck.questions.size)
        assertEquals(QuizRepository.questions.size, repo.getActiveQuestions().size)
        assertEquals(FlashcardRepository.DEFAULT_DECK_ID, repo.getActiveDeckId())
        assertFalse(repo.deleteDeck(FlashcardRepository.DEFAULT_DECK_ID))
    }

    @Test
    fun enforcesMaximumOfTenCustomDecks() {
        val repo = FlashcardRepository(InMemoryFlashcardStore())
        for (i in 1..FlashcardRepository.MAX_CUSTOM_DECKS) {
            val res = repo.createDeck("Deck $i")
            assertTrue("Expected deck $i to succeed", res.isSuccess)
        }
        assertEquals(10, repo.getCustomDecks().size)

        val eleventh = repo.createDeck("Deck 11")
        assertTrue(eleventh.isFailure)
        assertEquals(10, repo.getCustomDecks().size)
    }

    @Test
    fun addUpdateDeleteQuestionsAndHandleOptionalHintsAndMultipleAnswers() {
        val repo = FlashcardRepository(InMemoryFlashcardStore())
        val deck = repo.createDeck("Biology").getOrThrow()

        // Empty deck cannot be activated yet
        assertFalse(repo.setActiveDeck(deck.id))

        // Add question with multiple answers and NO hint (optional)
        val afterAdd = repo.addQuestion(
            deck.id,
            "What is the capital of France?",
            "Paris, paris , City of Light",
            "   ",
        ).getOrThrow()
        assertEquals(1, afterAdd.questions.size)
        assertEquals(listOf("Paris", "City of Light"), afterAdd.questions[0].acceptedAnswers)
        assertEquals("", afterAdd.questions[0].hint)

        // Update with a hint
        val afterUpdate = repo.updateQuestion(
            deck.id,
            0,
            "Capital of France?",
            "Paris",
            "Home of the Eiffel Tower",
        ).getOrThrow()
        assertEquals("Capital of France?", afterUpdate.questions[0].prompt)
        assertEquals("Home of the Eiffel Tower", afterUpdate.questions[0].hint)

        // Can now activate
        assertTrue(repo.setActiveDeck(deck.id))
        assertEquals(deck.id, repo.getActiveDeckId())

        // Deleting the last question resets active deck back to default
        repo.deleteQuestion(deck.id, 0).getOrThrow()
        assertEquals(FlashcardRepository.DEFAULT_DECK_ID, repo.getActiveDeckId())
    }

    @Test
    fun serializationRoundTripPreservesSpecialCharactersEmptyHintsAndActiveDeck() {
        val store = InMemoryFlashcardStore()
        val repo1 = FlashcardRepository(store)
        val deck = repo1.createDeck("Tricky \"Q&A\"").getOrThrow()

        val specialPrompt = "Line 1 \"quoted\"\nLine 2 \\ backslash\tTab?"
        val specialAnswer = "Alpha, Beta"
        val specialHint = "Look closely at \"this\" \\ clue\nSecond line"
        repo1.addQuestion(deck.id, specialPrompt, specialAnswer, specialHint).getOrThrow()
        repo1.addQuestion(deck.id, "Simple question?", "Yes", "").getOrThrow()
        assertTrue(repo1.setActiveDeck(deck.id))

        // Reload fresh repository from same serialized store
        val repo2 = FlashcardRepository(store)
        assertEquals(deck.id, repo2.getActiveDeckId())
        val loaded = repo2.getActiveDeck()
        assertEquals("Tricky \"Q&A\"", loaded.title)
        assertEquals(2, loaded.questions.size)
        assertEquals(specialPrompt, loaded.questions[0].prompt)
        assertEquals(listOf("Alpha", "Beta"), loaded.questions[0].acceptedAnswers)
        assertEquals(specialHint, loaded.questions[0].hint)
        assertEquals("", loaded.questions[1].hint)

        // Deleting active deck resets to default
        assertTrue(repo2.deleteDeck(deck.id))
        assertEquals(FlashcardRepository.DEFAULT_DECK_ID, repo2.getActiveDeckId())
    }

    @Test
    fun exportAndImportDeckCodeRoundTripsLosslesslyAndRejectsInvalidCodes() {
        val repo1 = FlashcardRepository(InMemoryFlashcardStore())
        val deck = repo1.createDeck("Chem Exam").getOrThrow()
        repo1.addQuestion(deck.id, "Symbol for \"gold\"?\nHint: Latin!", "Au, aurum", "Starts with 'A'\\u").getOrThrow()
        repo1.addQuestion(deck.id, "Atomic number of Carbon?", "6", "").getOrThrow()

        val code = repo1.exportDeckCode(deck.id).getOrThrow()
        assertTrue(code.startsWith(FlashcardRepository.SHARE_CODE_PREFIX))

        // Import into a brand-new repository
        val repo2 = FlashcardRepository(InMemoryFlashcardStore())
        val imported = repo2.importDeckCode("  $code\n").getOrThrow()
        assertEquals("Chem Exam", imported.title)
        assertEquals(2, imported.questions.size)
        assertEquals("Symbol for \"gold\"?\nHint: Latin!", imported.questions[0].prompt)
        assertEquals(listOf("Au", "aurum"), imported.questions[0].acceptedAnswers)
        assertEquals("Starts with 'A'\\u", imported.questions[0].hint)
        assertEquals("", imported.questions[1].hint)

        // Invalid & corrupted codes rejected cleanly
        assertTrue(repo2.importDeckCode("INVALID:abc").isFailure)
        assertTrue(repo2.importDeckCode("${FlashcardRepository.SHARE_CODE_PREFIX}not_valid_zlib!!!").isFailure)

        // Cannot export default deck
        assertTrue(repo2.exportDeckCode(FlashcardRepository.DEFAULT_DECK_ID).isFailure)

        // Enforces 10-deck cap on import
        repeat(9) { idx -> repo2.createDeck("Fill $idx").getOrThrow() }
        assertEquals(10, repo2.getCustomDecks().size)
        assertTrue(repo2.importDeckCode(code).isFailure)
    }
}
