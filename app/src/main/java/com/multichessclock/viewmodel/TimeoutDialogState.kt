package com.multichessclock.viewmodel

data class TimeoutDialogState(
    val playerIndex: Int,
    val canContinue: Boolean,
)

fun canContinueAfterTimeout(flaggedCount: Int, playerCount: Int): Boolean =
    playerCount - flaggedCount >= 2
