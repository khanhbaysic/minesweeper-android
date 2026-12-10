package com.example.minesweeper.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.minesweeper.R
import com.example.minesweeper.data.ThemeMode
import com.example.minesweeper.ui.theme.LocalPalette
import com.example.minesweeper.ui.theme.LocalSystemPalette
import com.example.minesweeper.ui.theme.MinesweeperPalette
import com.example.minesweeper.ui.theme.paletteForTheme

private val paletteTargetSize = 48.dp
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
    selected: ThemeMode,
    expanded: Boolean,
    onSelect: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val systemPalette = LocalSystemPalette.current
    val scroll = rememberScrollState()

    AnimatedVisibility(
        visible = expanded,
        modifier = modifier.clipToBounds(),
        enter = expandVertically(tween(PALETTE_SLIDE_MILLIS), expandFrom = Alignment.Top) +
            slideInVertically(tween(PALETTE_SLIDE_MILLIS)) { -it / 6 },
        exit = shrinkVertically(tween(PALETTE_SLIDE_MILLIS), shrinkTowards = Alignment.Top) +
            slideOutVertically(tween(PALETTE_SLIDE_MILLIS)) { -it / 6 }
    ) {
        val ready = transition.currentState == EnterExitState.Visible
        Surface(
            shape = CircleShape,
            color = LocalPalette.current.value.panelBackground,
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Column(
                Modifier.verticalScroll(scroll).selectableGroup().padding(vertical = 4.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val palette = paletteForTheme(mode, systemPalette)
                    ThemeSwatch(mode, palette, mode == selected, expanded, ready) { onSelect(mode) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThemeSwatch(
    mode: ThemeMode,
    palette: MinesweeperPalette,
    selected: Boolean,
    enabled: Boolean,
    ready: Boolean,
    onSelect: () -> Unit
) {
    val outline = MaterialTheme.colorScheme.onBackground
    val label = stringResource(mode.label)
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(selected, ready) {
        if (selected && ready) requester.bringIntoView()
    }

    Box(
        Modifier.size(paletteTargetSize)
            .bringIntoViewRequester(requester)
            .clip(CircleShape)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(38.dp)) {
            if (selected) drawCircle(outline, 17.dp.toPx(), style = Stroke(3.dp.toPx()))
            drawCircle(palette.background, 13.dp.toPx())
            drawCircle(outline.copy(alpha = .26f), 13.dp.toPx(), style = Stroke(1.dp.toPx()))
            drawCircle(palette.accent, 7.dp.toPx())
            if (mode == ThemeMode.SYSTEM) {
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
    }
