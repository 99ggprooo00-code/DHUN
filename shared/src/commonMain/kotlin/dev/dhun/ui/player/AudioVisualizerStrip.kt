package dev.dhun.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.dhun.design.DhunAnimations
import dev.dhun.design.DhunSpacing
import dev.dhun.player.visualizer.AudioSpectrumSnapshot

/**
 * Subtle decorative equalizer spectrum bars driven exclusively by real
 * decoded playback audio ([AudioSpectrumSnapshot]). Fades out to silence
 * whenever disabled, hidden behind dominant lyrics, or paused/idle.
 */
@Composable
internal fun AudioVisualizerStrip(
    spectrum: AudioSpectrumSnapshot,
    accent: Color,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val active = visible && spectrum.isActive
    val stripAlpha by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = DhunAnimations.mediumTween(),
        label = "visualizerStripAlpha",
    )
    if (stripAlpha <= 0.01f && !active) return

    val bandCount = AudioSpectrumSnapshot.BAND_COUNT
    val animatedBands = List(bandCount) { index ->
        val raw = if (active) spectrum.bands.getOrElse(index) { 0f }.coerceIn(0f, 1f) else 0f
        animateFloatAsState(
            targetValue = raw,
            animationSpec = tween(durationMillis = BAR_INTERPOLATION_MS),
            label = "visualizerBand$index",
        ).value
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(DhunSpacing.xxl)
            .clearAndSetSemantics { },
    ) {
        if (size.width <= 0f || size.height <= 0f || bandCount <= 0) return@Canvas
        val slotWidth = size.width / bandCount
        val barWidth = (slotWidth * BAR_FILL_RATIO).coerceAtLeast(2f)
        val gap = (slotWidth - barWidth) * 0.5f
        val minBarHeight = (size.height * MIN_BAR_RATIO).coerceAtLeast(2f)
        val cornerRadius = CornerRadius(barWidth * 0.5f, barWidth * 0.5f)
        val topColor = accent.copy(alpha = MAX_BAR_ALPHA * stripAlpha)
        val bottomColor = accent.copy(alpha = BASE_BAR_ALPHA * stripAlpha)
        val brush = Brush.verticalGradient(colors = listOf(topColor, bottomColor))

        for (i in 0 until bandCount) {
            val level = animatedBands[i]
            val barHeight = (minBarHeight + (size.height - minBarHeight) * level)
                .coerceIn(minBarHeight, size.height)
            val left = i * slotWidth + gap
            val top = size.height - barHeight
            drawRoundRect(
                brush = brush,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = cornerRadius,
            )
        }
    }
}

private const val BAR_INTERPOLATION_MS = 80
private const val BAR_FILL_RATIO = 0.56f
private const val MIN_BAR_RATIO = 0.12f
private const val MAX_BAR_ALPHA = 0.78f
private const val BASE_BAR_ALPHA = 0.24f
