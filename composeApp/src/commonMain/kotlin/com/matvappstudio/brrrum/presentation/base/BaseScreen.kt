package com.matvappstudio.brrrum.presentation.base

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.app_bg_2
import com.matvappstudio.brrrum.presentation.components.AppToastHost
import com.matvappstudio.brrrum.presentation.components.AppToolbar
import com.matvappstudio.brrrum.presentation.components.TokenAnimationOverlay
import com.matvappstudio.brrrum.presentation.components.BlurryScene
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.navigation.LocalNavController
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.ScreenOrientation
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.painterResource

@Composable
fun BaseScreen(
    title: String = "",
    onBackClick: (() -> Unit)? = null,
    navigationIcon: Painter? = null,
    tierBrush: Brush? = null,
    actions: @Composable RowScope.() -> Unit = {},
    useTopPadding: Boolean = true,
    showBackBtn: Boolean = true,
    orientation: ScreenOrientation = ScreenOrientation.PORTRAIT,
    content: @Composable () -> Unit
) {
    val hazeState = rememberHazeState()

    var lastClickTime by remember { mutableStateOf(0L) }

    DisposableEffect(orientation) {
        PlatformUtils.setScreenOrientation(orientation)
        onDispose { }
    }

    val navController = LocalNavController.current
    val debouncedBack: (() -> Unit)? = if (onBackClick != null || navController.previousBackStackEntry != null) {
        {
            val now = PlatformUtils.currentTimeMillis()
            if (now - lastClickTime > 700) {
                lastClickTime = now
                if (onBackClick != null) onBackClick() else navController.popBackStack()
            }
        }
    } else null

    AppTheme {
        BlurryScene {
            Box(Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(hazeState)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.app_bg_2),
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
                    onNavigationClick = debouncedBack,
                    showBackBtn = showBackBtn,
                    navigationIcon = navigationIcon,
                    tierBrush = tierBrush,
                    actions = actions,
                    hazeState = hazeState
                )

                AppToastHost()
                TokenAnimationOverlay()
            }
        }
    }
}

