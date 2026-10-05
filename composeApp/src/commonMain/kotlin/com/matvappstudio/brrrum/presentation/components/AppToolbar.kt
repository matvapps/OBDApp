package com.matvappstudio.brrrum.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_btn_back
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.presentation.theme.AppBackgroundTop
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.utils.PlatformUtils
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import org.jetbrains.compose.resources.painterResource

val statusBarShift = 0.dp

/**
 * Динамічна константа повної висоти тулбару (з урахуванням статус-бару)
 */
val FullToolbarHeight: Dp
    @Composable
    get() = (Contract.AppToolbarHeight + WindowInsets.statusBars.asPaddingValues().calculateTopPadding() - statusBarShift).coerceAtLeast(0.dp)


@Composable
fun AppToolbar(
    title: String = "",
    onNavigationClick: (() -> Unit)? = null,
    showBackBtn: Boolean = true,
    navigationIcon: Painter? = null,
    tierBrush: Brush? = null,
    onForwardClick: (() -> Unit)? = null,
    forwardIcon: Painter? = null,
    actions: @Composable RowScope.() -> Unit = {},
    hazeState: HazeState? = null
) {
    val isPreview = LocalInspectionMode.current
    val navIcon = navigationIcon ?: painterResource(Res.drawable.ic_btn_back)
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(FullToolbarHeight)
    ) {

        // Фоновий шар (блюр або градієнт якщо блюр не підтримується)
        if (hazeState != null && !isPreview) {
            if (PlatformUtils.isBlurSupported()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeBlur(
                            input = HazeInput.Sources(
                                state = hazeState,
                                selection = HazeSourceSelection.All
                            ),
                            style = HazeBlurStyle {
                                blurRadius(8.dp)
                            }
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    AppBackgroundTop,
                                    AppBackgroundTop.copy(alpha = 0.95f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }

        // Шар з контентом (зміщений під статус-бар)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = (statusBarHeight - statusBarShift).coerceAtLeast(0.dp), start = 4.dp, end = 4.dp)
        ) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackBtn && onNavigationClick != null) {
                    if (navigationIcon != null) {
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(AppTeal.copy(alpha = 0.2f))
                                .clickable { onNavigationClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = navIcon,
                                contentDescription = "Profile",
                                tint = AppTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    } else {
                        ActionIconButton(
                            navIcon
                        ) {
                            onNavigationClick()
                        }
                    }
                }
                if (onForwardClick != null) {
                    val fwdPainter = forwardIcon ?: navIcon
                    IconButton(
                        onClick = onForwardClick,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            painter = fwdPainter,
                            modifier = Modifier
                                .size(56.dp)
                                .padding(10.dp)
                                .graphicsLayer(scaleX = -1f),
                            tint = Color.Unspecified,
                            contentDescription = "Forward"
                        )
                    }
                }
            }

            Text(
                text = title,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 110.dp),
                style = MaterialTheme.typography.body1,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                actions()
            }
        }
    }
}

