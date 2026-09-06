package com.matvappstudio.brrrum.presentation.y_compose_ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.Typography
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

@Composable
fun AppToolbar(
    title: String = "",
    onNavigationClick: (() -> Unit)? = null,
    navigationIcon: Painter? = null,
    actions: @Composable RowScope.() -> Unit = {},
    hazeState: HazeState? = null
) {
    val isPreview = LocalInspectionMode.current
    
    val navIcon = navigationIcon ?: rememberAppPainter(id = R.drawable.ic_btn_back)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .run {
                if (hazeState != null && !isPreview) {
                    hazeBlur(
                        input = HazeInput.Sources(
                            state = hazeState,
                            selection = HazeSourceSelection.All
                        ),
                        style = HazeBlurStyle {
                            blurRadius(5.dp)
                        }
                    )
                } else this
            }
            .padding(top = 28.dp)

    ) {
        if (onNavigationClick != null) {
            ActionIconButton(
                navIcon
            ) {
                onNavigationClick()
            }
        }

        Text(
            text = title,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 56.dp),
            style = Typography.body1,
            color = Color.White,
            textAlign = TextAlign.Center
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
