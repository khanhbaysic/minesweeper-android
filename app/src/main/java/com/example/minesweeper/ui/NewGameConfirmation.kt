package com.example.minesweeper.ui

import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.minesweeper.R
import com.example.minesweeper.ui.theme.LocalPalette
import kotlin.math.roundToInt

private const val CONFIRMATION_MOTION_MILLIS = 360

@Composable
internal fun NewGameConfirmation(
    transition: Transition<Boolean>,
    buttonBounds: Rect?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val expansion = transition.animateFloat(
        transitionSpec = { tween(CONFIRMATION_MOTION_MILLIS) },
        label = "New game confirmation bounds"
    ) { if (it) 1f else 0f }
    val contentAlpha = transition.animateFloat(
        transitionSpec = { if (targetState) tween(180, delayMillis = 160) else tween(130) },
        label = "New game confirmation content"
    ) { if (it) 1f else 0f }
    val actionsActive = transition.currentState && transition.targetState
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }
    var panelBounds by remember { mutableStateOf<Rect?>(null) }
    var confirmLabelCenter by remember { mutableStateOf<Offset?>(null) }
    val colors = MaterialTheme.colorScheme
    val confirmInk = LocalPalette.current.value.settingsTitleColor
    val panelColor = AlertDialogDefaults.containerColor
    val buttonBorder = ButtonDefaults.outlinedButtonBorder()
    val title = stringResource(R.string.new_game_question)
    val label = stringResource(R.string.new_game)
    val keepPlayingFocus = remember { FocusRequester() }
    val inputMode = LocalInputModeManager.current
    LaunchedEffect(actionsActive) {
        if (actionsActive && inputMode.inputMode == InputMode.Keyboard) keepPlayingFocus.requestFocus()
    }

    Box(Modifier.fillMaxSize().onGloballyPositioned { overlayOrigin = it.positionInRoot() }) {
        Box(
            Modifier.matchParentSize()
                .drawBehind { drawRect(Color.Black, alpha = .32f * expansion.value) }
                .focusProperties { canFocus = false }
                .clearAndSetSemantics { hideFromAccessibility() }
                .clickable(interactionSource = null, indication = null, onClick = onDismiss)
        )
        Box(
            Modifier.matchParentSize()
                .drawWithCache {
                    val start = buttonBounds ?: panelBounds ?: Rect.Zero
                    val end = panelBounds ?: start
                    val fraction = expansion.value
                    val bounds = lerp(start, end, fraction).translate(-overlayOrigin)
                    val radius = lerp(
                        CornerRadius(start.height / 2),
                        CornerRadius(28.dp.toPx()),
                        fraction
                    )
                    val outline = Path().apply { addRoundRect(RoundRect(bounds, radius)) }
                    val borderStroke = Stroke(2f * buttonBorder.width.toPx())
                    onDrawWithContent {
                        drawPath(outline, panelColor, alpha = fraction)
                        clipPath(outline) {
                            this@onDrawWithContent.drawContent()
                            drawPath(outline, buttonBorder.brush, alpha = 1f - fraction, style = borderStroke)
                        }
                    }
                }
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier.widthIn(max = 560.dp).fillMaxWidth()
                    .onGloballyPositioned { panelBounds = it.boundsInRoot() }
                    .graphicsLayer { alpha = contentAlpha.value }
                    .screenInput(actionsActive)
                    .pointerInput(Unit) {
                        // Taps on blank space inside the confirmation stay inside it.
                        awaitPointerEventScope { while (true) awaitPointerEvent() }
                    }
                    .semantics { paneTitle = title }
                    .padding(24.dp)
            ) {
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        title, Modifier.semantics { heading() },
                        color = colors.onSurface, style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        stringResource(R.string.new_game_explanation),
                        color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium
                    )
                }
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = onDismiss, enabled = actionsActive,
                        modifier = Modifier.focusRequester(keepPlayingFocus),
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurface)
                    ) {
                        Text(stringResource(R.string.keep_playing))
                    }
                    TextButton(onClick = onConfirm, enabled = actionsActive) {
                        // The visible label is drawn once by the moving text below.
                        Text(
                            label,
                            Modifier.onGloballyPositioned { confirmLabelCenter = it.boundsInRoot().center },
                            color = Color.Transparent
                        )
                    }
                }
            }
        }
        Layout(
            modifier = Modifier.matchParentSize().clearAndSetSemantics { hideFromAccessibility() },
            content = {
                Text(
                    label, color = lerp(colors.onSurface, confirmInk, expansion.value),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        ) { measurables, constraints ->
            val text = measurables.single().measure(constraints.copy(minWidth = 0, minHeight = 0))
            layout(constraints.maxWidth, constraints.maxHeight) {
                val start = buttonBounds?.center ?: confirmLabelCenter
                if (start != null) {
                    val end = confirmLabelCenter ?: start
                    val center = lerp(start, end, expansion.value) - overlayOrigin
                    text.place((center.x - text.width / 2f).roundToInt(), (center.y - text.height / 2f).roundToInt())
                }
            }
        }
    }
}
