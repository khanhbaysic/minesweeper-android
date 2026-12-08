package com.example.minesweeper.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.minesweeper.GameUiState
import com.example.minesweeper.R
import com.example.minesweeper.data.AppLanguage
import com.example.minesweeper.data.Record
import com.example.minesweeper.data.ThemeMode
import com.example.minesweeper.game.Difficulty
import com.example.minesweeper.game.GameStatus
import com.example.minesweeper.ui.theme.MinesweeperTheme
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.Locale

private enum class Panel { DIFFICULTY, APPEARANCE, LANGUAGE, HELP, STATISTICS }

private val detonationShake = keyframes<Float> {
    durationMillis = 260
    -6f at 35
    4.5f at 75
    -3f at 115
    2f at 155
    -1f at 195
    .5f at 228
}

@Composable
fun MinesweeperApp(
    state: GameUiState,
    onTap: (Int) -> Unit,
    onFlag: (Int) -> Unit,
    onSelectFlagMode: (Boolean) -> Unit,
    onNewGame: (Difficulty) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onHome: () -> Unit,
    onResume: () -> Unit
) {
    val game = state.game
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    var pendingDifficulty by rememberSaveable { mutableStateOf<Difficulty?>(null) }
    var closedWin by rememberSaveable(state.roundId) { mutableStateOf(false) }
    var homeDifficulty by rememberSaveable(state.roundId) { mutableStateOf(game.difficulty) }
    var nextDifficulty by rememberSaveable(state.roundId) { mutableStateOf(game.difficulty) }
    val viewport = key(state.roundId) { rememberBoardViewport() }
    val shakeOffset = remember(state.roundId, state.boardOpen) { Animatable(0f) }

    fun requestGame(difficulty: Difficulty) {
        if (game.status == GameStatus.PLAYING) pendingDifficulty = difficulty else onNewGame(difficulty)
    }
    val dismissPanel = { panel = null }
    val goHome = {
        viewport.stopAnimation()
        onHome()
    }
    BackHandler(state.boardOpen && panel == null && pendingDifficulty == null, onBack = goHome)

    MinesweeperTheme(state.themeMode) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().graphicsLayer {
                translationX = shakeOffset.value.dp.toPx()
            }) {
                GameHeader(
                    state = state,
                    viewport = viewport.takeIf { state.boardOpen },
                    onHome = goHome,
                    onNewGame = { requestGame(game.difficulty) },
                    openPanel = { panel = it }
                )
                AnimatedContent(
                    targetState = state.boardOpen,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = { screenFade().using(null) },
                    label = "Game screen"
                ) { boardOpen ->
                    val placement = Modifier.fillMaxSize().screenInput(boardOpen == state.boardOpen)
                    if (boardOpen) {
                        RoundBoard(
                            state, viewport, onTap, onFlag, onSelectFlagMode,
                            nextDifficulty, { nextDifficulty = it }, { requestGame(nextDifficulty) },
                            closedWin, { closedWin = true }, placement,
                            shakeScreen = { shakeOffset.animateTo(0f, detonationShake) }
                        )
                    } else {
                        StartScreen(
                            homeDifficulty, { homeDifficulty = it }, { requestGame(homeDifficulty) },
                            onResume.takeIf { state.canResume }, placement
                        )
                    }
                }
            }
        }

        when (panel) {
            Panel.DIFFICULTY -> ChoiceDialog(
                title = stringResource(R.string.difficulty),
                options = Difficulty.entries,
                selected = game.difficulty,
                label = { stringResource(it.label) },
                detail = { pluralStringResource(R.plurals.difficulty_details, it.mines, it.rows, it.columns, it.mines) },
                onDismiss = dismissPanel
            ) { difficulty -> if (difficulty != game.difficulty) requestGame(difficulty) }

            Panel.APPEARANCE -> ChoiceDialog(
                title = stringResource(R.string.appearance),
                options = ThemeMode.entries,
                selected = state.themeMode,
                label = { stringResource(it.label) },
                onDismiss = dismissPanel,
                onSelect = onThemeSelected
            )

            Panel.LANGUAGE -> ChoiceDialog(
                title = stringResource(R.string.language),
                options = AppLanguage.entries,
                selected = state.language,
                label = {
                    stringResource(
                        if (it == AppLanguage.ENGLISH) R.string.language_english
                        else R.string.language_vietnamese
                    )
                },
                onDismiss = dismissPanel,
                onSelect = onLanguageSelected
            )

            Panel.HELP -> HelpDialog(dismissPanel)
            Panel.STATISTICS -> StatisticsDialog(state, dismissPanel)
            null -> Unit
        }

        pendingDifficulty?.let { difficulty ->
            AlertDialog(
                onDismissRequest = { pendingDifficulty = null },
                title = { Text(stringResource(R.string.new_game_question)) },
                text = { Text(stringResource(R.string.new_game_explanation)) },
                confirmButton = {
                    TextButton(onClick = { pendingDifficulty = null; onNewGame(difficulty) }) {
                        Text(stringResource(R.string.new_game))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDifficulty = null }) {
                        Text(stringResource(R.string.keep_playing))
                    }
                }
            )
        }

    }
}

private fun screenFade() = fadeIn(tween(240, delayMillis = 60)) togetherWith fadeOut(tween(180))

private fun Modifier.screenInput(active: Boolean): Modifier = if (active) this else {
    focusProperties { canFocus = false }
        .clearAndSetSemantics { hideFromAccessibility() }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }
}

@Composable
private fun RoundBoard(
    state: GameUiState,
    viewport: BoardViewport,
    onTap: (Int) -> Unit,
    onFlag: (Int) -> Unit,
    onSelectFlagMode: (Boolean) -> Unit,
    nextDifficulty: Difficulty,
    onDifficultyChange: (Difficulty) -> Unit,
    onNewGame: () -> Unit,
    closedWin: Boolean,
    onCloseWin: () -> Unit,
    modifier: Modifier,
    shakeScreen: suspend () -> Unit
) {
    val game = state.game
    val wave = remember(state.roundId, game.status, game.explodedIndex) {
        if (game.status == GameStatus.LOST && game.explodedIndex in game.cells.indices) {
            MineWave(game.explodedIndex, game.difficulty.columns, game.difficulty.rows)
        } else null
    }
    var waveStarted by rememberSaveable(state.roundId) { mutableStateOf(false) }
    val duration = MineWave.DURATION_MILLIS.toFloat()
    val elapsed = remember(wave) { wave?.let { Animatable(if (waveStarted) duration else 0f) } }
    val lossComplete by remember(elapsed, viewport) {
        derivedStateOf { elapsed == null || (elapsed.value >= duration && !viewport.isFittingAfterLoss) }
    }

    LaunchedEffect(wave, elapsed) {
        if (wave != null && elapsed != null && !waveStarted) {
            waveStarted = true
            viewport.showCell(wave.row, wave.column, game.difficulty.rows, game.difficulty.columns)
            coroutineScope {
                launch { shakeScreen() }
                launch(start = CoroutineStart.UNDISPATCHED) { viewport.fitAfterLoss(MineWave.DURATION_MILLIS) }
                elapsed.animateTo(duration, tween(durationMillis = MineWave.DURATION_MILLIS, easing = LinearEasing))
            }
        }
    }

    val boardContent = rememberUpdatedState<@Composable (Modifier) -> Unit> { placement ->
        GameBoard(game, state.flagMode, viewport, onTap, onFlag,
            placement.padding(horizontal = 12.dp), wave, elapsed?.asState(), lossComplete, state.revealOrigin)
    }
    val board = remember(state.roundId) {
        // Keep the last cell's reveal running when the result layout moves the board.
        movableContentOf { placement: Modifier -> boardContent.value(placement) }
    }
    val showingWinHistory = game.status == GameStatus.WON && !closedWin
    val showReplay = game.finished && !showingWinHistory && lossComplete
    val replayAlpha = animateFloatAsState(
        targetValue = if (showReplay) 1f else 0f,
        animationSpec = if (game.status == GameStatus.LOST) tween(400) else snap(),
        label = "Replay controls"
    )
    BoxWithConstraints(modifier) {
        val wide = maxWidth >= 520.dp && maxWidth > maxHeight * 1.2f
        val historyHeight = if (wide) maxHeight else maxHeight * .56f
        val actions: @Composable (Modifier) -> Unit = { placement ->
            AnimatedContent(
                targetState = showingWinHistory,
                modifier = placement,
                transitionSpec = { screenFade().using(SizeTransform(clip = false) { _, _ -> tween(300) }) },
                contentAlignment = Alignment.Center,
                label = "Round results"
            ) { winHistory ->
                val input = Modifier.screenInput(winHistory == showingWinHistory)
                if (winHistory) {
                    WinResults(
                        game.difficulty, state.recentMatches[game.difficulty].orEmpty(), state.language, onCloseWin,
                        input.widthIn(max = 460.dp).heightIn(max = historyHeight).padding(vertical = 12.dp)
                    )
                } else {
                    Box(input, contentAlignment = Alignment.Center) {
                        val accessibility = if (showReplay) Modifier else Modifier.clearAndSetSemantics { hideFromAccessibility() }
                        NextRoundActions(
                            nextDifficulty, onDifficultyChange, onNewGame,
                            Modifier.graphicsLayer { alpha = replayAlpha.value }.then(accessibility),
                            enabled = showReplay
                        )
                        if (!game.finished) ModeSwitch(state.flagMode, true, onSelectFlagMode)
                    }
                }
            }
        }
        if (wide) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                board(Modifier.weight(1f).fillMaxHeight())
                Box(Modifier.weight(.72f).fillMaxHeight().padding(12.dp), contentAlignment = Alignment.Center) {
                    actions(Modifier.widthIn(max = 360.dp).fillMaxWidth())
                }
            }
        } else {
            val fittedHeight = (maxWidth - 24.dp).coerceAtLeast(0.dp) *
                (game.difficulty.rows.toFloat() / game.difficulty.columns)
            Column(
                Modifier.fillMaxSize().padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                board(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = fittedHeight))
                actions(Modifier.padding(horizontal = 12.dp))
            }
        }
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    viewport: BoardViewport?,
    onHome: () -> Unit,
    onNewGame: () -> Unit,
    openPanel: (Panel) -> Unit
) {
    val lost = state.boardOpen && state.game.status == GameStatus.LOST
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = if (state.boardOpen) 4.dp else 16.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (state.boardOpen) {
            val label = stringResource(R.string.return_to_start)
            IconButton(onClick = onHome, modifier = Modifier.semantics { contentDescription = label }) {
                Icon(painterResource(R.drawable.symbol_back), null)
            }
        }
        Text(
            text = stringResource(if (lost) R.string.result_lost else R.string.app_name),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = if (lost) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (state.boardOpen) {
            val remainingMines = state.game.remainingMines
            val time = formatTime(state.seconds)
            Metric(remainingMines.toString(), pluralStringResource(R.plurals.mines_remaining, remainingMines, remainingMines)) {
                MineIcon(MaterialTheme.colorScheme.primary, Modifier.size(18.dp))
            }
            Metric(time, stringResource(R.string.elapsed_time, time)) {
                Icon(
                    painterResource(R.drawable.symbol_timer), null,
                    modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        GameMenu(viewport, state.boardOpen && !state.game.finished, onNewGame, openPanel)
    }
}

@Composable
private fun Metric(value: String, description: String, icon: @Composable () -> Unit) {
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Text(value, style = MaterialTheme.typography.labelLarge, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun GameMenu(viewport: BoardViewport?, playing: Boolean, onNewGame: () -> Unit, openPanel: (Panel) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(painterResource(R.drawable.symbol_more), stringResource(R.string.more_options))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            @Composable
            fun Action(label: Int, enabled: Boolean = true, onClick: () -> Unit) {
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    enabled = enabled,
                    onClick = { expanded = false; onClick() }
                )
            }

            if (playing) {
                Action(R.string.new_game, onClick = onNewGame)
                Action(R.string.difficulty) { openPanel(Panel.DIFFICULTY) }
                HorizontalDivider()
            }
            if (viewport != null) {
                val canAdjust = !viewport.isFittingAfterLoss
                Action(R.string.zoom_in, canAdjust && viewport.canZoomIn) { viewport.zoomBy(1.5f) }
                Action(R.string.zoom_out, canAdjust && viewport.isZoomed) { viewport.zoomBy(1f / 1.5f) }
                Action(R.string.fit_board, canAdjust && viewport.isZoomed, viewport::fit)
                HorizontalDivider()
            }
            Action(R.string.appearance) { openPanel(Panel.APPEARANCE) }
            Action(R.string.language) { openPanel(Panel.LANGUAGE) }
            Action(R.string.how_to_play) { openPanel(Panel.HELP) }
            Action(R.string.statistics) { openPanel(Panel.STATISTICS) }
        }
    }
}

@Composable
private fun ModeSwitch(
    flagMode: Boolean,
    enabled: Boolean,
    onSelectFlagMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(
            Modifier.padding(4.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModeButton(
                selected = !flagMode,
                enabled = enabled,
                label = stringResource(R.string.reveal_mode),
                icon = R.drawable.symbol_reveal,
                onClick = { onSelectFlagMode(false) }
            )
            ModeButton(
                selected = flagMode,
                enabled = enabled,
                label = stringResource(R.string.flag_mode),
                icon = R.drawable.symbol_flag,
                onClick = { onSelectFlagMode(true) }
            )
        }
    }
}

@Composable
private fun ModeButton(selected: Boolean, enabled: Boolean, label: String, icon: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(
        if (selected) colors.primary else Color.Transparent, label = "Mode selection"
    )
    val foreground = if (selected) colors.onPrimary else colors.onSurfaceVariant
    Box(
        modifier = Modifier.size(width = 64.dp, height = 48.dp).clip(CircleShape).background(background)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(icon), null,
            tint = if (enabled) foreground else foreground.copy(alpha = .55f)
        )
    }
}

@Composable
private fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    detail: (@Composable (T) -> String)? = null,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit
) {
    InformationDialog(title, onDismiss) {
        Column(Modifier.selectableGroup()) {
            options.forEach { option ->
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).selectable(
                        selected = option == selected,
                        role = Role.RadioButton,
                        onClick = { onDismiss(); onSelect(option) }
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = option == selected, onClick = null)
                    Column(Modifier.padding(vertical = 8.dp)) {
                        Text(label(option), style = MaterialTheme.typography.bodyLarge)
                        if (detail != null) Text(detail(option), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun InformationDialog(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { content() } },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )
}

@Composable
private fun HelpDialog(onDismiss: () -> Unit) {
    InformationDialog(stringResource(R.string.help_title, stringResource(R.string.app_name)), onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.help_goal))
            Text(stringResource(R.string.help_clues))
            Text(stringResource(R.string.help_flags))
            Text(stringResource(R.string.help_chord))
            Text(stringResource(R.string.help_zoom))
            Text(stringResource(R.string.help_resume))
        }
    }
}

@Composable
private fun StatisticsDialog(state: GameUiState, onDismiss: () -> Unit) {
    val game = state.game
    InformationDialog(stringResource(R.string.statistics), onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text(
                    stringResource(
                        R.string.round_summary, stringResource(game.difficulty.label),
                        stringResource(game.status.label)
                    ),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(pluralStringResource(R.plurals.safe_progress, game.safeCount, game.revealedSafe, game.safeCount))
            }
            HorizontalDivider()
            Difficulty.entries.forEach { difficulty ->
                val record = state.records[difficulty] ?: Record()
                Column {
                    Text(
                        stringResource(difficulty.label),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(stringResource(R.string.record_counts, record.played, record.won))
                    val bestTime = record.bestSeconds?.let(::formatTime) ?: stringResource(R.string.no_record)
                    Text(stringResource(R.string.record_time, bestTime))
                }
            }
            Text(stringResource(R.string.record_explanation), style = MaterialTheme.typography.bodySmall)
        }
    }
}

internal val Difficulty.label: Int
    get() = when (this) {
        Difficulty.EASY -> R.string.easy
        Difficulty.MEDIUM -> R.string.medium
        Difficulty.HARD -> R.string.hard
    }

internal val GameStatus.label: Int
    get() = when (this) {
        GameStatus.READY -> R.string.status_ready
        GameStatus.PLAYING -> R.string.status_playing
        GameStatus.WON -> R.string.status_won
        GameStatus.LOST -> R.string.status_lost
    }

private val ThemeMode.label: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }

fun formatTime(seconds: Int): String = String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
