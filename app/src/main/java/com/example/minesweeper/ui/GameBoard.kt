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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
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
import com.example.minesweeper.ui.theme.detonationBackground
import com.example.minesweeper.ui.theme.detonationInk
import kotlinx.coroutines.flow.collectLatest
import kotlin.coroutines.coroutineContext
import kotlin.math.roundToInt

private val boardShape = RoundedCornerShape(5.dp)

@Composable
internal fun GameBoard(
    game: GameState,
    flagMode: Boolean,
    viewport: BoardViewport,
    onTap: (Int) -> Unit,
    onFlag: (Int) -> Unit,
    lossComplete: State<Boolean>,
    modifier: Modifier = Modifier,
    fitPadding: PaddingValues = PaddingValues(0.dp),
    wave: RevealWave? = null,
    waveElapsed: State<Float>? = null,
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
            val cellCorners = remember(game.cells, columns, game.explodedIndex) {
                boardCellCorners(game.cells, columns, game.explodedIndex)
            }
            val cellAppearances = game.cells.mapIndexed { index, cell ->
                val safeOpened = cell.revealed && !cell.mine
                animateFloatAsState(
                    targetValue = if (safeOpened || cell.flagged || index == game.explodedIndex) 1f else 0f,
                    animationSpec = when {
                        safeOpened -> tween(
                            RevealWave.POP_MILLIS,
                            safeWave?.arrivalMillis(index)?.roundToInt() ?: 0,
                            RevealWave.popEasing
                        )
                        !game.finished -> tween(RevealWave.POP_MILLIS, easing = RevealWave.popEasing)
                        else -> snap()
                    },
                    label = "Cell appearance"
                )
            }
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
                            value = { geometry.panLimit(viewport.scale).x - viewport.restingOffset(geometry).x },
                            maxValue = { geometry.panLimit(viewport.scale).x * 2f }
                        )
                        verticalScrollAxisRange = ScrollAxisRange(
                            value = { geometry.panLimit(viewport.scale).y - viewport.restingOffset(geometry).y },
                            maxValue = { geometry.panLimit(viewport.scale).y * 2f }
                        )
                        scrollBy { x, y -> viewport.scrollBy(geometry, Offset(-x, -y)) }
                    }
                }
            }
            Box(Modifier.fillMaxSize().then(navigation), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.graphicsLayer {
                        scaleX = viewport.scale
                        scaleY = viewport.scale
                        val offset = viewport.boardCenterOffset(geometry)
                        translationX = offset.x
                        translationY = offset.y
                        shape = boardShape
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
                            // A tile animation only re-records its row's drawing commands.
                            Row(Modifier.graphicsLayer()) {
                                repeat(columns) { column ->
                                    val index = row * columns + column
                                    val cell = game.cells[index]
                                    BoardCell(
                                        game, index, flagMode, tileSize, wave, waveElapsed, lossComplete,
                                        corners = cellCorners[index],
                                        cellAppearances = cellAppearances,
                                        inputEnabled = entranceComplete && !game.finished,
                                        onTap = {
                                            if (game.status == GameStatus.READY && !flagMode && !cell.flagged) {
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
    lossWave: RevealWave?,
    waveElapsed: State<Float>?,
    lossComplete: State<Boolean>,
    corners: CellCorners,
    cellAppearances: List<State<Float>>,
    inputEnabled: Boolean,
    onTap: () -> Unit,
    onFlag: () -> Unit
) {
    val cell = game.cells[index]
    val palette = LocalPalette.current
    val exploded = index == game.explodedIndex
    val mineArrival = if (lossWave != null && cell.mine) {
        remember(lossWave, index) { lossWave.arrivalMillis(index) }
    } else null
    // Observe the wave inside each mine cell so an arrival only recomposes that cell.
    val waveReachedMine = if (mineArrival != null && waveElapsed != null && !cell.revealed) {
        remember(waveElapsed, mineArrival) {
            derivedStateOf { waveElapsed.value >= mineArrival }
        }.value
    } else true
    val showMine = cell.mine &&
        (cell.revealed || game.status == GameStatus.WON || (game.status == GameStatus.LOST && waveReachedMine))
    val wrongFlag = game.status == GameStatus.LOST && cell.flagged && !cell.mine && lossComplete.value
    val flaggedMine = cell.flagged && showMine
    val covered = !cell.flagged && !showMine && !cell.revealed
    val marked = exploded || cell.flagged
    val usesAccentFill = !marked && (showMine || covered)
    val foreground = ColorProducer {
        val colors = palette.value
        when {
            exploded -> detonationInk
            usesAccentFill -> colors.onAccent
            cell.flagged -> colors.onFlaggedCell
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
    val playerFlagged = cell.flagged && !game.finished
    val description = stringResource(R.string.cell_description, index / columns + 1, index % columns + 1, cellLabel)
    val flagAction = stringResource(R.string.cell_flag_action)
    val tapAction = if (flagMode && !cell.revealed) flagAction else stringResource(R.string.cell_reveal_action)
    val cellFontSize = with(LocalDensity.current) { (tileSize * .56f).toSp() }
    val interactions = remember { MutableInteractionSource() }
    val pressScale = remember { Animatable(1f) }
    // Let Compose dispose the listener with the cell instead of cancelling every listener at detonation.
    LaunchedEffect(interactions) {
        if (game.finished) return@LaunchedEffect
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
    Box(
        modifier = Modifier.size(tileSize)
            .semantics { contentDescription = description }
            .combinedClickable(
                interactionSource = interactions,
                enabled = inputEnabled, role = Role.Button,
                onClickLabel = tapAction, onLongClickLabel = flagAction,
                onLongClick = onFlag, onClick = onTap
            )
            .drawWithCache {
                val radius = 2.5.dp.toPx().coerceAtMost(size.minDimension * .2f)
                val markInset = 2.dp.toPx().coerceAtMost(size.minDimension * .1f)
                val outlineWidth = 1.2.dp.toPx().coerceAtMost(size.minDimension * .16f)
                val endGap = size.minDimension * .18f
                val flagFill = Path()
                val leftNeighbor = (index - 1).takeIf { index % columns > 0 }
                val rightNeighbor = (index + 1).takeIf { index % columns < columns - 1 }
                val topNeighbor = (index - columns).takeIf { it >= 0 }
                val bottomNeighbor = (index + columns).takeIf { it < game.cells.size }

                fun outlineInset(neighbor: Int?): Float {
                    val adjacent = neighbor?.let(game.cells::get)
                    val sharesOutline = adjacent != null && (adjacent.flagged || adjacent.revealed)
                    return if (sharesOutline) 0f else markInset * .55f
                }

                val outlineLeft = outlineInset(leftNeighbor)
                val outlineTop = outlineInset(topNeighbor)
                val outlineRight = size.width - outlineInset(rightNeighbor)
                val outlineBottom = size.height - outlineInset(bottomNeighbor)

                fun DrawScope.drawOutline(
                    color: Color,
                    left: Float = 1f,
                    top: Float = 1f,
                    right: Float = 1f,
                    bottom: Float = 1f
                ) = clipRect {
                    // The two halves of a shared stroke meet at the cell boundary.
                    if (left > 0f) {
                        drawLine(
                            color, Offset(outlineLeft, endGap), Offset(outlineLeft, size.height - endGap),
                            outlineWidth, cap = StrokeCap.Round, alpha = left
                        )
                    }
                    if (top > 0f) {
                        drawLine(
                            color, Offset(endGap, outlineTop), Offset(size.width - endGap, outlineTop),
                            outlineWidth, cap = StrokeCap.Round, alpha = top
                        )
                    }
                    if (right > 0f) {
                        drawLine(
                            color, Offset(outlineRight, endGap), Offset(outlineRight, size.height - endGap),
                            outlineWidth, cap = StrokeCap.Round, alpha = right
                        )
                    }
                    if (bottom > 0f) {
                        drawLine(
                            color, Offset(endGap, outlineBottom), Offset(size.width - endGap, outlineBottom),
                            outlineWidth, cap = StrokeCap.Round, alpha = bottom
                        )
                    }
                }

                val roundedTile = if (corners.rounded.isEmpty()) null else {
                    fun radiusAt(corner: CellCorner) = CornerRadius(if (corner in corners.rounded) radius else 0f)
                    Path().apply {
                        addRoundRect(
                            RoundRect(
                                Rect(Offset.Zero, size),
                                radiusAt(CellCorner.TopLeft),
                                radiusAt(CellCorner.TopRight),
                                radiusAt(CellCorner.BottomRight),
                                radiusAt(CellCorner.BottomLeft)
                            )
                        )
                    }
                }
                val insetPaths = corners.insets.map { inset ->
                    val corner = inset.corner
                    val x = if (corner.columnStep < 0) 0f else size.width
                    val y = if (corner.rowStep < 0) 0f else size.height
                    val dx = -corner.columnStep * radius
                    val dy = -corner.rowStep * radius
                    Path().apply {
                        moveTo(x, y)
                        lineTo(x + dx, y)
                        // A quarter-circle approximation, with the center inside the covered tile.
                        cubicTo(x + dx * .45f, y, x, y + dy * .45f, x, y + dy)
                        close()
                    }
                }
                onDrawWithContent {
                    val cellProgress = cellAppearances[index].value
                    val flagProgress = when {
                        playerFlagged || (covered && !game.finished) -> cellProgress
                        cell.flagged -> 1f
                        else -> 0f
                    }
                    val appearance = when {
                        safeOpened -> cellProgress
                        cell.flagged || flagProgress > 0f -> flagProgress
                        else -> 1f
                    }
                    val press = if (game.finished) 1f else pressScale.value
                    val colors = palette.value
                    // The board underlay already paints idle covered tiles.
                    if (appearance > 0f && (!covered || flagProgress > 0f || press != 1f)) {
                        val outlineColor = lerp(colors.text, colors.accent, .7f).copy(alpha = .55f)
                        val background = when {
                            covered && flagProgress > 0f -> lerp(colors.accent, colors.background, flagProgress)
                            usesAccentFill -> colors.accent
                            else -> colors.background
                        }
                        fun drawTile() {
                            drawRect(background)
                            if (flagProgress > 0f) {
                                fun edgeExposure(neighbor: Int?): Float {
                                    val adjacent = neighbor?.let(game.cells::get) ?: return 1f
                                    if (game.finished) return if (adjacent.flagged) 0f else 1f
                                    if (adjacent.revealed) return 1f
                                    return 1f - minOf(flagProgress, cellAppearances[neighbor].value)
                                }

                                val left = edgeExposure(leftNeighbor)
                                val top = edgeExposure(topNeighbor)
                                val right = edgeExposure(rightNeighbor)
                                val bottom = edgeExposure(bottomNeighbor)
                                flagFill.reset()
                                flagFill.addRoundRect(
                                    RoundRect(
                                        Rect(
                                            markInset * left, markInset * top,
                                            size.width - markInset * right, size.height - markInset * bottom
                                        ),
                                        CornerRadius(radius * minOf(left, top)),
                                        CornerRadius(radius * minOf(right, top)),
                                        CornerRadius(radius * minOf(right, bottom)),
                                        CornerRadius(radius * minOf(left, bottom))
                                    )
                                )
                                drawPath(flagFill, lerp(colors.accent, colors.flaggedCellBackground, flagProgress))
                                drawOutline(outlineColor, left, top, right, bottom)
                            } else if (exploded) {
                                drawRoundRect(
                                    detonationBackground,
                                    topLeft = Offset(markInset, markInset),
                                    size = Size(size.width - 2 * markInset, size.height - 2 * markInset),
                                    cornerRadius = CornerRadius(radius)
                                )
                            } else if (safeOpened) {
                                drawOutline(outlineColor)
                            }
                            this@onDrawWithContent.drawContent()
                            if (press < 1f && covered) drawRect(foreground().copy(alpha = (1f - press) * 2f))
                        }
                        fun drawRoundedTile() {
                            if (roundedTile == null) drawTile() else clipPath(roundedTile) { drawTile() }
                        }
                        val tileScale = appearance * press
                        if (tileScale == 1f) drawRoundedTile() else scale(tileScale) { drawRoundedTile() }
                    }
                    corners.insets.forEachIndexed { insetIndex, inset ->
                        // Let the connected tiles reach the corner before drawing the curve between them.
                        val progress = inset.connectedCells.minOf { cellAppearances[it].value }
                        val alpha = ((progress - .9f) * 10f).coerceIn(0f, 1f)
                        if (alpha > 0f) {
                            drawPath(insetPaths[insetIndex], colors.background, alpha = alpha)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        when {
            showMine -> {
                val popScale = if (waveElapsed != null && mineArrival != null) {
                    remember(waveElapsed, mineArrival, exploded) {
                        // Stop updating the icon's layer once the shared clock passes its pop.
                        derivedStateOf(structuralEqualityPolicy()) {
                            val progress = RevealWave.popProgress(waveElapsed.value - mineArrival)
                            if (exploded) .62f + .38f * progress else progress
                        }
                    }
                } else null
                MineIcon(
                    foreground,
                    Modifier.fillMaxSize(.60f).graphicsLayer {
                        val scale = popScale?.value ?: 1f
                        scaleX = scale
                        scaleY = scale
                    }
                )
            }
            cell.flagged -> FlagIcon(foreground, Modifier.fillMaxSize(.68f))
            cell.revealed && cell.adjacent > 0 -> BasicText(
                text = cell.adjacent.toString(),
                modifier = Modifier.clearAndSetSemantics {},
                style = MinesweeperTypography.titleSmall.copy(
                    lineHeight = TextUnit.Unspecified,
                    fontSize = cellFontSize,
                    fontWeight = FontWeight.Bold
                ),
                color = foreground,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

private val flagPath = Path().apply {
    moveTo(6f, 4f)
    lineTo(19f, 4f)
    lineTo(19f, 13f)
    lineTo(8f, 13f)
    lineTo(8f, 21f)
    lineTo(6f, 21f)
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
        val spoke = Offset(radius * 1.55f, 0f)
        repeat(4) { index ->
            rotate(index * 45f) {
                drawLine(ink, center - spoke, center + spoke, strokeWidth = radius * .4f)
            }
        }
    }
}
