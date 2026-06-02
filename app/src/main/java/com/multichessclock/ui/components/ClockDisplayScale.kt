package com.multichessclock.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.multichessclock.ui.theme.MonospaceClock

enum class ClockDisplayScale {
    Large,
    Medium,
    Compact,
    Dense,
    ;

    val cardPadding: Dp
        get() = when (this) {
            Large -> 12.dp
            Medium -> 8.dp
            Compact -> 6.dp
            Dense -> 4.dp
        }

    @Composable
    fun playerNameStyle(): TextStyle = when (this) {
        Large -> MaterialTheme.typography.titleLarge
        Medium -> MaterialTheme.typography.titleMedium
        Compact -> MaterialTheme.typography.titleSmall
        Dense -> MaterialTheme.typography.labelLarge
    }

    @Composable
    fun flagStyle(): TextStyle = when (this) {
        Large -> MaterialTheme.typography.labelLarge
        Medium -> MaterialTheme.typography.labelMedium
        Compact -> MaterialTheme.typography.labelSmall
        Dense -> MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
    }

    @Composable
    fun byoyomiStyle(): TextStyle = when (this) {
        Large -> MaterialTheme.typography.bodyLarge
        Medium -> MaterialTheme.typography.bodyMedium
        Compact -> MaterialTheme.typography.bodySmall
        Dense -> MaterialTheme.typography.labelSmall
    }

    fun timeStyle(isLow: Boolean): TextStyle {
        val mono = MonospaceClock
        val bold = FontWeight.Bold
        val semi = FontWeight.SemiBold
        return when (this) {
            Large -> if (isLow) {
                TextStyle(fontFamily = mono, fontWeight = bold, fontSize = 72.sp)
            } else {
                TextStyle(fontFamily = mono, fontWeight = bold, fontSize = 56.sp)
            }
            Medium -> if (isLow) {
                TextStyle(fontFamily = mono, fontWeight = bold, fontSize = 44.sp)
            } else {
                TextStyle(fontFamily = mono, fontWeight = bold, fontSize = 40.sp)
            }
            Compact -> if (isLow) {
                TextStyle(fontFamily = mono, fontWeight = semi, fontSize = 32.sp)
            } else {
                TextStyle(fontFamily = mono, fontWeight = bold, fontSize = 28.sp)
            }
            Dense -> if (isLow) {
                TextStyle(fontFamily = mono, fontWeight = semi, fontSize = 26.sp)
            } else {
                TextStyle(fontFamily = mono, fontWeight = bold, fontSize = 22.sp)
            }
        }
    }

    companion object {
        fun forPlayerCount(count: Int): ClockDisplayScale = when (count) {
            in 4..6 -> Medium
            in 7..8 -> Compact
            in 9..10 -> Dense
            else -> Large
        }
    }
}
