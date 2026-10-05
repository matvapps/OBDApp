package com.matvappstudio.brrrum.presentation.components.dnd

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ic_plus
import brrrum.composeapp.generated.resources.add_dashboard_page
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun DragAndDropPager(
    state: DNDState,
    pagerState: PagerState,
    isGoldTier: Boolean = false,
    maxCustomDashboards: Int = Int.MAX_VALUE,
    onAddPage: () -> Unit = {},
    modifier: Modifier = Modifier,
    headerContent: @Composable () -> Unit = {},
    itemContent: @Composable (DNDItemData) -> Unit
) {
    var gridPositionInWindow by remember { mutableStateOf(Offset.Zero) }
    val horizontalPadding = 16.dp
    var pullOffset by remember { mutableStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned {
                gridPositionInWindow = it.positionInWindow()
            }
    ) {
        val density = LocalDensity.current
        val paddingPx = with(density) { horizontalPadding.toPx() }

        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val gridWidth = width - (paddingPx * 2)
        val cellSize = gridWidth / state.cellCount
        val rowCount = (height / cellSize).toInt()
        val pageCount = pagerState.pageCount

        // Sync grid size with state
        LaunchedEffect(rowCount) {
            state.updateGridSize(rowCount)
        }

        // Logic for auto-scrolling
        LaunchedEffect(state.dragOffset, state.draggingItem) {
            if (state.draggingItem == null) return@LaunchedEffect
            val x = state.dragOffset.x
            val edgeThreshold = width * 0.15f

            if (x < edgeThreshold && pagerState.currentPage > 0) {
                // Left edge zone
                delay(500.milliseconds) // Fast response for auto-scroll
                if (state.dragOffset.x < edgeThreshold && !pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                }
            } else if (x > width - edgeThreshold && pagerState.currentPage < pageCount - 1) {
                // Right edge zone
                delay(500.milliseconds)
                if (state.dragOffset.x > width - edgeThreshold && !pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
            }
        }

        // Sync currentDragPage and recalculate target when pager scrolls
        LaunchedEffect(pagerState.currentPage) {
            if (state.draggingItem != null) {
                // When page changes, we need to recalculate the target position on the NEW page
                val itemTopLeftX = state.dragOffset.x - state.touchOffset.x - gridPositionInWindow.x - paddingPx
                val itemTopLeftY = state.dragOffset.y - state.touchOffset.y - gridPositionInWindow.y

                val targetX = (itemTopLeftX / cellSize).roundToInt()
                val targetY = (itemTopLeftY / cellSize).roundToInt()

                state.updateDrag(
                    offset = state.dragOffset,
                    pageIndex = pagerState.currentPage,
                    newTarget = GridPosition(targetX, targetY, pagerState.currentPage)
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = state.draggingItem == null,
            beyondViewportPageCount = 1
        ) { pageIndex ->
            val isLastPage = pageIndex == pageCount - 1
            val pageModifier = if (isLastPage && isGoldTier) {
                Modifier
                    .padding(horizontal = horizontalPadding)
                    .pointerInput(isGoldTier, pagerState.currentPage, pageCount) {
                        detectHorizontalDragGestures(
                            onDragStart = { pullOffset = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                if (dragAmount < 0f) {
                                    pullOffset = (pullOffset - dragAmount).coerceIn(0f, width / 3f)
                                } else if (pullOffset > 0f) {
                                    pullOffset = (pullOffset - dragAmount).coerceIn(0f, width / 3f)
                                }
                            },
                            onDragEnd = {
                                val threshold = width / 3f
                                if (pullOffset >= threshold) {
                                    onAddPage()
                                }
                                pullOffset = 0f
                            },
                            onDragCancel = {
                                pullOffset = 0f
                            }
                        )
                    }
            } else {
                Modifier.padding(horizontal = horizontalPadding)
            }

            if (pageIndex == 0) {
                headerContent()
            } else {
                DNDPageGrid(
                    state = state,
                    pageIndex = pageIndex,
                    cellSize = cellSize,
                    rowCount = rowCount,
                    itemContent = itemContent,
                    modifier = pageModifier.dndController(state, cellSize, rowCount, pagerState, gridPositionInWindow, paddingPx)
                )
            }
        }

        // Pull to add visual overlay on the right edge of the last page
        if (isGoldTier && pagerState.currentPage == pageCount - 1 && pullOffset > 0f) {
            val progress = (pullOffset / (width / 3f)).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentWidth(Alignment.End, unbounded = true)
                    .width(140.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, AppTeal.copy(alpha = 0.4f * progress))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .graphicsLayer { alpha = progress }
                        .padding(horizontal = 12.dp)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_plus),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(Res.string.add_dashboard_page),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Overlay for dragging item and target shadow
        DNDOverlay(
            state = state,
            cellSize = cellSize,
            currentPage = pagerState.currentPage,
            gridPositionInWindow = gridPositionInWindow,
            horizontalPadding = horizontalPadding,
            itemContent = itemContent
        )
    }
}


@Composable
fun DNDPagerIndicator(
    pagerState: PagerState,
    maxCustomDashboards: Int = Int.MAX_VALUE,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pagerState.pageCount) { iteration ->
            val isSelected = pagerState.currentPage == iteration
            val isRestricted = iteration > 0 && iteration > maxCustomDashboards
            val activeColor = if (isRestricted) AppRed else AppTeal

            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .size(if (isSelected) 8.dp else 8.dp)
                    .drawBehind {
                        if (isSelected) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        activeColor.copy(alpha = 0.6f),
                                        activeColor.copy(alpha = 0.2f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = size.width * 0.95f
                                ),
                                radius = size.width * 0.95f,
                                center = center
                            )
                        }
                    }
                    .clip(CircleShape)
                    .background(
                        if (isSelected) activeColor
                        else AppGray.copy(alpha = 0.4f)
                    )
            )
        }
    }
}

@Composable
fun DNDPageGrid(
    state: DNDState,
    pageIndex: Int,
    cellSize: Float,
    rowCount: Int,
    modifier: Modifier = Modifier,
    itemContent: @Composable (DNDItemData) -> Unit
) {
    val density = LocalDensity.current
    val cellSizeDp = with(density) { cellSize.toDp() }

    val pageItems by remember(pageIndex) {
        derivedStateOf { state.items.filter { it.pageIndex == pageIndex } }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (state.draggingItem != null && state.currentDragPage == pageIndex) {
            GridBackground(state.cellCount, rowCount, cellSize)
        }

        pageItems.forEach { item ->
            // Only show items that fit within the calculated row count
            if (item.y + item.heightRatio <= rowCount) {
                key(item.id) {
                    val isDragging = state.draggingItem?.id == item.id

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (item.x * cellSize).toInt(),
                                    (item.y * cellSize).toInt()
                                )
                            }
                            .size(
                                width = cellSizeDp * item.widthRatio,
                                height = cellSizeDp * item.heightRatio
                            )
                            .graphicsLayer {
                                alpha = if (isDragging) 0.3f else 1.0f
                            }
                    ) {
                        itemContent(item)
                    }
                }
            }
        }
    }
}

@Composable
fun GridBackground(cellCount: Int, rowCount: Int, cellSize: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val color = Color.Gray.copy(alpha = 0.2f)
        val gridHeight = rowCount * cellSize

        for (i in 0..cellCount) {
            drawLine(
                color = color,
                start = Offset(i * cellSize, 0f),
                end = Offset(i * cellSize, gridHeight),
                strokeWidth = 1.dp.toPx()
            )
        }
        for (i in 0..rowCount) {
            drawLine(
                color = color,
                start = Offset(0f, i * cellSize),
                end = Offset(size.width, i * cellSize),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

fun Modifier.dndController(
    state: DNDState,
    cellSize: Float,
    rowCount: Int,
    pagerState: PagerState,
    gridPositionInWindow: Offset,
    paddingPx: Float
): Modifier = this.pointerInput(cellSize, rowCount, state, gridPositionInWindow, paddingPx) {
    detectDragGesturesAfterLongPress(
        onDragStart = { offset ->
            val pageIndex = pagerState.currentPage

            // Header page (index 0) is static
            if (pageIndex == 0) return@detectDragGesturesAfterLongPress

            val gridX = (offset.x / cellSize).toInt()
            val gridY = (offset.y / cellSize).toInt()

            // Respect grid bounds
            if (gridX < 0 || gridX >= state.cellCount || gridY < 0 || gridY >= rowCount) return@detectDragGesturesAfterLongPress

            val item = state.items.find {
                it.pageIndex == pageIndex &&
                        gridX >= it.x && gridX < it.x + it.widthRatio &&
                        gridY >= it.y && gridY < it.y + it.heightRatio
            }

            if (item != null) {
                // itemTouchOffset should be relative to the item's top-left in the grid
                val itemTouchOffset =
                    Offset(offset.x - item.x * cellSize, offset.y - item.y * cellSize)
                // StartDrag needs global offset
                state.startDrag(item, offset + gridPositionInWindow + Offset(paddingPx, 0f), itemTouchOffset, pageIndex)
            }
        },
        onDrag = { change, dragAmount ->
            change.consume()
            val newOffset = state.dragOffset + dragAmount

            if (state.draggingItem == null) return@detectDragGesturesAfterLongPress

            // Local offset for grid calculation
            val localOffset = newOffset - gridPositionInWindow
            val itemTopLeftX = localOffset.x - state.touchOffset.x - paddingPx
            val itemTopLeftY = localOffset.y - state.touchOffset.y

            val targetX = (itemTopLeftX / cellSize).roundToInt()
            val targetY = (itemTopLeftY / cellSize).roundToInt()

            state.updateDrag(
                offset = newOffset,
                pageIndex = pagerState.currentPage,
                newTarget = GridPosition(targetX, targetY, pagerState.currentPage)
            )
        },
        onDragEnd = { state.stopDrag() },
        onDragCancel = { state.stopDrag() }
    )
}


