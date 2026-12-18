package com.example.minesweeper.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.minesweeper.R
import com.example.minesweeper.data.ThemeCatalog
import com.example.minesweeper.data.ThemeChoice
import com.example.minesweeper.data.ThemeColors
import com.example.minesweeper.data.ThemeMode
import com.example.minesweeper.ui.theme.LocalPalette
import com.example.minesweeper.ui.theme.MinesweeperPalette

internal val paletteTargetSize = 48.dp
private const val PALETTE_SLIDE_MILLIS = 240

@Composable
internal fun PaletteButton(
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expansion = stringResource(if (expanded) R.string.themes_expanded else R.string.themes_collapsed)
    IconButton(
        onClick = onToggle,
        modifier = modifier.size(paletteTargetSize)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .semantics { stateDescription = expansion }
    ) {
        Icon(painterResource(R.drawable.symbol_palette), stringResource(R.string.themes))
    }
}

@Composable
internal fun PalettePicker(
    catalog: ThemeCatalog,
    expanded: Boolean,
    creatorOpen: Boolean,
    onOpenCreator: () -> Unit,
    onCloseCreator: () -> Unit,
    onSelect: (String) -> Unit,
    onSave: (String?, ThemeColors, String?) -> String?,
    onPreviewColors: (ThemeColors?) -> Unit,
    onDelete: (String) -> Unit,
    onMove: (String, Int) -> Unit,
    headerBottom: Dp,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val scroll = rememberScrollState()
    var creatorSlotId by remember { mutableStateOf<String?>(null) }
    val progress = animateFloatAsState(if (creatorOpen) 1f else 0f, tween(300), label = "Theme Creator panel")
    val transitionVisible by remember { derivedStateOf { progress.value > 0f } }
    val showingCreator = creatorOpen || transitionVisible
    var rootPosition by remember { mutableStateOf(Offset.Zero) }
    var pickerBounds by remember { mutableStateOf(Rect.Zero) }
    var restoreCreatorFocus by remember { mutableStateOf(false) }
    val creatorFocus = remember { FocusRequester() }
    val inputMode = LocalInputModeManager.current
    val keyboard = inputMode.inputMode == InputMode.Keyboard
    LaunchedEffect(showingCreator) {
        if (!showingCreator && restoreCreatorFocus) {
            if (inputMode.inputMode == InputMode.Keyboard) creatorFocus.requestFocus()
            restoreCreatorFocus = false
        }
    }

    Box(modifier.onGloballyPositioned { rootPosition = it.positionInRoot() }) {
        AnimatedVisibility(
            visible = expanded,
            modifier = Modifier.align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .padding(top = headerBottom, end = 4.dp, bottom = 8.dp).clipToBounds(),
            enter = expandVertically(tween(PALETTE_SLIDE_MILLIS), expandFrom = Alignment.Top) +
                slideInVertically(tween(PALETTE_SLIDE_MILLIS)) { -it / 6 },
            exit = shrinkVertically(tween(PALETTE_SLIDE_MILLIS), shrinkTowards = Alignment.Top) +
                slideOutVertically(tween(PALETTE_SLIDE_MILLIS)) { -it / 6 }
        ) {
            val ready = transition.currentState == EnterExitState.Visible
            Surface(
                modifier = Modifier.onGloballyPositioned {
                    pickerBounds = Rect(
                        it.positionInRoot() - rootPosition,
                        Size(it.size.width.toFloat(), it.size.height.toFloat())
                    )
                }.graphicsLayer { alpha = if (showingCreator) 0f else 1f }.screenInput(!showingCreator),
                shape = CircleShape,
                color = LocalPalette.current.value.panelBackground,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                PaletteThemeList(
                    catalog = catalog,
                    scroll = scroll,
                    enabled = expanded && !showingCreator,
                    ready = ready,
                    onSelect = onSelect,
                    onEdit = { id ->
                        creatorSlotId = id
                        onOpenCreator()
                    },
                    onDelete = onDelete,
                    onMove = onMove
                ) {
                    CreatorTrigger(expanded, keyboard, creatorFocus) {
                        creatorSlotId = null
                        onOpenCreator()
                    }
                }
            }
        }
        if (showingCreator) {
            val close = {
                if (creatorOpen) {
                    restoreCreatorFocus = true
                    onCloseCreator()
                }
            }
            ThemeCreatorMorph(pickerBounds, { progress.value }, close, Modifier.matchParentSize()) {
                ThemeCreator(catalog, creatorSlotId, onSave, onPreviewColors, close, creatorOpen)
            }
        }
    }
}

@Composable
private fun CreatorTrigger(enabled: Boolean, keyboard: Boolean, focus: FocusRequester, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val label = stringResource(R.string.theme_creator)
    val outline = if (keyboard && focused) MaterialTheme.colorScheme.onSurface else Color.Transparent
    Box(
        Modifier.size(paletteTargetSize).clip(CircleShape).border(1.dp, outline, CircleShape)
            .focusRequester(focus).focusProperties { canFocus = keyboard }
            .onFocusChanged { focused = it.isFocused }
            .clickable(enabled = enabled, role = Role.Button, interactionSource = null, indication = null, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(R.drawable.symbol_add), null)
    }
}

@Composable
internal fun ThemeSwatchIcon(
    palette: MinesweeperPalette,
    selected: Boolean,
    system: Boolean,
    outline: Color
) {
    Canvas(Modifier.size(38.dp)) {
        if (selected) drawCircle(outline, 17.dp.toPx(), style = Stroke(3.dp.toPx()))
        drawCircle(palette.background, 13.dp.toPx())
        drawCircle(outline.copy(alpha = .26f), 13.dp.toPx(), style = Stroke(1.dp.toPx()))
        drawCircle(palette.accent, 7.dp.toPx())
        if (system) {
            val width = 5.dp.toPx()
            val height = 8.dp.toPx()
            drawRoundRect(
                palette.onAccent,
                topLeft = center - Offset(width / 2, height / 2),
                size = Size(width, height),
                cornerRadius = CornerRadius(1.dp.toPx()),
                style = Stroke(1.dp.toPx())
            )
        }
    }
}

@Composable
internal fun ThemeChoice.label(): String = name ?: defaultLabel()

@Composable
internal fun ThemeChoice.defaultLabel(): String = when (this) {
    is ThemeChoice.Preset -> stringResource(mode.label)
    is ThemeChoice.Custom -> stringResource(R.string.theme_custom_number, number)
}

private val ThemeMode.label: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
        ThemeMode.IRIS -> R.string.theme_iris
        ThemeMode.ROSE -> R.string.theme_rose
        ThemeMode.COPPER -> R.string.theme_copper
        ThemeMode.MINT -> R.string.theme_mint
        ThemeMode.GALAXY -> R.string.theme_galaxy
        ThemeMode.SEABED -> R.string.theme_seabed
        ThemeMode.WINE -> R.string.theme_wine
    }
