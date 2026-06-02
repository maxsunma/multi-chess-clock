package com.multichessclock.ui.game.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.multichessclock.clock.GameSnapshot
import com.multichessclock.clock.PlayerState
import com.multichessclock.ui.components.ClockDisplayScale
import com.multichessclock.ui.components.PlayerClockCard
import com.multichessclock.viewmodel.GamePreferences

@Composable
fun TwoColumnGridLayout(
    snapshot: GameSnapshot,
    prefs: GamePreferences,
    isLandscape: Boolean,
    displayMs: (PlayerState) -> Long,
    bronsteinInDelay: (PlayerState) -> Boolean = { false },
    onPlayerPressed: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val players = snapshot.players
    val activeIndex = snapshot.activeIndex
    val listScale = ClockDisplayScale.forPlayerCount(players.size)
    val focusScale = ClockDisplayScale.Large
    val gridIndices = players.indices.toList()
    val focusW = activeFocusWeight(players.size, isLandscape)
    val listW = inactiveListWeight(players.size, isLandscape)

    if (isLandscape) {
        Row(modifier = modifier.fillMaxSize().padding(4.dp)) {
            ActiveFocusSlot(
                players = players,
                activeIndex = activeIndex,
                snapshot = snapshot,
                prefs = prefs,
                displayMs = displayMs,
                bronsteinInDelay = bronsteinInDelay,
                onPlayerPressed = onPlayerPressed,
                scale = focusScale,
                modifier = Modifier.weight(focusW).fillMaxHeight(),
            )
            PlayerTwoColumnGrid(
                players = players,
                playerIndices = gridIndices,
                activeIndex = activeIndex,
                snapshot = snapshot,
                prefs = prefs,
                displayMs = displayMs,
                bronsteinInDelay = bronsteinInDelay,
                onPlayerPressed = onPlayerPressed,
                scale = listScale,
                modifier = Modifier.weight(listW).fillMaxHeight(),
            )
        }
    } else {
        Column(modifier = modifier.fillMaxSize().padding(4.dp)) {
            ActiveFocusSlot(
                players = players,
                activeIndex = activeIndex,
                snapshot = snapshot,
                prefs = prefs,
                displayMs = displayMs,
                bronsteinInDelay = bronsteinInDelay,
                onPlayerPressed = onPlayerPressed,
                scale = focusScale,
                modifier = Modifier.weight(focusW).fillMaxWidth(),
            )
            PlayerTwoColumnGrid(
                players = players,
                playerIndices = gridIndices,
                activeIndex = activeIndex,
                snapshot = snapshot,
                prefs = prefs,
                displayMs = displayMs,
                bronsteinInDelay = bronsteinInDelay,
                onPlayerPressed = onPlayerPressed,
                scale = listScale,
                modifier = Modifier.weight(listW).fillMaxWidth(),
            )
        }
    }
}

/**
 * 竖屏：5~6 为 40%，7~8 为 35%，9~10 为 30%。
 * 横屏（5 人及以上）：当前玩家区域固定 40%（4:6）。
 */
private fun activeFocusWeight(playerCount: Int, isLandscape: Boolean): Float =
    if (isLandscape) {
        4f
    } else {
        when (playerCount) {
            in 5..6 -> 4f
            in 7..8 -> 3.5f
            else -> 3f
        }
    }

private fun inactiveListWeight(playerCount: Int, isLandscape: Boolean): Float =
    if (isLandscape) {
        6f
    } else {
        when (playerCount) {
            in 5..6 -> 6f
            in 7..8 -> 6.5f
            else -> 7f
        }
    }

@Composable
private fun ActiveFocusSlot(
    players: List<PlayerState>,
    activeIndex: Int,
    snapshot: GameSnapshot,
    prefs: GamePreferences,
    displayMs: (PlayerState) -> Long,
    bronsteinInDelay: (PlayerState) -> Boolean = { false },
    onPlayerPressed: (Int) -> Unit,
    scale: ClockDisplayScale,
    modifier: Modifier,
) {
    Box(modifier = modifier.padding(4.dp)) {
        val p = players[activeIndex]
        PlayerClockCard(
            player = p,
            displayMs = displayMs(p),
            mode = snapshot.config.mode,
            playerIndex = activeIndex,
            isActive = true,
            isPaused = snapshot.isPaused,
            lowTimeThresholdMs = prefs.lowTimeThresholdMs,
            displayScale = scale,
            bronsteinInDelay = bronsteinInDelay(p),
            onClick = { onPlayerPressed(activeIndex) },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun PlayerTwoColumnGrid(
    players: List<PlayerState>,
    playerIndices: List<Int>,
    activeIndex: Int,
    snapshot: GameSnapshot,
    prefs: GamePreferences,
    displayMs: (PlayerState) -> Long,
    bronsteinInDelay: (PlayerState) -> Boolean = { false },
    onPlayerPressed: (Int) -> Unit,
    scale: ClockDisplayScale,
    modifier: Modifier,
) {
    val rows = (playerIndices.size + 1) / 2
    Column(modifier = modifier) {
        for (row in 0 until rows) {
            val leftSlot = playerIndices[row * 2]
            val rightSlot = playerIndices.getOrNull(row * 2 + 1)
            val isLastOddRow = rightSlot == null

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                if (isLastOddRow) {
                    Spacer(modifier = Modifier.weight(0.5f))
                    PlayerGridCell(
                        players = players,
                        index = leftSlot,
                        activeIndex = activeIndex,
                        snapshot = snapshot,
                        prefs = prefs,
                        displayMs = displayMs,
                        bronsteinInDelay = bronsteinInDelay,
                        onPlayerPressed = onPlayerPressed,
                        scale = scale,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    Spacer(modifier = Modifier.weight(0.5f))
                } else {
                    PlayerGridCell(
                        players = players,
                        index = leftSlot,
                        activeIndex = activeIndex,
                        snapshot = snapshot,
                        prefs = prefs,
                        displayMs = displayMs,
                        bronsteinInDelay = bronsteinInDelay,
                        onPlayerPressed = onPlayerPressed,
                        scale = scale,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    PlayerGridCell(
                        players = players,
                        index = rightSlot,
                        activeIndex = activeIndex,
                        snapshot = snapshot,
                        prefs = prefs,
                        displayMs = displayMs,
                        bronsteinInDelay = bronsteinInDelay,
                        onPlayerPressed = onPlayerPressed,
                        scale = scale,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerGridCell(
    players: List<PlayerState>,
    index: Int,
    activeIndex: Int,
    snapshot: GameSnapshot,
    prefs: GamePreferences,
    displayMs: (PlayerState) -> Long,
    bronsteinInDelay: (PlayerState) -> Boolean = { false },
    onPlayerPressed: (Int) -> Unit,
    scale: ClockDisplayScale,
    modifier: Modifier,
) {
    Box(modifier = modifier.padding(3.dp)) {
        val p = players[index]
        PlayerClockCard(
            player = p,
            displayMs = displayMs(p),
            mode = snapshot.config.mode,
            playerIndex = index,
            isActive = index == activeIndex,
            isPaused = snapshot.isPaused,
            lowTimeThresholdMs = prefs.lowTimeThresholdMs,
            displayScale = scale,
            bronsteinInDelay = bronsteinInDelay(p),
            onClick = { onPlayerPressed(index) },
            modifier = Modifier.fillMaxSize(),
        )
    }
}
