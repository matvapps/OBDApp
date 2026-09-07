package com.matvappstudio.brrrum.presentation.y_compose_ui.base

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.AppToolbar
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.BlurryScene
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.LocalAppExitHandler
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun BaseScreen(
    title: String = "",
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    useTopPadding: Boolean = true,
    content: @Composable () -> Unit
) {
    val hazeState = rememberHazeState()
    val isPreview = LocalInspectionMode.current

    val finalOnBackClick: (() -> Unit)? = if (onBackClick != null) {
        onBackClick
    } else if (!isPreview) {
        val navController = LocalNavController.current
        val exitHandler = LocalAppExitHandler.current
        val canGoBack = navController.previousBackStackEntry != null
        
        if (canGoBack) {
            { 
                navController.popBackStack()
                Unit
            }
        } else {
            null // Приховуємо іконку на головному екрані
        }
    } else null

    AppTheme {
        BlurryScene {
            Box(Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (isPreview) Modifier else Modifier.hazeSource(hazeState))
                ) {
                    Image(
                        painter = rememberAppPainter(id = R.drawable.app_bg_2),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = 0.dp,
                                top = if (useTopPadding) FullToolbarHeight else 0.dp,
                                end = 0.dp,
                                bottom = 0.dp
                            )
                    ) {
                        content()
                    }
                }

                AppToolbar(
                    title = title,
                    onNavigationClick = finalOnBackClick,
                    actions = actions,
                    hazeState = hazeState
                )
            }
        }
    }
}
