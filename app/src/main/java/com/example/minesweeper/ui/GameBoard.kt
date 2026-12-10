package com.example.minesweeper.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.horizontalScrollAxisRange
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.verticalScrollAxisRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minesweeper.CellReveal
import com.example.minesweeper.R
import com.example.minesweeper.game.GameState
import com.example.minesweeper.game.GameStatus
import com.example.minesweeper.ui.theme.LocalPalette
import com.example.minesweeper.ui.theme.MinesweeperTypography
import kotlinx.coroutines.flow.collectLatest
import kotlin.coroutines.coroutineContext
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
internal fun GameBoard(
    game: GameState,
    flagMode: Boolean,
    viewport: BoardViewport,
    onTap: (Int) -> Unit,
    onFlag: (Int) -> Unit,
    modifier: Modifier = Modifier,
    fitPadding: PaddingValues = PaddingValues(0.dp),
    wave: RevealWave? = null,
    waveElapsed: State<Float>? = null,
    lossComplete: Boolean = true,
    cellReveal: CellReveal? = null,
    openingFocusPadding: PaddingValues? = null,
    entranceElapsed: State<Float>? = null,
    canNavigate: Boolean = true,
    resumeWhenVisible: Boolean = false
) {
    val palette = LocalPalette.current
    BoxWithConstraints(modifier.clipToBounds(), contentAlignment = Alignment.Center) {
        val rows = game.rows
        val columns = game.difficulty.columns
        val entranceComplete by remember(entranceElapsed) {
            derivedStateOf { entranceElapsed == null || entranceElapsed.value >= RevealWave.ENTRANCE_MILLIS }
        }
        val safeWave = remember(cellReveal, columns) {
            cellReveal?.let { RevealWave.forSafeReveal(it.origin, columns, it.isFirst) }
        }
        val viewportSize = IntSize(constraints.maxWidth, constraints.maxHeight)
        val layoutDirection = LocalLayoutDirection.current
        val density = LocalDensity.current
        fun paddedArea(padding: PaddingValues) = with(density) {
            IntRect(
                padding.calculateLeftPadding(layoutDirection).roundToPx(),
                padding.calculateTopPadding().roundToPx(),
                viewportSize.width - padding.calculateRightPadding(layoutDirection).roundToPx(),
                viewportSize.height - padding.calculateBottomPadding().roundToPx()
            )
        }
        val fitArea = paddedArea(fitPadding)
        val tilePixels = BoardGeometry.fitTilePixels(IntSize(fitArea.width, fitArea.height), rows, columns)
        if (tilePixels > 0) {
            val geometry = BoardGeometry(viewportSize, IntSize(tilePixels * columns, tilePixels * rows), fitArea)
            val tileSize = with(density) { tilePixels.toDp() }
            SideEffect { viewport.updateGeometry(geometry) }
            LaunchedEffect(viewport, geometry, resumeWhenVisible) {
                if (resumeWhenVisible && !game.finished) viewport.resumeCamera(geometry)
            }
            val openingWave = safeWave.takeIf { cellReveal?.isFirst == true && game.status == GameStatus.PLAYING }
            val visibleArea = openingFocusPadding?.let(::paddedArea)
            LaunchedEffect(openingWave, geometry, visibleArea) {
                if (openingWave != null && visibleArea != null) {
                    viewport.frameOpening(game, openingWave, geometry, tilePixels, visibleArea)
                }
            }

            val navigation = if (viewport.isFittingAfterRoundEnd) Modifier else {
                val gestures = Modifier.boardGestures(viewport, geometry, canNavigate)
                if (!canNavigate) gestures else {
                    val boardLabel = stringResource(R.string.game_board)
                    val zoomIn = stringResource(R.string.zoom_in)
                    val zoomOut = stringResource(R.string.zoom_out)
                    val fitBoard = stringResource(R.string.fit_board)
                    gestures.semantics {
                        contentDescription = boardLabel
                        customActions = buildList {
                            if (viewport.canZoomIn) add(CustomAccessibilityAction(zoomIn) {
                                viewport.zoomBy(1.5f)
                                true
                            })
                            if (viewport.canZoomOut) add(CustomAccessibilityAction(zoomOut) {
                                viewport.zoomBy(1f / 1.5f)
                                true
                            })
                            if (viewport.canFitBoard) add(CustomAccessibilityAction(fitBoard) {
                                viewport.fit()
                                true
                            })
                        }
                        horizontalScrollAxisRange = ScrollAxisRange(
                            value = { geometry.panLimit(viewport.scale).x - viewport.offset(geometry).x },
                            maxValue = { geometry.panLimit(viewport.scale).x * 2f }
                        )
                        verticalScrollAxisRange = ScrollAxisRange(
                            value = { geometry.panLimit(viewport.scale).y - viewport.offset(geometry).y },
                            maxValue = { geometry.panLimit(viewport.scale).y * 2f }
                        )
                        scrollBy { x, y ->
                            val before = viewport.offset(geometry)
                            viewport.interruptCamera()
                            viewport.gesture(geometry, geometry.center, Offset(-x, -y), 1f)
                            viewport.releaseZoom()
                            viewport.offset(geometry) != before
                        }
                    }
                }
            }
            Box(Modifier.fillMaxSize().then(navigation), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.graphicsLayer {
                        scaleX = viewport.scale
                        scaleY = viewport.scale
                        val offset = geometry.centerOffset + viewport.offset(geometry)
                        translationX = offset.x
                        translationY = offset.y
                        clip = true
                    }.drawBehind {
                        if (entranceComplete) {
                            drawRect(palette.value.accent)
                        } else if (entranceElapsed != null && entranceElapsed.value > 0f) {
                            drawCircle(
                                color = palette.value.accent,
                                radius = RevealWave.entranceRadius(size.width, size.height, entranceElapsed.value),
                                center = Offset(0f, size.height)
                            )
                        }
                    }.then(if (entranceComplete) Modifier else Modifier.clearAndSetSemantics { hideFromAccessibility() })
                ) {
                    Column {
                        repeat(rows) { row ->
                            Row {
                                repeat(columns) { column ->
                                    val index = row * columns + column
                                    val lostMine = game.cells[index].mine && game.status == GameStatus.LOST
                                    val arrival = if (lostMine) remember(wave, index) { wave?.arrivalMillis(index) }
                                        else null
                                    val visibleMine = if (lostMine && arrival != null && waveElapsed != null) {
                                        val crossed by remember(waveElapsed, arrival) {
                                            derivedStateOf { waveElapsed.value >= arrival }
                                        }
                                        crossed
                                    } else lostMine
                                    BoardCell(
                                        game, index, flagMode, tileSize, visibleMine, lossComplete, waveElapsed, arrival, safeWave,
                                        inputEnabled = entranceComplete && !game.finished,
                                        onTap = {
                                            if (game.status == GameStatus.READY && !flagMode && !game.cells[index].flagged) {
                                                viewport.requestOpeningFocus()
                                            }
                                            onTap(index)
                                        },
                                        onFlag = { onFlag(index) }
                                    )
                                }
                            }
                        }
                    }
                    Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                        AnimatedVisibility(
                            visible = entranceComplete && game.status == GameStatus.READY && game.flags == 0,
                            enter = fadeIn(tween(500)),
                            exit = fadeOut(tween(180))
                        ) {
                            val boardWidth = tileSize * columns
                            BasicText(
                                text = stringResource(R.string.tap_to_begin),
                                modifier = Modifier.widthIn(max = boardWidth * .9f),
                                color = ColorProducer { palette.value.onAccent },
                                style = MinesweeperTypography.headlineSmall.copy(
                                    lineHeight = TextUnit.Unspecified,
                                    fontSize = (boardWidth.value * .09f).coerceAtMost(42f).sp,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun BoardViewport.frameOpening(
    game: GameState,
    wave: RevealWave,
    geometry: BoardGeometry,
    tilePixels: Int,
    visibleArea: IntRect
) {
    val columns = game.difficulty.columns
    var top = wave.row
    var bottom = wave.row
    var left = wave.column
    var right = wave.column
    var lastArrival = 0
    game.cells.forEachIndexed { index, cell ->
        if (cell.revealed && !cell.mine) {
            val row = index / columns
            val column = index % columns
            top = minOf(top, row)
            bottom = maxOf(bottom, row)
            left = minOf(left, column)
            right = maxOf(right, column)
            lastArrival = maxOf(lastArrival, wave.arrivalMillis(index).roundToInt())
        }
    }
    val region = IntRect(left * tilePixels, top * tilePixels, (right + 1) * tilePixels, (bottom + 1) * tilePixels)
    val tappedCell = Offset((wave.column + .5f) * tilePixels, (wave.row + .5f) * tilePixels)
    val focus = geometry.focusRegion(region, tappedCell, visibleArea) ?: return
    // Allow the last cell to finish drawing before moving the camera.
    focusOpening(geometry, focus, lastArrival + RevealWave.POP_MILLIS + 32)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoardCell(
    game: GameState,
    index: Int,
    flagMode: Boolean,
    tileSize: Dp,
    visibleMine: Boolean,
    lossComplete: Boolean,
    waveElapsed: State<Float>?,
    mineArrival: Float?,
    safeWave: RevealWave?,
    inputEnabled: Boolean,
    onTap: () -> Unit,
    onFlag: () -> Unit
) {
    val cell = game.cells[index]
    val palette = LocalPalette.current
    val exploded = index == game.explodedIndex
    val showMine = visibleMine || (cell.mine && cell.revealed)
    val wrongFlag = game.status == GameStatus.LOST && lossComplete && cell.flagged && !cell.mine
    val flaggedMine = cell.flagged && showMine
    val covered = !cell.flagged && !showMine && !cell.revealed
    val foreground = ColorProducer {
        val colors = palette.value
        when {
            exploded -> colors.boardMarks.onDetonation
            wrongFlag -> colors.boardMarks.onIncorrectFlag
            cell.flagged -> colors.boardMarks.onFlag
            covered -> colors.onAccent
            else -> colors.text
        }
    }
    val cellLabel = when {
        exploded -> stringResource(R.string.cell_exploded)
        wrongFlag -> stringResource(R.string.cell_wrong_flag)
        flaggedMine -> stringResource(R.string.cell_flagged_mine)
        showMine -> stringResource(R.string.cell_mine)
        cell.flagged -> stringResource(R.string.cell_flagged)
        !cell.revealed -> stringResource(R.string.cell_covered)
        cell.adjacent == 0 -> stringResource(R.string.cell_blank)
        else -> pluralStringResource(R.plurals.cell_clue, cell.adjacent, cell.adjacent)
    }
    val columns = game.difficulty.columns
    val safeOpened = cell.revealed && !cell.mine
    val revealProgress = animateFloatAsState(
        targetValue = if (safeOpened) 1f else 0f,
        animationSpec = if (safeOpened) {
            tween(RevealWave.POP_MILLIS, safeWave?.arrivalMillis(index)?.roundToInt() ?: 0, RevealWave.popEasing)
        } else snap(),
        label = "Cell reveal"
    )
    val playerFlagged = cell.flagged && !game.finished
    val flagProgress = animateFloatAsState(
        targetValue = if (playerFlagged) 1f else 0f,
        animationSpec = if (playerFlagged) tween(RevealWave.POP_MILLIS, easing = RevealWave.popEasing) else snap(),
        label = "Flag placement"
    )
    val description = stringResource(R.string.cell_description, index / columns + 1, index % columns + 1, cellLabel)
    val flagAction = stringResource(R.string.cell_flag_action)
    val tapAction = if (flagMode && !cell.revealed) flagAction else stringResource(R.string.cell_reveal_action)
    val cellFontSize = with(LocalDensity.current) { (tileSize * .56f).toSp() }
    val interactions = remember { MutableInteractionSource() }
    val pressScale = remember { Animatable(1f) }
    LaunchedEffect(interactions, game.finished) {
        pressScale.snapTo(1f)
        if (!game.finished) {
            interactions.interactions.collectLatest { touch ->
                if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) {
                    pressScale.snapTo(1f)
                } else when (touch) {
                    is PressInteraction.Press -> pressScale.animateTo(.94f, tween(65))
                    is PressInteraction.Release -> {
                        if (pressScale.value > .975f) pressScale.animateTo(.94f, tween(45))
                        pressScale.animateTo(1f, tween(125))
                    }
                    is PressInteraction.Cancel -> pressScale.animateTo(1f, tween(90))
                    else -> Unit
                }
            }
        }
    }
    Box(
        modifier = Modifier.size(tileSize)
            .semantics { contentDescription = description }
            .combinedClickable(
                interactionSource = interactions,
                enabled = inputEnabled, role = Role.Button,
                onClickLabel = tapAction, onLongClickLabel = flagAction,
                onLongClick = onFlag, onClick = onTap
            )
            .drawWithContent {
                val appearance = when {
                    safeOpened -> revealProgress.value
                    playerFlagged -> flagProgress.value
                    else -> 1f
                }
                val press = pressScale.value
                if (appearance == 0f) return@drawWithContent
                // The board underlay already paints idle covered tiles.
                if (covered && press == 1f) {
                    return@drawWithContent
                }
                val colors = palette.value
                val background = when {
                    exploded -> colors.boardMarks.detonation
                    wrongFlag -> colors.boardMarks.incorrectFlag
                    cell.flagged -> colors.boardMarks.flag
                    covered -> colors.accent
                    else -> colors.background
                }
                fun drawTile() {
                    drawRect(background)
                    if (!exploded && !cell.flagged && !covered) {
                        val edge = .5.dp.toPx().coerceAtMost(size.minDimension * .15f)
                        drawRect(
                            foreground().copy(alpha = .13f),
                            topLeft = Offset(edge / 2, edge / 2),
                            size = Size(size.width - edge, size.height - edge),
                            style = Stroke(edge)
                        )
                    }
                    drawContent()
                    if (press < 1f && covered) drawRect(foreground().copy(alpha = (1f - press) * 2f))
                }
                val tileScale = appearance * press
                if (tileScale == 1f) drawTile() else scale(tileScale) { drawTile() }
            },
        contentAlignment = Alignment.Center
    ) {
        when {
            showMine -> {
                MineIcon(
                    foreground,
                    Modifier.fillMaxSize(if (flaggedMine) .50f else .60f).graphicsLayer {
                        val scale = if (waveElapsed != null && mineArrival != null) {
                            val progress = RevealWave.popProgress(waveElapsed.value - mineArrival)
                            if (exploded) .62f + .38f * progress else progress
                        } else 1f
                        scaleX = scale
                        scaleY = scale
                    }
                )
                if (flaggedMine) {
                    FlagIcon(foreground, Modifier.align(Alignment.TopStart).fillMaxSize(.32f))
                }
            }
            cell.flagged -> {
                FlagIcon(foreground, Modifier.fillMaxSize(.68f))
                if (wrongFlag) {
                    Canvas(Modifier.fillMaxSize(.76f)) {
                        drawLine(foreground(), Offset(0f, size.height), Offset(size.width, 0f),
                            strokeWidth = size.minDimension * .12f, cap = StrokeCap.Round)
                    }
                }
            }
            cell.revealed && cell.adjacent > 0 -> BasicText(
                text = cell.adjacent.toString(),
                modifier = Modifier.clearAndSetSemantics {},
                style = MinesweeperTypography.titleSmall.copy(
                    lineHeight = TextUnit.Unspecified,
                    fontSize = cellFontSize,
                    fontWeight = FontWeight.Bold
                ),
                color = ColorProducer { palette.value.boardMarks.clues[cell.adjacent - 1] },
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

private val flagPath = Path().apply {
    moveTo(14.4f, 6f)
    lineTo(14f, 4f)
    lineTo(5f, 4f)
    lineTo(5f, 21f)
    lineTo(7f, 21f)
    lineTo(7f, 14f)
    lineTo(12.6f, 14f)
    lineTo(13f, 16f)
    lineTo(20f, 16f)
    lineTo(20f, 6f)
    close()
}

@Composable
internal fun FlagIcon(color: ColorProducer, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val scale = size.minDimension / 24f
        withTransform({
            translate((size.width - size.minDimension) / 2f, (size.height - size.minDimension) / 2f)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawPath(flagPath, color())
        }
    }
}

@Composable
internal fun MineIcon(color: ColorProducer, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val ink = color()
        val radius = size.minDimension * .29f
        drawCircle(ink, radius)
        repeat(8) { index ->
            val angle = index * Math.PI / 4
            val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
            drawLine(ink, center + direction * radius * .75f, center + direction * radius * 1.48f,
                strokeWidth = radius * .38f, cap = StrokeCap.Round)
        }
    }
}
