package com.multichessclock.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {

    @Test
    fun formatNormal_showsMinutesAndSeconds() {
        assertEquals("10:05", TimeFormat.format(605_000))
    }

    @Test
    fun formatLowTime_showsSecondsOnlyUnderThreshold() {
        assertEquals("46", TimeFormat.format(45_500, lowTimeThresholdMs = 60_000))
    }
}
