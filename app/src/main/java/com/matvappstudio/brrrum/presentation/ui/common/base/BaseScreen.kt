package com.matvappstudio.brrrum.presentation.ui.common.base

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.ui.common.AppToolbar
import com.matvappstudio.brrrum.presentation.ui.common.BlurryScene
import com.matvappstudio.brrrum.presentation.ui.theme.AppTheme


@Composable
fun BaseScreen(
    title: String = "",
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable () -> Unit
) {

    AppTheme {
        BlurryScene {
            Box(
                Modifier.fillMaxSize()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_bg_2),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Scaffold(
                    backgroundColor = Color.Transparent,
                    topBar = {
                        AppToolbar(
                            title = title,
                            onNavigationClick = onBackClick,
                            actions = actions
                        )
                    }
                ) {
                    content()
                }
            }
        }
    }

}