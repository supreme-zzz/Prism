package com.prism.studio.pipeline.step03_extraction

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap
import com.prism.studio.pipeline.step02_discovery.DiscoveredApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pipeline Step 3: Icon Extraction.
 *
 * Loads each discovered app's Drawable on a background thread and normalizes
 * AdaptiveIconDrawable (foreground, background, monochrome), BitmapDrawable,
 * monochrome-only, and missing (null) icons into cached ARGB_8888 Bitmaps.
 */
enum class IconKind {
    ADAPTIVE,
    BITMAP,
    MONOCHROME_ONLY,
    FALLBACK_NULL
}

data class ExtractedIcon(
    val packageName: String,
    val activityName: String,
    val kind: IconKind,
    val composited: Bitmap,
    val foreground: Bitmap? = null,
    val background: Bitmap? = null,
    val monochrome: Bitmap? = null
)

class IconExtractor(
    private val context: Context,
    private val iconSizePx: Int = 192
) {

    private val cache = object : LruCache<String, ExtractedIcon>(160) {}

    suspend fun extract(app: DiscoveredApp): ExtractedIcon = withContext(Dispatchers.IO) {
        val key = "${app.packageName}/${app.activityName}"
        cache.get(key)?.let { return@withContext it }

        val pm = context.packageManager
        val drawable: Drawable? = runCatching {
            app.resolveInfo.loadIcon(pm)
        }.getOrNull() ?: runCatching {
            pm.getApplicationIcon(app.packageName)
        }.getOrNull()

        val extracted = when (drawable) {
            null -> buildNullFallback(app)
            is AdaptiveIconDrawable -> extractAdaptive(app, drawable)
            is BitmapDrawable -> extractBitmap(app, drawable)
            else -> extractGenericDrawable(app, drawable)
        }

        cache.put(key, extracted)
        extracted
    }

    private fun extractAdaptive(
        app: DiscoveredApp,
        drawable: AdaptiveIconDrawable
    ): ExtractedIcon {
        val fgBitmap = drawable.foreground?.let { renderDrawable(it, iconSizePx) }
        val bgBitmap = drawable.background?.let { renderDrawable(it, iconSizePx) }
        val monoBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            drawable.monochrome?.let { renderDrawable(it, iconSizePx) }
        } else {
            null
        }

        val kind = if (fgBitmap == null && bgBitmap == null && monoBitmap != null) {
            IconKind.MONOCHROME_ONLY
        } else {
            IconKind.ADAPTIVE
        }

        val composited = if (kind == IconKind.MONOCHROME_ONLY && monoBitmap != null) {
            composeMonochromeBackdrop(monoBitmap)
        } else {
            renderDrawable(drawable, iconSizePx)
        }

        return ExtractedIcon(
            packageName = app.packageName,
            activityName = app.activityName,
            kind = kind,
            composited = composited,
            foreground = fgBitmap,
            background = bgBitmap,
            monochrome = monoBitmap
        )
    }

    private fun extractBitmap(
        app: DiscoveredApp,
        drawable: BitmapDrawable
    ): ExtractedIcon {
        val raw = drawable.bitmap
        val scaled = if (raw != null && (raw.width != iconSizePx || raw.height != iconSizePx)) {
            Bitmap.createScaledBitmap(raw, iconSizePx, iconSizePx, true)
        } else {
            raw?.copy(Bitmap.Config.ARGB_8888, false) ?: renderDrawable(drawable, iconSizePx)
        }

        return ExtractedIcon(
            packageName = app.packageName,
            activityName = app.activityName,
            kind = IconKind.BITMAP,
            composited = scaled
        )
    }

    private fun extractGenericDrawable(
        app: DiscoveredApp,
        drawable: Drawable
    ): ExtractedIcon {
        val rendered = renderDrawable(drawable, iconSizePx)
        val isMonochrome = isMostlyMonochrome(rendered)
        return ExtractedIcon(
            packageName = app.packageName,
            activityName = app.activityName,
            kind = if (isMonochrome) IconKind.MONOCHROME_ONLY else IconKind.BITMAP,
            composited = if (isMonochrome) composeMonochromeBackdrop(rendered) else rendered,
            monochrome = if (isMonochrome) rendered else null
        )
    }

    private fun buildNullFallback(app: DiscoveredApp): ExtractedIcon {
        val bitmap = Bitmap.createBitmap(iconSizePx, iconSizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(255, 36, 40, 56)
        }
        canvas.drawRect(0f, 0f, iconSizePx.toFloat(), iconSizePx.toFloat(), bgPaint)

        val letter = app.label.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = iconSizePx * 0.42f
        }
        val yPos = (canvas.height / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(letter, canvas.width / 2f, yPos, textPaint)

        return ExtractedIcon(
            packageName = app.packageName,
            activityName = app.activityName,
            kind = IconKind.FALLBACK_NULL,
            composited = bitmap
        )
    }

    private fun composeMonochromeBackdrop(monochromeLayer: Bitmap): Bitmap {
        val bitmap = Bitmap.createBitmap(iconSizePx, iconSizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(255, 28, 32, 46)
        }
        canvas.drawRect(0f, 0f, iconSizePx.toFloat(), iconSizePx.toFloat(), bgPaint)
        canvas.drawBitmap(monochromeLayer, 0f, 0f, Paint(Paint.FILTER_BITMAP_FLAG))
        return bitmap
    }

    private fun renderDrawable(drawable: Drawable, size: Int): Bitmap {
        return drawable.toBitmap(width = size, height = size, config = Bitmap.Config.ARGB_8888)
    }

    private fun isMostlyMonochrome(bitmap: Bitmap): Boolean {
        var sampled = 0
        var colorful = 0
        val step = (bitmap.width / 12).coerceAtLeast(1)
        for (x in 0 until bitmap.width step step) {
            for (y in 0 until bitmap.height step step) {
                val pixel = bitmap.getPixel(x, y)
                if (Color.alpha(pixel) < 32) continue
                sampled++
                val maxCh = maxOf(Color.red(pixel), Color.green(pixel), Color.blue(pixel))
                val minCh = minOf(Color.red(pixel), Color.green(pixel), Color.blue(pixel))
                if (maxCh - minCh > 28) {
                    colorful++
                }
            }
        }
        return sampled > 0 && colorful == 0
    }

    fun clearCache() {
        cache.evictAll()
    }
}
