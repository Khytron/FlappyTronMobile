package com.khytron.flappytron.data

import android.content.Context
import androidx.core.content.edit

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

    companion object {
        private const val PREFS_NAME = "flappytron_prefs"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_VOLUME_STATE = "volume_state"
        const val DEFAULT_VOLUME_STATE = 3 // High (1.0f), matching volumeScript.cs
    }
}
