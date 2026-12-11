package com.prism.studio.ui.screens.reflect

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prism.studio.pipeline.step02_discovery.AppDiscovery
import com.prism.studio.pipeline.step03_extraction.IconExtractor
import com.prism.studio.ui.components.GlassCard
import com.prism.studio.ui.theme.LocalPrismStyle

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ReflectScreen(
    appDiscovery: AppDiscovery,
    iconExtractor: IconExtractor,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onOpenCreate: (IconPackStyle?) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val styleTokens = LocalPrismStyle.current
    val haptics = LocalHapticFeedback.current
    val presetStore = remember(context) { LocalPresetStore(context) }

    var savedPresets by remember { mutableStateOf(presetStore.loadSaved()) }
    LaunchedEffect(Unit) {
        savedPresets = presetStore.loadSaved()
    }

    val allPacks = remember(savedPresets) {
        BUILT_IN_PACKS + savedPresets
    }

    val previewIcons by rememberLoadedPreviewIcons(
        appDiscovery = appDiscovery,
        iconExtractor = iconExtractor,
        count = 16
    )

    var searchQuery by remember { mutableStateOf("") }
    var codeError by remember { mutableStateOf<String?>(null) }
    var appliedPackId by remember { mutableStateOf<String?>(null) }

    val isPrsmQuery = remember(searchQuery) { PrsmCodeCodec.looksLikeCode(searchQuery) }

    val filteredPacks = remember(allPacks, searchQuery, isPrsmQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty() || isPrsmQuery) {
            allPacks
        } else {
            allPacks.filter {
                it.style.name.contains(q, ignoreCase = true) ||
                    it.style.author.contains(q, ignoreCase = true)
            }
        }
    }

    fun tapHaptic() {
        if (styleTokens.hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun tryOpenCode(raw: String) {
        val decoded = PrsmCodeCodec.decode(raw)
        if (decoded != null) {
            codeError = null
            tapHaptic()
            onOpenCreate(decoded)
        } else {
            codeError = "Invalid PRSM code. Expected format: PRSM#A\"7K2M9Q\""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        with(sharedTransitionScope) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .sharedBounds(
                        rememberSharedContentState(key = "card-reflect"),
                        animatedVisibilityScope = animatedVisibilityScope
                    ),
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
                        text = "Reflect",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Built-in & saved packs · ${allPacks.size} styles",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                codeError = null
            },
            placeholder = { Text("Search packs or paste PRSM#A\"XXXXXX\"") },
            leadingIcon = {
                Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        searchQuery = ""
                        codeError = null
                    }) {
                        Icon(imageVector = Icons.Outlined.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    if (PrsmCodeCodec.looksLikeCode(searchQuery)) {
                        tryOpenCode(searchQuery)
                    }
                }
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (isPrsmQuery) {
            Spacer(modifier = Modifier.height(8.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                onClick = { tryOpenCode(searchQuery) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = styleTokens.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Load style code in Create",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "Open",
                        style = MaterialTheme.typography.labelMedium,
                        color = styleTokens.accent
                    )
                }
            }
        }

        codeError?.let { err ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = err,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                tapHaptic()
                onOpenCreate(null)
            },
            shape = RoundedCornerShape(styleTokens.cornerRadiusDp),
            colors = ButtonDefaults.buttonColors(
                containerColor = styleTokens.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Create New Pack",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = filteredPacks,
                key = { it.style.id }
            ) { preset ->
                val isApplied = appliedPackId == preset.style.id
                PackCard(
                    preset = preset,
                    icons = previewIcons,
                    isApplied = isApplied,
                    onApply = {
                        tapHaptic()
                        appliedPackId = preset.style.id
                    },
                    onEditInCreate = {
                        tapHaptic()
                        onOpenCreate(preset.style)
                    }
                )
            }

            if (filteredPacks.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "No matching icon packs",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Clear the search bar or tap Create New Pack to design your own style.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PackCard(
    preset: IconPackPreset,
    icons: List<PreviewIconSource>,
    isApplied: Boolean,
    onApply: () -> Unit,
    onEditInCreate: () -> Unit
) {
    val styleTokens = LocalPrismStyle.current

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onEditInCreate
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StyledIconGrid4x4(
                icons = icons,
                style = preset.style,
                tileSpacing = 10.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = preset.style.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val originLabel = if (preset.isBuiltIn) "Built-in" else "Saved preset"
                    Text(
                        text = "${preset.style.author} · $originLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onEditInCreate) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Customize in Create"
                    )
                }

                if (isApplied) {
                    OutlinedButton(
                        onClick = onApply,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = styleTokens.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Applied", color = styleTokens.accent)
                    }
                } else {
                    Button(
                        onClick = onApply,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = styleTokens.accent,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(if (preset.isBuiltIn) "Apply" else "Download")
                    }
                }
            }
        }
    }
}
