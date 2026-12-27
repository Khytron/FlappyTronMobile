package com.khytron.flappytron.data

import android.content.Context
import androidx.core.content.edit
import java.util.UUID

class GamePreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var highScore: Int
        get() = prefs.getInt(KEY_HIGH_SCORE, 0)
        set(value) {
            prefs.edit { putInt(KEY_HIGH_SCORE, value) }
        }

    var volumeStateIndex: Int
        get() = prefs.getInt(KEY_VOLUME_STATE, DEFAULT_VOLUME_STATE).coerceIn(0, 3)
        set(value) {
            prefs.edit { putInt(KEY_VOLUME_STATE, value.coerceIn(0, 3)) }
        }

    var musicVolumeStateIndex: Int
        get() = prefs.getInt(KEY_MUSIC_VOLUME_STATE, DEFAULT_VOLUME_STATE).coerceIn(0, 3)
        set(value) {
            prefs.edit { putInt(KEY_MUSIC_VOLUME_STATE, value.coerceIn(0, 3)) }
        }

    /** Stable unique ID per install so re-uploading a PB replaces the player's previous entry. */
    val playerId: String
        get() {
            val existing = prefs.getString(KEY_PLAYER_ID, null)
            if (!existing.isNullOrBlank()) return existing
            val generated = UUID.randomUUID().toString().replace("-", "")
            prefs.edit { putString(KEY_PLAYER_ID, generated) }
            return generated
        }

    var playerName: String
        get() = prefs.getString(KEY_PLAYER_NAME, "") ?: ""
        set(value) {
            prefs.edit { putString(KEY_PLAYER_NAME, value) }
        }

    var localLeaderboardJson: String
        get() = prefs.getString(KEY_LOCAL_LEADERBOARD, "{}") ?: "{}"
        set(value) {
            prefs.edit { putString(KEY_LOCAL_LEADERBOARD, value) }
        }

    var customFlashcardsJson: String
        get() = prefs.getString(KEY_CUSTOM_FLASHCARDS, "") ?: ""
        set(value) {
            prefs.edit { putString(KEY_CUSTOM_FLASHCARDS, value) }
        }

    var activeFlashcardDeckId: String
        get() = prefs.getString(KEY_ACTIVE_FLASHCARD_DECK_ID, DEFAULT_FLASHCARD_DECK_ID) ?: DEFAULT_FLASHCARD_DECK_ID
        set(value) {
            prefs.edit { putString(KEY_ACTIVE_FLASHCARD_DECK_ID, value) }
        }

    var lastUploadedLeaderboardScore: Int
        get() = prefs.getInt(KEY_LAST_UPLOADED_LB_SCORE, 0)
        set(value) {
            prefs.edit { putInt(KEY_LAST_UPLOADED_LB_SCORE, value) }
        }

    var hardHighScore: Int
        get() = prefs.getInt(KEY_HARD_HIGH_SCORE, 0)
        set(value) {
            prefs.edit { putInt(KEY_HARD_HIGH_SCORE, value) }
        }

    var lastUploadedHardLeaderboardScore: Int
        get() = prefs.getInt(KEY_LAST_UPLOADED_HARD_LB_SCORE, 0)
        set(value) {
            prefs.edit { putInt(KEY_LAST_UPLOADED_HARD_LB_SCORE, value) }
        }

    var localHardLeaderboardJson: String
        get() = prefs.getString(KEY_LOCAL_HARD_LEADERBOARD, "{}") ?: "{}"
        set(value) {
            prefs.edit { putString(KEY_LOCAL_HARD_LEADERBOARD, value) }
        }

    var hardModeEnabled: Boolean
        get() = prefs.getBoolean(KEY_HARD_MODE, false)
        set(value) {
            prefs.edit { putBoolean(KEY_HARD_MODE, value) }
        }

    companion object {
        private const val PREFS_NAME = "flappytron_prefs"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_VOLUME_STATE = "volume_state"
        private const val KEY_MUSIC_VOLUME_STATE = "music_volume_state"
        private const val KEY_PLAYER_ID = "player_id"
        private const val KEY_PLAYER_NAME = "player_name"
        private const val KEY_LOCAL_LEADERBOARD = "local_leaderboard_json"
        private const val KEY_CUSTOM_FLASHCARDS = "custom_flashcards_json"
        private const val KEY_ACTIVE_FLASHCARD_DECK_ID = "active_flashcard_deck_id"
        private const val KEY_LAST_UPLOADED_LB_SCORE = "last_uploaded_lb_score"
        private const val KEY_HARD_HIGH_SCORE = "hard_high_score"
        private const val KEY_LAST_UPLOADED_HARD_LB_SCORE = "last_uploaded_hard_lb_score"
        private const val KEY_LOCAL_HARD_LEADERBOARD = "local_hard_leaderboard_json"
        private const val KEY_HARD_MODE = "hard_mode_enabled"
        const val DEFAULT_FLASHCARD_DECK_ID = "default_science"
        const val DEFAULT_VOLUME_STATE = 3 // High (1.0f)
    }
}
