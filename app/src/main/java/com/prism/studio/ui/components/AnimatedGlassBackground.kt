package com.prism.studio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.prism.studio.data.PrismUiSettings
import kotlin.math.cos
import kotlin.math.sin

/**
 * 60fps drifting gradient blob backdrop behind frosted glass cards.
 * Uses repeatOnLifecycle(RESUMED) so frame updates pause cleanly when backgrounded.
 */
@Composable
fun AnimatedGlassBackground(
    settings: PrismUiSettings,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var phaseSeconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(
        lifecycleOwner,
        settings.backgroundAnimationEnabled,
        settings.backgroundAnimationSpeed
    ) {
        if (!settings.backgroundAnimationEnabled) return@LaunchedEffect

        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val deltaSec = (frameNanos - lastNanos) / 1_000_000_000f
                        phaseSeconds += deltaSec * settings.backgroundAnimationSpeed
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    val baseBackground = if (settings.amoledBlackMode) Color(0xFF000000) else Color(0xFF070910)
    val accent = Color(settings.accentColorArgb)
    val secondaryBlob = Color(0xFF6366F1)
    val tertiaryBlob = Color(0xFF14B8A6)
    val blobAlpha = if (settings.amoledBlackMode) 0.22f else 0.34f
    val blurAmount = (settings.glassBlurStrength * 1.4f).coerceAtLeast(18f).dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBackground)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(blurAmount)
        ) {
            val w = size.width
            val h = size.height
            val t = phaseSeconds * 0.35f

            val blob1Center = Offset(
                x = w * (0.28f + 0.16f * sin(t)),
                y = h * (0.24f + 0.12f * cos(t * 0.8f))
            )
            val blob2Center = Offset(
                x = w * (0.76f + 0.14f * cos(t * 0.7f + 1.4f)),
                y = h * (0.48f + 0.16f * sin(t * 0.6f + 0.9f))
            )
            val blob3Center = Offset(
                x = w * (0.42f + 0.18f * sin(t * 0.5f + 2.6f)),
                y = h * (0.80f + 0.10f * cos(t * 0.9f + 2.1f))
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = blobAlpha), Color.Transparent),
                    center = blob1Center,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = blob1Center
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondaryBlob.copy(alpha = blobAlpha * 0.85f), Color.Transparent),
                    center = blob2Center,
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = blob2Center
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tertiaryBlob.copy(alpha = blobAlpha * 0.7f), Color.Transparent),
                    center = blob3Center,
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = blob3Center
            )
        }
    }
}
