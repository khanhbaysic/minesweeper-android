package com.example.minesweeper.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.exponentialDecay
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.minesweeper.data.BoardCamera
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.sqrt

internal const val STARTING_SCALE = .8f
internal const val MIN_RESTING_SCALE = .7f
internal const val MIN_ELASTIC_SCALE = .6f
private const val MIN_PINCH_SCALE = .14f
private const val PAN_MARGIN_FRACTION = .35f
private const val PAN_STRETCH_FRACTION = .20f
private const val PAN_VISIBLE_FRACTION = .10f
private const val EDGE_RETURN_MILLIS = 420
private const val FOCUS_MILLIS = 450
private const val FLING_RELEASE_PAUSE_MILLIS = 70L
private val flingDecay = exponentialDecay<Float>(frictionMultiplier = 1.5f, absVelocityThreshold = 20f)

internal data class BoardFocus(val scale: Float, val offset: Offset)

internal data class BoardGeometry(
    val viewport: IntSize,
    val board: IntSize,
    val fitArea: IntRect = IntRect(0, 0, viewport.width, viewport.height)
) {
    val center = Offset(fitArea.left + fitArea.width / 2f, fitArea.top + fitArea.height / 2f)
    val centerOffset = center - Offset(viewport.width / 2f, viewport.height / 2f)
    val maxScale = maxOf(4f, viewport.width.toFloat() / board.width + .75f,
        viewport.height.toFloat() / board.height + .75f)

    fun scaleForPinch(current: Float, factor: Float): Float {
        if (factor == 1f || factor <= 0f || !factor.isFinite()) return current
        // Undo the resistance before applying the next input so the curve is independent of event rate.
        val raw = if (current >= MIN_RESTING_SCALE) current else {
            val progress = ((current - MIN_ELASTIC_SCALE) / (MIN_RESTING_SCALE - MIN_ELASTIC_SCALE)).coerceIn(0f, 1f)
            MIN_PINCH_SCALE + (MIN_RESTING_SCALE - MIN_PINCH_SCALE) * sqrt(progress)
        }
        val target = (raw * factor).coerceIn(MIN_PINCH_SCALE, maxScale)
        if (target >= MIN_RESTING_SCALE) return target
        val progress = (target - MIN_PINCH_SCALE) / (MIN_RESTING_SCALE - MIN_PINCH_SCALE)
        return MIN_ELASTIC_SCALE + (MIN_RESTING_SCALE - MIN_ELASTIC_SCALE) * progress * progress
    }

    // Let the camera travel beyond the grid edges while keeping part of the board reachable.
    fun panLimit(scale: Float) = Offset(
        (board.width * scale - fitArea.width).coerceAtLeast(0f) / 2f + fitArea.width * PAN_MARGIN_FRACTION,
        (board.height * scale - fitArea.height).coerceAtLeast(0f) / 2f + fitArea.height * PAN_MARGIN_FRACTION
    )

    fun clamp(offset: Offset, scale: Float, allowStretch: Boolean = false): Offset {
        val restingLimit = panLimit(scale)
        val limit = if (allowStretch) restingLimit + panStretch(scale, restingLimit) else restingLimit
        return Offset(offset.x.coerceIn(-limit.x, limit.x), offset.y.coerceIn(-limit.y, limit.y))
    }

    fun panForDrag(current: Offset, delta: Offset, scale: Float): Offset {
        val limit = panLimit(scale)
        val stretch = panStretch(scale, limit)
        return Offset(
            resistDrag(current.x, delta.x, limit.x, stretch.x),
            resistDrag(current.y, delta.y, limit.y, stretch.y)
        )
    }

    // Measure along the fling's direction so a diagonal stops at the first wall it touches.
    fun flingDistanceToWall(current: Offset, direction: Offset, scale: Float): Float {
        val limit = panLimit(scale)
        val stretch = panStretch(scale, limit)
        return minOf(
            distanceToWall(current.x, direction.x, limit.x, stretch.x),
            distanceToWall(current.y, direction.y, limit.y, stretch.y)
        )
    }

    private fun distanceToWall(current: Float, direction: Float, limit: Float, stretch: Float): Float {
        if (direction == 0f) return Float.POSITIVE_INFINITY
        val hardLimit = limit + 2f * stretch
        return ((hardLimit - direction.sign * unresistedPan(current, limit, stretch)) / abs(direction))
            .coerceAtLeast(0f)
    }

    private fun panStretch(scale: Float, limit: Offset): Offset = Offset(
        stretchForAxis(fitArea.width, board.width * scale, limit.x),
        stretchForAxis(fitArea.height, board.height * scale, limit.y)
    )

    private fun stretchForAxis(areaSize: Int, boardSize: Float, restingLimit: Float): Float {
        // Keep a visible strip even when the board is narrow relative to the play area.
        val visibleStrip = minOf(areaSize.toFloat(), boardSize) * PAN_VISIBLE_FRACTION
        val lastReachableOffset = (areaSize + boardSize) / 2f - visibleStrip
        return minOf(areaSize * PAN_STRETCH_FRACTION, lastReachableOffset - restingLimit).coerceAtLeast(0f)
    }

    private fun resistDrag(current: Float, delta: Float, limit: Float, stretch: Float): Float {
        if (stretch == 0f) return (current + delta).coerceIn(-limit, limit)

        val target = unresistedPan(current, limit, stretch) + delta
        if (abs(target) <= limit) return target
        val remaining = 1f - ((abs(target) - limit) / (2f * stretch)).coerceAtMost(1f)
        return target.sign * (limit + stretch * (1f - remaining * remaining))
    }

    private fun unresistedPan(current: Float, limit: Float, stretch: Float): Float {
        // Undo the resistance first so splitting a drag into more events does not add resistance.
        val fromEdge = (abs(current) - limit).coerceIn(0f, stretch)
        return if (fromEdge == 0f) current else {
            current.sign * (limit + 2f * stretch * (1f - sqrt(1f - fromEdge / stretch)))
        }
    }

    fun captureCamera(scale: Float, offset: Offset): BoardCamera = BoardCamera(
        scale,
        (0f - offset.x) / (board.width * scale),
        (0f - offset.y) / (board.height * scale)
    )

    fun restoreCamera(camera: BoardCamera): BoardFocus {
        val scale = camera.scale.coerceIn(MIN_RESTING_SCALE, maxScale)
        val offset = Offset(
            0f - camera.boardX * (board.width * scale),
            0f - camera.boardY * (board.height * scale)
        )
        return BoardFocus(scale, clamp(offset, scale))
    }

    fun offsetForZoom(offset: Offset, fromScale: Float, toScale: Float, focus: Offset): Offset {
        val anchor = focus - center
        return anchor + (offset - anchor) * (toScale / fromScale)
    }

    fun offsetToShowCell(offset: Offset, scale: Float, row: Int, column: Int, rows: Int, columns: Int): Offset {
        val tileWidth = board.width * scale / columns
        val tileHeight = board.height * scale / rows
        val cell = offset + Offset((column + .5f - columns / 2f) * tileWidth, (row + .5f - rows / 2f) * tileHeight)
        val xLimit = ((fitArea.width - tileWidth) / 2f).coerceAtLeast(0f)
        val yLimit = ((fitArea.height - tileHeight) / 2f).coerceAtLeast(0f)
        val visible = Offset(cell.x.coerceIn(-xLimit, xLimit), cell.y.coerceIn(-yLimit, yLimit))
        return clamp(offset + visible - cell, scale)
    }

    fun focusRegion(region: IntRect, target: Offset, visibleArea: IntRect): BoardFocus? {
        // Leave one pixel at the edges for rounding during layout and drawing.
        val targetScale = minOf(maxScale, (visibleArea.width - 2f) / region.width, (visibleArea.height - 2f) / region.height)
        if (targetScale < MIN_RESTING_SCALE) return null

        val boardCenter = Offset(board.width / 2f, board.height / 2f)
        val scaledOrigin = center - boardCenter * targetScale
        val limit = panLimit(targetScale)
        val minX = maxOf(-limit.x, visibleArea.left + 1f - scaledOrigin.x - region.left * targetScale)
        val maxX = minOf(limit.x, visibleArea.right - 1f - scaledOrigin.x - region.right * targetScale)
        val minY = maxOf(-limit.y, visibleArea.top + 1f - scaledOrigin.y - region.top * targetScale)
        val maxY = minOf(limit.y, visibleArea.bottom - 1f - scaledOrigin.y - region.bottom * targetScale)
        if (minX > maxX + .001f || minY > maxY + .001f) return null

        val visibleCenter = Offset(visibleArea.left + visibleArea.width / 2f, visibleArea.top + visibleArea.height / 2f)
        val desired = visibleCenter - scaledOrigin - target * targetScale
        return BoardFocus(targetScale, Offset(
            desired.x.coerceIn(minX, maxOf(minX, maxX)),
            desired.y.coerceIn(minY, maxOf(minY, maxY))
        ))
    }

    companion object {
        fun fitTilePixels(viewport: IntSize, rows: Int, columns: Int): Int =
            minOf(viewport.width / columns, viewport.height / rows)
    }
}

private data class BoardTransform(val scale: Float = STARTING_SCALE, val panFraction: Offset = Offset.Zero)
private enum class OpeningFocus { READY, PENDING, HANDLED }

@Stable
internal class BoardViewport(
    private val scope: CoroutineScope,
    private val onCameraSettled: (BoardCamera) -> Unit
) {
    private var transform by mutableStateOf(BoardTransform())
    private var geometry by mutableStateOf<BoardGeometry?>(null)
    private var animation: Job? = null
    private var openingFocus = OpeningFocus.READY
    private var resumeTarget: BoardCamera? = null
    private val animationsDisabled get() = scope.coroutineContext[MotionDurationScale]?.scaleFactor == 0f

    var isFittingAfterRoundEnd by mutableStateOf(false)
        private set
    val scale get() = transform.scale
    val canZoomIn get() = geometry?.let { scale < it.maxScale } == true
    val canZoomOut get() = scale > MIN_RESTING_SCALE
    val canFitBoard get() = scale != STARTING_SCALE || transform.panFraction != Offset.Zero

    fun updateGeometry(value: BoardGeometry) {
        if (geometry == value) return
        stopAnimation()
        geometry = value
        val minScale = if (isFittingAfterRoundEnd) MIN_ELASTIC_SCALE else MIN_RESTING_SCALE
        transform = transform.copy(
            scale = scale.coerceIn(minScale, value.maxScale),
            panFraction = restingPanFraction(transform.panFraction)
        )
        if (animationsDisabled) resumeCamera(value)
    }

    fun savedCamera(): BoardCamera? {
        resumeTarget?.let { return it }
        val geometry = geometry ?: return null
        val restingScale = scale.coerceAtLeast(MIN_RESTING_SCALE)
        return geometry.captureCamera(restingScale, geometry.clamp(offset(geometry), restingScale))
    }

    fun prepareResume(camera: BoardCamera?) {
        interruptCamera()
        resumeTarget = camera
        transform = BoardTransform(scale = camera?.scale?.coerceIn(MIN_RESTING_SCALE, STARTING_SCALE) ?: STARTING_SCALE)
        if (animationsDisabled) geometry?.let(::resumeCamera)
    }

    fun resumeCamera(geometry: BoardGeometry) {
        val target = resumeTarget?.let(geometry::restoreCamera) ?: return
        if (animationsDisabled || (scale == target.scale && offset(geometry) == target.offset)) {
            applyTransform(geometry, target.scale, target.offset)
            resumeTarget = null
            return
        }
        animateTo(geometry, target.scale, target.offset, tween(FOCUS_MILLIS)) {
            resumeTarget = null
        }
    }

    fun offset(geometry: BoardGeometry): Offset {
        val limit = geometry.panLimit(scale)
        val fraction = transform.panFraction
        return Offset(fraction.x * limit.x, fraction.y * limit.y)
    }

    fun restingOffset(geometry: BoardGeometry): Offset = geometry.clamp(offset(geometry), scale)

    fun boardCenterOffset(geometry: BoardGeometry? = this.geometry): Offset =
        geometry?.let { it.centerOffset + offset(it) } ?: Offset.Zero

    fun gesture(geometry: BoardGeometry, focus: Offset, pan: Offset, factor: Float) {
        val newScale = geometry.scaleForPinch(scale, factor)
        val zoomedOffset = geometry.offsetForZoom(offset(geometry), scale, newScale, focus)
        applyTransform(geometry, newScale, geometry.panForDrag(zoomedOffset, pan, newScale))
    }

    fun scrollBy(geometry: BoardGeometry, pan: Offset): Boolean {
        interruptCamera()
        val start = restingOffset(geometry)
        val target = geometry.clamp(start + pan, scale)
        applyTransform(geometry, scale, target)
        releaseGesture()
        return start != target
    }

    fun zoomBy(factor: Float) {
        val geometry = geometry ?: return
        interruptCamera()
        val target = (scale.coerceAtLeast(MIN_RESTING_SCALE) * factor).coerceIn(MIN_RESTING_SCALE, geometry.maxScale)
        val targetOffset = geometry.offsetForZoom(offset(geometry), scale, target, geometry.center)
        animateTo(geometry, target, targetOffset)
    }

    fun fit() {
        val geometry = geometry ?: return
        interruptCamera()
        animateTo(geometry, STARTING_SCALE, Offset.Zero)
    }

    fun requestOpeningFocus() {
        if (openingFocus != OpeningFocus.READY) return
        if (resumeTarget != null) interruptCamera()
        openingFocus = OpeningFocus.PENDING
    }

    fun focusOpening(geometry: BoardGeometry, focus: BoardFocus, openingMillis: Int) {
        if (openingFocus != OpeningFocus.PENDING) return
        openingFocus = OpeningFocus.HANDLED
        animateTo(geometry, focus.scale, focus.offset, tween(FOCUS_MILLIS, delayMillis = openingMillis))
    }

    fun onTouchDown() {
        if (resumeTarget == null) interruptCamera()
    }

    fun interruptCamera() {
        resumeTarget = null
        if (openingFocus == OpeningFocus.PENDING) openingFocus = OpeningFocus.HANDLED
        stopAnimation()
    }

    fun releaseGesture(velocity: Offset = Offset.Zero) {
        if (resumeTarget != null || isFittingAfterRoundEnd) return
        val geometry = geometry ?: return
        if (!animationsDisabled && startFling(geometry, velocity)) return

        val targetScale = scale.coerceAtLeast(MIN_RESTING_SCALE)
        val current = offset(geometry)
        val target = geometry.clamp(current, targetScale)
        if (scale == targetScale && current == target) {
            savedCamera()?.let(onCameraSettled)
            return
        }
        animateTo(geometry, targetScale, target, tween(EDGE_RETURN_MILLIS))
    }

    private fun startFling(geometry: BoardGeometry, velocity: Offset): Boolean {
        val speed = velocity.getDistance()
        if (!speed.isFinite() || speed <= 0f) return false
        val flingScale = scale
        val start = offset(geometry)
        val direction = velocity / speed
        val wallDistance = geometry.flingDistanceToWall(start, direction, flingScale)
        if (wallDistance <= .01f) return false

        stopAnimation()
        animation = scope.launch {
            val distance = Animatable(0f)
            distance.updateBounds(upperBound = wallDistance)
            distance.animateDecay(speed, flingDecay) {
                val pan = geometry.panForDrag(start, direction * value, flingScale)
                applyTransform(geometry, flingScale, pan)
            }
            animation = null
            releaseGesture()
        }
        return true
    }

    suspend fun fitAfterRoundEnd(pauseMillis: Int = 0) {
        interruptCamera()
        val targetScale = scale.coerceIn(MIN_RESTING_SCALE, STARTING_SCALE)
        if (scale == targetScale && transform.panFraction == Offset.Zero) return
        val start = transform
        val zoomOutMillis = 740
        isFittingAfterRoundEnd = true
        try {
            animate(0f, 1f, animationSpec = tween(zoomOutMillis, delayMillis = pauseMillis)) { progress, _ ->
                val remaining = 1f - progress
                transform = BoardTransform(
                    scale = targetScale + (start.scale - targetScale) * remaining,
                    panFraction = start.panFraction * remaining
                )
            }
        } finally {
            transform = BoardTransform(scale = targetScale)
            isFittingAfterRoundEnd = false
        }
    }

    fun stopAnimation() {
        animation?.cancel()
    }

    fun showCell(row: Int, column: Int, rows: Int, columns: Int) {
        val geometry = geometry ?: return
        interruptCamera()
        applyTransform(geometry, scale, geometry.offsetToShowCell(offset(geometry), scale, row, column, rows, columns))
    }

    private fun animateTo(
        geometry: BoardGeometry,
        targetScale: Float,
        targetOffset: Offset,
        animationSpec: AnimationSpec<Float> = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
            visibilityThreshold = .005f
        ),
        onFinished: () -> Unit = {}
    ) {
        stopAnimation()
        val startScale = scale
        val startOffset = offset(geometry)
        val endOffset = geometry.clamp(targetOffset, targetScale)
        animation = scope.launch {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = animationSpec
            ) { value, _ ->
                val fraction = value.coerceIn(0f, 1f)
                val scale = startScale + (targetScale - startScale) * fraction
                applyTransform(geometry, scale, startOffset + (endOffset - startOffset) * fraction)
            }
            applyTransform(geometry, targetScale, endOffset)
            onFinished()
            savedCamera()?.let(onCameraSettled)
        }
    }

    private fun applyTransform(geometry: BoardGeometry, scale: Float, offset: Offset) {
        val limit = geometry.panLimit(scale)
        val clamped = geometry.clamp(offset, scale, allowStretch = true)
        transform = BoardTransform(scale, Offset(
            if (limit.x == 0f) 0f else clamped.x / limit.x,
            if (limit.y == 0f) 0f else clamped.y / limit.y
        ))
    }

    companion object {
        private fun restingPanFraction(pan: Offset) = Offset(
            pan.x.coerceIn(-1f, 1f),
            pan.y.coerceIn(-1f, 1f)
        )

        fun saver(scope: CoroutineScope, onCameraSettled: (BoardCamera) -> Unit) = listSaver<BoardViewport, Float>(
            save = { viewport ->
                val savedTransform = if (viewport.isFittingAfterRoundEnd) {
                    BoardTransform(scale = viewport.scale.coerceIn(MIN_RESTING_SCALE, STARTING_SCALE))
                } else viewport.transform.copy(
                    scale = viewport.scale.coerceAtLeast(MIN_RESTING_SCALE),
                    panFraction = restingPanFraction(viewport.transform.panFraction)
                )
                buildList {
                    add(savedTransform.scale)
                    add(savedTransform.panFraction.x)
                    add(savedTransform.panFraction.y)
                    add(if (viewport.openingFocus == OpeningFocus.READY) 0f else 1f)
                    viewport.resumeTarget?.let { addAll(listOf(it.scale, it.boardX, it.boardY)) }
                }
            },
            restore = { values ->
                BoardViewport(scope, onCameraSettled).apply {
                    transform = BoardTransform(values[0], Offset(values[1], values[2]))
                    if (values.getOrNull(3) == 1f) openingFocus = OpeningFocus.HANDLED
                    if (values.size >= 7) resumeTarget = BoardCamera(values[4], values[5], values[6])
                }
            }
        )
    }
}

@Composable
internal fun rememberBoardViewport(onCameraSettled: (BoardCamera) -> Unit): BoardViewport {
    val scope = rememberCoroutineScope()
    val currentCallback by rememberUpdatedState(onCameraSettled)
    val callback: (BoardCamera) -> Unit = { currentCallback(it) }
    return rememberSaveable(saver = BoardViewport.saver(scope, callback)) { BoardViewport(scope, callback) }
}

internal fun Density.flingVelocityForSwipe(velocity: Offset, swipeDistance: Float): Offset {
    val speed = velocity.getDistance()
    if (swipeDistance < 24.dp.toPx() || !speed.isFinite() || speed < 420.dp.toPx()) return Offset.Zero
    return velocity * (4_000.dp.toPx() / speed).coerceAtMost(1f)
}

internal fun Modifier.boardGestures(viewport: BoardViewport, geometry: BoardGeometry, canNavigate: Boolean): Modifier =
    pointerInput(viewport, geometry, canNavigate) {
        val velocityTracker = VelocityTracker()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            viewport.onTouchDown()
            velocityTracker.resetTracking()
            velocityTracker.addPosition(down.uptimeMillis, down.position)
            var transforming = false
            var swipeOrigin = down.position
            var lastMoveMillis = down.uptimeMillis
            var releaseVelocity = Offset.Zero
            try {
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val multiple = event.changes.count { it.pressed || it.previousPressed } > 1
                    val first = event.changes.firstOrNull { it.id == down.id }
                    if (canNavigate && multiple) {
                        // Keep pinch motion out of the velocity, then track a remaining finger from here.
                        velocityTracker.resetTracking()
                        event.changes.singleOrNull { it.pressed }?.let { remaining ->
                            velocityTracker.addPosition(remaining.uptimeMillis, remaining.position)
                            swipeOrigin = remaining.position
                            lastMoveMillis = remaining.uptimeMillis
                        }
                    } else if (canNavigate) {
                        val finger = event.changes.singleOrNull { it.pressed || it.previousPressed }
                        if (finger?.pressed == true) {
                            velocityTracker.addPosition(finger.uptimeMillis, finger.position)
                            if (finger.position != finger.previousPosition) lastMoveMillis = finger.uptimeMillis
                        } else if (finger != null && !finger.isConsumed && transforming &&
                            finger.uptimeMillis - lastMoveMillis <= FLING_RELEASE_PAUSE_MILLIS
                        ) {
                            val tracked = velocityTracker.calculateVelocity()
                            releaseVelocity = flingVelocityForSwipe(
                                Offset(tracked.x, tracked.y),
                                (finger.position - swipeOrigin).getDistance()
                            )
                        }
                    }
                    val moved = first != null && (first.position - down.position).getDistance() > viewConfiguration.touchSlop
                    if (!transforming && (multiple || moved)) {
                        if (canNavigate) viewport.interruptCamera()
                        transforming = true
                    }
                    if (transforming) {
                        val focus = event.calculateCentroid(useCurrent = false)
                        if (canNavigate && focus.isSpecified) {
                            viewport.gesture(geometry, focus, event.calculatePan(), event.calculateZoom())
                        }
                        // Intercept before a cell can treat the movement or second contact as a tap.
                        event.changes.forEach { it.consume() }
                    }
                } while (event.changes.any { it.pressed })
            } finally {
                if (canNavigate) viewport.releaseGesture(releaseVelocity)
            }
        }
    }
