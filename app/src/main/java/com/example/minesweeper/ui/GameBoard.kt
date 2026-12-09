package com.example.minesweeper.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.horizontalScrollAxisRange
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.verticalScrollAxisRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.minesweeper.CellReveal
import com.example.minesweeper.R
import com.example.minesweeper.game.Cell
import com.example.minesweeper.game.GameState
import com.example.minesweeper.game.GameStatus
import com.example.minesweeper.ui.theme.LocalBoardColors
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
    openingFocusPadding: PaddingValues? = null
) {
    val colors = LocalBoardColors.current
    BoxWithConstraints(modifier.clipToBounds(), contentAlignment = Alignment.Center) {
        val rows = game.rows
        val columns = game.difficulty.columns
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
            val clueStyle = MaterialTheme.typography.titleSmall.copy(
                lineHeight = TextUnit.Unspecified,
                fontSize = with(density) { (tileSize * .56f).toSp() },
                fontWeight = FontWeight.Bold
            )
            SideEffect { viewport.updateGeometry(geometry) }
            val openingWave = safeWave.takeIf { cellReveal?.isFirst == true && game.status == GameStatus.PLAYING }
            val visibleArea = openingFocusPadding?.let(::paddedArea)
            LaunchedEffect(openingWave, geometry, visibleArea) {
                if (openingWave != null && visibleArea != null) {
                    viewport.frameOpening(game, openingWave, geometry, tilePixels, visibleArea)
                }
            }

            val navigation = if (viewport.isFittingAfterLoss) Modifier else {
                Modifier.boardGestures(viewport, geometry).semantics {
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
            Box(Modifier.fillMaxSize().then(navigation), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.graphicsLayer {
                        scaleX = viewport.scale
                        scaleY = viewport.scale
                        val offset = geometry.centerOffset + viewport.offset(geometry)
                        translationX = offset.x
                        translationY = offset.y
                        clip = true
                    }.background(colors.frame)
                ) {
                    repeat(rows) { row ->
                        Row {
                            repeat(columns) { column ->
                                val index = row * columns + column
                                val cell = game.cells[index]
                                val lost = game.status == GameStatus.LOST
                                val lostMine = cell.mine && lost
                                val arrival = if (lostMine) remember(wave, index) { wave?.arrivalMillis(index) }
                                    else null
                                val visibleMine = if (lostMine && arrival != null && waveElapsed != null) {
                                    val crossed by remember(waveElapsed, arrival) {
                                        derivedStateOf { waveElapsed.value >= arrival }
                                    }
                                    crossed
                                } else lostMine
                                val canFocusOpening = game.status == GameStatus.READY && !flagMode && !cell.flagged
                                val revealDelay = remember(cell.revealed) {
                                    if (cell.revealed && !cell.mine) safeWave?.arrivalMillis(index)?.roundToInt() ?: 0
                                    else 0
                                }
                                BoardCell(
                                    cell, row, column, flagMode, tileSize, clueStyle, game.finished,
                                    exploded = index == game.explodedIndex,
                                    showMine = visibleMine || (cell.mine && cell.revealed),
                                    wrongFlag = lost && lossComplete && cell.flagged && !cell.mine,
                                    waveElapsed = waveElapsed, mineArrival = arrival, revealDelay = revealDelay,
                                    onTap = {
                                        if (canFocusOpening) viewport.requestOpeningFocus()
                                        onTap(index)
                                    },
                                    onFlag = { onFlag(index) }
                                )
                            }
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
    cell: Cell,
    row: Int,
    column: Int,
    flagMode: Boolean,
    tileSize: Dp,
    clueStyle: TextStyle,
    finished: Boolean,
    exploded: Boolean,
    showMine: Boolean,
    wrongFlag: Boolean,
    waveElapsed: State<Float>?,
    mineArrival: Float?,
    revealDelay: Int,
    onTap: () -> Unit,
    onFlag: () -> Unit
) {
    val colors = LocalBoardColors.current
    val background = when {
        exploded -> colors.explosion
        wrongFlag -> colors.wrongFlag
        showMine || cell.revealed -> colors.opened
        cell.flagged -> colors.flag
        else -> colors.covered
    }
    val cellLabel = when {
        exploded -> stringResource(R.string.cell_exploded)
        wrongFlag -> stringResource(R.string.cell_wrong_flag)
        showMine -> stringResource(R.string.cell_mine)
        cell.flagged -> stringResource(R.string.cell_flagged)
        !cell.revealed -> stringResource(R.string.cell_covered)
        cell.adjacent == 0 -> stringResource(R.string.cell_blank)
        else -> pluralStringResource(R.plurals.cell_clue, cell.adjacent, cell.adjacent)
    }
    val safeOpened = cell.revealed && !cell.mine
    val revealProgress = animateFloatAsState(
        targetValue = if (safeOpened) 1f else 0f,
        animationSpec = if (safeOpened) {
            tween(RevealWave.POP_MILLIS, revealDelay, RevealWave.popEasing)
        } else snap(),
        label = "Cell reveal"
    )
    val description = stringResource(R.string.cell_description, row + 1, column + 1, cellLabel)
    val flagAction = stringResource(R.string.cell_flag_action)
    val tapAction = if (flagMode && !cell.revealed) flagAction else stringResource(R.string.cell_reveal_action)
    val cornerSize = (tileSize * .10f).coerceAtMost(3.dp)
    val coveredOutline = !cell.revealed && !cell.flagged && !showMine
    val interactions = remember { MutableInteractionSource() }
    val pressScale = remember { Animatable(1f) }
    LaunchedEffect(interactions, finished) {
        pressScale.snapTo(1f)
        if (!finished) {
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
                enabled = !finished, role = Role.Button,
                onClickLabel = tapAction, onLongClickLabel = flagAction,
                onLongClick = onFlag, onClick = onTap
            )
            .padding((tileSize * .035f).coerceAtMost(1.dp))
            .drawWithCache {
                val radius = cornerSize.toPx().coerceAtMost(size.minDimension / 2f)
                val corner = CornerRadius(radius)
                val outlineSize = Size((size.width - 1f).coerceAtLeast(0f), (size.height - 1f).coerceAtLeast(0f))
                val outlineCorner = CornerRadius((radius - .5f).coerceAtLeast(0f))
                val outlineStroke = Stroke(width = 1f)
                fun ContentDrawScope.drawTile() {
                    val progress = if (safeOpened) revealProgress.value else 1f
                    if (progress < 1f) {
                        drawRoundRect(colors.covered, cornerRadius = corner)
                        if (progress > 0f) {
                            scale(progress) {
                                drawRoundRect(background, cornerRadius = corner)
                                this@drawTile.drawContent()
                            }
                        }
                    } else {
                        drawRoundRect(background, cornerRadius = corner)
                        drawContent()
                    }
                    if (coveredOutline) {
                        drawRoundRect(colors.outline, Offset(.5f, .5f), outlineSize, outlineCorner, style = outlineStroke)
                    }
                }
                onDrawWithContent {
                    val pressed = pressScale.value
                    if (pressed == 1f) drawTile() else scale(pressed) { this@onDrawWithContent.drawTile() }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        when {
            showMine -> MineIcon(
                if (exploded) colors.explosionInk else colors.mineInk,
                Modifier.fillMaxSize(.62f).graphicsLayer {
                    val scale = if (waveElapsed != null && mineArrival != null) {
                        val progress = RevealWave.popProgress(waveElapsed.value - mineArrival)
                        if (exploded) .62f + .38f * progress else progress
                    } else 1f
                    scaleX = scale
                    scaleY = scale
                }
            )
            cell.flagged -> {
                FlagIcon(if (wrongFlag) colors.wrongFlagInk else colors.flagInk, Modifier.fillMaxSize(.68f))
                if (wrongFlag) {
                    Canvas(Modifier.fillMaxSize(.76f)) {
                        drawLine(colors.wrongFlagInk, Offset(0f, size.height), Offset(size.width, 0f),
                            strokeWidth = size.minDimension * .12f, cap = StrokeCap.Round)
                    }
                }
            }
            cell.revealed && cell.adjacent > 0 -> Text(
                text = cell.adjacent.toString(),
                modifier = Modifier.clearAndSetSemantics {},
                style = clueStyle,
                color = colors.clues[cell.adjacent],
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
internal fun FlagIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val scale = size.minDimension / 24f
        withTransform({
            translate((size.width - size.minDimension) / 2f, (size.height - size.minDimension) / 2f)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawPath(flagPath, color)
        }
    }
}

@Composable
internal fun MineIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val radius = size.minDimension * .29f
        drawCircle(color, radius)
        repeat(8) { index ->
            val angle = index * Math.PI / 4
            val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
            drawLine(color, center + direction * radius * .75f, center + direction * radius * 1.48f,
                strokeWidth = radius * .38f, cap = StrokeCap.Round)
        }
    }
}
