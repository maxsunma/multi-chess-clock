package com.multichessclock.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MonospaceClock = FontFamily.Monospace

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = MonospaceClock,
        fontWeight = FontWeight.Bold,
        fontSize = 72.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = MonospaceClock,
        fontWeight = FontWeight.Bold,
        fontSize = 56.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = MonospaceClock,
        fontWeight = FontWeight.SemiBold,
        fontSize = 40.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
    ),
    bodyLarge = TextStyle(fontSize = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp),
)
