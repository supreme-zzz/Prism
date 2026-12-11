package com.prism.studio.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.prism.studio.ui.components.GlassCard
import com.prism.studio.ui.theme.LocalPrismStyle

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MainMenuScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onOpenReflect: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOthers: () -> Unit,
    onOpenIconGrid: () -> Unit
) {
    val style = LocalPrismStyle.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(modifier = Modifier.padding(bottom = 8.dp)) {
            Text(
                text = "Prism",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "On-device icon pack studio",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        with(sharedTransitionScope) {
            MenuGlassButton(
                title = "Reflect",
                subtitle = "Browse packs and launch the icon studio",
                icon = Icons.Outlined.AutoAwesome,
                accentTint = true,
                modifier = Modifier.sharedBounds(
                    rememberSharedContentState(key = "card-reflect"),
                    animatedVisibilityScope = animatedVisibilityScope
                ),
                onClick = onOpenReflect
            )

            MenuGlassButton(
                title = "Settings",
                subtitle = "Accent, glass blur, animation, AMOLED black",
                icon = Icons.Outlined.Tune,
                modifier = Modifier.sharedBounds(
                    rememberSharedContentState(key = "card-settings"),
                    animatedVisibilityScope = animatedVisibilityScope
                ),
                onClick = onOpenSettings
            )

            MenuGlassButton(
                title = "Others",
                subtitle = "Updater, share codes, backup and diagnostics",
                icon = Icons.Outlined.Extension,
                modifier = Modifier.sharedBounds(
                    rememberSharedContentState(key = "card-others"),
                    animatedVisibilityScope = animatedVisibilityScope
                ),
                onClick = onOpenOthers
            )

            Spacer(modifier = Modifier.height(4.dp))

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .sharedBounds(
                        rememberSharedContentState(key = "card-icons-grid"),
                        animatedVisibilityScope = animatedVisibilityScope
                    ),
                onClick = onOpenIconGrid
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Apps,
                        contentDescription = null,
                        tint = style.accent,
                        modifier = Modifier.size(26.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Installed App Icons",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Pipeline steps 1–3: query, extract & inspect drawables",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuGlassButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentTint: Boolean = false,
    onClick: () -> Unit
) {
    val style = LocalPrismStyle.current

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .height(116.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accentTint) style.accent else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(32.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
