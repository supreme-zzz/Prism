package com.prism.studio.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.prism.studio.AppContainer
import com.prism.studio.data.PrismUiSettings
import com.prism.studio.ui.screens.AppIconsGridScreen
import com.prism.studio.ui.screens.MainMenuScreen
import com.prism.studio.ui.screens.OthersStubScreen
import com.prism.studio.ui.screens.ReflectStubScreen
import com.prism.studio.ui.screens.SettingsScreen

object PrismRoutes {
    const val MAIN_MENU = "main_menu"
    const val REFLECT = "reflect"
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
                ReflectStubScreen(
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this@composable,
                    onOpenIconGrid = { navController.navigate(PrismRoutes.ICONS_GRID) },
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
