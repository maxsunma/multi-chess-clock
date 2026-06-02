package com.multichessclock.ui.game

import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.multichessclock.R
import com.multichessclock.clock.GameSnapshot
import com.multichessclock.ui.game.layout.MultiSplitLayout
import com.multichessclock.ui.game.layout.TwoColumnGridLayout
import com.multichessclock.ui.game.layout.TwoPlayerLayout
import com.multichessclock.viewmodel.GamePreferences
import com.multichessclock.viewmodel.GameViewModel
import com.multichessclock.viewmodel.TimeoutDialogState

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onExitToSetup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snapshot by viewModel.snapshot.collectAsState()
    val prefs by viewModel.preferences.collectAsState()
    val showSettings by viewModel.showSettings.collectAsState()
    val pauseMenuVisible by viewModel.pauseMenuVisible.collectAsState()
    val timeoutDialog by viewModel.timeoutDialog.collectAsState()
    val snap = snapshot ?: return

    val context = LocalContext.current
    val activity = context as? android.app.Activity
    DisposableEffect(snap.isRunning, snap.isPaused) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    BackHandler(enabled = timeoutDialog == null) {
        viewModel.onBackFromGame(onExitToSetup)
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp
    val isExpanded = configuration.screenWidthDp >= 600

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                snapshot = snap,
                onBack = { viewModel.onBackFromGame(onExitToSetup) },
                onPauseToggle = { viewModel.toggleQuickPause() },
                onReset = { viewModel.resetGame() },
                onSettings = { viewModel.setShowSettings(true) },
            )
            GameBoard(
                snapshot = snap,
                prefs = prefs,
                isLandscape = isLandscape,
                displayMs = { viewModel.displayMsFor(it) },
                bronsteinInDelay = { viewModel.isBronsteinInDelay(it) },
                onPlayerPressed = { viewModel.onPlayerPressed(it) },
                modifier = Modifier
                    .weight(1f)
                    .padding(if (isExpanded) 12.dp else 0.dp),
            )
        }

        if (snap.isPaused && pauseMenuVisible && timeoutDialog == null) {
            PausedOverlay(
                onResume = { viewModel.resume() },
                onReset = { viewModel.resetGame() },
                onExit = onExitToSetup,
            )
        }

        timeoutDialog?.let { dialog ->
            TimeoutDialog(
                state = dialog,
                onContinue = { viewModel.continueAfterTimeout() },
                onRestart = { viewModel.resetGame() },
                onNewGame = onExitToSetup,
            )
        }

        if (showSettings) {
            SettingsDialog(
                prefs = prefs,
                onDismiss = { viewModel.setShowSettings(false) },
                onUpdate = { viewModel.updatePreferences(it) },
            )
        }
    }
}

@Composable
private fun GameTopBar(
    snapshot: GameSnapshot,
    onBack: () -> Unit,
    onPauseToggle: () -> Unit,
    onReset: () -> Unit,
    onSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
            )
        }
        IconButton(onClick = onPauseToggle) {
            Icon(
                imageVector = if (snapshot.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                contentDescription = stringResource(
                    if (snapshot.isPaused) R.string.resume else R.string.pause,
                ),
            )
        }
        IconButton(onClick = onReset) {
            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.reset))
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
        }
    }
}

@Composable
private fun GameBoard(
    snapshot: GameSnapshot,
    prefs: GamePreferences,
    isLandscape: Boolean,
    displayMs: (com.multichessclock.clock.PlayerState) -> Long,
    bronsteinInDelay: (com.multichessclock.clock.PlayerState) -> Boolean = { false },
    onPlayerPressed: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val count = snapshot.playerCount
    when {
        count == 2 -> TwoPlayerLayout(
            snapshot = snapshot,
            prefs = prefs,
            isLandscape = isLandscape,
            displayMs = displayMs,
            bronsteinInDelay = bronsteinInDelay,
            onPlayerPressed = onPlayerPressed,
            modifier = modifier,
        )
        count in 3..4 -> MultiSplitLayout(
            snapshot = snapshot,
            prefs = prefs,
            isLandscape = isLandscape,
            displayMs = displayMs,
            bronsteinInDelay = bronsteinInDelay,
            onPlayerPressed = onPlayerPressed,
            modifier = modifier,
        )
        else -> TwoColumnGridLayout(
            snapshot = snapshot,
            prefs = prefs,
            isLandscape = isLandscape,
            displayMs = displayMs,
            bronsteinInDelay = bronsteinInDelay,
            onPlayerPressed = onPlayerPressed,
            modifier = modifier,
        )
    }
}

@Composable
private fun TimeoutDialog(
    state: TimeoutDialogState,
    onContinue: () -> Unit,
    onRestart: () -> Unit,
    onNewGame: () -> Unit,
) {
    val playerName = stringResource(R.string.player_label, state.playerIndex + 1)
    AlertDialog(
        onDismissRequest = {},
        title = { Text(stringResource(R.string.timeout_title)) },
        text = {
            Text(
                stringResource(
                    if (state.canContinue) {
                        R.string.timeout_message_can_continue
                    } else {
                        R.string.timeout_message_game_over
                    },
                    playerName,
                ),
            )
        },
        confirmButton = {
            if (state.canContinue) {
                TextButton(onClick = onContinue) {
                    Text(stringResource(R.string.timeout_continue))
                }
            } else {
                TextButton(onClick = onRestart) {
                    Text(stringResource(R.string.timeout_restart))
                }
            }
        },
        dismissButton = {
            if (state.canContinue) {
                TextButton(onClick = onRestart) {
                    Text(stringResource(R.string.timeout_restart))
                }
            } else {
                TextButton(onClick = onNewGame) {
                    Text(stringResource(R.string.setup_title))
                }
            }
        },
    )
}

@Composable
private fun PausedOverlay(
    onResume: () -> Unit,
    onReset: () -> Unit,
    onExit: () -> Unit,
) {
    val buttonTextStyle = MaterialTheme.typography.titleLarge

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.paused),
                style = MaterialTheme.typography.headlineLarge,
            )
            TextButton(onClick = onResume, modifier = Modifier.padding(top = 16.dp)) {
                Text(stringResource(R.string.resume), style = buttonTextStyle)
            }
            TextButton(onClick = onReset) {
                Text(stringResource(R.string.reset), style = buttonTextStyle)
            }
            TextButton(onClick = onExit) {
                Text(stringResource(R.string.setup_title), style = buttonTextStyle)
            }
        }
    }
}

@Composable
private fun SettingsDialog(
    prefs: GamePreferences,
    onDismiss: () -> Unit,
    onUpdate: (GamePreferences) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.switch_sound_on))
                    Switch(checked = prefs.switchSoundOn, onCheckedChange = {
                        onUpdate(prefs.copy(switchSoundOn = it))
                    })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.countdown_sound_on))
                    Switch(checked = prefs.countdownSoundOn, onCheckedChange = {
                        onUpdate(prefs.copy(countdownSoundOn = it))
                    })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.vibrate_on))
                    Switch(checked = prefs.vibrateOn, onCheckedChange = {
                        onUpdate(prefs.copy(vibrateOn = it))
                    })
                }
                Text(stringResource(R.string.low_time_threshold))
                val sec = (prefs.lowTimeThresholdMs / 1000).toInt()
                androidx.compose.material3.Slider(
                    value = sec.toFloat(),
                    onValueChange = { onUpdate(prefs.copy(lowTimeThresholdMs = it.toLong() * 1000)) },
                    valueRange = 10f..120f,
                )
                Text(stringResource(R.string.seconds, sec))
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.ok)) }
        },
    )
}
