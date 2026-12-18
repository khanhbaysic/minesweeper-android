package com.example.minesweeper.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.minesweeper.R
import com.example.minesweeper.data.ThemeCatalog
import com.example.minesweeper.data.ThemeColors
import com.example.minesweeper.ui.theme.LocalSystemPalette
import com.example.minesweeper.ui.theme.MinesweeperPalette
import com.example.minesweeper.ui.theme.asThemeColors
import com.example.minesweeper.ui.theme.customPalette
import com.example.minesweeper.ui.theme.paletteForTheme

private enum class EditableColor(val label: Int) {
    ACCENT(R.string.theme_accent), BACKGROUND(R.string.theme_background);

    fun read(colors: ThemeColors) = if (this == ACCENT) colors.accent else colors.background

    fun write(colors: ThemeColors, color: Int) =
        if (this == ACCENT) colors.copy(accent = color) else colors.copy(background = color)
}

@Composable
internal fun ThemeCreator(
    catalog: ThemeCatalog,
    initialSlotId: String?,
    onSave: (String?, ThemeColors, String?) -> String?,
    onPreviewColors: (ThemeColors?) -> Unit,
    onDismiss: () -> Unit,
    interactive: Boolean,
    modifier: Modifier = Modifier
) {
    val system = LocalSystemPalette.current
    var slotId by remember { mutableStateOf(initialSlotId) }
    var draft by remember { mutableStateOf<ThemeColors?>(null) }
    var draftName by remember { mutableStateOf<String?>(null) }
    var editor by remember { mutableStateOf<EditableColor?>(null) }
    var wheelPreview by remember { mutableStateOf<Int?>(null) }
    val slot = catalog.visible.firstOrNull { it.id == slotId }
    val savedPalette = remember(slot, catalog.selected, system) { paletteForTheme(slot ?: catalog.selected, system) }
    val original = savedPalette.asThemeColors()
    val colors = draft ?: original
    val defaultName = slot?.defaultLabel() ?: stringResource(R.string.theme_new_slot)
    val originalName = slot?.name ?: defaultName
    val name = draftName ?: originalName
    val trimmedName = name.trim()
    val colorsChanged = colors != original
    val liveColors = editor?.let { role -> wheelPreview?.let { role.write(colors, it) } } ?: colors
    SideEffect {
        onPreviewColors(liveColors.takeIf { interactive && slotId == catalog.selectedId && it != original })
    }
    val preview = remember(colors, savedPalette) { if (colorsChanged) customPalette(colors) else savedPalette }
    val changed = slot == null || colorsChanged || trimmedName != originalName
    val checkDuplicate = slot == null || colorsChanged
    val duplicate = remember(catalog, colors, slotId, system, checkDuplicate) {
        checkDuplicate && catalog.hasColorPair(colors, slotId) { paletteForTheme(it, system).asThemeColors() }
    }
    val title = stringResource(R.string.theme_creator)
    val inputMode = LocalInputModeManager.current
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(interactive) {
        if (interactive && inputMode.inputMode == InputMode.Keyboard) closeFocus.requestFocus()
    }
    val closeWheel = {
        wheelPreview = null
        editor = null
    }
    BackHandler(interactive) {
        if (editor != null) closeWheel() else onDismiss()
    }

    AnimatedContent(
        targetState = editor,
        modifier = modifier.semantics { paneTitle = title },
        transitionSpec = {
            val direction = if (targetState == null) -1 else 1
            (slideInHorizontally(tween(230)) { direction * it / 4 } + fadeIn(tween(180))) togetherWith
                (slideOutHorizontally(tween(230)) { -direction * it / 4 } + fadeOut(tween(150)))
        },
        label = "Theme color page"
    ) { page ->
        Column(
            Modifier.fillMaxWidth().screenInput(interactive && page == editor)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (page != null) {
                ColorWheelPage(
                    title = stringResource(page.label),
                    initialColor = page.read(colors),
                    onBack = closeWheel,
                    onPreview = { if (page == editor) wheelPreview = it },
                    onDone = { color ->
                        draft = page.write(colors, color)
                        closeWheel()
                    }
                )
            } else {
                val ink = MaterialTheme.colorScheme.onSurface
                val outlinedActions = ButtonDefaults.outlinedButtonColors(contentColor = ink)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { draftName = it.lineSequence().joinToString(" ") },
                        modifier = Modifier.weight(1f),
                        label = { Text(stringResource(R.string.theme_name)) },
                        singleLine = true,
                        isError = trimmedName.isEmpty(),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedLabelColor = ink,
                            focusedBorderColor = ink,
                            cursorColor = ink
                        )
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.focusRequester(closeFocus).size(paletteTargetSize)) {
                        Icon(painterResource(R.drawable.symbol_close), stringResource(R.string.theme_close))
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (role in EditableColor.entries) {
                            OutlinedButton(
                                onClick = { editor = role },
                                modifier = Modifier.fillMaxWidth().heightIn(min = paletteTargetSize),
                                colors = outlinedActions
                            ) {
                                Box(Modifier.size(14.dp).background(Color(role.read(colors)), CircleShape)
                                    .border(1.dp, ink.copy(alpha = .6f), CircleShape))
                                Text(stringResource(role.label), Modifier.padding(start = 6.dp))
                            }
                        }
                    }
                    ThemePreview(preview, Modifier.weight(1f))
                }
                if (changed && duplicate) {
                    Text(
                        stringResource(R.string.theme_duplicate),
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            draft = null
                            draftName = null
                        },
                        enabled = colorsChanged || name != originalName,
                        modifier = Modifier.weight(1f).heightIn(min = paletteTargetSize),
                        colors = outlinedActions
                    ) { Text(stringResource(R.string.theme_revert)) }
                    Button(
                        onClick = {
                            val savedName = trimmedName.takeUnless { slot != null && it == defaultName }
                            onSave(slotId, colors, savedName)?.let { id ->
                                slotId = id
                                draft = colors
                                draftName = trimmedName
                            }
                        },
                        enabled = changed && !duplicate && trimmedName.isNotEmpty(),
                        modifier = Modifier.weight(1f).heightIn(min = paletteTargetSize)
                    ) { Text(stringResource(R.string.theme_save)) }
                }
            }
        }
    }
}

@Composable
private fun ThemePreview(palette: MinesweeperPalette, modifier: Modifier) {
    Surface(
        modifier, shape = MaterialTheme.shapes.medium, color = palette.background, contentColor = palette.text,
        border = BorderStroke(1.dp, palette.text.copy(alpha = .35f))
    ) {
        Column(
            Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(stringResource(R.string.theme_preview), style = MaterialTheme.typography.labelLarge)
            Box(
                Modifier.background(palette.accent, MaterialTheme.shapes.small)
                    .sizeIn(minWidth = 28.dp, minHeight = 28.dp).padding(horizontal = 3.dp, vertical = 2.dp),
                Alignment.Center
            ) {
                Text("Aa", color = palette.onAccent, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
