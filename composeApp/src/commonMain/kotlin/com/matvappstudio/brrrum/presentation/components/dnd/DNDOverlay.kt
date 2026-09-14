package com.matvappstudio.brrrum.presentation.components.dnd

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.theme.AppOrangeBrush
import com.matvappstudio.brrrum.presentation.theme.AppTealBrush

@Composable
fun DNDOverlay(
    state: DNDState,
    cellSize: Float,
    currentPage: Int,
    gridPositionInWindow: Offset,
    horizontalPadding: Dp = 0.dp,
    itemContent: @Composable (DNDItemData) -> Unit
) {
    val draggingItem = state.draggingItem ?: return
    val density = LocalDensity.current
    val cellSizeDp = with(density) { cellSize.toDp() }
    val paddingPx = with(density) { horizontalPadding.toPx() }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Target Shadow
        state.targetPosition?.let { pos ->
            // The shadow is only shown on the current drag page
            if (pos.pageIndex == currentPage) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (pos.x * cellSize + paddingPx).toInt(),
                                (pos.y * cellSize).toInt()
                            )
                        }
                        .size(
                            width = cellSizeDp * draggingItem.widthRatio,
                            height = cellSizeDp * draggingItem.heightRatio
                        )
                        .border(
                            width = 2.dp,
                            brush = if (state.isTargetValid) AppTealBrush else AppOrangeBrush,
                            shape = RoundedCornerShape(8.dp)
                        )
                )
            }
        }

        // 2. Floating Item (following finger)
        // We center the item on the drag offset or keep the initial touch relative offset
        // The dragOffset in state is the pointer position relative to the grid
        // To make it look natural, we subtract the initial touch offset within the item
        // But for simplicity, let's just offset it. 
        // We need to store the 'touch offset' during startDrag to keep the item under the finger correctly.
        
        Box(
            modifier = Modifier
                .offset {
                    val localOffset = state.dragOffset - gridPositionInWindow
                    IntOffset(
                        (localOffset.x - state.touchOffset.x).toInt(),
                        (localOffset.y - state.touchOffset.y).toInt()
                    )
                }
                .size(
                    width = cellSizeDp * draggingItem.widthRatio,
                    height = cellSizeDp * draggingItem.heightRatio
                )
                .alpha(0.7f)
        ) {
            itemContent(draggingItem)
        }
    }
}
