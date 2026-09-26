package com.matvappstudio.brrrum.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.Montserrat

@Composable
fun AppTabSelectorSwitch(
    leftOptionText: String,
    rightOptionText: String,
    isRightSelected: Boolean,
    onSelectionChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val cornerShape = RoundedCornerShape(16.dp)
    val innerShape = RoundedCornerShape(16.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .background(Color(0xFF1E1F22), cornerShape)
            .padding(0.dp)
    ) {
        val totalWidth = maxWidth
        val indicatorWidth = totalWidth / 2

        // Sliding background indicator
        val sliderOffset by animateDpAsState(
            targetValue = if (isRightSelected) indicatorWidth else 0.dp,
            animationSpec = tween(durationMillis = 250)
        )

        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .fillMaxHeight()
                .offset(x = sliderOffset)
                .clip(innerShape)
                .background(if (isRightSelected) AppTeal else Color(0xFF2C3735))
        )

        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(innerShape) // Clip before clickable to make ripple rounded
                    .clickable { onSelectionChanged(false) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    fontFamily = Montserrat,
                    text = leftOptionText,
                    color = if (!isRightSelected) AppTeal else Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(innerShape) // Clip before clickable to make ripple rounded
                    .clickable { onSelectionChanged(true) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    fontFamily = Montserrat,
                    text = rightOptionText,
                    color = if (isRightSelected) AppBackground else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
