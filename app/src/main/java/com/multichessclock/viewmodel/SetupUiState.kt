package com.multichessclock.viewmodel

import com.multichessclock.clock.TimeConfig
import com.multichessclock.clock.TimingMode

data class SetupUiState(
    val playerCount: Int = 2,
    val config: TimeConfig = TimeConfig(),
) {
    fun withMode(mode: TimingMode): SetupUiState = copy(config = config.withMode(mode))
}
