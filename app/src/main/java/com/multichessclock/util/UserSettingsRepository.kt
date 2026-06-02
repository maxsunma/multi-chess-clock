package com.multichessclock.util

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.multichessclock.viewmodel.GamePreferences

class UserSettingsRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(savedState: SavedStateHandle? = null): GamePreferences {
        if (!prefs.contains(KEY_SWITCH_SOUND)) {
            migrateFromSavedState(savedState)
        }
        return GamePreferences(
            switchSoundOn = prefs.getBoolean(KEY_SWITCH_SOUND, true),
            countdownSoundOn = prefs.getBoolean(KEY_COUNTDOWN_SOUND, true),
            vibrateOn = prefs.getBoolean(KEY_VIBRATE, true),
            lowTimeThresholdMs = prefs.getLong(KEY_LOW_THRESHOLD_MS, 10_000L),
        )
    }

    fun save(settings: GamePreferences) {
        prefs.edit()
            .putBoolean(KEY_SWITCH_SOUND, settings.switchSoundOn)
            .putBoolean(KEY_COUNTDOWN_SOUND, settings.countdownSoundOn)
            .putBoolean(KEY_VIBRATE, settings.vibrateOn)
            .putLong(KEY_LOW_THRESHOLD_MS, settings.lowTimeThresholdMs)
            .apply()
    }

    private fun migrateFromSavedState(savedState: SavedStateHandle?) {
        val legacySound = savedState?.get<Boolean>(LEGACY_KEY_SOUND)
        val legacyVibrate = savedState?.get<Boolean>(LEGACY_KEY_VIBRATE)
        val legacyThreshold = savedState?.get<Long>(LEGACY_KEY_LOW_THRESHOLD)
        prefs.edit()
            .putBoolean(KEY_SWITCH_SOUND, legacySound ?: true)
            .putBoolean(KEY_COUNTDOWN_SOUND, legacySound ?: true)
            .putBoolean(KEY_VIBRATE, legacyVibrate ?: true)
            .putLong(KEY_LOW_THRESHOLD_MS, legacyThreshold ?: 10_000L)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "user_settings"
        private const val KEY_SWITCH_SOUND = "switch_sound_on"
        private const val KEY_COUNTDOWN_SOUND = "countdown_sound_on"
        private const val KEY_VIBRATE = "vibrate_on"
        private const val KEY_LOW_THRESHOLD_MS = "low_time_threshold_ms"
        private const val LEGACY_KEY_SOUND = "sound_on"
        private const val LEGACY_KEY_VIBRATE = "vibrate_on"
        private const val LEGACY_KEY_LOW_THRESHOLD = "low_threshold"
    }
}
