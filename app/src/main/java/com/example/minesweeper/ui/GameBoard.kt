package com.example.minesweeper.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun GameBoard(
    game: GameState,
    flagMode: Boolean,
    viewport: BoardViewport,
    onTap: (Int) -> Unit,
    onFlag: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBoardColors.current
    BoxWithConstraints(modifier.clipToBounds(), contentAlignment = Alignment.Center) {
        val rows = game.difficulty.rows
        val columns = game.difficulty.columns
        val viewportSize = IntSize(constraints.maxWidth, constraints.maxHeight)
        val tilePixels = BoardGeometry.fitTilePixels(viewportSize, rows, columns)
        if (tilePixels > 0) {
            val geometry = BoardGeometry(viewportSize, IntSize(tilePixels * columns, tilePixels * rows))
            val tileSize = with(LocalDensity.current) { tilePixels.toDp() }
            SideEffect { viewport.updateGeometry(geometry) }

            Box(
                Modifier.fillMaxSize().boardGestures(viewport, geometry).semantics {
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
                },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    Modifier.graphicsLayer {
                        scaleX = viewport.scale
                        scaleY = viewport.scale
                        val offset = viewport.offset(geometry)
                        translationX = offset.x
                        translationY = offset.y
                        clip = true
                    }.background(colors.frame)
                ) {
                    repeat(rows) { row ->
                        Row {
                            repeat(columns) { column ->
                                val index = row * columns + column
                                BoardCell(game, index, flagMode, tileSize, { onTap(index) }, { onFlag(index) })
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
    onTap: () -> Unit,
    onFlag: () -> Unit
) {
    val cell = game.cells[index]
    val colors = LocalBoardColors.current
    val exploded = index == game.explodedIndex
    val showMine = cell.mine && (cell.revealed || game.status == GameStatus.LOST)
    val wrongFlag = game.status == GameStatus.LOST && cell.flagged && !cell.mine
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
    val description = stringResource(R.string.cell_description, index / columns + 1, index % columns + 1, cellLabel)
    val flagAction = stringResource(R.string.cell_flag_action)
    val tapAction = if (flagMode && !cell.revealed) flagAction else stringResource(R.string.cell_reveal_action)
    val corner = RoundedCornerShape((tileSize * .10f).coerceAtMost(3.dp))
    val cellFontSize = with(LocalDensity.current) { (tileSize * .56f).toSp() }
    Box(
        modifier = Modifier.size(tileSize)
            .semantics { contentDescription = description }
            .combinedClickable(
                enabled = !game.finished, role = Role.Button,
                onClickLabel = tapAction, onLongClickLabel = flagAction,
                onLongClick = onFlag, onClick = onTap
            )
            .padding((tileSize * .035f).coerceAtMost(1.dp))
            .clip(corner)
            .background(background)
            .then(
                if (!cell.revealed && !cell.flagged && !showMine) Modifier.border(Dp.Hairline, colors.outline, corner)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            showMine -> MineIcon(
                if (exploded) colors.explosionInk else colors.mineInk, Modifier.fillMaxSize(.62f)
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
                modifier = Modifier.clearAndSetSemantics {},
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
