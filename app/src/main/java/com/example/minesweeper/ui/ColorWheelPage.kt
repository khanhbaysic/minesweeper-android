package com.example.minesweeper.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.minesweeper.R
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private data class Hsv(val hue: Float, val saturation: Float, val brightness: Float) {
    fun toColor() = Color.hsv(hue, saturation, brightness)
}

@Composable
internal fun ColumnScope.ColorWheelPage(
    title: String,
    initialColor: Int,
    onBack: () -> Unit,
    onPreview: (Int) -> Unit,
    onDone: (Int) -> Unit
) {
    var selection by remember(initialColor) { mutableStateOf(initialColor.toHsv()) }
    var hex by remember(initialColor) { mutableStateOf(initialColor.hex()) }
    val parsed = hex.parseColor()
    val ink = MaterialTheme.colorScheme.onSurface
    val brightness = stringResource(R.string.theme_brightness)
    val pick: (Hsv) -> Unit = {
        selection = it
        val color = it.toColor().toArgb()
        hex = color.hex()
        onPreview(color)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(paletteTargetSize)) {
            Icon(painterResource(R.drawable.symbol_back), stringResource(R.string.theme_color_back))
        }
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
    }
    ColorWheel(
        selection, pick, hex,
        Modifier.align(Alignment.CenterHorizontally).widthIn(max = 224.dp).fillMaxWidth().aspectRatio(1f)
    )
    Text(brightness, style = MaterialTheme.typography.labelLarge)
    Slider(
        selection.brightness, { pick(selection.copy(brightness = it)) },
        modifier = Modifier.semantics { contentDescription = brightness },
        colors = SliderDefaults.colors(thumbColor = ink, inactiveTrackColor = ink.copy(alpha = .25f))
    )
    OutlinedTextField(
        value = hex,
        onValueChange = { value ->
            hex = value
            value.parseColor()?.let {
                selection = it.toHsv()
                onPreview(it)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.theme_hex_color)) },
        leadingIcon = {
            Box(Modifier.size(22.dp).background(selection.toColor(), CircleShape)
                .border(1.dp, ink.copy(alpha = .6f), CircleShape))
        },
        prefix = { Text("#") }, singleLine = true, isError = parsed == null,
        supportingText = if (parsed == null) {
            { Text(stringResource(R.string.theme_hex_error)) }
        } else null,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false),
        colors = OutlinedTextFieldDefaults.colors(focusedLabelColor = ink, focusedBorderColor = ink, cursorColor = ink)
    )
    Button(
        onClick = { parsed?.let(onDone) },
        enabled = parsed != null,
        modifier = Modifier.fillMaxWidth().heightIn(min = paletteTargetSize)
    ) {
        Text(stringResource(R.string.theme_color_done))
    }
}

@Composable
private fun ColorWheel(selection: Hsv, onPick: (Hsv) -> Unit, hex: String, modifier: Modifier) {
    val chosen by rememberUpdatedState(selection)
    val pick by rememberUpdatedState(onPick)
    val label = stringResource(R.string.theme_color_wheel)
    val brightness = selection.brightness
    val hues = remember(brightness) { (0..6).map { Color.hsv((it * 60f) % 360f, 1f, brightness) } }
    val neutral = Color.hsv(0f, 0f, brightness)
    Canvas(
        modifier
            .semantics {
                contentDescription = label
                stateDescription = "#$hex"
            }
            .onKeyEvent {
                if (it.type != KeyEventType.KeyDown) return@onKeyEvent false
                val color = when (it.key) {
                    Key.DirectionLeft -> selection.copy(hue = (selection.hue + 355f) % 360f)
                    Key.DirectionRight -> selection.copy(hue = (selection.hue + 5f) % 360f)
                    Key.DirectionUp -> selection.copy(saturation = (selection.saturation + .05f).coerceAtMost(1f))
                    Key.DirectionDown -> selection.copy(saturation = (selection.saturation - .05f).coerceAtLeast(0f))
                    else -> return@onKeyEvent false
                }
                onPick(color)
                true
            }
            .focusable()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = (minOf(size.width, size.height) / 2f - 8.dp.toPx()).coerceAtLeast(1f)
                    if ((down.position - center).getDistance() > radius + 8.dp.toPx()) return@awaitEachGesture
                    fun choose(position: Offset) {
                        val offset = position - center
                        val degrees = (atan2(offset.y, offset.x) * (180 / PI)).toFloat()
                        val saturation = (offset.getDistance() / radius).coerceIn(0f, 1f)
                        val hue = if (saturation == 0f) chosen.hue else (degrees + 360f) % 360f
                        pick(chosen.copy(hue = hue, saturation = saturation))
                    }
                    down.consume()
                    choose(down.position)
                    do {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        if (change.pressed) {
                            choose(change.position)
                            change.consume()
                        }
                    } while (change.pressed)
                }
            }
    ) {
        val radius = (size.minDimension / 2f - 8.dp.toPx()).coerceAtLeast(1f)
        drawCircle(Brush.sweepGradient(hues, center), radius)
        drawCircle(Brush.radialGradient(listOf(neutral, neutral.copy(alpha = 0f)), center, radius), radius)
        val angle = selection.hue * (PI / 180)
        val handle = center + Offset(cos(angle).toFloat(), sin(angle).toFloat()) * (radius * selection.saturation)
        drawCircle(Color.Black, 8.dp.toPx(), handle)
        drawCircle(Color.White, 6.dp.toPx(), handle)
        drawCircle(selection.toColor(), 4.dp.toPx(), handle)
    }
}

private fun Int.toHsv(): Hsv {
    val components = FloatArray(3)
    android.graphics.Color.colorToHSV(this, components)
    return Hsv(components[0], components[1], components[2])
}

private fun Int.hex(): String = (this and 0xFFFFFF).toString(16).padStart(6, '0').uppercase(Locale.ROOT)

private fun String.parseColor(): Int? {
    val digits = trim().removePrefix("#")
    if (digits.length != 6 || digits.any { it.digitToIntOrNull(16) == null }) return null
    return digits.toInt(16) or 0xFF000000.toInt()
}
