package com.example.minesweeper.ui

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.ResizeMode
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.minesweeper.GameUiState
import com.example.minesweeper.R
import com.example.minesweeper.data.AppLanguage
import com.example.minesweeper.data.BoardCamera
import com.example.minesweeper.data.Record
import com.example.minesweeper.data.ThemeMode
import com.example.minesweeper.game.Difficulty
import com.example.minesweeper.game.GameStatus
import com.example.minesweeper.ui.theme.LocalPalette
import com.example.minesweeper.ui.theme.PaletteMaterialTheme
import com.example.minesweeper.ui.theme.ProvideAnimatedPalette
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.PI
import kotlin.math.cos
import java.util.Locale

private enum class Panel { SETTINGS, LANGUAGE, HELP, STATISTICS }
private enum class RoundControls { MODE, HISTORY, REPLAY }
private object RoundControlsBounds
private object VictoryTitleBounds
private const val SCREEN_FADE_OUT_MILLIS = 220
private const val SCREEN_FADE_IN_MILLIS = 300
private const val BOARD_ENTRANCE_PAUSE_MILLIS = 100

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

private val modeButtonWidth = 64.dp
private val modeButtonHeight = 48.dp
private val modeButtonGap = 4.dp
private val modeIndicatorTravel = modeButtonWidth + modeButtonGap
private val modeSlideEasing = Easing { fraction ->
    // Advance through the cosine curve faster at the start to give the landing more time.
    val phase = fraction * (2f - fraction)
    ((1.0 - cos(phase * PI)) / 2.0).toFloat()
}

@Composable
fun MinesweeperApp(
    state: GameUiState,
    onTap: (Int) -> Unit,
    onFlag: (Int) -> Unit,
    onSelectFlagMode: (Boolean) -> Unit,
    onNewGame: (Difficulty) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onThemeBackgroundChanged: (Color) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onHome: () -> Unit,
    onResume: () -> Unit,
    onCameraCheckpoint: (Int, BoardCamera) -> Unit
) {
    val game = state.game
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    var paletteExpanded by rememberSaveable(state.boardOpen) { mutableStateOf(false) }
    var pendingDifficulty by rememberSaveable { mutableStateOf<Difficulty?>(null) }
    var closedWin by rememberSaveable(state.roundId) { mutableStateOf(false) }
    var victoryTitleUntil by rememberSaveable(state.roundId) { mutableLongStateOf(0L) }
    var winHistoryReady by rememberSaveable(state.roundId) { mutableStateOf(false) }
    var entranceStarted by rememberSaveable(state.roundId) { mutableStateOf(false) }
    var homeDifficulty by rememberSaveable(state.roundId) { mutableStateOf(game.difficulty) }
    var nextDifficulty by rememberSaveable(state.roundId) { mutableStateOf(game.difficulty) }
    val viewport = key(state.roundId) {
        rememberBoardViewport { camera -> onCameraCheckpoint(state.roundId, camera) }
    }
    fun saveCamera() {
        if (state.boardOpen && state.canResume) {
            viewport.savedCamera()?.let { onCameraCheckpoint(state.roundId, it) }
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { saveCamera() }
    val canNavigate = game.status != GameStatus.READY && (game.status != GameStatus.WON || winHistoryReady)
    val showVictoryTitle = state.boardOpen && game.status == GameStatus.WON && victoryTitleUntil != 0L && !winHistoryReady
    LaunchedEffect(state.roundId, state.boardOpen, game.status) {
        if (state.boardOpen && game.status == GameStatus.WON && !winHistoryReady) {
            if (victoryTitleUntil == 0L) {
                viewport.fitAfterRoundEnd()
                victoryTitleUntil = SystemClock.elapsedRealtime() + 1_000L
            }
            delay((victoryTitleUntil - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
            winHistoryReady = true
        }
    }
    val shakeOffset = remember(state.roundId, state.boardOpen) { Animatable(0f) }
    val screenTransition = updateTransition(state.boardOpen, label = "Start and board")
    var headerHeight by remember { mutableIntStateOf(0) }
    val headerBottom = if (headerHeight > 0) with(LocalDensity.current) { headerHeight.toDp() }
        else 56.dp + WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()

    fun requestGame(difficulty: Difficulty) {
        if (game.status == GameStatus.PLAYING) pendingDifficulty = difficulty else onNewGame(difficulty)
    }
    val dismissPanel = { panel = null }
    val returnToSettings = { panel = Panel.SETTINGS }
    val goHome = {
        saveCamera()
        viewport.interruptCamera()
        onHome()
    }
    BackHandler((state.boardOpen || paletteExpanded) && panel == null && pendingDifficulty == null) {
        if (paletteExpanded) paletteExpanded = false else goHome()
    }

    ProvideAnimatedPalette(state.themeMode, onThemeBackgroundChanged) {
        val palette = LocalPalette.current
        Box(Modifier.fillMaxSize().drawBehind { drawRect(palette.value.background) }) {
            Box(Modifier.fillMaxSize().graphicsLayer {
                translationX = shakeOffset.value.dp.toPx()
            }) {
                screenTransition.AnimatedContent(
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = { screenFade().using(null) }
                ) { boardOpen ->
                    val active = boardOpen == state.boardOpen && transition.currentState == EnterExitState.Visible
                    val placement = Modifier.fillMaxSize().screenInput(active)
                    if (boardOpen) {
                        RoundBoard(
                            state, viewport, onTap, onFlag, onSelectFlagMode,
                            nextDifficulty, { nextDifficulty = it }, { requestGame(nextDifficulty) },
                            closedWin, { closedWin = true }, headerBottom, placement,
                            animateEntrance = state.roundId > 0 && !entranceStarted,
                            onEntranceStarted = { entranceStarted = true },
                            canNavigate = canNavigate,
                            screenVisible = active && !screenTransition.isRunning,
                            showVictoryTitle = showVictoryTitle,
                            winHistoryReady = winHistoryReady,
                            shakeScreen = { shakeOffset.animateTo(0f, detonationShake) }
                        )
                    } else {
                        PaletteMaterialTheme {
                            StartScreen(
                                homeDifficulty, { homeDifficulty = it }, { requestGame(homeDifficulty) },
                                onResume = if (state.canResume) {
                                    {
                                        viewport.prepareResume(state.camera)
                                        onResume()
                                    }
                                } else null,
                                onSettings = {
                                    paletteExpanded = false
                                    panel = Panel.SETTINGS
                                },
                                modifier = placement
                                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                                    .padding(top = headerBottom)
                            )
                        }
                    }
                }
                PaletteMaterialTheme {
                    val colors = MaterialTheme.colorScheme
                    val headerBackground = if (state.boardOpen) palette.value.panelBackground else colors.background
                    Surface(
                        modifier = Modifier.align(Alignment.TopCenter).onSizeChanged { headerHeight = it.height },
                        color = headerBackground,
                        contentColor = if (state.boardOpen) colors.onSurface else colors.onBackground,
                        shadowElevation = if (state.boardOpen) 2.dp else 0.dp
                    ) {
                        GameHeader(
                            state = state,
                            screenTransition = screenTransition,
                            onHome = goHome,
                            paletteExpanded = paletteExpanded,
                            onTogglePalette = { paletteExpanded = !paletteExpanded },
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                        )
                    }
                    PalettePicker(
                        selected = state.themeMode,
                        expanded = paletteExpanded,
                        onSelect = onThemeSelected,
                        modifier = Modifier.align(Alignment.TopEnd)
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                            .padding(top = headerBottom, end = 4.dp, bottom = 8.dp)
                    )
                }
            }
        }

        if (panel != null || pendingDifficulty != null) PaletteMaterialTheme {
            when (panel) {
                Panel.SETTINGS -> SettingsDialog(dismissPanel) { panel = it }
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
                    onDismiss = returnToSettings,
                    onSelect = onLanguageSelected
                )

                Panel.HELP -> HelpDialog(returnToSettings)
                Panel.STATISTICS -> StatisticsDialog(state, returnToSettings)
                null -> Unit
            }

            pendingDifficulty?.let { difficulty ->
                val actionColors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
                AlertDialog(
                    onDismissRequest = { pendingDifficulty = null },
                    title = { Text(stringResource(R.string.new_game_question)) },
                    text = { Text(stringResource(R.string.new_game_explanation)) },
                    confirmButton = {
                        TextButton(onClick = { pendingDifficulty = null; onNewGame(difficulty) }, colors = actionColors) {
                            Text(stringResource(R.string.new_game))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { pendingDifficulty = null }, colors = actionColors) {
                            Text(stringResource(R.string.keep_playing))
                        }
                    }
                )
            }
        }

    }
}

private fun screenFade() =
    fadeIn(tween(SCREEN_FADE_IN_MILLIS, delayMillis = SCREEN_FADE_OUT_MILLIS)) togetherWith
        fadeOut(tween(SCREEN_FADE_OUT_MILLIS))

private fun Modifier.screenInput(active: Boolean): Modifier = if (active) this else {
    focusProperties { canFocus = false }
        .clearAndSetSemantics { hideFromAccessibility() }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }
}

@OptIn(ExperimentalSharedTransitionApi::class)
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
    animateEntrance: Boolean,
    onEntranceStarted: () -> Unit,
    canNavigate: Boolean,
    screenVisible: Boolean,
    showVictoryTitle: Boolean,
    winHistoryReady: Boolean,
    shakeScreen: suspend () -> Unit
) {
    val game = state.game
    val entranceDuration = RevealWave.ENTRANCE_MILLIS.toFloat()
    val entrance = remember(state.roundId) {
        Animatable(if (animateEntrance && game.status == GameStatus.READY) 0f else entranceDuration)
    }
    LaunchedEffect(entrance, screenVisible) {
        if (screenVisible && entrance.value < entranceDuration) {
            onEntranceStarted()
            entrance.animateTo(
                entranceDuration,
                tween(RevealWave.ENTRANCE_MILLIS, delayMillis = BOARD_ENTRANCE_PAUSE_MILLIS, easing = LinearEasing)
            )
        }
    }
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
        derivedStateOf { elapsed == null || (elapsed.value >= duration && !viewport.isFittingAfterRoundEnd) }
    }

    LaunchedEffect(wave, elapsed) {
        if (wave != null && elapsed != null && !waveStarted) {
            waveStarted = true
            viewport.showCell(wave.row, wave.column, game.rows, game.difficulty.columns)
            coroutineScope {
                launch { shakeScreen() }
                launch(start = CoroutineStart.UNDISPATCHED) { viewport.fitAfterRoundEnd(pauseMillis = 90) }
                elapsed.animateTo(duration, tween(durationMillis = revealMillis, easing = LinearEasing))
            }
        }
    }

    val controls = when {
        game.status == GameStatus.WON && !winHistoryReady -> RoundControls.MODE
        game.status == GameStatus.WON && !closedWin -> RoundControls.HISTORY
        game.finished && lossComplete -> RoundControls.REPLAY
        else -> RoundControls.MODE
    }
    val replayVerticalPadding = 10.dp
    var replayHeight by remember { mutableStateOf(104.dp + replayVerticalPadding * 2) }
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
                ) else null,
                entranceElapsed = entrance.asState(),
                canNavigate = canNavigate,
                resumeWhenVisible = screenVisible
            )
        }
        PaletteMaterialTheme {
            SharedTransitionLayout(
                Modifier.matchParentSize().padding(top = topMargin, bottom = bottomMargin, start = leftMargin, end = rightMargin)
            ) {
                AnimatedContent(
                    targetState = controls,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        (fadeIn(tween(300, delayMillis = 75)) togetherWith fadeOut(tween(225))).using(null)
                    },
                    label = "Round controls"
                ) { content ->
                    val sharedPanel = Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState(RoundControlsBounds),
                        animatedVisibilityScope = this@AnimatedContent,
                        enter = fadeIn(tween(310, delayMillis = 100)),
                        exit = fadeOut(tween(275)),
                        boundsTransform = { _, _ -> tween(480) },
                        resizeMode = ResizeMode.scaleToBounds(ContentScale.FillBounds, Alignment.Center)
                    ).screenInput(content == controls && state.boardOpen)
                    Box(Modifier.fillMaxSize()) {
                        if (!wide && content != RoundControls.REPLAY && content == controls) {
                            // Measure the replay panel before it appears so its animation never moves the board.
                            NextRoundActions(nextDifficulty, {}, {}, Modifier.layout { measurable, constraints ->
                                measurable.measure(constraints)
                                layout(0, 0) {}
                            }.onSizeChanged { replayHeight = with(density) { it.height.toDp() } }
                                .padding(horizontal = 12.dp, vertical = replayVerticalPadding), enabled = false)
                        }
                        val resultPlacement = if (wide) Modifier.align(Alignment.CenterEnd) else {
                            Modifier.align(Alignment.BottomCenter).padding(bottom = replayLift)
                        }
                        val resultWidth = if (wide) Modifier.width(actionWidth) else Modifier
                        when (content) {
                            RoundControls.MODE -> ModeSwitch(
                                state.flagMode, !game.finished, onSelectFlagMode,
                                Modifier.align(Alignment.BottomCenter).then(sharedPanel)
                                    .onSizeChanged { modeSwitchHeight = with(density) { it.height.toDp() } }
                            )
                            RoundControls.HISTORY -> WinResults(
                                game.difficulty, state.recentMatches[game.difficulty].orEmpty(), state.language, onCloseWin,
                                resultPlacement.then(sharedPanel).then(resultWidth).widthIn(max = 460.dp)
                                    .heightIn(max = if (wide) availableHeight else availableHeight * .56f),
                                titleModifier = victoryTitleBounds(this@AnimatedContent)
                            )
                            RoundControls.REPLAY -> {
                                val replayBackground = LocalPalette.current.value.panelBackground
                                val replayOutline = MaterialTheme.colorScheme.outlineVariant
                                val replayShape = MaterialTheme.shapes.extraLarge
                                NextRoundActions(
                                    nextDifficulty, onDifficultyChange, onNewGame,
                                    resultPlacement.then(sharedPanel).then(resultWidth)
                                        .onSizeChanged { replayHeight = with(density) { it.height.toDp() } }
                                        .background(replayBackground, replayShape)
                                        .border(1.dp, replayOutline, replayShape)
                                        .padding(horizontal = 12.dp, vertical = replayVerticalPadding),
                                    enabled = content == controls
                                )
                            }
                        }
                    }
                }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AnimatedVisibility(
                        visible = showVictoryTitle,
                        modifier = Modifier.offset(y = (bottomMargin - topMargin) / 2),
                        enter = fadeIn(tween(500)),
                        exit = fadeOut(tween(240))
                    ) {
                        VictoryAnnouncement(victoryTitleBounds(this@AnimatedVisibility))
                    }
                }
            }
        }
    }
}

@Composable
private fun VictoryAnnouncement(modifier: Modifier) {
    val title = stringResource(R.string.result_won)
    val palette = LocalPalette.current.value
    val style = MaterialTheme.typography.displaySmall
    Box(modifier, contentAlignment = Alignment.Center) {
        palette.victoryOutline?.let { outline ->
            Text(
                title,
                modifier = Modifier.clearAndSetSemantics { hideFromAccessibility() },
                color = outline,
                style = style.copy(drawStyle = Stroke(with(LocalDensity.current) { 2.dp.toPx() })),
                textAlign = TextAlign.Center
            )
        }
        Text(title, color = palette.text, style = style, textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.victoryTitleBounds(visibility: AnimatedVisibilityScope): Modifier =
    Modifier.sharedBounds(
        rememberSharedContentState(VictoryTitleBounds),
        animatedVisibilityScope = visibility,
        enter = fadeIn(tween(500, delayMillis = 100)),
        exit = fadeOut(tween(320, delayMillis = 50)),
        boundsTransform = { _, _ -> tween(480) },
        resizeMode = ResizeMode.scaleToBounds(),
        zIndexInOverlay = 1f
    )

@Composable
private fun GameHeader(
    state: GameUiState,
    screenTransition: Transition<Boolean>,
    onHome: () -> Unit,
    paletteExpanded: Boolean,
    onTogglePalette: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        screenTransition.AnimatedContent(
            modifier = Modifier.fillMaxWidth(),
            transitionSpec = { screenFade().using(null) }
        ) { boardOpen ->
            val active = boardOpen == state.boardOpen && transition.currentState == EnterExitState.Visible
            Box(Modifier.fillMaxWidth().heightIn(min = 56.dp).screenInput(active)) {
                if (boardOpen) {
                    val label = stringResource(R.string.return_to_start)
                    IconButton(
                        onClick = onHome,
                        modifier = Modifier.align(Alignment.CenterStart)
                            .semantics { contentDescription = label }
                    ) {
                        Icon(painterResource(R.drawable.symbol_back), null)
                    }
                    val remainingMines = state.game.remainingMines
                    val time = formatTime(state.seconds)
                    val colors = MaterialTheme.colorScheme
                    val lossMessage = if (state.game.status == GameStatus.LOST) stringResource(R.string.result_lost) else null
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = 48.dp, vertical = 4.dp)
                            .semantics {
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
                            MaterialTheme.typography.titleMedium.copy(color = colors.onSurface)
                        ) {
                            MineIcon({ colors.onSurface }, Modifier.size(18.dp))
                        }
                        Metric(time, stringResource(R.string.elapsed_time, time),
                            MaterialTheme.typography.labelMedium.copy(color = colors.onSurfaceVariant))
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
            }
        }
        PaletteButton(
            paletteExpanded,
            onTogglePalette,
            Modifier.align(Alignment.CenterEnd)
        )
    }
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
private fun ModeSwitch(
    flagMode: Boolean,
    enabled: Boolean,
    onSelectFlagMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val indicatorOffset = animateDpAsState(
        targetValue = if (flagMode) modeIndicatorTravel else 0.dp,
        animationSpec = tween(durationMillis = 80, easing = modeSlideEasing),
        label = "Mode highlight position"
    )
    val revealHighlighted by remember(indicatorOffset) {
        derivedStateOf { indicatorOffset.value < modeButtonWidth / 2 }
    }
    val flagHighlighted by remember(indicatorOffset) {
        derivedStateOf { modeIndicatorTravel - indicatorOffset.value < modeButtonWidth / 2 }
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 6.dp
    ) {
        Row(
            Modifier.padding(4.dp).selectableGroup().drawBehind {
                val width = modeButtonWidth.toPx()
                val height = modeButtonHeight.toPx()
                val offset = indicatorOffset.value.toPx()
                val left = if (layoutDirection == LayoutDirection.Ltr) offset else size.width - width - offset
                drawRoundRect(
                    color = colors.primary,
                    topLeft = Offset(left, 0f),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(height / 2)
                )
            },
            horizontalArrangement = Arrangement.spacedBy(modeButtonGap)
        ) {
            ModeButton(
                selected = !flagMode,
                highlighted = revealHighlighted,
                enabled = enabled,
                label = stringResource(R.string.reveal_mode),
                onClick = { onSelectFlagMode(false) }
            ) { color -> Icon(painterResource(R.drawable.symbol_reveal), null, tint = color) }
            ModeButton(
                selected = flagMode,
                highlighted = flagHighlighted,
                enabled = enabled,
                label = stringResource(R.string.flag_mode),
                onClick = { onSelectFlagMode(true) }
            ) { color -> FlagIcon({ color }, Modifier.size(24.dp)) }
        }
    }
}

@Composable
private fun ModeButton(
    selected: Boolean,
    highlighted: Boolean,
    enabled: Boolean,
    label: String,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val foreground = if (highlighted) colors.onPrimary else colors.onSurfaceVariant
    Box(
        modifier = Modifier.size(width = modeButtonWidth, height = modeButtonHeight).clip(CircleShape)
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
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit
) {
    InformationDialog(title, onDismiss) {
        val radioColors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.onSurface)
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
                    RadioButton(selected = option == selected, onClick = null, colors = radioColors)
                    Text(label(option), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun InformationDialog(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val actionColors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Column(Modifier.verticalScroll(rememberScrollState())) { content() } },
        confirmButton = { TextButton(onClick = onDismiss, colors = actionColors) { Text(stringResource(R.string.close)) } }
    )
}

@Composable
private fun SettingsDialog(onDismiss: () -> Unit, onSelect: (Panel) -> Unit) {
    InformationDialog(stringResource(R.string.settings), onDismiss) {
        listOf(
            Panel.LANGUAGE to R.string.language,
            Panel.HELP to R.string.how_to_play,
            Panel.STATISTICS to R.string.statistics
        ).forEach { (panel, label) ->
            ListItem(
                headlineContent = { Text(stringResource(label)) },
                modifier = Modifier.clickable(role = Role.Button) { onSelect(panel) }
            )
        }
    }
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
                        style = MaterialTheme.typography.titleSmall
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

fun formatTime(seconds: Int): String = String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
