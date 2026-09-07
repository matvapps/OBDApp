package com.matvappstudio.brrrum.presentation.y_compose_ui.components.dnd

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.matvappstudio.brrrum.presentation.y_compose_ui.components.dashboarddevices.ComposeDeviceType

data class DNDItemData(
    val id: Long,
    val title: String,
    val widthRatio: Int = 1,
    val heightRatio: Int = 1,
    val x: Int = 0,
    val y: Int = 0,
    val pageIndex: Int = 0,
    val deviceType: ComposeDeviceType? = null,
    val deviceId: String? = null,
    val unit: String? = null,
    val extraData: Any? = null
)

class DNDState(
    val cellCount: Int = 4,
    initialItems: List<DNDItemData> = emptyList(),
    var onItemMoved: (DNDItemData) -> Unit = {},
    var onItemDeleted: (DNDItemData) -> Unit = {}
) {
    val items = mutableStateListOf<DNDItemData>().apply { addAll(initialItems) }
    
    var rowCount by mutableStateOf(100) // Default high value
        private set

    var draggingItem by mutableStateOf<DNDItemData?>(null)
        private set

    var deleteZoneBounds by mutableStateOf<Rect?>(null)

    var isOverDeleteZone by mutableStateOf(false)
        private set

    fun updateGridSize(rows: Int) {
        rowCount = rows
    }
        
    var dragOffset by mutableStateOf(Offset.Zero)
        private set

    var touchOffset by mutableStateOf(Offset.Zero)
        private set

    var currentDragPage by mutableStateOf(0)
        private set

    var targetPosition by mutableStateOf<GridPosition?>(null)
        private set

    var isTargetValid by mutableStateOf(true)
        private set

    fun startDrag(item: DNDItemData, initialPointerOffset: Offset, itemTouchOffset: Offset, pageIndex: Int) {
        draggingItem = item
        dragOffset = initialPointerOffset
        touchOffset = itemTouchOffset
        currentDragPage = pageIndex
        targetPosition = GridPosition(item.x, item.y, pageIndex)
        isTargetValid = true
        isOverDeleteZone = false
    }

    fun updateDrag(offset: Offset, pageIndex: Int, newTarget: GridPosition?) {
        dragOffset = offset
        currentDragPage = pageIndex
        
        isOverDeleteZone = deleteZoneBounds?.contains(offset) ?: false

        if (newTarget != null && draggingItem != null && !isOverDeleteZone) {
            // Ensure the target's pageIndex matches the current page we are on
            val correctedTarget = if (newTarget.pageIndex != pageIndex) {
                newTarget.copy(pageIndex = pageIndex)
            } else newTarget

            targetPosition = correctedTarget
            isTargetValid = isValidPosition(correctedTarget, draggingItem!!)
        } else {
            targetPosition = null
            isTargetValid = false
        }
    }

    fun stopDrag() {
        val item = draggingItem ?: return
        
        if (isOverDeleteZone) {
            items.removeAll { it.id == item.id }
            onItemDeleted(item)
        } else {
            val pos = targetPosition
            if (pos != null && isTargetValid) {
                // Update item position
                val index = items.indexOfFirst { it.id == item.id }
                if (index != -1) {
                    val updatedItem = item.copy(
                        x = pos.x,
                        y = pos.y,
                        pageIndex = pos.pageIndex
                    )
                    items[index] = updatedItem
                    onItemMoved(updatedItem)
                }
            }
        }
        
        draggingItem = null
        dragOffset = Offset.Zero
        targetPosition = null
        isTargetValid = true
        isOverDeleteZone = false
    }

    fun findFirstFreeSpot(page: Int, width: Int, height: Int): Pair<Int, Int> {
        val occupied = Array(rowCount) { BooleanArray(cellCount) }

        // Mark occupied cells
        items.filter { it.pageIndex == page }.forEach { item ->
            for (r in item.y until (item.y + item.heightRatio)) {
                for (c in item.x until (item.x + item.widthRatio)) {
                    if (r in 0 until rowCount && c in 0 until cellCount) {
                        occupied[r][c] = true
                    }
                }
            }
        }

        // Search for first free spot
        for (y in 0 until (rowCount - height + 1)) {
            for (x in 0 until (cellCount - width + 1)) {
                var canFit = true
                for (r in y until (y + height)) {
                    for (c in x until (x + width)) {
                        if (occupied[r][c]) {
                            canFit = false
                            break
                        }
                    }
                    if (!canFit) break
                }
                if (canFit) return Pair(x, y)
            }
        }

        return Pair(0, 0)
    }

    private fun isValidPosition(pos: GridPosition, item: DNDItemData): Boolean {
        // Bounds check
        if (pos.x < 0 || pos.x + item.widthRatio > cellCount) return false
        if (pos.y < 0 || pos.y + item.heightRatio > rowCount) return false
        
        // Overlap check
        return items.filter { it.id != item.id && it.pageIndex == pos.pageIndex }.none { other ->
            rectsOverlap(
                pos.x, pos.y, item.widthRatio, item.heightRatio,
                other.x, other.y, other.widthRatio, other.heightRatio
            )
        }
    }

    private fun rectsOverlap(
        x1: Int, y1: Int, w1: Int, h1: Int,
        x2: Int, y2: Int, w2: Int, h2: Int
    ): Boolean {
        return x1 < x2 + w2 && x1 + w1 > x2 &&
               y1 < y2 + h2 && y1 + h1 > y2
    }
}

data class GridPosition(
    val x: Int,
    val y: Int,
    val pageIndex: Int
)
