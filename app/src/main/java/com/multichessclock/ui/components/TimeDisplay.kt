package com.multichessclock.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.multichessclock.clock.PlayerState
import com.multichessclock.clock.TimingMode
import com.multichessclock.util.TimeFormat

@Composable
fun TimeDisplay(
    displayMs: Long,
    player: PlayerState,
    mode: TimingMode,
    lowTimeThresholdMs: Long,
    isActive: Boolean,
    displayScale: ClockDisplayScale,
    modifier: Modifier = Modifier,
) {
    val isLow = displayMs in 1 until lowTimeThresholdMs
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive && isLow) 0.88f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    val text = TimeFormat.format(displayMs, lowTimeThresholdMs)
    val baseStyle = displayScale.timeStyle(isLow)

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val textMeasurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.roundToPx() }
        val fittedStyle = remember(text, maxWidthPx, baseStyle) {
            shrinkStyleToFit(textMeasurer, text, baseStyle, maxWidthPx)
        }

        Text(
            text = text,
            style = fittedStyle,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            modifier = Modifier.graphicsLayer { alpha = if (isActive && isLow) pulse else 1f },
        )
    }
}

private fun shrinkStyleToFit(
    textMeasurer: TextMeasurer,
    text: String,
    style: TextStyle,
    maxWidthPx: Int,
): TextStyle {
    if (maxWidthPx <= 0) return style

    val minFontSize = 14.sp
    var fontSize = style.fontSize
    while (fontSize > minFontSize) {
        val width = textMeasurer.measure(
            text = AnnotatedString(text),
            style = style.copy(fontSize = fontSize),
            maxLines = 1,
            softWrap = false,
        ).size.width
        if (width <= maxWidthPx) {
            return style.copy(fontSize = fontSize)
        }
        fontSize = (fontSize.value - 2f).coerceAtLeast(minFontSize.value).sp
    }
    return style.copy(fontSize = minFontSize)
}
