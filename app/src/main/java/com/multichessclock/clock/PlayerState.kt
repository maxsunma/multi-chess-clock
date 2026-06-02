package com.multichessclock.clock

data class PlayerState(
    val id: Int,
    val displayName: String,
    val remainingMs: Long,
    val inByoyomi: Boolean = false,
    val periodsLeft: Int = 0,
    val periodRemainingMs: Long = 0,
    val inCanadianOvertime: Boolean = false,
    val movesThisPeriod: Int = 0,
    val movesPerPeriodTarget: Int = 0,
    val isFlagged: Boolean = false,
) {
    fun displayRemainingMs(): Long = when {
        inCanadianOvertime -> periodRemainingMs
        inByoyomi -> periodRemainingMs
        else -> remainingMs
    }
}
