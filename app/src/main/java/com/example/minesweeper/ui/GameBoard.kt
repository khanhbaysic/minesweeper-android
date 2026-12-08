package com.example.minesweeper.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.minesweeper.R
import com.example.minesweeper.game.GameState
import com.example.minesweeper.game.GameStatus
import com.example.minesweeper.ui.theme.LocalBoardColors
import kotlinx.coroutines.flow.collectLatest
import kotlin.coroutines.coroutineContext
import kotlin.math.cos
import kotlin.math.hypot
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
    wave: MineWave? = null,
    waveElapsed: State<Float>? = null,
    lossComplete: Boolean = true,
    revealOrigin: Int? = null
) {
    val colors = LocalBoardColors.current
    val waveInk = MaterialTheme.colorScheme.primary
    BoxWithConstraints(modifier.clipToBounds(), contentAlignment = Alignment.Center) {
        val rows = game.difficulty.rows
        val columns = game.difficulty.columns
        val viewportSize = IntSize(constraints.maxWidth, constraints.maxHeight)
        val tilePixels = BoardGeometry.fitTilePixels(viewportSize, rows, columns)
        if (tilePixels > 0) {
            val geometry = BoardGeometry(viewportSize, IntSize(tilePixels * columns, tilePixels * rows))
            val tileSize = with(LocalDensity.current) { tilePixels.toDp() }
            SideEffect { viewport.updateGeometry(geometry) }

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
                        viewport.stopAnimation()
                        viewport.gesture(geometry, geometry.center, Offset(-x, -y), 1f)
                        viewport.offset(geometry) != before
                    }
                }
            }
            Box(Modifier.fillMaxSize().then(navigation), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.graphicsLayer {
                        scaleX = viewport.scale
                        scaleY = viewport.scale
                        val offset = viewport.offset(geometry)
                        translationX = offset.x
                        translationY = offset.y
                        clip = true
                    }.background(colors.frame).drawWithContent {
                        drawContent()
                        if (wave != null && waveElapsed != null) {
                            val current = wave.radiusAt(waveElapsed.value)
                            if (current > 0f && current < wave.endRadius) {
                                val tile = size.width / columns
                                drawCircle(
                                    color = waveInk.copy(alpha = .42f * (1f - current / wave.endRadius)),
                                    radius = current * tile,
                                    center = Offset((wave.column + .5f) * tile, (wave.row + .5f) * tile),
                                    style = Stroke(width = tile * .08f)
                                )
                            }
                        }
                    }
                ) {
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
                                BoardCell(game, index, flagMode, tileSize, visibleMine, lossComplete, waveElapsed, arrival,
                                    revealOrigin, { onTap(index) }, { onFlag(index) })
                            }
                        }
                    }
                }
            }
        }
    }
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
    revealOrigin: Int?,
    onTap: () -> Unit,
    onFlag: () -> Unit
) {
    val cell = game.cells[index]
    val colors = LocalBoardColors.current
    val exploded = index == game.explodedIndex
    val showMine = visibleMine || (cell.mine && cell.revealed)
    val wrongFlag = game.status == GameStatus.LOST && lossComplete && cell.flagged && !cell.mine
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
    val columns = game.difficulty.columns
    val safeOpened = cell.revealed && !cell.mine
    val revealDelay = if (safeOpened && revealOrigin != null) {
        val rowsAway = index / columns - revealOrigin / columns
        val columnsAway = index % columns - revealOrigin % columns
        (hypot(rowsAway.toFloat(), columnsAway.toFloat()) * 22f).roundToInt().coerceAtMost(140)
    } else 0
    val revealProgress = animateFloatAsState(
        targetValue = if (safeOpened) 1f else 0f,
        animationSpec = if (safeOpened) tween(175, revealDelay, FastOutSlowInEasing) else snap(),
        label = "Cell reveal"
    )
    val description = stringResource(R.string.cell_description, index / columns + 1, index % columns + 1, cellLabel)
    val flagAction = stringResource(R.string.cell_flag_action)
    val tapAction = if (flagMode && !cell.revealed) flagAction else stringResource(R.string.cell_reveal_action)
    val corner = RoundedCornerShape((tileSize * .10f).coerceAtMost(3.dp))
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
                enabled = !game.finished, role = Role.Button,
                onClickLabel = tapAction, onLongClickLabel = flagAction,
                onLongClick = onFlag, onClick = onTap
            )
            .padding((tileSize * .035f).coerceAtMost(1.dp))
            .graphicsLayer {
                scaleX = pressScale.value
                scaleY = pressScale.value
            }
            .clip(corner)
            .drawBehind {
                val painted = if (safeOpened) lerp(colors.covered, background, revealProgress.value) else background
                drawRect(painted)
            }
            .then(
                if (!cell.revealed && !cell.flagged && !showMine) Modifier.border(Dp.Hairline, colors.outline, corner)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            showMine -> MineIcon(
                if (exploded) colors.explosionInk else colors.mineInk,
                Modifier.fillMaxSize(.62f).graphicsLayer {
                    val scale = if (waveElapsed != null && mineArrival != null)
                        MineWave.iconScale(waveElapsed.value - mineArrival) else 1f
                    scaleX = scale
                    scaleY = scale
                }
            )
            cell.flagged -> {
                Icon(
                    painterResource(R.drawable.symbol_flag), null, Modifier.fillMaxSize(.68f),
                    tint = if (wrongFlag) colors.wrongFlagInk else colors.flagInk
                )
                if (wrongFlag) {
                    Canvas(Modifier.fillMaxSize(.76f)) {
                        drawLine(colors.wrongFlagInk, Offset(0f, size.height), Offset(size.width, 0f),
                            strokeWidth = size.minDimension * .12f, cap = StrokeCap.Round)
                    }
                }
            }
            cell.revealed && cell.adjacent > 0 -> Text(
                text = cell.adjacent.toString(),
                modifier = Modifier.clearAndSetSemantics {}.graphicsLayer {
                    alpha = revealProgress.value
                    val scale = .88f + .12f * alpha
                    scaleX = scale
                    scaleY = scale
                },
                style = MaterialTheme.typography.titleSmall.copy(lineHeight = TextUnit.Unspecified),
                fontSize = cellFontSize,
                fontWeight = FontWeight.Bold,
                color = colors.clues[cell.adjacent],
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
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
