package com.prism.studio.ui.screens.reflect

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint as AndroidPaint
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prism.studio.pipeline.step02_discovery.AppDiscovery
import com.prism.studio.pipeline.step03_extraction.IconExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class PreviewIconSource(
    val id: String,
    val label: String,
    val bitmap: Bitmap?,
    val fallbackGlyph: String,
    val fallbackColorArgb: Long
)

private val PLACEHOLDER_SPECS = listOf(
    Triple("Messages", "M", 0xFF38BDF8L),
    Triple("Camera", "C", 0xFFF472B6L),
    Triple("Browser", "B", 0xFF60A5FAL),
    Triple("Music", "♪", 0xFF34D399L),
    Triple("Gallery", "G", 0xFFFBBF24L),
    Triple("Notes", "N", 0xFFA78BFAL),
    Triple("Clock", "◷", 0xFF2DD4BFL),
    Triple("Weather", "☀", 0xFFFB923CL),
    Triple("Maps", "⌖", 0xFF4ADE80L),
    Triple("Files", "F", 0xFF818CF8L),
    Triple("Phone", "☎", 0xFF22D3EEL),
    Triple("Mail", "@", 0xFFE879F9L),
    Triple("Calendar", "12", 0xFFF87171L),
    Triple("Store", "S", 0xFF38BDF8L),
    Triple("Terminal", ">_", 0xFF94A3B8L),
    Triple("Settings", "⚙", 0xFFCBD5E1L)
)

fun buildPlaceholderIcons(count: Int = 16): List<PreviewIconSource> {
    return List(count) { idx ->
        val (label, glyph, color) = PLACEHOLDER_SPECS[idx % PLACEHOLDER_SPECS.size]
        PreviewIconSource(
            id = "placeholder_$idx",
            label = label,
            bitmap = null,
            fallbackGlyph = glyph,
            fallbackColorArgb = color
        )
    }
}

@Composable
fun rememberLoadedPreviewIcons(
    appDiscovery: AppDiscovery,
    iconExtractor: IconExtractor,
    count: Int = 16
): State<List<PreviewIconSource>> {
    val placeholders = remember(count) { buildPlaceholderIcons(count) }
    return produceState(initialValue = placeholders, key1 = count) {
        val apps = runCatching { appDiscovery.discoverLaunchableApps() }.getOrDefault(emptyList())
        if (apps.isEmpty()) return@produceState

        val selected = apps.take(count)
        val working = placeholders.toMutableList()

        selected.forEachIndexed { index, app ->
            val extracted = runCatching { iconExtractor.extract(app) }.getOrNull()
            if (extracted != null) {
                val layer = extracted.foreground ?: extracted.composited
                working[index] = PreviewIconSource(
                    id = "${app.packageName}/${app.activityName}",
                    label = app.label,
                    bitmap = layer,
                    fallbackGlyph = app.label.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    fallbackColorArgb = PLACEHOLDER_SPECS[index % PLACEHOLDER_SPECS.size].third
                )
                value = working.toList()
            }
        }
    }
}

@Composable
fun StyledIconGrid4x4(
    icons: List<PreviewIconSource>,
    style: IconPackStyle,
    modifier: Modifier = Modifier,
    tileSpacing: Dp = 10.dp
) {
    val context = LocalContext.current
    val bgImage by produceState<ImageBitmap?>(initialValue = null, key1 = style.bgImageUri, key2 = style.bgMode) {
        value = if (style.bgMode == IconBgMode.IMAGE && !style.bgImageUri.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(style.bgImageUri)
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, bounds)
                    }
                    var sample = 1
                    while (bounds.outWidth / sample > 256 && bounds.outHeight / sample > 256) {
                        sample *= 2
                    }
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        } else {
            null
        }
    }

    val padded = remember(icons) {
        if (icons.size >= 16) icons.take(16)
        else icons + buildPlaceholderIcons(16 - icons.size)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tileSpacing)
    ) {
        for (row in 0 until 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(tileSpacing)
            ) {
                for (col in 0 until 4) {
                    val item = padded[row * 4 + col]
                    StyledIconTile(
                        source = item,
                        style = style,
                        bgImage = bgImage,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun StyledIconTile(
    source: PreviewIconSource,
    style: IconPackStyle,
    bgImage: ImageBitmap? = null,
    modifier: Modifier = Modifier
) {
    val tileShape = remember(style.shape, style.cornerRadiusFraction) {
        shapeForStyle(style.shape, style.cornerRadiusFraction)
    }
    val tintFilter = remember(style.tintColorArgb, style.tintStrength) {
        buildTintColorFilter(Color(style.tintColorArgb), style.tintStrength)
    }
    val imageBitmap = remember(source.bitmap) {
        source.bitmap?.asImageBitmap()
    }

    val shadowPaint = remember {
        AndroidPaint().apply {
            isAntiAlias = true
            color = android.graphics.Color.TRANSPARENT
        }
    }

    Box(
        modifier = modifier
            .drawBehind {
                if (style.shadowStrength > 0.01f) {
                    val blurPx = style.shadowBlurDp.dp.toPx().coerceAtLeast(0.5f)
                    val offsetPx = style.shadowOffsetDp.dp.toPx()
                    val alphaInt = (style.shadowStrength.coerceIn(0f, 1f) * 210f).roundToInt()
                    val shadowColor = android.graphics.Color.argb(alphaInt, 0, 0, 0)
                    shadowPaint.setShadowLayer(blurPx, 0f, offsetPx, shadowColor)
                    val cornerPx = when (style.shape) {
                        IconShapeMode.CIRCLE -> size.minDimension / 2f
                        else -> size.minDimension * style.cornerRadiusFraction
                    }
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawRoundRect(
                            0f,
                            0f,
                            size.width,
                            size.height,
                            cornerPx,
                            cornerPx,
                            shadowPaint
                        )
                    }
                }
            }
            .clip(tileShape)
    ) {
        // Background layer (solid, gradient, or image) with blur
        val bgModifier = Modifier
            .fillMaxSize()
            .let { mod ->
                if (style.blurDp > 0.5f) mod.blur(style.blurDp.dp) else mod
            }

        when {
            style.bgMode == IconBgMode.IMAGE && bgImage != null -> {
                Image(
                    bitmap = bgImage,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = bgModifier
                )
            }

            style.bgMode == IconBgMode.GRADIENT -> {
                Box(
                    modifier = bgModifier.background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(style.bgGradientStartArgb),
                                Color(style.bgGradientEndArgb)
                            )
                        )
                    )
                )
            }

            else -> {
                Box(modifier = bgModifier.background(Color(style.bgColorArgb)))
            }
        }

        // Subtle frosted glass sheen over background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.White.copy(alpha = (style.blurDp / 24f) * 0.07f)
                )
        )

        // Foreground app icon scaled & tinted
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val scale = style.iconScale.coerceIn(0.4f, 1.0f)
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = source.label,
                    colorFilter = tintFilter,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(scale)
                )
            } else {
                val baseColor = Color(source.fallbackColorArgb)
                val tinted = if (style.tintStrength > 0.01f) {
                    lerpColor(baseColor, Color(style.tintColorArgb), style.tintStrength)
                } else {
                    baseColor
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize(scale * 0.86f)
                        .clip(RoundedCornerShape(28))
                        .background(tinted.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = source.fallbackGlyph,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = tinted
                    )
                }
            }
        }

        // Top-left glass highlight
        if (style.highlightStrength > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = style.highlightStrength * 0.45f),
                                Color.White.copy(alpha = style.highlightStrength * 0.10f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Specular inner border
        if (style.borderWidthDp > 0.1f && style.borderAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        BorderStroke(
                            width = style.borderWidthDp.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = style.borderAlpha),
                                    Color.White.copy(alpha = style.borderAlpha * 0.22f),
                                    Color(style.tintColorArgb).copy(alpha = style.borderAlpha * 0.5f)
                                )
                            )
                        ),
                        shape = tileShape
                    )
            )
        }
    }
}

private fun shapeForStyle(shape: IconShapeMode, radiusFraction: Float): Shape {
    return when (shape) {
        IconShapeMode.CIRCLE -> CircleShape
        IconShapeMode.ROUNDED_SQUARE -> {
            val pct = (radiusFraction * 100f).roundToInt().coerceIn(4, 50)
            RoundedCornerShape(percent = pct)
        }
        IconShapeMode.SQUIRCLE -> GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            val r = (minOf(w, h) * radiusFraction.coerceIn(0.10f, 0.48f))
            val c = r * 0.22f
            val path = Path().apply {
                moveTo(r, 0f)
                lineTo(w - r, 0f)
                cubicTo(w - c, 0f, w, c, w, r)
                lineTo(w, h - r)
                cubicTo(w, h - c, w - c, h, w - r, h)
                lineTo(r, h)
                cubicTo(c, h, 0f, h - c, 0f, h - r)
                lineTo(0f, r)
                cubicTo(0f, c, c, 0f, r, 0f)
                close()
            }
            addPath(path)
        }
    }
}

private fun buildTintColorFilter(tint: Color, strength: Float): ColorFilter? {
    val s = strength.coerceIn(0f, 1f)
    if (s <= 0.01f) return null
    val inv = 1f - s
    val r = tint.red * s * 255f
    val g = tint.green * s * 255f
    val b = tint.blue * s * 255f
    val matrix = ColorMatrix(
        floatArrayOf(
            inv, 0f, 0f, 0f, r,
            0f, inv, 0f, 0f, g,
            0f, 0f, inv, 0f, b,
            0f, 0f, 0f, 1f, 0f
        )
    )
    return ColorFilter.colorMatrix(matrix)
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * t,
        green = start.green + (end.green - start.green) * t,
        blue = start.blue + (end.blue - start.blue) * t,
        alpha = start.alpha + (end.alpha - start.alpha) * t
    )
}
