package com.example.minesweeper.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal data class BoardGeometry(val viewport: IntSize, val board: IntSize) {
    val center = Offset(viewport.width / 2f, viewport.height / 2f)
    val maxScale = maxOf(4f, viewport.width.toFloat() / board.width + .75f,
        viewport.height.toFloat() / board.height + .75f)

    fun panLimit(scale: Float) = Offset(
        (board.width * scale - viewport.width).coerceAtLeast(0f) / 2f,
        (board.height * scale - viewport.height).coerceAtLeast(0f) / 2f
    )

    fun clamp(offset: Offset, scale: Float): Offset {
        val limit = panLimit(scale)
        return Offset(offset.x.coerceIn(-limit.x, limit.x), offset.y.coerceIn(-limit.y, limit.y))
    }

    fun offsetForZoom(offset: Offset, fromScale: Float, toScale: Float, focus: Offset): Offset {
        val anchor = focus - center
        return anchor + (offset - anchor) * (toScale / fromScale)
    }

    fun offsetToShowCell(offset: Offset, scale: Float, row: Int, column: Int, rows: Int, columns: Int): Offset {
        val tileWidth = board.width * scale / columns
        val tileHeight = board.height * scale / rows
        val cell = offset + Offset((column + .5f - columns / 2f) * tileWidth, (row + .5f - rows / 2f) * tileHeight)
        val xLimit = ((viewport.width - tileWidth) / 2f).coerceAtLeast(0f)
        val yLimit = ((viewport.height - tileHeight) / 2f).coerceAtLeast(0f)
        val visible = Offset(cell.x.coerceIn(-xLimit, xLimit), cell.y.coerceIn(-yLimit, yLimit))
        return clamp(offset + visible - cell, scale)
    }

    companion object {
        fun fitTilePixels(viewport: IntSize, rows: Int, columns: Int): Int =
            minOf(viewport.width / columns, viewport.height / rows)
    }
}

private data class BoardTransform(val scale: Float = 1f, val panFraction: Offset = Offset.Zero)

@Stable
internal class BoardViewport(private val scope: CoroutineScope) {
    private var transform by mutableStateOf(BoardTransform())
    private var geometry by mutableStateOf<BoardGeometry?>(null)
    private var animation: Job? = null

    var isFittingAfterLoss by mutableStateOf(false)
        private set
    val scale get() = transform.scale
    val isZoomed get() = scale > 1f
    val canZoomIn get() = geometry?.let { scale < it.maxScale } == true

    fun updateGeometry(value: BoardGeometry) {
        if (geometry == value) return
        stopAnimation()
        geometry = value
        if (scale > value.maxScale) transform = transform.copy(scale = value.maxScale)
    }

    fun offset(geometry: BoardGeometry): Offset {
        val limit = geometry.panLimit(scale)
        val fraction = transform.panFraction
        return Offset(fraction.x * limit.x, fraction.y * limit.y)
    }

    fun gesture(geometry: BoardGeometry, focus: Offset, pan: Offset, factor: Float) {
        val newScale = (scale * factor).coerceIn(1f, geometry.maxScale)
        val zoomedOffset = geometry.offsetForZoom(offset(geometry), scale, newScale, focus)
        applyTransform(geometry, newScale, zoomedOffset + pan)
    }

    fun zoomBy(factor: Float) {
        val geometry = geometry ?: return
        val target = (scale * factor).coerceIn(1f, geometry.maxScale)
        val targetOffset = geometry.offsetForZoom(offset(geometry), scale, target, geometry.center)
        animateTo(geometry, target, targetOffset)
    }

    fun fit() {
        val geometry = geometry ?: return
        animateTo(geometry, 1f, Offset.Zero)
    }

    suspend fun fitAfterLoss(durationMillis: Int) {
        if (!isZoomed) return
        stopAnimation()
        val start = transform
        val detonationPauseMillis = 90
        isFittingAfterLoss = true
        try {
            animate(0f, 1f, animationSpec = tween(durationMillis - detonationPauseMillis, delayMillis = detonationPauseMillis)) { progress, _ ->
                val remaining = 1f - progress
                transform = BoardTransform(
                    scale = 1f + (start.scale - 1f) * remaining,
                    panFraction = start.panFraction * remaining
                )
            }
        } finally {
            transform = BoardTransform()
            isFittingAfterLoss = false
        }
    }

    fun stopAnimation() {
        animation?.cancel()
    }

    fun showCell(row: Int, column: Int, rows: Int, columns: Int) {
        val geometry = geometry ?: return
        stopAnimation()
        applyTransform(geometry, scale, geometry.offsetToShowCell(offset(geometry), scale, row, column, rows, columns))
    }

    private fun animateTo(geometry: BoardGeometry, targetScale: Float, targetOffset: Offset) {
        stopAnimation()
        val startScale = scale
        val startOffset = offset(geometry)
        val endOffset = geometry.clamp(targetOffset, targetScale)
        animation = scope.launch {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                    visibilityThreshold = .005f
                )
            ) { value, _ ->
                val fraction = value.coerceIn(0f, 1f)
                val scale = startScale + (targetScale - startScale) * fraction
                applyTransform(geometry, scale, startOffset + (endOffset - startOffset) * fraction)
            }
            applyTransform(geometry, targetScale, endOffset)
        }
    }

    private fun applyTransform(geometry: BoardGeometry, scale: Float, offset: Offset) {
        val limit = geometry.panLimit(scale)
        val clamped = geometry.clamp(offset, scale)
        transform = BoardTransform(scale, Offset(
            if (limit.x == 0f) 0f else clamped.x / limit.x,
            if (limit.y == 0f) 0f else clamped.y / limit.y
        ))
    }

    companion object {
        fun saver(scope: CoroutineScope) = listSaver<BoardViewport, Float>(
            save = { viewport ->
                val savedTransform = if (viewport.isFittingAfterLoss) BoardTransform() else viewport.transform
                listOf(savedTransform.scale, savedTransform.panFraction.x, savedTransform.panFraction.y)
            },
            restore = { values ->
                BoardViewport(scope).apply {
                    transform = BoardTransform(values[0], Offset(values[1], values[2]))
                }
            }
        )
    }
}

@Composable
internal fun rememberBoardViewport(): BoardViewport {
    val scope = rememberCoroutineScope()
    return rememberSaveable(saver = BoardViewport.saver(scope)) { BoardViewport(scope) }
}

internal fun Modifier.boardGestures(viewport: BoardViewport, geometry: BoardGeometry): Modifier =
    pointerInput(viewport, geometry) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            viewport.stopAnimation()
            var transforming = false
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val multiple = event.changes.count { it.pressed || it.previousPressed } > 1
                val first = event.changes.firstOrNull { it.id == down.id }
                val moved = first != null && (first.position - down.position).getDistance() > viewConfiguration.touchSlop
                transforming = transforming || multiple || moved
                if (transforming) {
                    val focus = event.calculateCentroid(useCurrent = false)
                    if (focus.isSpecified) {
                        viewport.gesture(geometry, focus, event.calculatePan(), event.calculateZoom())
                    }
                    // Intercept before a cell can treat the movement or second contact as a tap.
                    event.changes.forEach { it.consume() }
                }
            } while (event.changes.any { it.pressed })
        }
    }
