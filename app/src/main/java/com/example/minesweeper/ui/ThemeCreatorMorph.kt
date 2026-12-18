package com.example.minesweeper.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.minesweeper.ui.theme.LocalPalette

@Composable
internal fun ThemeCreatorMorph(
    source: Rect,
    progress: () -> Float,
    onOutsideTap: () -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    var target by remember { mutableStateOf(Rect.Zero) }
    val insets = WindowInsets.safeDrawing
    val panelColor = LocalPalette.current
    val outline = MaterialTheme.colorScheme.outlineVariant
    Layout(
        modifier = modifier.drawWithContent {
            val fraction = progress()
            if (target != Rect.Zero) {
                val frame = lerp(source, target, fraction)
                val corner = CornerRadius(24.dp.toPx() + 4.dp.toPx() * fraction)
                val palette = panelColor.value
                drawRoundRect(
                    lerp(palette.panelBackground, palette.background, fraction),
                    frame.topLeft, frame.size, corner
                )
                val clip = Path().apply { addRoundRect(RoundRect(frame, corner)) }
                clipPath(clip) { this@drawWithContent.drawContent() }
                drawRoundRect(outline, frame.topLeft, frame.size, corner, style = Stroke(1.dp.toPx()))
            }
        },
        content = {
            Box(
                Modifier.clearAndSetSemantics {}
                    .clickable(interactionSource = null, indication = null, onClick = onOutsideTap)
            )
            Box(
                Modifier
                    // The panel intercepts blank-space taps so the scrim only handles taps outside it.
                    .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
                    .graphicsLayer {
                        alpha = ((progress() - .6f) / .4f).coerceIn(0f, 1f)
                        clip = true
                    }
            ) { content() }
        }
    ) { measurables, constraints ->
        val scrim = measurables[0].measure(Constraints.fixed(constraints.maxWidth, constraints.maxHeight))
        val margin = 8.dp.roundToPx()
        val left = insets.getLeft(this, layoutDirection) + margin
        val right = constraints.maxWidth - insets.getRight(this, layoutDirection) - margin
        val top = insets.getTop(this) + margin
        val bottom = constraints.maxHeight - insets.getBottom(this) - margin
        val width = (right - left).coerceIn(1, 400.dp.roundToPx())
        val height = (bottom - top).coerceAtLeast(1)
        val panel = measurables[1].measure(Constraints(minWidth = width, maxWidth = width, maxHeight = height))
        val x = (right - panel.width).coerceAtLeast(left)
        val y = top + (height - panel.height) / 2
        layout(constraints.maxWidth, constraints.maxHeight) {
            target = Rect(x.toFloat(), y.toFloat(), (x + panel.width).toFloat(), (y + panel.height).toFloat())
            scrim.place(0, 0)
            panel.place(x, y)
        }
    }
}
