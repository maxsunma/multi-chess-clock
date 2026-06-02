package com.multichessclock.clock

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class TimeConfig(
    val mode: TimingMode = TimingMode.Fischer,
    val initialMs: Long = 10 * 60_000L,
    val mainMs: Long = 10 * 60_000L,
    val periodMs: Long = 30_000L,
    val periodCount: Int = 3,
    val incrementMs: Long = 5_000L,
    val delayMs: Long = 5_000L,
    /** 加拿大读秒：每段须完成的步数 */
    val movesPerPeriod: Int = 20,
) : Parcelable {
    fun withMode(mode: TimingMode): TimeConfig = copy(mode = mode)
}
