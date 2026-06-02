package com.multichessclock.viewmodel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeoutDialogStateTest {

    @Test
    fun canContinue_whenAtLeastTwoPlayersHaveTime() {
        assertTrue(canContinueAfterTimeout(flaggedCount = 1, playerCount = 3))
        assertTrue(canContinueAfterTimeout(flaggedCount = 0, playerCount = 2))
    }

    @Test
    fun cannotContinue_whenFewerThanTwoPlayersHaveTime() {
        assertFalse(canContinueAfterTimeout(flaggedCount = 1, playerCount = 2))
        assertFalse(canContinueAfterTimeout(flaggedCount = 2, playerCount = 2))
        assertFalse(canContinueAfterTimeout(flaggedCount = 3, playerCount = 3))
    }
}
