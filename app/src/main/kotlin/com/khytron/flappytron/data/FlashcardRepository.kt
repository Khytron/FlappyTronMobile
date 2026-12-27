package com.khytron.flappytron.data

import com.khytron.flappytron.game.QuizQuestion
import com.khytron.flappytron.game.QuizRepository
import java.util.UUID

interface FlashcardStore {
    var customDecksSerialized: String
    var activeDeckId: String
}

class GamePreferencesFlashcardStore(
    private val preferences: GamePreferences,
) : FlashcardStore {
    override var customDecksSerialized: String
        get() = preferences.customFlashcardsJson
        set(value) {
            preferences.customFlashcardsJson = value
        }

    override var activeDeckId: String
        get() = preferences.activeFlashcardDeckId
        set(value) {
            preferences.activeFlashcardDeckId = value
        }
}

data class FlashcardDeck(
    val id: String,
    val title: String,
    val questions: List<QuizQuestion>,
    val isDefault: Boolean = false,
)

/**
 * Pure-Kotlin repository managing the built-in 400-question default deck plus up to 10
 * user-created custom flashcard decks with optional hints. Uses escape-safe pure-Kotlin
 * JSON encoding/decoding so JVM unit tests run cleanly without Robolectric/Android mocks.
 */
class FlashcardRepository(
    private val store: FlashcardStore,
) {
    private val customDecks = mutableListOf<FlashcardDeck>()

    init {
        customDecks.addAll(decodeDecks(store.customDecksSerialized))
    }

    fun getDefaultDeck(): FlashcardDeck = FlashcardDeck(
        id = DEFAULT_DECK_ID,
        title = DEFAULT_DECK_TITLE,
        questions = QuizRepository.questions,
        isDefault = true,
    )

    fun getCustomDecks(): List<FlashcardDeck> = customDecks.toList()

    fun getAllDecks(): List<FlashcardDeck> = listOf(getDefaultDeck()) + customDecks

    fun getActiveDeckId(): String {
        val storedId = store.activeDeckId
        if (storedId == DEFAULT_DECK_ID) return DEFAULT_DECK_ID
        val custom = customDecks.firstOrNull { it.id == storedId }
        return if (custom != null && custom.questions.isNotEmpty()) {
            custom.id
        } else {
            DEFAULT_DECK_ID
        }
    }

    fun getActiveDeck(): FlashcardDeck {
        val activeId = getActiveDeckId()
        return if (activeId == DEFAULT_DECK_ID) {
            getDefaultDeck()
        } else {
            customDecks.firstOrNull { it.id == activeId } ?: getDefaultDeck()
        }
    }

    fun getActiveQuestions(): List<QuizQuestion> {
        val active = getActiveDeck()
        return active.questions.ifEmpty { QuizRepository.questions }
    }

    fun setActiveDeck(deckId: String): Boolean {
        if (deckId == DEFAULT_DECK_ID) {
            store.activeDeckId = DEFAULT_DECK_ID
            return true
        }
        val deck = customDecks.firstOrNull { it.id == deckId } ?: return false
        if (deck.questions.isEmpty()) return false
        store.activeDeckId = deck.id
        return true
    }

    fun createDeck(rawTitle: String): Result<FlashcardDeck> {
        val title = sanitizeTitle(rawTitle)
        if (title.isEmpty()) {
            return Result.failure(IllegalArgumentException("Deck name cannot be empty."))
        }
        if (customDecks.size >= MAX_CUSTOM_DECKS) {
            return Result.failure(IllegalArgumentException("Maximum of $MAX_CUSTOM_DECKS custom decks reached."))
        }
        val deck = FlashcardDeck(
            id = "custom_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            title = title,
            questions = emptyList(),
            isDefault = false,
        )
        customDecks.add(deck)
        persist()
        return Result.success(deck)
    }

    fun renameDeck(deckId: String, rawTitle: String): Result<FlashcardDeck> {
        if (deckId == DEFAULT_DECK_ID) {
            return Result.failure(IllegalArgumentException("The default deck cannot be renamed."))
        }
        val title = sanitizeTitle(rawTitle)
        if (title.isEmpty()) {
            return Result.failure(IllegalArgumentException("Deck name cannot be empty."))
        }
        val index = customDecks.indexOfFirst { it.id == deckId }
        if (index < 0) {
            return Result.failure(IllegalArgumentException("Deck not found."))
        }
        val updated = customDecks[index].copy(title = title)
        customDecks[index] = updated
        persist()
        return Result.success(updated)
    }

    fun deleteDeck(deckId: String): Boolean {
        if (deckId == DEFAULT_DECK_ID) return false
        val removed = customDecks.removeAll { it.id == deckId }
        if (!removed) return false
        if (store.activeDeckId == deckId) {
            store.activeDeckId = DEFAULT_DECK_ID
        }
        persist()
        return true
    }

    fun addQuestion(
        deckId: String,
        rawPrompt: String,
        rawAnswers: String,
        rawHint: String,
    ): Result<FlashcardDeck> {
        if (deckId == DEFAULT_DECK_ID) {
            return Result.failure(IllegalArgumentException("The default deck cannot be edited."))
        }
        val index = customDecks.indexOfFirst { it.id == deckId }
        if (index < 0) {
            return Result.failure(IllegalArgumentException("Deck not found."))
        }
        val questionResult = validateQuestion(rawPrompt, rawAnswers, rawHint)
        val question = questionResult.getOrElse { return Result.failure(it) }
        val updatedQuestions = customDecks[index].questions + question
        val updated = customDecks[index].copy(questions = updatedQuestions)
        customDecks[index] = updated
        persist()
        return Result.success(updated)
    }

    fun updateQuestion(
        deckId: String,
        questionIndex: Int,
        rawPrompt: String,
        rawAnswers: String,
        rawHint: String,
    ): Result<FlashcardDeck> {
        if (deckId == DEFAULT_DECK_ID) {
            return Result.failure(IllegalArgumentException("The default deck cannot be edited."))
        }
        val index = customDecks.indexOfFirst { it.id == deckId }
        if (index < 0) {
            return Result.failure(IllegalArgumentException("Deck not found."))
        }
        val currentQuestions = customDecks[index].questions
        if (questionIndex !in currentQuestions.indices) {
            return Result.failure(IllegalArgumentException("Question not found."))
        }
        val questionResult = validateQuestion(rawPrompt, rawAnswers, rawHint)
        val question = questionResult.getOrElse { return Result.failure(it) }
        val mutable = currentQuestions.toMutableList()
        mutable[questionIndex] = question
        val updated = customDecks[index].copy(questions = mutable)
        customDecks[index] = updated
        persist()
        return Result.success(updated)
    }

    fun deleteQuestion(deckId: String, questionIndex: Int): Result<FlashcardDeck> {
        if (deckId == DEFAULT_DECK_ID) {
            return Result.failure(IllegalArgumentException("The default deck cannot be edited."))
        }
        val index = customDecks.indexOfFirst { it.id == deckId }
        if (index < 0) {
            return Result.failure(IllegalArgumentException("Deck not found."))
        }
        val currentQuestions = customDecks[index].questions
        if (questionIndex !in currentQuestions.indices) {
            return Result.failure(IllegalArgumentException("Question not found."))
        }
        val mutable = currentQuestions.toMutableList()
        mutable.removeAt(questionIndex)
        val updated = customDecks[index].copy(questions = mutable)
        customDecks[index] = updated
        if (mutable.isEmpty() && store.activeDeckId == deckId) {
            store.activeDeckId = DEFAULT_DECK_ID
        }
        persist()
        return Result.success(updated)
    }

    private fun validateQuestion(
        rawPrompt: String,
        rawAnswers: String,
        rawHint: String,
    ): Result<QuizQuestion> {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty()) {
            return Result.failure(IllegalArgumentException("Question cannot be empty."))
        }
        val answers = parseAcceptedAnswers(rawAnswers)
        if (answers.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter at least one answer."))
        }
        return Result.success(
            QuizQuestion(
                prompt = prompt,
                acceptedAnswers = answers,
                hint = rawHint.trim(),
            )
        )
    }

    private fun persist() {
        store.customDecksSerialized = encodeDecks(customDecks)
    }

    companion object {
        const val DEFAULT_DECK_ID = GamePreferences.DEFAULT_FLASHCARD_DECK_ID
        const val DEFAULT_DECK_TITLE = "Default Science & CS"
        const val MAX_CUSTOM_DECKS = 10
        const val MAX_DECK_TITLE_LENGTH = 24

        fun sanitizeTitle(rawTitle: String): String =
            rawTitle.trim().replace("\n", " ").replace("\r", " ").take(MAX_DECK_TITLE_LENGTH).trim()

        fun parseAcceptedAnswers(rawAnswers: String): List<String> {
            val seen = mutableSetOf<String>()
            val result = mutableListOf<String>()
            for (part in rawAnswers.split(',')) {
                val clean = part.trim()
                if (clean.isNotEmpty() && seen.add(clean.lowercase())) {
                    result.add(clean)
                }
            }
            return result
        }

        private fun escapeJson(value: String): String = buildString(value.length + 8) {
            for (ch in value) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> {
                        if (ch < ' ') {
                            append("\\u")
                            append(ch.code.toString(16).padStart(4, '0'))
                        } else {
                            append(ch)
                        }
                    }
                }
            }
        }

        internal fun encodeDecks(decks: List<FlashcardDeck>): String = buildString {
            append('[')
            decks.forEachIndexed { dIdx, deck ->
                if (dIdx > 0) append(',')
                append("{\"id\":\"")
                append(escapeJson(deck.id))
                append("\",\"title\":\"")
                append(escapeJson(deck.title))
                append("\",\"questions\":[")
                deck.questions.forEachIndexed { qIdx, q ->
                    if (qIdx > 0) append(',')
                    append("{\"prompt\":\"")
                    append(escapeJson(q.prompt))
                    append("\",\"answers\":[")
                    q.acceptedAnswers.forEachIndexed { aIdx, ans ->
                        if (aIdx > 0) append(',')
                        append('"')
                        append(escapeJson(ans))
                        append('"')
                    }
                    append("],\"hint\":\"")
                    append(escapeJson(q.hint))
                    append("\"}")
                }
                append("]}")
            }
            append(']')
        }

        internal fun decodeDecks(json: String): List<FlashcardDeck> {
            if (json.isBlank()) return emptyList()
            return try {
                val parsed = MiniJsonParser(json).parseValue()
                val deckList = parsed as? List<*> ?: return emptyList()
                deckList.mapNotNull { rawDeck ->
                    val map = rawDeck as? Map<*, *> ?: return@mapNotNull null
                    val id = (map["id"] as? String)?.trim().orEmpty()
                    val title = sanitizeTitle(map["title"] as? String ?: "")
                    if (id.isEmpty() || id == DEFAULT_DECK_ID || title.isEmpty()) return@mapNotNull null
                    val rawQuestions = map["questions"] as? List<*> ?: emptyList<Any>()
                    val questions = rawQuestions.mapNotNull { rawQ ->
                        val qMap = rawQ as? Map<*, *> ?: return@mapNotNull null
                        val prompt = (qMap["prompt"] as? String)?.trim().orEmpty()
                        val rawAnswers = qMap["answers"] as? List<*> ?: emptyList<Any>()
                        val answers = rawAnswers.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        val hint = (qMap["hint"] as? String)?.trim().orEmpty()
                        if (prompt.isEmpty() || answers.isEmpty()) return@mapNotNull null
                        QuizQuestion(
                            prompt = prompt,
                            acceptedAnswers = answers,
                            hint = hint,
                        )
                    }
                    FlashcardDeck(
                        id = id,
                        title = title,
                        questions = questions,
                        isDefault = false,
                    )
                }.take(MAX_CUSTOM_DECKS)
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    private class MiniJsonParser(private val src: String) {
        private var pos = 0

        fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= src.length) throw IllegalArgumentException("Unexpected end of JSON")
            return when (src[pos]) {
                '[' -> parseArray()
                '{' -> parseObject()
                '"' -> parseString()
                't' -> parseLiteral("true", true)
                'f' -> parseLiteral("false", false)
                'n' -> parseLiteral("null", null)
                else -> throw IllegalArgumentException("Unexpected character '${src[pos]}' at $pos")
            }
        }

        private fun parseArray(): List<Any?> {
            expect('[')
            skipWhitespace()
            val list = mutableListOf<Any?>()
            if (peek() == ']') {
                pos++
                return list
            }
            while (true) {
                list.add(parseValue())
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> throw IllegalArgumentException("Expected ',' or ']' at $pos")
                }
            }
        }

        private fun parseObject(): Map<String, Any?> {
            expect('{')
            skipWhitespace()
            val map = mutableMapOf<String, Any?>()
            if (peek() == '}') {
                pos++
                return map
            }
            while (true) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                when (peek()) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> throw IllegalArgumentException("Expected ',' or '}' at $pos")
                }
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < src.length) {
                val ch = src[pos++]
                if (ch == '"') return sb.toString()
                if (ch == '\\') {
                    if (pos >= src.length) throw IllegalArgumentException("Unterminated escape at $pos")
                    when (val esc = src[pos++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (pos + 4 > src.length) throw IllegalArgumentException("Invalid unicode escape at $pos")
                            val hex = src.substring(pos, pos + 4)
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> throw IllegalArgumentException("Unknown escape '\\$esc' at $pos")
                    }
                } else {
                    sb.append(ch)
                }
            }
            throw IllegalArgumentException("Unterminated string")
        }

        private fun parseLiteral(expected: String, value: Any?): Any? {
            if (src.startsWith(expected, pos)) {
                pos += expected.length
                return value
            }
            throw IllegalArgumentException("Expected '$expected' at $pos")
        }

        private fun skipWhitespace() {
            while (pos < src.length && src[pos].isWhitespace()) {
                pos++
            }
        }

        private fun expect(ch: Char) {
            if (pos >= src.length || src[pos] != ch) {
                throw IllegalArgumentException("Expected '$ch' at $pos")
            }
            pos++
        }

        private fun peek(): Char? = if (pos < src.length) src[pos] else null
    }
}
