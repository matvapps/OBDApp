package com.matvappstudio.brrrum.presentation.y_compose_ui.features.test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.BlurryScene
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.AppNavGraph
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.LocalAppExitHandler
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme

class TestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                CompositionLocalProvider(LocalAppExitHandler provides { finish() }) {
                    BlurryScene {
                        AppNavGraph()
                    }
                }
            }
        }
    }
}
