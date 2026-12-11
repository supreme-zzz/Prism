package com.prism.studio.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prism.studio.data.FontChoice
import com.prism.studio.data.PrismUiSettings

data class PrismStyleTokens(
    val accent: Color,
    val glassBlurDp: Dp,
    val cornerRadiusDp: Dp,
    val hapticsEnabled: Boolean,
    val amoledBlackMode: Boolean
)

val LocalPrismStyle = staticCompositionLocalOf {
    PrismStyleTokens(
        accent = Color(0xFF7DD3FC),
        glassBlurDp = 24.dp,
        cornerRadiusDp = 24.dp,
        hapticsEnabled = true,
        amoledBlackMode = false
    )
}

@Composable
fun PrismTheme(
    settings: PrismUiSettings,
    content: @Composable () -> Unit
) {
    val accent = Color(settings.accentColorArgb)
    val background = if (settings.amoledBlackMode) Color(0xFF000000) else Color(0xFF07090F)
    val surface = if (settings.amoledBlackMode) Color(0xFF0A0B0F) else Color(0xFF111622)
    val surfaceVariant = if (settings.amoledBlackMode) Color(0xFF12141C) else Color(0xFF1A2233)

    val colorScheme = darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFF04101A),
        secondary = accent.copy(alpha = 0.75f),
        background = background,
        onBackground = Color(0xFFF1F5F9),
        surface = surface,
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = Color(0xFF94A3B8),
        outline = Color.White.copy(alpha = 0.14f)
    )

    val fontFamily = when (settings.fontChoice) {
        FontChoice.SYSTEM -> FontFamily.SansSerif
        FontChoice.GEOMETRIC -> FontFamily.SansSerif
        FontChoice.MONOSPACE -> FontFamily.Monospace
    }

    val typography = Typography(
        displaySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 30.sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    )

    val radius = settings.cornerRoundnessDp.dp
    val shapes = Shapes(
        small = RoundedCornerShape((radius * 0.5f).coerceAtLeast(8.dp)),
        medium = RoundedCornerShape((radius * 0.75f).coerceAtLeast(12.dp)),
        large = RoundedCornerShape(radius),
        extraLarge = RoundedCornerShape(radius + 8.dp)
    )

    val tokens = PrismStyleTokens(
        accent = accent,
        glassBlurDp = settings.glassBlurStrength.dp,
        cornerRadiusDp = radius,
        hapticsEnabled = settings.hapticsEnabled,
        amoledBlackMode = settings.amoledBlackMode
    )

    CompositionLocalProvider(LocalPrismStyle provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
