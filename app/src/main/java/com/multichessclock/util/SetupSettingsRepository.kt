package com.multichessclock.util

import android.content.Context
import com.multichessclock.clock.TimeConfig
import com.multichessclock.clock.TimingMode
import com.multichessclock.viewmodel.SetupUiState

class SetupSettingsRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): SetupUiState {
        if (!prefs.contains(KEY_PLAYER_COUNT)) {
            return SetupUiState()
        }
        val mode = TimingMode.fromStoredName(prefs.getString(KEY_MODE, null))
            ?: TimingMode.Fischer
        return SetupUiState(
            playerCount = prefs.getInt(KEY_PLAYER_COUNT, 2).coerceIn(2, 10),
            config = TimeConfig(
                mode = mode,
                initialMs = prefs.getLong(KEY_INITIAL_MS, 10 * 60_000L),
                mainMs = prefs.getLong(KEY_MAIN_MS, 10 * 60_000L),
                periodMs = prefs.getLong(KEY_PERIOD_MS, 30_000L),
                periodCount = prefs.getInt(KEY_PERIOD_COUNT, 3),
                incrementMs = prefs.getLong(KEY_INCREMENT_MS, 5_000L),
                delayMs = prefs.getLong(KEY_DELAY_MS, 5_000L),
                movesPerPeriod = prefs.getInt(KEY_MOVES_PER_PERIOD, 20),
            ),
        )
    }

    fun save(state: SetupUiState) {
        val config = state.config
        prefs.edit()
            .putInt(KEY_PLAYER_COUNT, state.playerCount.coerceIn(2, 10))
            .putString(KEY_MODE, config.mode.name)
            .putLong(KEY_INITIAL_MS, config.initialMs)
            .putLong(KEY_MAIN_MS, config.mainMs)
            .putLong(KEY_PERIOD_MS, config.periodMs)
            .putInt(KEY_PERIOD_COUNT, config.periodCount)
            .putLong(KEY_INCREMENT_MS, config.incrementMs)
            .putLong(KEY_DELAY_MS, config.delayMs)
            .putInt(KEY_MOVES_PER_PERIOD, config.movesPerPeriod)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "setup_settings"
        private const val KEY_PLAYER_COUNT = "player_count"
        private const val KEY_MODE = "timing_mode"
        private const val KEY_INITIAL_MS = "initial_ms"
        private const val KEY_MAIN_MS = "main_ms"
        private const val KEY_PERIOD_MS = "period_ms"
        private const val KEY_PERIOD_COUNT = "period_count"
        private const val KEY_INCREMENT_MS = "increment_ms"
        private const val KEY_DELAY_MS = "delay_ms"
        private const val KEY_MOVES_PER_PERIOD = "moves_per_period"
    }
}
