package com.prism.studio.ui.screens.reflect

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

enum class IconShapeMode(val label: String) {
    ROUNDED_SQUARE("Rounded"),
    SQUIRCLE("Squircle"),
    CIRCLE("Circle")
}

enum class IconBgMode(val label: String) {
    SOLID("Solid"),
    GRADIENT("Gradient"),
    IMAGE("Image")
}

data class IconPackStyle(
    val id: String,
    val name: String,
    val author: String,
    val bgMode: IconBgMode = IconBgMode.GRADIENT,
    val bgColorArgb: Long = 0xFF151C2C,
    val bgGradientStartArgb: Long = 0xFF1E293B,
    val bgGradientEndArgb: Long = 0xFF0F172A,
    val bgImageUri: String? = null,
    val tintColorArgb: Long = 0xFF7DD3FC,
    val tintStrength: Float = 0.22f,
    val shadowStrength: Float = 0.45f,
    val shadowBlurDp: Float = 10f,
    val shadowOffsetDp: Float = 4f,
    val blurDp: Float = 10f,
    val cornerRadiusFraction: Float = 0.26f,
    val borderWidthDp: Float = 1.2f,
    val borderAlpha: Float = 0.32f,
    val highlightStrength: Float = 0.38f,
    val iconScale: Float = 0.72f,
    val shape: IconShapeMode = IconShapeMode.SQUIRCLE
)

data class IconPackPreset(
    val style: IconPackStyle,
    val isBuiltIn: Boolean
)

val BUILT_IN_PACKS: List<IconPackPreset> = listOf(
    IconPackPreset(
        isBuiltIn = true,
        style = IconPackStyle(
            id = "builtin_frosted_prism",
            name = "Frosted Prism",
            author = "Prism Studio",
            bgMode = IconBgMode.GRADIENT,
            bgColorArgb = 0xFF162238,
            bgGradientStartArgb = 0xFF1F3456,
            bgGradientEndArgb = 0xFF0D1526,
            tintColorArgb = 0xFF7DD3FC,
            tintStrength = 0.20f,
            shadowStrength = 0.45f,
            shadowBlurDp = 10f,
            shadowOffsetDp = 4f,
            blurDp = 12f,
            cornerRadiusFraction = 0.26f,
            borderWidthDp = 1.3f,
            borderAlpha = 0.36f,
            highlightStrength = 0.42f,
            iconScale = 0.72f,
            shape = IconShapeMode.SQUIRCLE
        )
    ),
    IconPackPreset(
        isBuiltIn = true,
        style = IconPackStyle(
            id = "builtin_obsidian_glass",
            name = "Obsidian Glass",
            author = "Prism Studio",
            bgMode = IconBgMode.SOLID,
            bgColorArgb = 0xFF10131C,
            bgGradientStartArgb = 0xFF161B28,
            bgGradientEndArgb = 0xFF090B10,
            tintColorArgb = 0xFFCBD5E1,
            tintStrength = 0.14f,
            shadowStrength = 0.65f,
            shadowBlurDp = 14f,
            shadowOffsetDp = 5f,
            blurDp = 8f,
            cornerRadiusFraction = 0.22f,
            borderWidthDp = 1.0f,
            borderAlpha = 0.22f,
            highlightStrength = 0.26f,
            iconScale = 0.70f,
            shape = IconShapeMode.ROUNDED_SQUARE
        )
    ),
    IconPackPreset(
        isBuiltIn = true,
        style = IconPackStyle(
            id = "builtin_aurora_mint",
            name = "Aurora Mint",
            author = "Prism Studio",
            bgMode = IconBgMode.GRADIENT,
            bgColorArgb = 0xFF0B2E2B,
            bgGradientStartArgb = 0xFF115E59,
            bgGradientEndArgb = 0xFF0B1F2A,
            tintColorArgb = 0xFF34D399,
            tintStrength = 0.28f,
            shadowStrength = 0.40f,
            shadowBlurDp = 9f,
            shadowOffsetDp = 3f,
            blurDp = 14f,
            cornerRadiusFraction = 0.30f,
            borderWidthDp = 1.4f,
            borderAlpha = 0.34f,
            highlightStrength = 0.45f,
            iconScale = 0.74f,
            shape = IconShapeMode.SQUIRCLE
        )
    ),
    IconPackPreset(
        isBuiltIn = true,
        style = IconPackStyle(
            id = "builtin_solar_amber",
            name = "Solar Amber",
            author = "Prism Studio",
            bgMode = IconBgMode.GRADIENT,
            bgColorArgb = 0xFF2B1C0E,
            bgGradientStartArgb = 0xFF78350F,
            bgGradientEndArgb = 0xFF1C120C,
            tintColorArgb = 0xFFFBBF24,
            tintStrength = 0.25f,
            shadowStrength = 0.50f,
            shadowBlurDp = 11f,
            shadowOffsetDp = 4f,
            blurDp = 10f,
            cornerRadiusFraction = 0.50f,
            borderWidthDp = 1.5f,
            borderAlpha = 0.38f,
            highlightStrength = 0.40f,
            iconScale = 0.68f,
            shape = IconShapeMode.CIRCLE
        )
    ),
    IconPackPreset(
        isBuiltIn = true,
        style = IconPackStyle(
            id = "builtin_rose_quartz",
            name = "Rose Quartz",
            author = "Prism Studio",
            bgMode = IconBgMode.GRADIENT,
            bgColorArgb = 0xFF2C1327,
            bgGradientStartArgb = 0xFF701A75,
            bgGradientEndArgb = 0xFF1F102E,
            tintColorArgb = 0xFFF472B6,
            tintStrength = 0.30f,
            shadowStrength = 0.42f,
            shadowBlurDp = 10f,
            shadowOffsetDp = 3f,
            blurDp = 15f,
            cornerRadiusFraction = 0.28f,
            borderWidthDp = 1.2f,
            borderAlpha = 0.34f,
            highlightStrength = 0.46f,
            iconScale = 0.74f,
            shape = IconShapeMode.ROUNDED_SQUARE
        )
    )
)

/**
 * Encodes and decodes 30-bit PRSM#A"XXXXXX" share codes using Crockford Base32.
 * Bit layout (30 bits):
 * blur(4) | tintHue(6) | tintAlpha(3) | corner(4) | border(2) |
 * highlight(3) | shadow(2) | shape(2) | bgMode(2) | iconScale(2)
 */
object PrsmCodeCodec {
    private const val PREFIX = "PRSM#A"
    private const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"

    fun looksLikeCode(input: String): Boolean {
        return input.trim().uppercase().startsWith("PRSM#")
    }

    fun encode(style: IconPackStyle): String {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(Color(style.tintColorArgb).toArgb(), hsv)

        val blur4 = quantize(style.blurDp / 24f, 15)
        val hue6 = quantize(hsv[0] / 360f, 63)
        val alpha3 = quantize(style.tintStrength, 7)
        val corner4 = quantize((style.cornerRadiusFraction - 0.08f) / 0.42f, 15)
        val border2 = quantize(style.borderWidthDp / 4f, 3)
        val highlight3 = quantize(style.highlightStrength, 7)
        val shadow2 = quantize(style.shadowStrength, 3)
        val shape2 = when (style.shape) {
            IconShapeMode.ROUNDED_SQUARE -> 0
            IconShapeMode.SQUIRCLE -> 1
            IconShapeMode.CIRCLE -> 2
        }
        val bg2 = when (style.bgMode) {
            IconBgMode.SOLID -> 0
            IconBgMode.GRADIENT -> 1
            IconBgMode.IMAGE -> 2
        }
        val scale2 = quantize((style.iconScale - 0.45f) / 0.55f, 3)

        var bits = 0
        bits = (bits shl 4) or blur4
        bits = (bits shl 6) or hue6
        bits = (bits shl 3) or alpha3
        bits = (bits shl 4) or corner4
        bits = (bits shl 2) or border2
        bits = (bits shl 3) or highlight3
        bits = (bits shl 2) or shadow2
        bits = (bits shl 2) or shape2
        bits = (bits shl 2) or bg2
        bits = (bits shl 2) or scale2

        val chars = CharArray(6)
        for (i in 5 downTo 0) {
            chars[i] = ALPHABET[bits and 0x1F]
            bits = bits ushr 5
        }
        return "$PREFIX\"${String(chars)}\""
    }

    fun decode(raw: String): IconPackStyle? {
        val trimmed = raw.trim()
        if (!trimmed.uppercase().startsWith(PREFIX)) return null

        val body = trimmed.substring(PREFIX.length)
            .trim()
            .trim('"', '\u201C', '\u201D', '\'', ' ')
            .uppercase()

        if (body.length != 6) return null

        var bits = 0
        for (ch in body) {
            val idx = ALPHABET.indexOf(ch)
            if (idx < 0) return null
            bits = (bits shl 5) or idx
        }

        val scale2 = bits and 0x3; bits = bits ushr 2
        val bg2 = bits and 0x3; bits = bits ushr 2
        val shape2 = bits and 0x3; bits = bits ushr 2
        val shadow2 = bits and 0x3; bits = bits ushr 2
        val highlight3 = bits and 0x7; bits = bits ushr 3
        val border2 = bits and 0x3; bits = bits ushr 2
        val corner4 = bits and 0xF; bits = bits ushr 4
        val alpha3 = bits and 0x7; bits = bits ushr 3
        val hue6 = bits and 0x3F; bits = bits ushr 6
        val blur4 = bits and 0xF

        val hue = (hue6 / 63f) * 360f
        val tintColorInt = android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.58f, 0.96f))
        val darkStartInt = android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.62f, 0.28f))
        val darkEndInt = android.graphics.Color.HSVToColor(floatArrayOf((hue + 24f) % 360f, 0.55f, 0.14f))

        val shape = when (shape2) {
            0 -> IconShapeMode.ROUNDED_SQUARE
            2 -> IconShapeMode.CIRCLE
            else -> IconShapeMode.SQUIRCLE
        }
        val bgMode = when (bg2) {
            0 -> IconBgMode.SOLID
            else -> IconBgMode.GRADIENT
        }

        return IconPackStyle(
            id = "code_${body}",
            name = "Shared $body",
            author = "PRSM Code",
            bgMode = bgMode,
            bgColorArgb = darkStartInt.toLong() and 0xFFFFFFFFL,
            bgGradientStartArgb = darkStartInt.toLong() and 0xFFFFFFFFL,
            bgGradientEndArgb = darkEndInt.toLong() and 0xFFFFFFFFL,
            tintColorArgb = tintColorInt.toLong() and 0xFFFFFFFFL,
            tintStrength = alpha3 / 7f,
            shadowStrength = shadow2 / 3f,
            shadowBlurDp = 6f + (shadow2 * 3f),
            shadowOffsetDp = 2f + shadow2.toFloat(),
            blurDp = (blur4 / 15f) * 24f,
            cornerRadiusFraction = 0.08f + (corner4 / 15f) * 0.42f,
            borderWidthDp = (border2 / 3f) * 3f,
            borderAlpha = 0.14f + (border2 / 3f) * 0.30f,
            highlightStrength = highlight3 / 7f,
            iconScale = 0.45f + (scale2 / 3f) * 0.55f,
            shape = shape
        )
    }

    private fun quantize(norm: Float, max: Int): Int {
        return (norm.coerceIn(0f, 1f) * max).roundToInt().coerceIn(0, max)
    }
}

class LocalPresetStore(context: Context) {
    private val prefs = context.getSharedPreferences("prism_saved_presets", Context.MODE_PRIVATE)

    fun loadSaved(): List<IconPackPreset> {
        val raw = prefs.getString("presets_json", null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        IconPackPreset(
                            isBuiltIn = false,
                            style = IconPackStyle(
                                id = obj.getString("id"),
                                name = obj.getString("name"),
                                author = obj.optString("author", "You"),
                                bgMode = runCatching {
                                    IconBgMode.valueOf(obj.getString("bgMode"))
                                }.getOrDefault(IconBgMode.GRADIENT),
                                bgColorArgb = obj.getLong("bgColorArgb"),
                                bgGradientStartArgb = obj.getLong("bgGradientStartArgb"),
                                bgGradientEndArgb = obj.getLong("bgGradientEndArgb"),
                                bgImageUri = obj.optString("bgImageUri").ifBlank { null },
                                tintColorArgb = obj.getLong("tintColorArgb"),
                                tintStrength = obj.getDouble("tintStrength").toFloat(),
                                shadowStrength = obj.getDouble("shadowStrength").toFloat(),
                                shadowBlurDp = obj.getDouble("shadowBlurDp").toFloat(),
                                shadowOffsetDp = obj.getDouble("shadowOffsetDp").toFloat(),
                                blurDp = obj.getDouble("blurDp").toFloat(),
                                cornerRadiusFraction = obj.getDouble("cornerRadiusFraction").toFloat(),
                                borderWidthDp = obj.getDouble("borderWidthDp").toFloat(),
                                borderAlpha = obj.getDouble("borderAlpha").toFloat(),
                                highlightStrength = obj.getDouble("highlightStrength").toFloat(),
                                iconScale = obj.getDouble("iconScale").toFloat(),
                                shape = runCatching {
                                    IconShapeMode.valueOf(obj.getString("shape"))
                                }.getOrDefault(IconShapeMode.SQUIRCLE)
                            )
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun savePreset(style: IconPackStyle) {
        val existing = loadSaved().filterNot { it.style.id == style.id }
        val updated = listOf(IconPackPreset(style = style, isBuiltIn = false)) + existing
        val array = JSONArray()
        updated.forEach { preset ->
            val s = preset.style
            val obj = JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("author", s.author)
                put("bgMode", s.bgMode.name)
                put("bgColorArgb", s.bgColorArgb)
                put("bgGradientStartArgb", s.bgGradientStartArgb)
                put("bgGradientEndArgb", s.bgGradientEndArgb)
                put("bgImageUri", s.bgImageUri ?: "")
                put("tintColorArgb", s.tintColorArgb)
                put("tintStrength", s.tintStrength.toDouble())
                put("shadowStrength", s.shadowStrength.toDouble())
                put("shadowBlurDp", s.shadowBlurDp.toDouble())
                put("shadowOffsetDp", s.shadowOffsetDp.toDouble())
                put("blurDp", s.blurDp.toDouble())
                put("cornerRadiusFraction", s.cornerRadiusFraction.toDouble())
                put("borderWidthDp", s.borderWidthDp.toDouble())
                put("borderAlpha", s.borderAlpha.toDouble())
                put("highlightStrength", s.highlightStrength.toDouble())
                put("iconScale", s.iconScale.toDouble())
                put("shape", s.shape.name)
            }
            array.put(obj)
        }
        prefs.edit().putString("presets_json", array.toString()).apply()
    }
}
