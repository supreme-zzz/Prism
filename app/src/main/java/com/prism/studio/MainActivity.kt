package com.prism.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prism.studio.data.PrismUiSettings
import com.prism.studio.ui.components.AnimatedGlassBackground
import com.prism.studio.ui.navigation.PrismNavGraph
import com.prism.studio.ui.theme.PrismTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as PrismApp).container

        setContent {
            val settings by container.settingsRepository.settingsFlow
                .collectAsStateWithLifecycle(initialValue = PrismUiSettings())

            PrismTheme(settings = settings) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedGlassBackground(settings = settings)
                    PrismNavGraph(
                        container = container,
                        settings = settings
                    )
                }
            }
        }
    }
}
