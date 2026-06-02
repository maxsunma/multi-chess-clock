package com.multichessclock.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.multichessclock.R
import com.multichessclock.clock.PlayerState
import com.multichessclock.clock.TimingMode
import com.multichessclock.ui.theme.playerColorActive
import com.multichessclock.ui.theme.playerColorLight
import com.multichessclock.util.TimeFormat

@Composable
fun PlayerClockCard(
    player: PlayerState,
    displayMs: Long,
    mode: TimingMode,
    playerIndex: Int,
    isActive: Boolean,
    isPaused: Boolean,
    lowTimeThresholdMs: Long,
    displayScale: ClockDisplayScale = ClockDisplayScale.Large,
    contentRotationDegrees: Float = 0f,
    bronsteinInDelay: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canPress = isActive && !isPaused
    val bg = if (canPress) {
        playerColorActive(playerIndex)
    } else {
        playerColorLight(playerIndex)
    }
    val borderColor = if (canPress) Color.White else Color.Transparent

    val infiniteTransition = rememberInfiniteTransition(label = "border")
    val borderAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "borderPulse",
    )

    val timeStr = TimeFormat.format(displayMs, lowTimeThresholdMs)
    val name = stringResource(R.string.player_label, playerIndex + 1)
    val cd = if (canPress) {
        stringResource(R.string.cd_player_tap_to_end, name, timeStr)
    } else {
        stringResource(R.string.cd_player_waiting, name, timeStr)
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .alpha(if (canPress) 1f else 0.88f)
            .semantics { contentDescription = cd },
        color = bg,
        border = if (canPress) {
            BorderStroke(2.dp, borderColor.copy(alpha = borderAlpha))
        } else null,
        shape = MaterialTheme.shapes.large,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(displayScale.cardPadding),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = if (contentRotationDegrees != 0f) {
                    Modifier.graphicsLayer { rotationZ = contentRotationDegrees }
                } else {
                    Modifier
                },
            ) {
                ClockCardContent(
                    name = name,
                    player = player,
                    displayMs = displayMs,
                    mode = mode,
                    lowTimeThresholdMs = lowTimeThresholdMs,
                    canPress = canPress,
                    displayScale = displayScale,
                    bronsteinInDelay = bronsteinInDelay,
                )
            }
        }
    }
}

@Composable
private fun ClockCardContent(
    name: String,
    player: PlayerState,
    displayMs: Long,
    mode: TimingMode,
    lowTimeThresholdMs: Long,
    canPress: Boolean,
    displayScale: ClockDisplayScale,
    bronsteinInDelay: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = name,
            style = displayScale.playerNameStyle(),
            color = Color.White,
        )
        if (player.isFlagged) {
            Text(
                text = stringResource(R.string.flag),
                style = displayScale.flagStyle(),
                color = Color(0xFFFF5252),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        TimeDisplay(
            displayMs = displayMs,
            player = player,
            mode = mode,
            lowTimeThresholdMs = lowTimeThresholdMs,
            isActive = canPress,
            displayScale = displayScale,
        )
        if (mode == TimingMode.Byoyomi && player.inByoyomi) {
            Text(
                text = stringResource(R.string.byoyomi_label) +
                    " " + stringResource(R.string.periods_left, player.periodsLeft),
                style = displayScale.byoyomiStyle(),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        if (mode == TimingMode.BronsteinDelay && bronsteinInDelay) {
            Text(
                text = stringResource(R.string.delay_byoyomi_label),
                style = displayScale.byoyomiStyle(),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        if (mode == TimingMode.CanadianByoyomi && player.inCanadianOvertime) {
            Text(
                text = stringResource(
                    R.string.canadian_progress,
                    player.movesThisPeriod,
                    player.movesPerPeriodTarget,
                ),
                style = displayScale.byoyomiStyle(),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}
