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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import kotlin.math.ceil
import java.util.Locale

private enum class Panel { DIFFICULTY, APPEARANCE, LANGUAGE, HELP, STATISTICS }

private val detonationShake = keyframes<Float> {
    durationMillis = 320
    -13f at 32
    11f at 71
    -8f at 109
    6f at 149
    -4f at 189
    2.5f at 229
    -1f at 270
    .5f at 294
}

@Composable
fun MinesweeperApp(
    state: GameUiState,
    elapsedSeconds: State<Int>,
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
    var headerHeight by remember { mutableIntStateOf(0) }
    val headerBottom = if (headerHeight > 0) with(LocalDensity.current) { headerHeight.toDp() }
        else 56.dp + WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()

    fun requestGame(difficulty: Difficulty) {
        if (game.status == GameStatus.PLAYING) pendingDifficulty = difficulty else onNewGame(difficulty)
    }
    val dismissPanel = { panel = null }
    val goHome = {
        viewport.interruptCamera()
        viewport.releaseZoom()
        onHome()
    }
    BackHandler(state.boardOpen && panel == null && pendingDifficulty == null, onBack = goHome)

    MinesweeperTheme(state.themeMode) {
        val colors = MaterialTheme.colorScheme
        val headerBackground = if (state.boardOpen) colors.surfaceContainerHigh.copy(alpha = .88f)
            else colors.background
        Surface(color = colors.background) {
            Box(Modifier.fillMaxSize().graphicsLayer {
                translationX = shakeOffset.value.dp.toPx()
            }) {
                AnimatedContent(
                    targetState = state.boardOpen,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = { screenFade().using(null) },
                    label = "Game screen"
                ) { boardOpen ->
                    val placement = Modifier.fillMaxSize().screenInput(boardOpen == state.boardOpen)
                    if (boardOpen) {
                        RoundBoard(
                            state, viewport, onTap, onFlag, onSelectFlagMode,
                            nextDifficulty, { nextDifficulty = it }, { requestGame(nextDifficulty) },
                            closedWin, { closedWin = true }, headerBottom, placement,
                            shakeScreen = { shakeOffset.animateTo(0f, detonationShake) }
                        )
                    } else {
                        StartScreen(
                            homeDifficulty, { homeDifficulty = it }, { requestGame(homeDifficulty) },
                            onResume.takeIf { state.canResume }, placement
                                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                                .padding(top = headerBottom)
                        )
                    }
                }
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).onSizeChanged { headerHeight = it.height },
                    color = headerBackground,
                    contentColor = if (state.boardOpen) colors.onSurface else colors.onBackground,
                    shadowElevation = if (state.boardOpen) 2.dp else 0.dp
                ) {
                    GameHeader(
                        state = state,
                        elapsedSeconds = elapsedSeconds,
                        viewport = viewport.takeIf { state.boardOpen },
                        onHome = goHome,
                        onNewGame = { requestGame(game.difficulty) },
                        openPanel = { panel = it },
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                    )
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
    headerBottom: Dp,
    modifier: Modifier,
    shakeScreen: suspend () -> Unit
) {
    val game = state.game
    val wave = remember(state.roundId, game.status, game.explodedIndex) {
        if (game.status == GameStatus.LOST && game.explodedIndex in game.cells.indices) {
            RevealWave.forLoss(game.explodedIndex, game.rows, game.difficulty.columns)
        } else null
    }
    var waveStarted by rememberSaveable(state.roundId) { mutableStateOf(false) }
    val revealMillis = remember(wave) {
        if (wave == null) 0 else {
            val lastArrival = game.cells.foldIndexed(0f) { index, latest, cell ->
                if (cell.mine) maxOf(latest, wave.arrivalMillis(index)) else latest
            }
            ceil(lastArrival).toInt() + RevealWave.POP_MILLIS
        }
    }
    val duration = revealMillis.toFloat()
    val elapsed = remember(wave) { wave?.let { Animatable(if (waveStarted) duration else 0f) } }
    val lossComplete by remember(elapsed, viewport) {
        derivedStateOf { elapsed == null || (elapsed.value >= duration && !viewport.isFittingAfterLoss) }
    }

    LaunchedEffect(wave, elapsed) {
        if (wave != null && elapsed != null && !waveStarted) {
            waveStarted = true
            viewport.showCell(wave.row, wave.column, game.rows, game.difficulty.columns)
            coroutineScope {
                launch { shakeScreen() }
                launch(start = CoroutineStart.UNDISPATCHED) { viewport.fitAfterLoss() }
                elapsed.animateTo(duration, tween(durationMillis = revealMillis, easing = LinearEasing))
            }
        }
    }

    val showingWinHistory = game.status == GameStatus.WON && !closedWin
    val showReplay = game.finished && !showingWinHistory && lossComplete
    val replayAlpha = animateFloatAsState(
        targetValue = if (showReplay) 1f else 0f,
        animationSpec = if (game.status == GameStatus.LOST) tween(400) else snap(),
        label = "Replay controls"
    )
    var replayHeight by remember { mutableStateOf(104.dp) }
    var modeSwitchHeight by remember { mutableStateOf(56.dp) }
    val density = LocalDensity.current
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val direction = LocalLayoutDirection.current
    val leftMargin = insets.calculateLeftPadding(direction) + 12.dp
    val rightMargin = insets.calculateRightPadding(direction) + 12.dp
    val topMargin = headerBottom + 8.dp
    val bottomMargin = insets.calculateBottomPadding() + 12.dp
    BoxWithConstraints(modifier) {
        val wide = maxWidth >= 520.dp && maxWidth > maxHeight * 1.2f
        val availableWidth = (maxWidth - leftMargin - rightMargin).coerceAtLeast(0.dp)
        val availableHeight = (maxHeight - topMargin - bottomMargin).coerceAtLeast(0.dp)
        val actionWidth = (availableWidth * .34f).coerceAtMost(320.dp)
        val replaySpace = (replayHeight + 12.dp).coerceAtMost(availableHeight * .6f)
        val boardHeight = availableWidth * (game.rows.toFloat() / game.difficulty.columns)
        val replayLift = if (wide) 0.dp else (availableHeight - replaySpace - boardHeight).coerceAtLeast(0.dp) / 2
        // Fit within the unobstructed area but allow the scaled board to draw into the whole window.
        val fitPadding = PaddingValues.Absolute(
            left = leftMargin,
            top = topMargin,
            right = rightMargin + if (wide) actionWidth + 12.dp else 0.dp,
            bottom = bottomMargin + if (wide) 0.dp else replaySpace + replayLift
        )
        key(state.roundId) {
            GameBoard(
                game, state.flagMode, viewport, onTap, onFlag, Modifier.matchParentSize(), fitPadding,
                wave, elapsed?.asState(), lossComplete, state.cellReveal,
                openingFocusPadding = if (state.boardOpen) PaddingValues.Absolute(
                    left = leftMargin, top = topMargin, right = rightMargin,
                    bottom = bottomMargin + modeSwitchHeight + 8.dp
                ) else null
            )
        }
        Box(Modifier.matchParentSize().padding(top = topMargin, bottom = bottomMargin, start = leftMargin, end = rightMargin)) {
            val actionsPlacement = if (wide) Modifier.align(Alignment.CenterEnd).width(actionWidth)
                else Modifier.align(Alignment.BottomCenter).padding(bottom = replayLift)
            AnimatedContent(
                targetState = showingWinHistory,
                modifier = actionsPlacement,
                transitionSpec = { screenFade().using(SizeTransform(clip = false) { _, _ -> tween(300) }) },
                contentAlignment = Alignment.Center,
                label = "Round results"
            ) { winHistory ->
                val input = Modifier.screenInput(winHistory == showingWinHistory)
                if (winHistory) {
                    WinResults(
                        game.difficulty, state.recentMatches[game.difficulty].orEmpty(), state.language, onCloseWin,
                        input.widthIn(max = 460.dp).heightIn(max = if (wide) availableHeight else availableHeight * .56f)
                    )
                } else {
                    val accessibility = if (showReplay) Modifier else Modifier.clearAndSetSemantics { hideFromAccessibility() }
                    NextRoundActions(
                        nextDifficulty, onDifficultyChange, onNewGame,
                        input.graphicsLayer { alpha = replayAlpha.value }.then(accessibility)
                            .onSizeChanged { replayHeight = with(density) { it.height.toDp() } },
                        enabled = showReplay
                    )
                }
            }
        }
        if (!game.finished) {
            ModeSwitch(
                state.flagMode, true, onSelectFlagMode,
                Modifier.align(Alignment.BottomCenter).padding(start = leftMargin, end = rightMargin, bottom = bottomMargin)
                    .onSizeChanged { modeSwitchHeight = with(density) { it.height.toDp() } }
            )
        }
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    elapsedSeconds: State<Int>,
    viewport: BoardViewport?,
    onHome: () -> Unit,
    onNewGame: () -> Unit,
    openPanel: (Panel) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp)) {
        if (state.boardOpen) {
            val label = stringResource(R.string.return_to_start)
            IconButton(
                onClick = onHome,
                modifier = Modifier.align(Alignment.CenterStart).semantics { contentDescription = label }
            ) {
                Icon(painterResource(R.drawable.symbol_back), null)
            }
            val remainingMines = state.game.remainingMines
            val colors = MaterialTheme.colorScheme
            val lossMessage = if (state.game.status == GameStatus.LOST) stringResource(R.string.result_lost) else null
            Column(
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 48.dp, vertical = 4.dp).semantics {
                    if (lossMessage != null) {
                        stateDescription = lossMessage
                        liveRegion = LiveRegionMode.Polite
                    }
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Metric(
                    remainingMines.toString(),
                    pluralStringResource(R.plurals.mines_remaining, remainingMines, remainingMines),
                    MaterialTheme.typography.titleMedium.copy(color = if (lossMessage != null) colors.error else colors.onSurface)
                ) {
                    MineIcon(if (lossMessage != null) colors.error else colors.primary, Modifier.size(18.dp))
                }
                ElapsedMetric(elapsedSeconds)
            }
        } else {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp, end = 48.dp),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        GameMenu(viewport, state.boardOpen && !state.game.finished, onNewGame, openPanel, Modifier.align(Alignment.CenterEnd))
    }
}

@Composable
private fun ElapsedMetric(seconds: State<Int>) {
    val time = formatTime(seconds.value)
    val style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    Metric(time, stringResource(R.string.elapsed_time, time), style)
}

@Composable
private fun Metric(value: String, description: String, style: TextStyle, icon: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.invoke()
        Text(value, style = style, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun GameMenu(
    viewport: BoardViewport?, playing: Boolean, onNewGame: () -> Unit, openPanel: (Panel) -> Unit, modifier: Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box(modifier) {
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
                Action(R.string.zoom_out, canAdjust && viewport.canZoomOut) { viewport.zoomBy(1f / 1.5f) }
                Action(R.string.fit_board, canAdjust && viewport.canFitBoard, viewport::fit)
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
    Surface(
        modifier = modifier, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, shadowElevation = 6.dp
    ) {
        Row(
            Modifier.padding(4.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModeButton(
                selected = !flagMode,
                enabled = enabled,
                label = stringResource(R.string.reveal_mode),
                onClick = { onSelectFlagMode(false) }
            ) { color -> Icon(painterResource(R.drawable.symbol_reveal), null, tint = color) }
            ModeButton(
                selected = flagMode,
                enabled = enabled,
                label = stringResource(R.string.flag_mode),
                onClick = { onSelectFlagMode(true) }
            ) { color -> FlagIcon(color, Modifier.size(24.dp)) }
        }
    }
}

@Composable
private fun ModeButton(
    selected: Boolean, enabled: Boolean, label: String, onClick: () -> Unit, icon: @Composable (Color) -> Unit
) {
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
        icon(if (enabled) foreground else foreground.copy(alpha = .55f))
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
        Difficulty.EXTREME -> R.string.extreme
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
