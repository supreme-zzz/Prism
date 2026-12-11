package com.prism.studio.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.prism.studio.data.FontChoice
import com.prism.studio.data.PrismUiSettings
import com.prism.studio.data.SettingsRepository
import com.prism.studio.ui.components.GlassCard
import com.prism.studio.ui.theme.LocalPrismStyle
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val AccentSwatches = listOf(
    0xFF7DD3FC, // Sky
    0xFFA78BFA, // Violet
    0xFF34D399, // Mint
    0xFFF472B6, // Rose
    0xFFFBBF24, // Amber
    0xFF60A5FA  // Cobalt
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SettingsScreen(
    settings: PrismUiSettings,
    repository: SettingsRepository,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val style = LocalPrismStyle.current

    fun update(transform: (PrismUiSettings) -> PrismUiSettings) {
        scope.launch { repository.update(transform) }
    }

    fun tapHaptic() {
        if (settings.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        with(sharedTransitionScope) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .sharedBounds(
                        rememberSharedContentState(key = "card-settings"),
                        animatedVisibilityScope = animatedVisibilityScope
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Accent Color", style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AccentSwatches.forEach { argb ->
                        val selected = settings.accentColorArgb == argb
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    tapHaptic()
                                    update { it.copy(accentColorArgb = argb) }
                                }
                        )
                    }
                }
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LabeledSlider(
                    title = "Glass Blur Strength",
                    valueLabel = "${settings.glassBlurStrength.roundToInt()} dp",
                    value = settings.glassBlurStrength,
                    range = 4f..48f,
                    accent = style.accent,
                    onValueChange = { v -> update { it.copy(glassBlurStrength = v) } }
                )

                LabeledSlider(
                    title = "Corner Roundness",
                    valueLabel = "${settings.cornerRoundnessDp.roundToInt()} dp",
                    value = settings.cornerRoundnessDp,
                    range = 8f..36f,
                    accent = style.accent,
                    onValueChange = { v -> update { it.copy(cornerRoundnessDp = v) } }
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SwitchRow(
                    title = "Background Animation",
                    subtitle = "60fps drifting gradient blobs, paused in background",
                    checked = settings.backgroundAnimationEnabled,
                    onCheckedChange = { checked ->
                        tapHaptic()
                        update { it.copy(backgroundAnimationEnabled = checked) }
                    }
                )

                if (settings.backgroundAnimationEnabled) {
                    LabeledSlider(
                        title = "Animation Speed",
                        valueLabel = "${String.format("%.1f", settings.backgroundAnimationSpeed)}x",
                        value = settings.backgroundAnimationSpeed,
                        range = 0.2f..2.5f,
                        accent = style.accent,
                        onValueChange = { v -> update { it.copy(backgroundAnimationSpeed = v) } }
                    )
                }

                SwitchRow(
                    title = "Haptic Feedback",
                    subtitle = "Subtle tactile response on button taps",
                    checked = settings.hapticsEnabled,
                    onCheckedChange = { checked ->
                        update { it.copy(hapticsEnabled = checked) }
                    }
                )

                SwitchRow(
                    title = "AMOLED Black Mode",
                    subtitle = "Pure #000000 canvas behind frosted glass",
                    checked = settings.amoledBlackMode,
                    onCheckedChange = { checked ->
                        tapHaptic()
                        update { it.copy(amoledBlackMode = checked) }
                    }
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Typography", style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FontChoice.entries.forEach { choice ->
                        FilterChip(
                            selected = settings.fontChoice == choice,
                            onClick = {
                                tapHaptic()
                                update { it.copy(fontChoice = choice) }
                            },
                            label = { Text(choice.label) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                valueLabel,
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

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
