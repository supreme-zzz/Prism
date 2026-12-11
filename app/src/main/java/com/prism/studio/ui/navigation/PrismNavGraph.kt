package com.prism.studio.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.prism.studio.AppContainer
import com.prism.studio.data.PrismUiSettings
import com.prism.studio.ui.screens.AppIconsGridScreen
import com.prism.studio.ui.screens.MainMenuScreen
import com.prism.studio.ui.screens.OthersStubScreen
import com.prism.studio.ui.screens.SettingsScreen
import com.prism.studio.ui.screens.reflect.CreateScreen
import com.prism.studio.ui.screens.reflect.IconPackStyle
import com.prism.studio.ui.screens.reflect.ReflectScreen

object PrismRoutes {
    const val MAIN_MENU = "main_menu"
    const val REFLECT = "reflect"
    const val CREATE = "create"
    const val SETTINGS = "settings"
    const val OTHERS = "others"
    const val ICONS_GRID = "icons_grid"
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PrismNavGraph(
    container: AppContainer,
    settings: PrismUiSettings
) {
    val navController = rememberNavController()
    var pendingCreateStyle by remember { mutableStateOf<IconPackStyle?>(null) }

    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = PrismRoutes.MAIN_MENU
        ) {
            composable(PrismRoutes.MAIN_MENU) {
                MainMenuScreen(
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onOpenReflect = { navController.navigate(PrismRoutes.REFLECT) },
                    onOpenSettings = { navController.navigate(PrismRoutes.SETTINGS) },
                    onOpenOthers = { navController.navigate(PrismRoutes.OTHERS) },
                    onOpenIconGrid = { navController.navigate(PrismRoutes.ICONS_GRID) }
                )
            }

            composable(PrismRoutes.REFLECT) {
                ReflectScreen(
                    appDiscovery = container.appDiscovery,
                    iconExtractor = container.iconExtractor,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onOpenCreate = { style ->
                        pendingCreateStyle = style
                        navController.navigate(PrismRoutes.CREATE)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(PrismRoutes.CREATE) {
                CreateScreen(
                    initialStyle = pendingCreateStyle,
                    appDiscovery = container.appDiscovery,
                    iconExtractor = container.iconExtractor,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(PrismRoutes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    repository = container.settingsRepository,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(PrismRoutes.OTHERS) {
                OthersStubScreen(
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(PrismRoutes.ICONS_GRID) {
                AppIconsGridScreen(
                    permissionGate = container.permissionGate,
                    appDiscovery = container.appDiscovery,
                    iconExtractor = container.iconExtractor,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
