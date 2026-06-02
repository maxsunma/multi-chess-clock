package com.multichessclock.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

val BackgroundDark = Color(0xFF12121A)
val SurfaceDark = Color(0xFF1E1E2E)
val OnDark = Color(0xFFF5F5F7)

val BackgroundLight = Color(0xFFFFFFFF)
val SurfaceLight = Color(0xFFF4F6F9)
/** Deepest blue from player palette — for setup / chrome text */
val OnLight = Color(0xFF277DA1)

/**
 * [Coolors 10-color palette](https://coolors.co/palette/f94144-f3722c-f8961e-f9844a-f9c74f-90be6d-43aa8b-4d908e-577590-277da1)
 */
/** Same Coolors palette; order shuffled so adjacent player numbers contrast more */
val PlayerColors = listOf(
    Color(0xFFF94144), // 1
    Color(0xFF43AA8B), // 2
    Color(0xFFF9C74F), // 3
    Color(0xFF577590), // 4
    Color(0xFFF3722C), // 5
    Color(0xFF90BE6D), // 6
    Color(0xFF277DA1), // 7
    Color(0xFFF9844A), // 8
    Color(0xFF4D908E), // 9
    Color(0xFFF8961E), // 10
)

fun playerColor(index: Int): Color = PlayerColors[index % PlayerColors.size]

/** Waiting players — lighter tint for contrast on white page background */
fun playerColorLight(index: Int): Color =
    lerp(playerColor(index), Color.White, 0.48f)

/** Active player — full palette color, no white mix */
fun playerColorActive(index: Int): Color = playerColor(index)
