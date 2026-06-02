package com.multichessclock.ui.game.layout



import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.Row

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

fun TwoPlayerLayout(

    snapshot: GameSnapshot,

    prefs: GamePreferences,

    isLandscape: Boolean,

    displayMs: (PlayerState) -> Long,

    bronsteinInDelay: (PlayerState) -> Boolean = { false },

    onPlayerPressed: (Int) -> Unit,

    modifier: Modifier = Modifier,

) {

    val players = snapshot.players

    val content: @Composable () -> Unit = {

        if (isLandscape) {

            Row(modifier = Modifier.fillMaxSize().padding(4.dp)) {

                PlayerSlot(players, 0, snapshot, prefs, isLandscape, displayMs, bronsteinInDelay, onPlayerPressed, Modifier.weight(1f).fillMaxHeight())

                PlayerSlot(players, 1, snapshot, prefs, isLandscape, displayMs, bronsteinInDelay, onPlayerPressed, Modifier.weight(1f).fillMaxHeight())

            }

        } else {

            Column(modifier = Modifier.fillMaxSize().padding(4.dp)) {

                PlayerSlot(players, 0, snapshot, prefs, isLandscape, displayMs, bronsteinInDelay, onPlayerPressed, Modifier.weight(1f).fillMaxWidth())

                PlayerSlot(players, 1, snapshot, prefs, isLandscape, displayMs, bronsteinInDelay, onPlayerPressed, Modifier.weight(1f).fillMaxWidth())

            }

        }

    }

    content()

}



@Composable

private fun PlayerSlot(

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

    val p = players[index]

    val contentRotation = if (!isLandscape && index == 0) 180f else 0f

    PlayerClockCard(

        player = p,

        displayMs = displayMs(p),

        mode = snapshot.config.mode,

        playerIndex = index,

        isActive = snapshot.activeIndex == index,

        isPaused = snapshot.isPaused,

        lowTimeThresholdMs = prefs.lowTimeThresholdMs,

        displayScale = ClockDisplayScale.Large,

        contentRotationDegrees = contentRotation,

        bronsteinInDelay = bronsteinInDelay(p),

        onClick = { onPlayerPressed(index) },

        modifier = modifier.padding(4.dp),

    )

}

