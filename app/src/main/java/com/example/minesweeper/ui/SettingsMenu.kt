package com.example.minesweeper.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.minesweeper.GameUiState
import com.example.minesweeper.R
import com.example.minesweeper.data.AppLanguage
import com.example.minesweeper.data.Record
import com.example.minesweeper.game.Difficulty
import com.example.minesweeper.ui.theme.LocalPalette
import kotlin.math.roundToInt

private const val PANEL_MOTION_MILLIS = 480
internal val menuIconButtonSize = 48.dp
private val gearIconSize = 24.dp
private val pagePadding = 24.dp
private val outlineWidth = 1.dp

@Composable
internal fun SettingsGear(
    visible: Boolean,
    onCenterChanged: (Offset) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    IconButton(
        onClick = onClick,
        enabled = visible,
        modifier = modifier.size(menuIconButtonSize)
            .onGloballyPositioned { coordinates ->
                val size = coordinates.size
                onCenterChanged(coordinates.positionInRoot() + Offset(size.width / 2f, size.height / 2f))
            }
            .graphicsLayer { alpha = if (visible) 1f else 0f }
            .border(outlineWidth, outlineColor, CircleShape)
    ) {
        SettingsGearIcon(description = stringResource(R.string.settings))
    }
}

@Composable
private fun SettingsGearIcon(modifier: Modifier = Modifier, description: String? = null) {
    Icon(painterResource(R.drawable.symbol_settings), description, modifier.size(gearIconSize))
}

@Composable
internal fun SettingsMenu(
    transition: Transition<Panel?>,
    visible: Boolean,
    gearCenter: Offset,
    state: GameUiState,
    onSelectPage: (Panel) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val expansion = transition.animateFloat(
        transitionSpec = { tween(PANEL_MOTION_MILLIS) }, label = "Settings bounds"
    ) { if (it == null) 0f else 1f }
    val scrimAlpha = transition.animateFloat(
        transitionSpec = { tween(300) }, label = "Settings scrim"
    ) { if (it == null) 0f else .32f }
    val surfaceAlpha = transition.animateFloat(
        transitionSpec = {
            if (targetState == null) tween(PANEL_MOTION_MILLIS)
            else tween(120, easing = LinearOutSlowInEasing)
        },
        label = "Settings surface opacity"
    ) { if (it == null) 0f else 1f }
    val gearAlpha = transition.animateFloat(
        transitionSpec = { tween(180, delayMillis = if (targetState == Panel.SETTINGS) 130 else 0) },
        label = "Settings gear opacity"
    ) { if (it == null || it == Panel.SETTINGS) 1f else 0f }
    var panelAreaOrigin by remember { mutableStateOf(Offset.Zero) }
    val colors = MaterialTheme.colorScheme
    val titleLineHeight = MaterialTheme.typography.headlineSmall.lineHeight
    val gearTitleSlotHeight = with(LocalDensity.current) { titleLineHeight.toDp().coerceAtLeast(gearIconSize) }

    Box(Modifier.fillMaxSize()) {
        if (visible) {
            Box(
                Modifier.matchParentSize()
                    .drawBehind { drawRect(colors.scrim, alpha = scrimAlpha.value) }
                    .focusProperties { canFocus = false }
                    .clearAndSetSemantics { hideFromAccessibility() }
                    .clickable(interactionSource = null, indication = null, onClick = onDismiss)
            )
        }
        Layout(
            modifier = Modifier.matchParentSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
                .onGloballyPositioned { panelAreaOrigin = it.positionInRoot() },
            content = {
                val panelInput = if (visible) Modifier.pointerInput(Unit) {
                    // Keep taps on blank areas of the panel from reaching the scrim.
                    awaitPointerEventScope { while (true) awaitPointerEvent() }
                } else Modifier
                transition.AnimatedContent(
                    modifier = Modifier
                        .drawWithCache {
                            val radius = CornerRadius((24.dp + 4.dp * expansion.value).toPx())
                            val panelOutline = Path().apply {
                                addRoundRect(RoundRect(Rect(Offset.Zero, size), radius))
                            }
                            // Clipping a centered stroke keeps its inner half within the moving surface.
                            val outlineStroke = Stroke(width = 2f * outlineWidth.toPx())
                            onDrawWithContent {
                                clipPath(panelOutline) {
                                    drawRect(colors.surfaceContainerHigh, alpha = surfaceAlpha.value)
                                    this@onDrawWithContent.drawContent()
                                    if (visible) drawPath(panelOutline, colors.outlineVariant, style = outlineStroke)
                                }
                            }
                        }
                        .then(panelInput),
                    contentAlignment = Alignment.Center,
                    transitionSpec = {
                        val enter = when {
                            targetState == null -> fadeIn(tween(220, delayMillis = 260))
                            initialState == null -> fadeIn(tween(170, delayMillis = 310))
                            else -> fadeIn(tween(220, delayMillis = 130))
                        }
                        (enter togetherWith fadeOut(tween(180)))
                            .using(SizeTransform { _, _ -> tween(PANEL_MOTION_MILLIS) })
                    }
                ) { page ->
                    if (page == null) {
                        Box(Modifier.size(menuIconButtonSize))
                    } else {
                        SettingsPage(
                            page, state, gearTitleSlotHeight, onSelectPage, onSelectLanguage, onDismiss,
                            active = page == transition.targetState
                        )
                    }
                }
                SettingsGearIcon(Modifier.graphicsLayer { alpha = if (visible) gearAlpha.value else 0f })
            }
        ) { measurables, constraints ->
            val panel = measurables[0].measure(
                constraints.copy(minWidth = 0, minHeight = 0, maxWidth = minOf(constraints.maxWidth, 400.dp.roundToPx()))
            )
            val gear = measurables[1].measure(Constraints())
            layout(constraints.maxWidth, constraints.maxHeight) {
                val center = Offset(constraints.maxWidth / 2f, constraints.maxHeight / 2f)
                val anchor = if (gearCenter == Offset.Unspecified) center else gearCenter - panelAreaOrigin
                val fraction = expansion.value
                val position = lerp(anchor, center, fraction)
                val panelCenter = Offset(panel.width / 2f, panel.height / 2f)
                val panelLeft = (position.x - panelCenter.x).roundToInt()
                val panelTop = (position.y - panelCenter.y).roundToInt()
                panel.place(panelLeft, panelTop)

                val titleGearCenter = Offset(
                    pagePadding.toPx() + gear.width / 2f,
                    (pagePadding + gearTitleSlotHeight / 2).toPx()
                )
                val iconCenter = lerp(panelCenter, titleGearCenter, fraction)
                gear.place(
                    panelLeft + (iconCenter.x - gear.width / 2f).roundToInt(),
                    panelTop + (iconCenter.y - gear.height / 2f).roundToInt()
                )
            }
        }
    }
}

@Composable
private fun SettingsPage(
    page: Panel,
    state: GameUiState,
    gearTitleSlotHeight: Dp,
    onSelectPage: (Panel) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
    active: Boolean
) {
    val title = when (page) {
        Panel.SETTINGS -> stringResource(R.string.settings)
        Panel.LANGUAGE -> stringResource(R.string.language)
        Panel.HELP -> stringResource(R.string.help_title, stringResource(R.string.app_name))
        Panel.STATISTICS -> stringResource(R.string.statistics)
    }
    val colors = MaterialTheme.colorScheme
    val accent = LocalPalette.current.value.settingsTitleColor
    val closeFocus = remember { FocusRequester() }
    val inputMode = LocalInputModeManager.current
    LaunchedEffect(active) {
        if (active && inputMode.inputMode == InputMode.Keyboard) closeFocus.requestFocus()
    }

    Column(
        Modifier.fillMaxWidth()
            .screenInput(active)
            .semantics { paneTitle = title }
            .padding(pagePadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (page == Panel.SETTINGS) Spacer(Modifier.size(gearIconSize, gearTitleSlotHeight))
            Text(
                title,
                color = accent,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
        }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
                ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                    when (page) {
                        Panel.SETTINGS -> SettingsOptions(onSelectPage)
                        Panel.LANGUAGE -> LanguageOptions(state.language, onSelectLanguage)
                        Panel.HELP -> HelpContent()
                        Panel.STATISTICS -> StatisticsContent(state, accent)
                    }
                }
            }
        }
        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.End).focusRequester(closeFocus),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
            border = BorderStroke(1.dp, accent)
        ) {
            Text(stringResource(R.string.close))
        }
    }
}

@Composable
private fun SettingsOptions(onSelectPage: (Panel) -> Unit) {
    val colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    listOf(
        Panel.LANGUAGE to R.string.language,
        Panel.HELP to R.string.how_to_play,
        Panel.STATISTICS to R.string.statistics
    ).forEach { (page, label) ->
        ListItem(
            headlineContent = { Text(stringResource(label)) },
            modifier = Modifier.clickable(role = Role.Button) { onSelectPage(page) },
            colors = colors
        )
    }
}

@Composable
private fun LanguageOptions(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    val radioColors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.onSurface)
    Column(Modifier.selectableGroup()) {
        AppLanguage.entries.forEach { option ->
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).selectable(
                    selected = option == selected,
                    role = Role.RadioButton,
                    onClick = { onSelect(option) }
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = option == selected, onClick = null, colors = radioColors)
                Text(
                    stringResource(
                        if (option == AppLanguage.ENGLISH) R.string.language_english
                        else R.string.language_vietnamese
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun HelpContent() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.help_goal))
        Text(stringResource(R.string.help_clues))
        Text(stringResource(R.string.help_flags))
        Text(stringResource(R.string.help_chord))
        Text(stringResource(R.string.help_zoom))
        Text(stringResource(R.string.help_resume))
    }
}

@Composable
private fun StatisticsContent(state: GameUiState, headingColor: Color) {
    val game = state.game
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
                    color = headingColor,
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
