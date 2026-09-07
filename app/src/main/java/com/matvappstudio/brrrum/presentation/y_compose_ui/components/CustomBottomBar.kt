package com.matvappstudio.brrrum.presentation.y_compose_ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.presentation.y_compose_ui.navigation.Screen
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGray
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppGrayDark
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrange
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.y_compose_ui.theme.AppTheme
import com.matvappstudio.brrrum.presentation.y_compose_ui.utils.rememberAppPainter

sealed class BottomNavItem(val screen: Screen, val icon: Int) {
    object Statistics : BottomNavItem(Screen.Statistics, R.drawable.ic_chart)
    object Diagnostics : BottomNavItem(Screen.Diagnostics, R.drawable.ic_engine_base)
    object AiAgent : BottomNavItem(Screen.AiAgent, R.drawable.ic_ai_agent)
    object Garage : BottomNavItem(Screen.Garage, R.drawable.ic_garage)
    object Settings : BottomNavItem(Screen.Settings, R.drawable.ic_settings)
}

@Composable
fun CustomBottomBar(
    currentRoute: String?,
    onNavItemClick: (BottomNavItem) -> Unit
) {
    val items = listOf(
        BottomNavItem.Statistics,
        BottomNavItem.Diagnostics,
        BottomNavItem.AiAgent,
        BottomNavItem.Garage,
        BottomNavItem.Settings
    )

    val barHeight = 76.dp
    val humpHeight = 32.dp
    val humpWidth = 150.dp
    val cornerRadius = 20.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(barHeight + humpHeight)
            .drawBehind {
                val cr = cornerRadius.toPx()
                val hw = humpWidth.toPx()
                val hh = humpHeight.toPx()
                val bh = barHeight.toPx()
                
                val barTopY = size.height - bh
                val humpTopY = barTopY - hh
                val middle = size.width / 2

                val path = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(size.width, size.height)
                    lineTo(size.width, barTopY + cr)
                    
                    arcTo(
                        rect = Rect(size.width - cr * 2, barTopY, size.width, barTopY + cr * 2),
                        startAngleDegrees = 0f,
                        sweepAngleDegrees = -90f,
                        forceMoveTo = false
                    )
                    
                    lineTo(middle + hw / 2, barTopY)
                    
                    cubicTo(
                        x1 = middle + hw / 3.5f, y1 = barTopY,
                        x2 = middle + hw / 4, y2 = humpTopY,
                        x3 = middle, y3 = humpTopY
                    )
                    cubicTo(
                        x1 = middle - hw / 4, y1 = humpTopY,
                        x2 = middle - hw / 3.5f, y2 = barTopY,
                        x3 = middle - hw / 2, y3 = barTopY
                    )
                    
                    lineTo(cr, barTopY)
                    
                    arcTo(
                        rect = Rect(0f, barTopY, cr * 2, barTopY + cr * 2),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = -90f,
                        forceMoveTo = false
                    )
                    
                    close()
                }

                // 1. Glow effect for the top border (Reduced)
                drawIntoCanvas { canvas ->
                    val paint = Paint().asFrameworkPaint().apply {
                        isAntiAlias = true
                        style = android.graphics.Paint.Style.STROKE
                        strokeWidth = 1.dp.toPx()
                        color = Color.White.copy(alpha = 0.08f).toArgb()
                        maskFilter = BlurMaskFilter(6.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                    }
                    canvas.nativeCanvas.drawPath(path.asAndroidPath(), paint)
                }

                // 2. Shadow layer for the entire bar (Reduced)
                drawIntoCanvas { canvas ->
                    val shadowPaint = Paint().asFrameworkPaint().apply {
                        isAntiAlias = true
                        style = android.graphics.Paint.Style.FILL
                        color = AppGrayDark.toArgb()
                        setShadowLayer(15.dp.toPx(), 0f, -4.dp.toPx(), Color.Black.copy(alpha = 0.4f).toArgb())
                    }
                    canvas.nativeCanvas.drawPath(path.asAndroidPath(), shadowPaint)
                }
                
                // 3. Main Background
                drawPath(path, color = AppGrayDark)
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Navigation Content
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                if (index == 2) {
                    Spacer(modifier = Modifier.width(120.dp))
                } else {
                    val isSelected = currentRoute?.contains(item.screen.route) == true
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onNavItemClick(item) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = rememberAppPainter(id = item.icon),
                                contentDescription = null,
                                tint = if (isSelected) Color.White else AppGray,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }

        // AI Agent Button with Subtle Glow
        Box(
            modifier = Modifier
                .padding(bottom = barHeight - 44.dp)
                .size(60.dp)
                .drawBehind {
                    // Reduced Radial Glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AppOrange.copy(alpha = .4f),
                                AppOrange.copy(alpha = .15f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.width * 0.9f
                        ),
                        radius = size.width * 0.9f,
                        center = center
                    )
                }
                .clip(CircleShape)
                .background(AppOrangeBrush)
                .clickable { onNavItemClick(BottomNavItem.AiAgent) }
                .zIndex(1f),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = rememberAppPainter(id = R.drawable.ic_ai_agent),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Preview
@Composable
fun CustomBottomBarPreview() {
    AppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.BottomCenter
        ) {
            CustomBottomBar(currentRoute = Screen.Garage.route) {}
        }
    }
}
