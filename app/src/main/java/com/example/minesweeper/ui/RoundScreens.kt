package com.example.minesweeper.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.res.colorResource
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
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun StartScreen(
    difficulty: Difficulty,
    onDifficultyChange: (Difficulty) -> Unit,
    onNewGame: () -> Unit,
    onResume: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val icon: @Composable () -> Unit = {
            Image(
                painterResource(R.drawable.ic_mine), null,
                Modifier.size(128.dp).clip(RoundedCornerShape(30.dp))
                    .background(colorResource(R.color.minesweeper_icon_background))
            )
        }
        val controls: @Composable () -> Unit = {
            NextRoundActions(difficulty, onDifficultyChange, onNewGame, onResume = onResume)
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
    enabled: Boolean = true
) {
    Column(modifier.widthIn(max = 300.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DifficultyStepper(difficulty, onDifficultyChange, enabled)
        Button(onClick = onNewGame, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(R.string.new_game))
        }
        if (onResume != null) {
            OutlinedButton(onClick = onResume, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.resume_round))
            }
        }
    }
}

@Composable
private fun DifficultyStepper(difficulty: Difficulty, onDifficultyChange: (Difficulty) -> Unit, enabled: Boolean) {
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
        IconButton(
            onClick = { onDifficultyChange(choices[difficulty.ordinal - 1]) },
            modifier = Modifier.semantics { contentDescription = lowerLabel },
            enabled = enabled && difficulty.ordinal > 0
        ) {
            Icon(painterResource(R.drawable.symbol_chevron_left), null)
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
        IconButton(
            onClick = { onDifficultyChange(choices[difficulty.ordinal + 1]) },
            modifier = Modifier.semantics { contentDescription = raiseLabel },
            enabled = enabled && difficulty.ordinal < choices.lastIndex
        ) {
            Icon(painterResource(R.drawable.symbol_chevron_right), null)
        }
    }
}

@Composable
internal fun WinResults(
    difficulty: Difficulty,
    matches: List<MatchResult>,
    language: AppLanguage,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = remember(language) {
        DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag(language.tag))
    }
    Surface(modifier, shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.result_won), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(R.string.round_summary, stringResource(difficulty.label), stringResource(R.string.recent_matches)),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                matches.forEachIndexed { index, match ->
                    val colors = MaterialTheme.colorScheme
                    Surface(
                        color = if (index == 0) colors.primaryContainer else colors.surfaceContainer,
                        contentColor = if (index == 0) colors.onPrimaryContainer else colors.onSurface,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stringResource(
                                    R.string.round_summary, stringResource(match.outcome.label),
                                    formatter.format(Date(match.completedAtMillis))
                                ),
                                Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium
                            )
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
