package com.example.minesweeper.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minesweeper.GameUiState
import com.example.minesweeper.game.*
import com.example.minesweeper.data.ThemeMode
import com.example.minesweeper.ui.theme.LocalBoardColors
import com.example.minesweeper.ui.theme.MinesweeperTheme
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MinesweeperApp(
    state: GameUiState,
    onTap: (Int) -> Unit,
    onFlag: (Int) -> Unit,
    onToggleMode: () -> Unit,
    onNewGame: (Difficulty) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit
) {
    var themeChooser by rememberSaveable { mutableStateOf(false) }
    var help by rememberSaveable { mutableStateOf(false) }
    var stats by rememberSaveable { mutableStateOf(false) }
    var pendingDifficulty by remember { mutableStateOf<Difficulty?>(null) }
    var dismissedResult by rememberSaveable(state.game.status, state.game.difficulty) { mutableStateOf(false) }
    val game = state.game
    fun requestGame(difficulty: Difficulty) {
        if (game.status == GameStatus.PLAYING) pendingDifficulty = difficulty else onNewGame(difficulty)
    }

    MinesweeperTheme(state.themeMode) {
        val boardColors = LocalBoardColors.current
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            var zoom by rememberSaveable { mutableIntStateOf(1) }
            var levels by remember { mutableStateOf(false) }
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = boardColors.header, shape = RoundedCornerShape(22.dp)) {
                        Column(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MineIcon(boardColors.headerAccent, Modifier.size(28.dp))
                                Text("Dò mìn", Modifier.weight(1f).padding(start = 10.dp),
                                    color = boardColors.headerInk, fontSize = 24.sp, maxLines = 1, fontWeight = FontWeight.ExtraBold)
                                IconButton(onClick = { themeChooser = true },
                                    modifier = Modifier.size(48.dp).semantics { contentDescription = "Đổi giao diện" }) {
                                    ThemeIcon(state.themeMode, boardColors.headerInk, Modifier.size(24.dp))
                                }
                                Box {
                                    OutlinedButton(onClick = { levels = true }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                        Text("${game.difficulty.title} ▾", color = boardColors.headerInk)
                                    }
                                    DropdownMenu(expanded = levels, onDismissRequest = { levels = false }) {
                                        Difficulty.entries.forEach { level ->
                                            DropdownMenuItem(text = { Text("${level.title} · ${level.rows} × ${level.columns} · ${level.mines} mìn") },
                                                onClick = { levels = false; if (level != game.difficulty) requestGame(level) })
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(Modifier.padding(vertical = 8.dp), color = boardColors.headerDivider)
                            Row(Modifier.fillMaxWidth()) {
                                Metric("MÌN CÒN LẠI", "%02d".format(game.remainingMines), Modifier.weight(1f))
                                Metric("THỜI GIAN", formatTime(state.seconds), Modifier.weight(1f))
                                Metric("KỶ LỤC", state.records[game.difficulty]?.bestSeconds?.let(::formatTime) ?: "—", Modifier.weight(1f))
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(start = 4.dp)) {
                            Text(when (game.status) {
                                GameStatus.READY -> "Chọn ô đầu tiên"
                                GameStatus.PLAYING -> "Đang dò mìn"
                                GameStatus.WON -> "Đã thắng"
                                GameStatus.LOST -> "Đã trúng mìn"
                            }, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("${game.revealedSafe} / ${game.safeCount} ô an toàn", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        }
                        IconButton(onClick = { zoom-- }, enabled = zoom > 0,
                            modifier = Modifier.semantics { contentDescription = "Thu nhỏ ô" }) { Text("−", fontSize = 23.sp) }
                        Text(listOf("Gọn", "Lớn", "Rất lớn")[zoom], fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        IconButton(onClick = { zoom++ }, enabled = zoom < 2,
                            modifier = Modifier.semantics { contentDescription = "Phóng to ô" }) { Text("+", fontSize = 23.sp) }
                    }
                    Board(game, zoom, onTap, onFlag)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TextButton(onClick = { help = true }) { Text("Cách chơi") }
                        TextButton(onClick = { stats = true }) { Text("Thống kê") }
                    }
                }
                Surface(shadowElevation = 4.dp, color = MaterialTheme.colorScheme.surface) {
                    Box(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        GameControls(state, onToggleMode) { requestGame(game.difficulty) }
                    }
                }
            }
        }
        if (themeChooser) AlertDialog(
            onDismissRequest = { themeChooser = false },
            title = { Text("Giao diện") },
            text = {
                Column(Modifier.selectableGroup()) {
                    ThemeMode.entries.forEach { mode ->
                        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .selectable(selected = state.themeMode == mode, role = Role.RadioButton,
                                onClick = { onThemeSelected(mode); themeChooser = false }),
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = state.themeMode == mode, onClick = null)
                            Text(if (mode == ThemeMode.LIGHT) "Sáng" else "Tối", Modifier.padding(start = 12.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { themeChooser = false }) { Text("Đóng") } }
        )
        if (help) AlertDialog(onDismissRequest = { help = false }, title = { Text("Cách chơi Dò Mìn") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("1. Mở tất cả ô không chứa mìn để chiến thắng. Chạm phải mìn sẽ kết thúc ván.")
                Text("2. Con số cho biết có bao nhiêu mìn trong tối đa 8 ô liền kề, kể cả đường chéo.")
                Text("3. Nhấn giữ ô để cắm hoặc bỏ cờ. Bạn cũng có thể bật chế độ cắm cờ rồi chạm ô.")
                Text("4. Khi số cờ quanh ô số bằng con số đó, chạm lại để mở các ô còn lại. Cờ sai vẫn có thể khiến bạn thua!")
                Text("Lượt mở đầu và các ô liền kề luôn an toàn. Đồng hồ tạm dừng khi ứng dụng ra nền; ván đang chơi được lưu tự động.")
            } }, confirmButton = { TextButton(onClick = { help = false }) { Text("Bắt đầu thôi") } })
        if (stats) AlertDialog(onDismissRequest = { stats = false }, title = { Text("Thành tích của bạn") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Difficulty.entries.forEach { difficulty ->
                    val record = state.records.getValue(difficulty)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${difficulty.title} · ${difficulty.mines} mìn", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Đã chơi: ${record.played}   ·   Thắng: ${record.won}")
                        Text("Kỷ lục: ${record.bestSeconds?.let(::formatTime) ?: "Chưa có"}")
                    }
                }
                Text("Ván được tính từ lần mở ô đầu tiên, kể cả ván chưa hoàn thành.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } }, confirmButton = { TextButton(onClick = { stats = false }) { Text("Đóng") } })
        if (pendingDifficulty != null) AlertDialog(onDismissRequest = { pendingDifficulty = null },
            title = { Text("Bắt đầu ván mới?") }, text = { Text("Ván đang chơi sẽ được thay bằng một bàn cờ mới.") },
            confirmButton = { TextButton(onClick = {
                pendingDifficulty?.let(onNewGame)
                pendingDifficulty = null
            }) { Text("Ván mới") } }, dismissButton = { TextButton(onClick = { pendingDifficulty = null }) { Text("Chơi tiếp") } })
        if (game.finished && !dismissedResult) AlertDialog(onDismissRequest = { dismissedResult = true },
            title = { Text(if (game.status == GameStatus.WON) "Bạn thắng rồi!" else "Thử lại nhé!") },
            text = { Text(if (game.status == GameStatus.WON)
                "Bạn đã mở toàn bộ ${game.safeCount} ô an toàn trong ${formatTime(state.seconds)}. Tuyệt lắm!"
                else "Bạn đã mở ${game.revealedSafe}/${game.safeCount} ô an toàn. Xem lại bàn cờ để tìm ra chiến thuật cho ván sau.") },
            confirmButton = { TextButton(onClick = { onNewGame(game.difficulty) }) { Text("Chơi lại") } },
            dismissButton = { TextButton(onClick = { dismissedResult = true }) { Text("Xem bàn cờ") } })
    }
}

@Composable
private fun GameControls(state: GameUiState, onToggleMode: () -> Unit, onNewGame: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onToggleMode, enabled = !state.game.finished,
            modifier = Modifier.weight(1f).heightIn(min = 50.dp), shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = if (state.flagMode) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent),
            contentPadding = PaddingValues(horizontal = 12.dp)) {
            FlagIcon(MaterialTheme.colorScheme.primary, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (state.flagMode) "Cắm cờ: Bật" else "Cắm cờ: Tắt", fontSize = 13.sp)
        }
        Button(onClick = onNewGame, modifier = Modifier.weight(1f).heightIn(min = 50.dp),
            shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(horizontal = 12.dp)) {
            Text("Ván mới", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier) {
    val boardColors = LocalBoardColors.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 11.sp, color = boardColors.headerMuted, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 25.sp, fontFamily = FontFamily.Monospace, color = boardColors.headerInk, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Board(game: GameState, zoom: Int, onTap: (Int) -> Unit, onFlag: (Int) -> Unit) {
    val boardColors = LocalBoardColors.current
    val horizontal = rememberScrollState()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(shape = RoundedCornerShape(14.dp), color = boardColors.frame, modifier = Modifier.fillMaxWidth()) {
            BoxWithConstraints(Modifier.padding(4.dp)) {
                val fit = maxWidth / game.difficulty.columns
                val cellSize = when (zoom) {
                    0 -> fit.coerceIn(32.dp, 80.dp)
                    1 -> (fit * 1.2f).coerceIn(48.dp, 96.dp)
                    else -> (fit * 1.5f).coerceIn(64.dp, 120.dp)
                }
                Row(Modifier.align(Alignment.Center).horizontalScroll(horizontal)) {
                    Column {
                        repeat(game.difficulty.rows) { row ->
                            Row {
                                repeat(game.difficulty.columns) { column ->
                                    val index = row * game.difficulty.columns + column
                                    CellView(game, index, Modifier.size(cellSize), { onTap(index) }, { onFlag(index) })
                                }
                            }
                        }
                    }
                }
            }
        }
        if (horizontal.maxValue > 0) {
            Text("↔  Vuốt ngang để xem thêm cột", Modifier.align(Alignment.CenterHorizontally),
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CellView(game: GameState, index: Int, modifier: Modifier, onTap: () -> Unit, onFlag: () -> Unit) {
    val boardColors = LocalBoardColors.current
    val cell = game.cells[index]
    val showMine = cell.mine && (cell.revealed || game.status == GameStatus.LOST)
    val wrongFlag = game.status == GameStatus.LOST && cell.flagged && !cell.mine
    val background by animateColorAsState(when {
        index == game.explodedIndex -> boardColors.explosion
        wrongFlag -> boardColors.wrongFlag
        cell.revealed -> boardColors.opened
        cell.flagged -> boardColors.flag
        else -> boardColors.covered
    }, label = "cell")
    val description = "Hàng ${index / game.difficulty.columns + 1}, cột ${index % game.difficulty.columns + 1}, " + when {
        wrongFlag -> "cờ sai"
        showMine -> "mìn"
        cell.flagged -> "đã cắm cờ"
        cell.revealed -> if (cell.adjacent == 0) "ô trống" else "${cell.adjacent} mìn liền kề"
        else -> "chưa mở"
    }
    Box(modifier.clip(RoundedCornerShape(6.dp)).padding(1.dp).background(background, RoundedCornerShape(6.dp))
        .border(1.dp, if (cell.revealed) Color.Transparent else boardColors.outline, RoundedCornerShape(6.dp))
        .semantics { contentDescription = description }
        .combinedClickable(enabled = !game.finished, role = Role.Button,
            onClickLabel = "Mở ô hoặc thực hiện chế độ đã chọn", onLongClickLabel = "Cắm hoặc bỏ cờ",
            onLongClick = onFlag, onClick = onTap), contentAlignment = Alignment.Center) {
        if (!cell.revealed && !cell.flagged && !showMine) {
            Canvas(Modifier.fillMaxSize().padding(4.dp)) {
                drawLine(boardColors.bevelLight, Offset(3f, 1f), Offset(size.width - 3f, 1f), 1.dp.toPx())
                drawLine(boardColors.bevelShadow, Offset(3f, size.height), Offset(size.width - 3f, size.height), 2.dp.toPx())
            }
        }
        when {
            showMine -> MineIcon(if (index == game.explodedIndex) boardColors.explosionInk else boardColors.mineInk, Modifier.fillMaxSize(.56f))
            cell.flagged -> {
                FlagIcon(if (wrongFlag) boardColors.wrongFlagInk else boardColors.flagInk, Modifier.fillMaxSize(.56f))
                if (wrongFlag) Text("×", color = boardColors.wrongFlagInk, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            cell.revealed && cell.adjacent > 0 -> Text(cell.adjacent.toString(),
                fontSize = 23.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold,
                color = boardColors.clues[cell.adjacent])
        }
    }
}

@Composable
private fun ThemeIcon(mode: ThemeMode, color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val radius = size.minDimension * .22f
        if (mode == ThemeMode.LIGHT) {
            drawCircle(color, radius)
            repeat(8) { i ->
                val angle = i * Math.PI / 4
                val vector = Offset(cos(angle).toFloat(), sin(angle).toFloat())
                drawLine(color, center + vector * radius * 1.5f,
                    center + vector * radius * 2f, 2.dp.toPx(), StrokeCap.Round)
            }
        } else {
            drawPath(Path().apply {
                moveTo(size.width * .68f, size.height * .12f)
                cubicTo(-size.width * .2f, size.height * .12f, 0f, size.height, size.width * .8f, size.height * .8f)
                cubicTo(size.width * .25f, size.height * .7f, size.width * .32f, size.height * .3f, size.width * .68f, size.height * .12f)
                close()
            }, color)
        }
    }
}

@Composable
private fun MineIcon(color: Color, modifier: Modifier = Modifier) {
    val highlight = LocalBoardColors.current.mineHighlight
    Canvas(modifier) {
        val radius = size.minDimension * .27f
        drawCircle(color, radius)
        repeat(8) { i ->
            val angle = i * Math.PI / 4
            val vector = Offset(cos(angle).toFloat(), sin(angle).toFloat())
            drawLine(color, center + vector * radius, center + vector * size.minDimension * .44f,
                size.minDimension * .09f, StrokeCap.Round)
        }
        drawCircle(highlight, radius * .22f, center + Offset(-radius * .3f, -radius * .3f))
    }
}

@Composable
private fun FlagIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawLine(color, Offset(w * .28f, h * .12f), Offset(w * .28f, h * .88f), w * .09f, StrokeCap.Round)
        drawLine(color, Offset(w * .15f, h * .88f), Offset(w * .55f, h * .88f), w * .09f, StrokeCap.Round)
        drawPath(Path().apply {
            moveTo(w * .3f, h * .12f); lineTo(w * .85f, h * .3f)
            lineTo(w * .3f, h * .52f); close()
        }, color)
    }
}

fun formatTime(seconds: Int): String = String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
