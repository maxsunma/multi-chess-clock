package com.multichessclock.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.multichessclock.util.DebugSessionLog

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF43AA8B),
    secondary = Color(0xFFF9C74F),
    tertiary = Color(0xFF277DA1),
    background = BackgroundLight,
    surface = SurfaceLight,
    onBackground = OnLight,
    onSurface = OnLight,
)

@Composable
fun MultiChessClockTheme(content: @Composable () -> Unit) {
    val colorScheme = LightColorScheme
    // #region agent log
    SideEffect {
        DebugSessionLog.log(
            hypothesisId = "A",
            location = "Theme.kt:MultiChessClockTheme",
            message = "colorScheme applied",
            data = mapOf(
                "backgroundArgb" to colorScheme.background.value.toString(16),
                "surfaceArgb" to colorScheme.surface.value.toString(16),
                "scheme" to "light",
            ),
        )
    }
    // #endregion
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = true
            insetsController.isAppearanceLightNavigationBars = true
            // #region agent log
            DebugSessionLog.log(
                hypothesisId = "B",
                location = "Theme.kt:windowInsets",
                message = "system bars transparent, light icons",
                data = mapOf("lightStatusBars" to true),
            )
            // #endregion
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
