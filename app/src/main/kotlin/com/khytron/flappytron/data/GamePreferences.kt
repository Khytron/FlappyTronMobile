package com.khytron.flappytron.data

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import androidx.core.content.edit
import java.security.MessageDigest
import java.util.UUID

class GamePreferences(
    context: Context,
    prefsName: String = PREFS_NAME,
) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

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

    /**
     * Reinstall-persistent, privacy-hashed player ID derived from app-scoped ANDROID_ID.
     * On Android 8.0+ (API 26+), ANDROID_ID is unique per (signing key, device, user) and
     * survives uninstall/reinstall so players can't spam duplicate leaderboard entries.
     * Falls back to a persisted random UUID if ANDROID_ID is unavailable.
     */
    val playerId: String
        @SuppressLint("HardwareIds")
        get() {
            val stableDeviceId = runCatching {
                val rawAndroidId = Settings.Secure.getString(
                    appContext.contentResolver,
                    Settings.Secure.ANDROID_ID,
                )
                if (!rawAndroidId.isNullOrBlank() && rawAndroidId != LEGACY_EMULATOR_ANDROID_ID) {
                    sha256Hex("flappytron_player_v1:$rawAndroidId").take(32)
                } else {
                    null
                }
            }.getOrNull()

            if (stableDeviceId != null) {
                val saved = prefs.getString(KEY_PLAYER_ID, null)
                if (saved != stableDeviceId) {
                    prefs.edit { putString(KEY_PLAYER_ID, stableDeviceId) }
                }
                return stableDeviceId
            }

            val existing = prefs.getString(KEY_PLAYER_ID, null)
            if (!existing.isNullOrBlank()) return existing
            val generated = UUID.randomUUID().toString().replace("-", "")
            prefs.edit { putString(KEY_PLAYER_ID, generated) }
            return generated
        }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) {
            sb.append(HEX_CHARS[(b.toInt() shr 4) and 0xF])
            sb.append(HEX_CHARS[b.toInt() and 0xF])
        }
        return sb.toString()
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

    var eligibleNormalHighScore: Int
        get() = prefs.getInt(KEY_ELIGIBLE_NORMAL_HIGH_SCORE, 0)
        set(value) {
            prefs.edit { putInt(KEY_ELIGIBLE_NORMAL_HIGH_SCORE, value) }
        }

    var eligibleHardHighScore: Int
        get() = prefs.getInt(KEY_ELIGIBLE_HARD_HIGH_SCORE, 0)
        set(value) {
            prefs.edit { putInt(KEY_ELIGIBLE_HARD_HIGH_SCORE, value) }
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

    var selectedBirdSkinId: String
        get() = prefs.getString(KEY_SELECTED_BIRD_SKIN, BirdSkinCatalog.DEFAULT_SKIN_ID)
            ?: BirdSkinCatalog.DEFAULT_SKIN_ID
        set(value) {
            prefs.edit { putString(KEY_SELECTED_BIRD_SKIN, value) }
        }

    var hatchedSkinIds: Set<String>
        get() {
            val raw = prefs.getString(KEY_HATCHED_SKIN_IDS, BirdSkinCatalog.DEFAULT_SKIN_ID).orEmpty()
            val parsed = raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
            parsed.add(BirdSkinCatalog.DEFAULT_SKIN_ID)
            return parsed
        }
        set(value) {
            val normalized = (value + BirdSkinCatalog.DEFAULT_SKIN_ID)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSortedSet()
            prefs.edit { putString(KEY_HATCHED_SKIN_IDS, normalized.joinToString(",")) }
        }

    var uiThemeId: String
        get() = prefs.getString(KEY_UI_THEME, DEFAULT_UI_THEME) ?: DEFAULT_UI_THEME
        set(value) {
            prefs.edit { putString(KEY_UI_THEME, value) }
        }

    var mirrorModeEnabled: Boolean
        get() = prefs.getBoolean(KEY_MIRROR_MODE, false)
        set(value) {
            prefs.edit { putBoolean(KEY_MIRROR_MODE, value) }
        }

    var graphicsQualityId: String
        get() = prefs.getString(KEY_GRAPHICS_QUALITY, DEFAULT_GRAPHICS_QUALITY) ?: DEFAULT_GRAPHICS_QUALITY
        set(value) {
            prefs.edit { putString(KEY_GRAPHICS_QUALITY, value) }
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
        private const val KEY_ELIGIBLE_NORMAL_HIGH_SCORE = "eligible_normal_high_score"
        private const val KEY_ELIGIBLE_HARD_HIGH_SCORE = "eligible_hard_high_score"
        private const val KEY_LOCAL_HARD_LEADERBOARD = "local_hard_leaderboard_json"
        private const val KEY_HARD_MODE = "hard_mode_enabled"
        private const val KEY_SELECTED_BIRD_SKIN = "selected_bird_skin_id"
        private const val KEY_HATCHED_SKIN_IDS = "hatched_skin_ids"
        private const val KEY_UI_THEME = "ui_theme"
        private const val KEY_MIRROR_MODE = "mirror_mode_enabled"
        private const val KEY_GRAPHICS_QUALITY = "graphics_quality"
        const val DEFAULT_UI_THEME = "classic"
        const val DEFAULT_GRAPHICS_QUALITY = "normal"
        private const val LEGACY_EMULATOR_ANDROID_ID = "9774d56d682e549c"
        private const val HEX_CHARS = "0123456789abcdef"
        const val DEFAULT_FLASHCARD_DECK_ID = "default_science"
        const val DEFAULT_VOLUME_STATE = 3 // High (1.0f)
    }
}
