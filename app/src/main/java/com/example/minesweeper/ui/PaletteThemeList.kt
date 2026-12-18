package com.example.minesweeper.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import com.example.minesweeper.R
import com.example.minesweeper.data.ThemeCatalog
import com.example.minesweeper.ui.theme.LocalPalette
import com.example.minesweeper.ui.theme.LocalSystemPalette
import com.example.minesweeper.ui.theme.paletteForTheme
import kotlin.math.abs

private val listPadding = 4.dp
private const val SLOT_MOTION_MILLIS = 175

private class PaletteDrag(
    val id: String,
    private val initialY: Float,
    private val grabOffset: Float
) {
    var distance by mutableFloatStateOf(0f)
    var moving by mutableStateOf(false)
    val pointerY: Float get() = initialY + distance
    val centerY: Float get() = pointerY - grabOffset
}

@Composable
internal fun PaletteThemeList(
    catalog: ThemeCatalog,
    scroll: ScrollState,
    enabled: Boolean,
    ready: Boolean,
    onSelect: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
    onMove: (String, Int) -> Unit,
    addThemeButton: @Composable () -> Unit
) {
    val visible = catalog.visible
    val latestVisible by rememberUpdatedState(visible)
    val move by rememberUpdatedState(onMove)
    var menuId by remember { mutableStateOf<String?>(null) }
    var drag by remember { mutableStateOf<PaletteDrag?>(null) }
    var viewportHeight by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val slot = with(density) { paletteTargetSize.roundToPx().toFloat() }
    val padding = with(density) { listPadding.roundToPx().toFloat() }
    val edge = with(density) { 28.dp.toPx() }
    val maxSpeed = with(density) { 420.dp.toPx() }
    fun dropIndex(held: PaletteDrag): Int =
        ((held.centerY + scroll.value - padding) / slot).toInt().coerceIn(latestVisible.indices)
    val destination by remember(slot, padding) { derivedStateOf { drag?.takeIf { it.moving }?.let(::dropIndex) } }
    val moving = drag?.moving == true

    LaunchedEffect(enabled) {
        if (!enabled) {
            menuId = null
            drag = null
        }
    }
    LaunchedEffect(moving) {
        if (!moving) return@LaunchedEffect
        var previous = withFrameNanos { it }
        while (true) {
            val held = drag ?: break
            val now = withFrameNanos { it }
            val speed = when {
                held.pointerY < edge -> (held.pointerY / edge - 1f).coerceAtLeast(-1f)
                held.pointerY > viewportHeight - edge ->
                    ((held.pointerY - viewportHeight) / edge + 1f).coerceAtMost(1f)
                else -> 0f
            }
            if (speed != 0f) {
                val seconds = ((now - previous) / 1_000_000_000f).coerceAtMost(.05f)
                scroll.scrollBy(speed * maxSpeed * seconds)
            }
            previous = now
        }
    }

    val system = LocalSystemPalette.current
    val outline = LocalPalette.current.value.selectionRing
    val earlier = stringResource(R.string.theme_move_earlier)
    val later = stringResource(R.string.theme_move_later)
    val actionLabel = stringResource(R.string.theme_actions)
    val from = if (moving) visible.indexOfFirst { it.id == drag?.id } else -1

    Column(
        Modifier.onSizeChanged { viewportHeight = it.height }
            .verticalScroll(scroll, enabled = !moving)
            .animateContentSize(tween(SLOT_MOTION_MILLIS))
            .selectableGroup()
            .padding(vertical = listPadding)
    ) {
        visible.forEachIndexed { index, theme ->
            val id = theme.id
            key(id) {
                val selected = id == catalog.selectedId
                val label = theme.label()
                val palette = remember(theme, system) { paletteForTheme(theme, system) }
                val requester = remember { BringIntoViewRequester() }
                LaunchedEffect(ready) {
                    if (selected && ready) requester.bringIntoView()
                }
                val showMenu = { menuId = id }
                val options = buildList {
                    add(CustomAccessibilityAction(actionLabel) { showMenu(); true })
                    if (index > 0) add(CustomAccessibilityAction(earlier) { move(id, index - 1); true })
                    if (index < visible.lastIndex) add(CustomAccessibilityAction(later) { move(id, index + 1); true })
                }
                val drop = destination
                val previewIndex = when {
                    drop == null || from < 0 -> index
                    index == from -> drop
                    from < index && index <= drop -> index - 1
                    drop <= index && index < from -> index + 1
                    else -> index
                }
                val position = animateFloatAsState(previewIndex * slot, tween(SLOT_MOTION_MILLIS), label = "Palette swatch position")
                val gesture = if (!enabled) Modifier else Modifier.pointerInput(id, slot, padding) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val hold = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
                        val start = latestVisible.indexOfFirst { it.id == id }
                        if (start < 0 || drag != null) return@awaitEachGesture
                        val y = hold.position.y
                        val held = PaletteDrag(id, start * slot + padding + y - scroll.value, y - slot / 2f)
                        drag = held
                        showMenu()
                        var released = false
                        try {
                            while (true) {
                                // Take the release before the swatch can treat a stationary hold as a tap.
                                val change = awaitPointerEvent(PointerEventPass.Initial).changes
                                    .firstOrNull { it.id == hold.id } ?: break
                                if (change.isConsumed) break
                                held.distance += change.positionChange().y
                                if (!held.moving && abs(held.distance) >= viewConfiguration.touchSlop) {
                                    menuId = null
                                    held.moving = true
                                }
                                change.consume()
                                if (!change.pressed) {
                                    released = true
                                    if (held.moving) move(id, dropIndex(held))
                                    break
                                }
                            }
                        } finally {
                            if (!released && menuId == id) menuId = null
                            drag = null
                        }
                    }
                }
                Box(
                    Modifier.size(paletteTargetSize).zIndex(if (index == from) 1f else 0f)
                        .then(gesture)
                        .bringIntoViewRequester(requester)
                        .onKeyEvent { event ->
                            if (!enabled || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                            if (event.key == Key.Menu) {
                                showMenu()
                                return@onKeyEvent true
                            }
                            if (!event.isShiftPressed) return@onKeyEvent false
                            val target = when (event.key) {
                                Key.DirectionUp -> index - 1
                                Key.DirectionDown -> index + 1
                                else -> return@onKeyEvent false
                            }
                            if (target !in visible.indices) return@onKeyEvent false
                            move(id, target)
                            true
                        }
                        .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = { onSelect(id) })
                        .semantics {
                            contentDescription = label
                            customActions = options
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.graphicsLayer {
                        val held = drag?.takeIf { it.id == id && it.moving }
                        translationY = if (held == null) position.value - index * slot
                        else held.centerY + scroll.value - padding - (index + .5f) * slot
                        alpha = if (held == null) 1f else .88f
                    }) {
                        ThemeSwatchIcon(palette, selected, id == ThemeCatalog.SYSTEM_ID, outline)
                    }
                    if (enabled && !moving) ThemeActionsPopup(
                        visible = menuId == id,
                        holding = drag?.id == id,
                        editable = id != ThemeCatalog.SYSTEM_ID,
                        label = label,
                        onDismiss = { if (menuId == id) menuId = null },
                        onEdit = {
                            menuId = null
                            onEdit(id)
                        },
                        onDelete = {
                            menuId = null
                            onDelete(id)
                        }
                    )
                }
            }
        }
        val addPosition = animateFloatAsState(visible.size * slot, tween(SLOT_MOTION_MILLIS), label = "Add theme position")
        Box(Modifier.graphicsLayer { translationY = addPosition.value - visible.size * slot }) {
            addThemeButton()
        }
    }
}

@Composable
private fun ThemeActionsPopup(
    visible: Boolean,
    holding: Boolean,
    editable: Boolean,
    label: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val visibility = remember { MutableTransitionState(false) }
    visibility.targetState = visible
    if (!visibility.currentState && !visibility.targetState && visibility.isIdle) return
    val gap = with(LocalDensity.current) { 6.dp.roundToPx() }
    val position = remember(gap) { ThemeActionsPosition(gap) }
    val focus = remember { FocusRequester() }
    val inputMode = LocalInputModeManager.current

    Popup(
        popupPositionProvider = position,
        onDismissRequest = onDismiss,
        // Keep the swatch's touch stream active until the player releases or starts dragging.
        properties = PopupProperties(focusable = !holding, dismissOnClickOutside = !holding)
    ) {
        AnimatedVisibility(
            visibleState = visibility,
            enter = slideInHorizontally(tween(220)) { it } + fadeIn(tween(180)),
            exit = slideOutHorizontally(tween(180)) { it } + fadeOut(tween(140))
        ) {
            LaunchedEffect(visibility.currentState, holding) {
                if (visibility.currentState && !holding && editable && inputMode.inputMode == InputMode.Keyboard) {
                    focus.requestFocus()
                }
            }
            val colors = MaterialTheme.colorScheme
            Surface(
                shape = CircleShape,
                color = colors.surface,
                contentColor = colors.onSurface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Row(Modifier.padding(horizontal = 4.dp)) {
                    IconButton(onClick = onEdit, enabled = editable, modifier = Modifier.focusRequester(focus)) {
                        Icon(painterResource(R.drawable.symbol_edit), stringResource(R.string.theme_edit_named, label))
                    }
                    IconButton(onClick = onDelete, enabled = editable) {
                        Icon(painterResource(R.drawable.symbol_delete), stringResource(R.string.theme_delete_named, label))
                    }
                }
            }
        }
    }
}

private class ThemeActionsPosition(private val gap: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ) = IntOffset(
        (anchorBounds.left - popupContentSize.width - gap).coerceAtLeast(0),
        (anchorBounds.center.y - popupContentSize.height / 2)
            .coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0))
    )
}
