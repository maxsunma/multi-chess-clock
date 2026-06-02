package com.multichessclock.viewmodel

data class GamePreferences(
    val switchSoundOn: Boolean = true,
    val countdownSoundOn: Boolean = true,
    val vibrateOn: Boolean = true,
    val lowTimeThresholdMs: Long = 10_000L,
)
