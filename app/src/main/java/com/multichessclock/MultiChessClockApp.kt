package com.multichessclock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.multichessclock.util.DebugSessionLog
import com.multichessclock.ui.theme.BackgroundLight
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.multichessclock.ui.game.GameScreen
import com.multichessclock.ui.setup.SetupScreen
import com.multichessclock.ui.theme.MultiChessClockTheme
import com.multichessclock.viewmodel.GameViewModel

object Routes {
    const val SETUP = "setup"
    const val GAME = "game"
}

@Composable
fun MultiChessClockApp() {
    MultiChessClockTheme {
        val navController = rememberNavController()
        val gameViewModel: GameViewModel = viewModel()

        LaunchedEffect(Unit) {
            gameViewModel.loadFromSavedState()
            if (gameViewModel.hasRestoredGame()) {
                navController.navigate(Routes.GAME)
            }
        }

        // #region agent log
        LaunchedEffect(Unit) {
            DebugSessionLog.log(
                hypothesisId = "A",
                location = "MultiChessClockApp.kt:rootBox",
                message = "root container background",
                data = mapOf(
                    "backgroundLightArgb" to BackgroundLight.value.toString(16),
                ),
            )
        }
        // #endregion
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight)
                .safeDrawingPadding(),
        ) {
            NavHost(navController = navController, startDestination = Routes.SETUP) {
                composable(Routes.SETUP) {
                    SetupScreen(
                        onStart = { config, count ->
                            gameViewModel.initGame(config, count)
                            navController.navigate(Routes.GAME)
                        },
                    )
                }
                composable(Routes.GAME) {
                    GameScreen(
                        viewModel = gameViewModel,
                        onExitToSetup = {
                            gameViewModel.endGame()
                            navController.popBackStack(Routes.SETUP, false)
                        },
                    )
                }
            }
        }
    }
}
