package com.prism.studio.ui.screens.reflect

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prism.studio.pipeline.step02_discovery.AppDiscovery
import com.prism.studio.pipeline.step03_extraction.IconExtractor
import com.prism.studio.ui.components.GlassCard
import com.prism.studio.ui.theme.LocalPrismStyle
import java.util.Locale
import kotlin.math.roundToInt

private val BG_SWATCHES = listOf(
    0xFF10131CL,
    0xFF162238L,
    0xFF0B2E2BL,
    0xFF2B1C0EL,
    0xFF2C1327L,
    0xFF1E1B4BL,
    0xFF27272AL
)

private val TINT_SWATCHES = listOf(
    0xFF7DD3FCL,
    0xFFA78BFAL,
    0xFF34D399L,
    0xFFF472B6L,
    0xFFFBBF24L,
    0xFF60A5FAL,
    0xFFFFFFFFL
)

@Composable
fun CreateScreen(
    initialStyle: IconPackStyle?,
    appDiscovery: AppDiscovery,
    iconExtractor: IconExtractor,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    val styleTokens = LocalPrismStyle.current
    val presetStore = remember(context) { LocalPresetStore(context) }

    var style by remember(initialStyle) {
        mutableStateOf(
            initialStyle ?: BUILT_IN_PACKS.first().style.copy(
                id = "custom_${System.currentTimeMillis()}",
                name = "Custom Prism",
                author = "You"
            )
        )
    }

    val initialHue = remember(initialStyle) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(Color(style.tintColorArgb).toArgb(), hsv)
        hsv[0]
    }
    var tintHue by remember(initialStyle) { mutableFloatStateOf(initialHue) }

    var statusBanner by remember { mutableStateOf<String?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showBuildDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf(style.name) }

    val previewIcons by rememberLoadedPreviewIcons(
        appDiscovery = appDiscovery,
        iconExtractor = iconExtractor,
        count = 16
    )

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            style = style.copy(
                bgMode = IconBgMode.IMAGE,
                bgImageUri = uri.toString()
            )
            statusBanner = "Background image loaded"
        }
    }

    fun tapHaptic() {
        if (styleTokens.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                tapHaptic()
                onBack()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Create",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = style.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Top Half: Live 4x4 Icon Preview
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.44f),
            cornerRadius = 24.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                StyledIconGrid4x4(
                    icons = previewIcons,
                    style = style,
                    tileSpacing = 10.dp,
                    modifier = Modifier.fillMaxWidth(0.86f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        statusBanner?.let { msg ->
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                cornerRadius = 14.dp
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = styleTokens.accent,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Bottom Half: Scrollable Glass Control Panels
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.56f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Actions Row
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                tapHaptic()
                                presetNameInput = style.name
                                showSaveDialog = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Save preset", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        OutlinedButton(
                            onClick = {
                                tapHaptic()
                                val code = PrsmCodeCodec.encode(style)
                                clipboard.setText(AnnotatedString(code))
                                statusBanner = "Copied $code"
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("PRSM code", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Button(
                            onClick = {
                                tapHaptic()
                                showBuildDialog = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = styleTokens.accent,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Build pack", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Background Panel
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Background", style = MaterialTheme.typography.titleLarge)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconBgMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = style.bgMode == mode,
                                    onClick = {
                                        tapHaptic()
                                        style = style.copy(bgMode = mode)
                                    },
                                    label = { Text(mode.label) }
                                )
                            }
                        }

                        when (style.bgMode) {
                            IconBgMode.SOLID -> {
                                ColorSwatchRow(
                                    label = "Solid Color",
                                    swatches = BG_SWATCHES,
                                    selected = style.bgColorArgb,
                                    onSelect = { argb ->
                                        tapHaptic()
                                        style = style.copy(bgColorArgb = argb)
                                    }
                                )
                            }

                            IconBgMode.GRADIENT -> {
                                ColorSwatchRow(
                                    label = "Gradient Start",
                                    swatches = BG_SWATCHES,
                                    selected = style.bgGradientStartArgb,
                                    onSelect = { argb ->
                                        tapHaptic()
                                        style = style.copy(bgGradientStartArgb = argb)
                                    }
                                )
                                ColorSwatchRow(
                                    label = "Gradient End",
                                    swatches = BG_SWATCHES,
                                    selected = style.bgGradientEndArgb,
                                    onSelect = { argb ->
                                        tapHaptic()
                                        style = style.copy(bgGradientEndArgb = argb)
                                    }
                                )
                            }

                            IconBgMode.IMAGE -> {
                                OutlinedButton(
                                    onClick = {
                                        tapHaptic()
                                        imagePickerLauncher.launch(arrayOf("image/*"))
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Image,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (style.bgImageUri == null) "Pick Background Image"
                                        else "Change Background Image"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Color & Tint Panel
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Color", style = MaterialTheme.typography.titleLarge)

                        ColorSwatchRow(
                            label = "Tint Color",
                            swatches = TINT_SWATCHES,
                            selected = style.tintColorArgb,
                            onSelect = { argb ->
                                tapHaptic()
                                val hsv = FloatArray(3)
                                android.graphics.Color.colorToHSV(Color(argb).toArgb(), hsv)
                                tintHue = hsv[0]
                                style = style.copy(tintColorArgb = argb)
                            }
                        )

                        StudioSlider(
                            label = "Tint Hue",
                            valueText = "${tintHue.roundToInt()}°",
                            value = tintHue,
                            range = 0f..360f,
                            accent = styleTokens.accent,
                            onValueChange = { hue ->
                                tintHue = hue
                                val colorInt = android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.58f, 0.96f))
                                style = style.copy(tintColorArgb = colorInt.toLong() and 0xFFFFFFFFL)
                            }
                        )

                        StudioSlider(
                            label = "Tint Strength",
                            valueText = "${(style.tintStrength * 100).roundToInt()}%",
                            value = style.tintStrength,
                            range = 0f..1f,
                            accent = styleTokens.accent,
                            onValueChange = { v -> style = style.copy(tintStrength = v) }
                        )
                    }
                }
            }

            // Shape Panel
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Shape", style = MaterialTheme.typography.titleLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconShapeMode.entries.forEach { shapeMode ->
                                FilterChip(
                                    selected = style.shape == shapeMode,
                                    onClick = {
                                        tapHaptic()
                                        style = style.copy(shape = shapeMode)
                                    },
                                    label = { Text(shapeMode.label) }
                                )
                            }
                        }
                    }
                }
            }

            // Glass, Border, Highlight & Icon Size Panel
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Glass & Geometry", style = MaterialTheme.typography.titleLarge)

                        StudioSlider(
                            label = "Blur",
                            valueText = "${style.blurDp.roundToInt()} dp",
                            value = style.blurDp,
                            range = 0f..24f,
                            accent = styleTokens.accent,
                            onValueChange = { v -> style = style.copy(blurDp = v) }
                        )

                        StudioSlider(
                            label = "Corner Radius",
                            valueText = "${(style.cornerRadiusFraction * 100).roundToInt()}%",
                            value = style.cornerRadiusFraction,
                            range = 0.08f..0.50f,
                            accent = styleTokens.accent,
                            onValueChange = { v -> style = style.copy(cornerRadiusFraction = v) }
                        )

                        StudioSlider(
                            label = "Border",
                            valueText = "${String.format(Locale.US, "%.1f", style.borderWidthDp)} dp",
                            value = style.borderWidthDp,
                            range = 0f..4f,
                            accent = styleTokens.accent,
                            onValueChange = { v -> style = style.copy(borderWidthDp = v) }
                        )

                        StudioSlider(
                            label = "Highlight",
                            valueText = "${(style.highlightStrength * 100).roundToInt()}%",
                            value = style.highlightStrength,
                            range = 0f..1f,
                            accent = styleTokens.accent,
                            onValueChange = { v -> style = style.copy(highlightStrength = v) }
                        )

                        StudioSlider(
                            label = "Icon Size",
                            valueText = "${(style.iconScale * 100).roundToInt()}%",
                            value = style.iconScale,
                            range = 0.45f..1.0f,
                            accent = styleTokens.accent,
                            onValueChange = { v -> style = style.copy(iconScale = v) }
                        )
                    }
                }
            }

            // Shadow Panel
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Shadow", style = MaterialTheme.typography.titleLarge)

                        StudioSlider(
                            label = "Shadow Strength",
                            valueText = "${(style.shadowStrength * 100).roundToInt()}%",
                            value = style.shadowStrength,
                            range = 0f..1f,
                            accent = styleTokens.accent,
                            onValueChange = { v -> style = style.copy(shadowStrength = v) }
                        )

                        StudioSlider(
                            label = "Shadow Blur",
                            valueText = "${style.shadowBlurDp.roundToInt()} dp",
                            value = style.shadowBlurDp,
                            range = 0f..24f,
                            accent = styleTokens.accent,
                            onValueChange = { v -> style = style.copy(shadowBlurDp = v) }
                        )

                        StudioSlider(
                            label = "Shadow Offset",
                            valueText = "${style.shadowOffsetDp.roundToInt()} dp",
                            value = style.shadowOffsetDp,
                            range = -4f..12f,
                            accent = styleTokens.accent,
                            onValueChange = { v -> style = style.copy(shadowOffsetDp = v) }
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Preset") },
            text = {
                OutlinedTextField(
                    value = presetNameInput,
                    onValueChange = { presetNameInput = it },
                    label = { Text("Pack name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val cleanName = presetNameInput.trim().ifEmpty { "Custom Prism" }
                    val savedStyle = style.copy(
                        id = if (style.id.startsWith("builtin_") || style.id.startsWith("code_")) {
                            "preset_${System.currentTimeMillis()}"
                        } else {
                            style.id
                        },
                        name = cleanName,
                        author = "You"
                    )
                    presetStore.savePreset(savedStyle)
                    style = savedStyle
                    showSaveDialog = false
                    statusBanner = "Saved \"$cleanName\" to Reflect"
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showBuildDialog) {
        val encoded = remember(style) { PrsmCodeCodec.encode(style) }
        AlertDialog(
            onDismissRequest = { showBuildDialog = false },
            title = { Text("Build Icon Pack") },
            text = {
                Text(
                    "Pack \"${style.name}\" (${style.shape.label}, ${style.bgMode.label}) is ready.\n\n" +
                        "Share code: $encoded\n\n" +
                        "On-device APK packaging and signing (Pipeline Steps 9–15) are implemented in Phases 3–4."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(encoded))
                    showBuildDialog = false
                    statusBanner = "Copied $encoded"
                }) {
                    Text("Copy Code")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBuildDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    swatches: List<Long>,
    selected: Long,
    onSelect: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            swatches.forEach { argb ->
                val active = selected == argb
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(
                            width = if (active) 2.5.dp else 1.dp,
                            color = if (active) Color.White else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .clickable { onSelect(argb) }
                )
            }
        }
    }
}

@Composable
private fun StudioSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                valueText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent
            )
        )
    }
}
