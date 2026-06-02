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
fun MultiSplitLayout(
    snapshot: GameSnapshot,
    prefs: GamePreferences,
    isLandscape: Boolean,
    displayMs: (PlayerState) -> Long,
    bronsteinInDelay: (PlayerState) -> Boolean = { false },
    onPlayerPressed: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val players = snapshot.players
    when (players.size) {
        3 -> ThreePlayerLayout(
            players, snapshot, prefs, isLandscape, displayMs, bronsteinInDelay, onPlayerPressed, modifier,
        )
        4 -> FourPlayerLayout(players, snapshot, prefs, displayMs, bronsteinInDelay, onPlayerPressed, modifier)
    }
}

@Composable
private fun ThreePlayerLayout(
    players: List<PlayerState>,
    snapshot: GameSnapshot,
    prefs: GamePreferences,
    isLandscape: Boolean,
    displayMs: (PlayerState) -> Long,
    bronsteinInDelay: (PlayerState) -> Boolean,
    onPlayerPressed: (Int) -> Unit,
    modifier: Modifier,
) {
    if (isLandscape) {
        Row(modifier = modifier.fillMaxSize().padding(4.dp)) {
            for (index in 0..2) {
                ClockSlot(
                    players = players,
                    index = index,
                    snapshot = snapshot,
                    prefs = prefs,
                    isLandscape = true,
                    displayMs = displayMs,
                    bronsteinInDelay = bronsteinInDelay,
                    onPlayerPressed = onPlayerPressed,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    } else {
        Column(modifier = modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.weight(5f))
            Row(
                modifier = Modifier
                    .weight(60f)
                    .fillMaxWidth(),
            ) {
                ClockSlot(
                    players = players,
                    index = 1,
                    snapshot = snapshot,
                    prefs = prefs,
                    isLandscape = false,
                    displayMs = displayMs,
                    bronsteinInDelay = bronsteinInDelay,
                    onPlayerPressed = onPlayerPressed,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                ClockSlot(
                    players = players,
                    index = 2,
                    snapshot = snapshot,
                    prefs = prefs,
                    isLandscape = false,
                    displayMs = displayMs,
                    bronsteinInDelay = bronsteinInDelay,
                    onPlayerPressed = onPlayerPressed,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
            ClockSlot(
                players = players,
                index = 0,
                snapshot = snapshot,
                prefs = prefs,
                isLandscape = false,
                displayMs = displayMs,
                bronsteinInDelay = bronsteinInDelay,
                onPlayerPressed = onPlayerPressed,
                modifier = Modifier
                    .weight(30f)
                    .fillMaxWidth(),
            )
            Spacer(modifier = Modifier.weight(5f))
        }
    }
}

@Composable
private fun FourPlayerLayout(
    players: List<PlayerState>,
    snapshot: GameSnapshot,
    prefs: GamePreferences,
    displayMs: (PlayerState) -> Long,
    bronsteinInDelay: (PlayerState) -> Boolean,
    onPlayerPressed: (Int) -> Unit,
    modifier: Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(4.dp)) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            ClockSlot(players, 0, snapshot, prefs, isLandscape = false, displayMs, bronsteinInDelay, onPlayerPressed,
                modifier = Modifier.weight(1f).fillMaxHeight())
            ClockSlot(players, 1, snapshot, prefs, isLandscape = false, displayMs, bronsteinInDelay, onPlayerPressed,
                modifier = Modifier.weight(1f).fillMaxHeight())
        }
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            ClockSlot(players, 2, snapshot, prefs, isLandscape = false, displayMs, bronsteinInDelay, onPlayerPressed,
                modifier = Modifier.weight(1f).fillMaxHeight())
            ClockSlot(players, 3, snapshot, prefs, isLandscape = false, displayMs, bronsteinInDelay, onPlayerPressed,
                modifier = Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun ClockSlot(
    players: List<PlayerState>,
    index: Int,
    snapshot: GameSnapshot,
    prefs: GamePreferences,
    isLandscape: Boolean,
    displayMs: (PlayerState) -> Long,
    bronsteinInDelay: (PlayerState) -> Boolean,
    onPlayerPressed: (Int) -> Unit,
    modifier: Modifier,
) {
    Box(modifier = modifier.padding(4.dp)) {
        val p = players[index]
        PlayerClockCard(
            player = p,
            displayMs = displayMs(p),
            mode = snapshot.config.mode,
            playerIndex = index,
            isActive = snapshot.activeIndex == index,
            isPaused = snapshot.isPaused,
            lowTimeThresholdMs = prefs.lowTimeThresholdMs,
            displayScale = ClockDisplayScale.forPlayerCount(players.size),
            contentRotationDegrees = contentRotationForPlayer(index, players.size, isLandscape),
            bronsteinInDelay = bronsteinInDelay(p),
            onClick = { onPlayerPressed(index) },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private fun contentRotationForPlayer(index: Int, playerCount: Int, isLandscape: Boolean): Float =
    when {
        playerCount == 4 && index in 0..1 -> 180f
        !isLandscape && playerCount == 3 && index == 1 -> 90f
        !isLandscape && playerCount == 3 && index == 2 -> -90f
        else -> 0f
    }
