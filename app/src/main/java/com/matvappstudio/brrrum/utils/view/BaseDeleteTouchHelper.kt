package com.matvappstudio.brrrum.utils.view

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import timber.log.Timber
import kotlin.math.abs

class BaseDeleteTouchHelper private constructor(
    private val recyclerView: RecyclerView,
    private val leftActions: List<SwipeAction>,
    private val rightActions: List<SwipeAction>,
    private val showDemoSwipe: Boolean,
    private val exceptFirstPosition: Boolean
) {
    private var openPosition: Int = -1
    private var openTranslationX: Float = 0f
    private var isClosing: Boolean = false

    private lateinit var itemTouchHelper: ItemTouchHelper

    private val widthMultiplier = 0.7f

    class SwipeAction(
        @DrawableRes val iconRes: Int,
        @ColorInt val bgColor: Int,
        val showDivider: Boolean = false,
        val action: (position: Int) -> Unit
    )

    private var timerHandler = Handler(Looper.getMainLooper())
    private var closeRunnable = Runnable { closeOpened() }

    class Builder(private val recyclerView: RecyclerView) {
        private val leftActions = mutableListOf<SwipeAction>()
        private val rightActions = mutableListOf<SwipeAction>()
        private var showDemoSwipe: Boolean = true
        private var exceptFirstPosition: Boolean = false

        fun addLeftAction(
            iconRes: Int,
            bgColor: Int = Color.TRANSPARENT,
            showDivider: Boolean = false,
            action: (Int) -> Unit
        ) = apply {
            leftActions.add(SwipeAction(iconRes, bgColor, showDivider, action))
        }

        fun addRightAction(
            iconRes: Int,
            bgColor: Int,
            showDivider: Boolean = false,
            action: (Int) -> Unit
        ) = apply {
            rightActions.add(SwipeAction(iconRes, bgColor, showDivider, action))
        }

        fun showDemoSwipe(show: Boolean) = apply { this.showDemoSwipe = show }

        fun exceptFirstPosition(except: Boolean) = apply { this.exceptFirstPosition = except }

        fun build(): BaseDeleteTouchHelper {
            return BaseDeleteTouchHelper(
                recyclerView,
                leftActions,
                rightActions,
                showDemoSwipe,
                exceptFirstPosition
            ).apply { attach() }
        }
    }

    private fun attach() {
        val swipeDirs = (if (leftActions.isNotEmpty()) ItemTouchHelper.LEFT else 0) or
                (if (rightActions.isNotEmpty()) ItemTouchHelper.RIGHT else 0)

        recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                for (i in 0 until parent.childCount) {
                    val child = parent.getChildAt(i)
                    val tx = child.translationX
                    if (abs(tx) > 0.5f) {
                        val actions = if (tx < 0) leftActions else rightActions
                        drawButtons(c, child, actions, tx)
                    }
                }
            }
        })

        val callback = object : ItemTouchHelper.SimpleCallback(0, swipeDirs) {
            override fun getSwipeDirs(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                if (exceptFirstPosition && viewHolder.adapterPosition == 0) return 0
                return super.getSwipeDirs(recyclerView, viewHolder)
            }

            override fun onMove(
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                t: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val pos = vh.adapterPosition
                if (openPosition != pos) {
                    closeOpened()
                    openPosition = pos

                    timerHandler.postDelayed(closeRunnable, 1500)

                    val buttonsWidth = vh.itemView.width * widthMultiplier
                    openTranslationX =
                        if (direction == ItemTouchHelper.LEFT) -buttonsWidth else buttonsWidth
                }
            }

            override fun getSwipeThreshold(viewHolder: RecyclerView.ViewHolder) = 0.3f
            override fun getSwipeEscapeVelocity(defaultValue: Float) = defaultValue * 5f

            override fun onChildDraw(
                c: Canvas, rv: RecyclerView, vh: RecyclerView.ViewHolder,
                dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean
            ) {
                val pos = vh.adapterPosition
                val itemView = vh.itemView
                val buttonsWidth = itemView.width * widthMultiplier

                Timber.d("onChildDraw() -> buttonsWidth = $buttonsWidth")


                val translationX: Float
                if (pos == openPosition) {
                    Timber.d("onChildDraw() -> openTranslationX = $openTranslationX")
                    translationX = openTranslationX
                    itemView.translationX = translationX
                } else if (isCurrentlyActive) {

                    translationX = if (dX < 0) dX.coerceAtLeast(-buttonsWidth) else dX.coerceAtMost(
                        buttonsWidth
                    )
                    Timber.d("onChildDraw() -> translationX = $translationX")
                    itemView.translationX = translationX
                } else {

                    translationX =
                        if (abs(dX) <= abs(buttonsWidth)) dX else if (dX < 0) -buttonsWidth else buttonsWidth
                    Timber.d("onChildDraw() -> translationX2 = $translationX")
                    super.onChildDraw(c, rv, vh, translationX, dY, actionState, isCurrentlyActive)
                }
            }

            override fun clearView(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ) {
                if (viewHolder.adapterPosition != openPosition) {
                    super.clearView(recyclerView, viewHolder)
                }
            }
        }

        itemTouchHelper = ItemTouchHelper(callback)
        itemTouchHelper.attachToRecyclerView(recyclerView)
        setupTouchListener()

        if (showDemoSwipe) {
            if (leftActions.isNotEmpty()) {
                recyclerView.postDelayed({
                    showDemo()
                    if (rightActions.isNotEmpty())
                        recyclerView.postDelayed({ showRightDemo() }, 1100)
                }, 500)

            } else if (rightActions.isNotEmpty()) {
                recyclerView.postDelayed({ showRightDemo() }, 500)
            }
        }
    }

    private fun drawButtons(c: Canvas, itemView: View, actions: List<SwipeAction>, dX: Float) {
        if (actions.isEmpty()) return
        val totalButtonsWidth = itemView.width * widthMultiplier
        val buttonWidth = totalButtonsWidth / actions.size
        val paint = Paint()

        actions.forEachIndexed { index, action ->
            val left: Float
            val right: Float

            if (dX < 0) {
                left =
                    itemView.right + (dX / totalButtonsWidth * buttonWidth * (actions.size - index))
                right = left + buttonWidth
            } else {
                right =
                    itemView.left + (dX / totalButtonsWidth * buttonWidth * (actions.size - index))
                left = right - buttonWidth
            }

            paint.color = action.bgColor
            val rect = RectF(left, itemView.top.toFloat(), right, itemView.bottom.toFloat())
            c.drawRect(rect, paint)

            if (action.showDivider && index < actions.size - 1) {
                paint.color = Color.parseColor("#33000000")
                paint.strokeWidth = 2f
                val dividerX = if (dX < 0) right else left
                c.drawLine(dividerX, itemView.top + 20f, dividerX, itemView.bottom - 20f, paint)
            }

            val icon = ContextCompat.getDrawable(recyclerView.context, action.iconRes)
            icon?.let {
                val margin = (itemView.height - it.intrinsicHeight) / 2
                it.setBounds(
                    (left + (buttonWidth - it.intrinsicWidth) / 2).toInt(),
                    itemView.top + margin,
                    (left + (buttonWidth + it.intrinsicWidth) / 2).toInt(),
                    itemView.top + margin + it.intrinsicHeight
                )
                it.draw(c)
            }
        }
    }

    private fun setupTouchListener() {
        recyclerView.addOnItemTouchListener(object : RecyclerView.OnItemTouchListener {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                if (openPosition == -1) return false

                if (e.action == MotionEvent.ACTION_DOWN) {
                    val holder = rv.findViewHolderForAdapterPosition(openPosition)
                    if (holder != null) {
                        val itemView = holder.itemView
                        val x = e.x
                        val y = e.y

                        if (y >= itemView.top && y <= itemView.bottom) {
                            val buttonsWidth = itemView.width * widthMultiplier
                            val actions = if (openTranslationX < 0) leftActions else rightActions
                            val buttonWidth = buttonsWidth / actions.size

                            actions.forEachIndexed { index, action ->
                                val btnLeft = if (openTranslationX < 0) {
                                    itemView.right - buttonsWidth + (index * buttonWidth)
                                } else {
                                    itemView.left + (index * buttonWidth)
                                }

                                if (x >= btnLeft && x <= btnLeft + buttonWidth) {
                                    val currentPos = openPosition
                                    action.action(currentPos)
                                    closeItem(currentPos, holder)
                                    return true
                                }
                            }
                            closeItem(openPosition, holder)
                            return true
                        }
                    }
                    closeItem(openPosition)
                    return true
                }
                return false
            }

            override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {}
            override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {}
        })
    }

    private fun closeItem(pos: Int, holder: RecyclerView.ViewHolder? = null) {
        if (pos == -1 || isClosing) return
        val targetHolder = holder ?: recyclerView.findViewHolderForAdapterPosition(pos)

        if (targetHolder == null || targetHolder.adapterPosition == RecyclerView.NO_POSITION) {
            openPosition = -1
            openTranslationX = 0f
            return
        }

        openPosition = targetHolder.adapterPosition

        isClosing = true
        val startX = openTranslationX
        ValueAnimator.ofFloat(startX, 0f).apply {
            duration = 250
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                val value = it.animatedValue as Float
                openTranslationX = value
                targetHolder.itemView.translationX = value
                recyclerView.postInvalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    isClosing = false
                    openPosition = -1
                    openTranslationX = 0f

                    itemTouchHelper.attachToRecyclerView(null)
                    itemTouchHelper.attachToRecyclerView(recyclerView)
                }
            })
            start()
        }
    }

    private fun closeOpened() {
        timerHandler.removeCallbacks(closeRunnable)
        if (openPosition != -1) closeItem(openPosition)
    }

    private fun showDemo() {
        val pos = if (exceptFirstPosition) 1 else 0
        val holder = recyclerView.findViewHolderForAdapterPosition(pos) ?: return
        val itemView = holder.itemView

        ValueAnimator.ofFloat(0f, -itemView.width * widthMultiplier, 0f).apply {
            duration = 1200
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                val value = it.animatedValue as Float
                itemView.translationX = value
                recyclerView.invalidateItemDecorations()
            }
            start()
        }
    }

    private fun showRightDemo() {
        val pos = if (exceptFirstPosition) 1 else 0
        val holder = recyclerView.findViewHolderForAdapterPosition(pos) ?: return
        val itemView = holder.itemView

        ValueAnimator.ofFloat(0f, itemView.width * 0.6f, 0f).apply {
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                val value = it.animatedValue as Float
                itemView.translationX = value
                recyclerView.invalidateItemDecorations()
            }
            start()
        }
    }

    companion object {
        @Deprecated("Use Builder pattern")
        fun attachToRecyclerView(
            rv: RecyclerView,
            icon: Int?,
            bg: Int?,
            demo: Boolean,
            onDelete: (Int) -> Unit
        ) {
            val builder = Builder(rv).showDemoSwipe(demo)
            if (icon != null) {
                builder.addLeftAction(icon, bg ?: 0, action = onDelete)
            }
            builder.build()
        }
    }
}