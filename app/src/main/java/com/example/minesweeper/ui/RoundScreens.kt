package com.example.minesweeper.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.minesweeper.R
import com.example.minesweeper.data.AppLanguage
import com.example.minesweeper.data.MatchResult
import com.example.minesweeper.game.Difficulty
import com.example.minesweeper.ui.theme.LocalPalette
import java.text.DateFormat
import java.util.Date
import java.util.Locale

private val mainMenuControlSpacing = 20.dp

@Composable
internal fun StartScreen(
    difficulty: Difficulty,
    onDifficultyChange: (Difficulty) -> Unit,
    onNewGame: () -> Unit,
    onResume: (() -> Unit)?,
    settingsGear: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    newGameButtonModifier: Modifier = Modifier
) {
    val palette = LocalPalette.current.value
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val icon: @Composable () -> Unit = {
            Icon(
                painterResource(R.drawable.ic_mine), null,
                Modifier.size(128.dp).clip(RoundedCornerShape(30.dp))
                    .background(palette.accent),
                tint = palette.onAccent
            )
        }
        val controls: @Composable () -> Unit = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(mainMenuControlSpacing)
            ) {
                NextRoundActions(
                    difficulty, onDifficultyChange, onNewGame,
                    onResume = onResume,
                    isMainMenu = true,
                    newGameButtonModifier = newGameButtonModifier
                )
                settingsGear()
            }
        }
        if (maxWidth >= 520.dp && maxWidth > maxHeight * 1.25f) {
            Row(
                Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(52.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                icon()
                controls()
            }
        } else {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                icon()
                controls()
            }
        }
    }
}

@Composable
internal fun NextRoundActions(
    difficulty: Difficulty,
    onDifficultyChange: (Difficulty) -> Unit,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier,
    onResume: (() -> Unit)? = null,
    enabled: Boolean = true,
    isMainMenu: Boolean = false,
    newGameButtonModifier: Modifier = Modifier
) {
    val spacing = if (isMainMenu) mainMenuControlSpacing else 8.dp
    Column(modifier.widthIn(max = 300.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing)) {
        DifficultyStepper(difficulty, onDifficultyChange, enabled, outlineArrows = isMainMenu)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (isMainMenu) {
                OutlinedRoundAction(R.string.new_game, onNewGame, newGameButtonModifier, enabled)
            } else {
                Button(
                    onClick = onNewGame,
                    enabled = enabled,
                    modifier = newGameButtonModifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.new_game))
                }
            }
            if (onResume != null) OutlinedRoundAction(R.string.resume_round, onResume)
        }
    }
}

@Composable
private fun OutlinedRoundAction(
    @StringRes label: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    ) {
        Text(stringResource(label))
    }
}

@Composable
private fun DifficultyStepper(
    difficulty: Difficulty,
    onDifficultyChange: (Difficulty) -> Unit,
    enabled: Boolean,
    outlineArrows: Boolean
) {
    val choices = Difficulty.entries
    val selectedLabel = stringResource(difficulty.label)
    val selectorLabel = stringResource(R.string.difficulty)
    val lowerLabel = stringResource(R.string.easier_difficulty)
    val raiseLabel = stringResource(R.string.harder_difficulty)
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DifficultyArrow(
            R.drawable.symbol_chevron_left,
            lowerLabel,
            enabled = enabled && difficulty.ordinal > 0,
            outlined = outlineArrows
        ) {
            onDifficultyChange(choices[difficulty.ordinal - 1])
        }
        AnimatedContent(
            targetState = difficulty,
            modifier = Modifier.weight(1f).clipToBounds().clearAndSetSemantics {
                contentDescription = "$selectorLabel, $selectedLabel"
                liveRegion = LiveRegionMode.Polite
            },
            contentAlignment = Alignment.Center,
            transitionSpec = {
                val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                slideInHorizontally(tween(220)) { it * direction } togetherWith
                    slideOutHorizontally(tween(220)) { -it * direction }
            },
            label = "Difficulty selection"
        ) { target ->
            Text(
                stringResource(target.label), modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center, style = MaterialTheme.typography.titleLarge,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        DifficultyArrow(
            R.drawable.symbol_chevron_right,
            raiseLabel,
            enabled = enabled && difficulty.ordinal < choices.lastIndex,
            outlined = outlineArrows
        ) {
            onDifficultyChange(choices[difficulty.ordinal + 1])
        }
    }
}

@Composable
private fun DifficultyArrow(
    @DrawableRes icon: Int,
    label: String,
    enabled: Boolean,
    outlined: Boolean,
    onClick: () -> Unit
) {
    val outline = if (outlined) {
        val outlineColor = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 1f else 0.38f)
        Modifier.size(menuIconButtonSize).border(1.dp, outlineColor, CircleShape)
    } else {
        Modifier
    }
    IconButton(
        onClick = onClick,
        modifier = outline.semantics { contentDescription = label },
        enabled = enabled
    ) {
        Icon(painterResource(icon), contentDescription = null)
    }
}

@Composable
internal fun WinResults(
    difficulty: Difficulty,
    matches: List<MatchResult>,
    language: AppLanguage,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier
) {
    val formatter = remember(language) {
        DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag(language.tag))
    }
    val difficultyLabel = stringResource(difficulty.label)
    val palette = LocalPalette.current.value
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = palette.panelBackground,
        contentColor = palette.text,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.result_won),
                modifier = Modifier.align(Alignment.CenterHorizontally).then(titleModifier),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                stringResource(R.string.recent_matches),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                matches.forEachIndexed { index, match ->
                    Surface(
                        color = if (index == 0) palette.accent else Color.Transparent,
                        contentColor = if (index == 0) palette.onAccent else palette.text,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    stringResource(R.string.round_summary, difficultyLabel, stringResource(match.outcome.label)),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(formatter.format(Date(match.completedAtMillis)), style = MaterialTheme.typography.bodySmall)
                            }
                            Text(formatTime(match.seconds), fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.close))
            }
        }
    }
}
