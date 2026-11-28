package com.example.minesweeper.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.minesweeper.data.ThemeMode

data class BoardColors(
    val frame: Color,
    val covered: Color,
    val opened: Color,
    val flag: Color,
    val flagInk: Color,
    val explosion: Color,
    val explosionInk: Color,
    val wrongFlag: Color,
    val wrongFlagInk: Color,
    val mineInk: Color,
    val outline: Color,
    val bevelLight: Color,
    val bevelShadow: Color,
    val header: Color,
    val headerInk: Color,
    val headerMuted: Color,
    val headerAccent: Color,
    val headerDivider: Color,
    val mineHighlight: Color,
    val clues: List<Color>
)

val LightBoardColors = BoardColors(
    frame = Color(0xFFB8CEC2), covered = Color(0xFF438773), opened = Color(0xFFECF3E9),
    flag = Color(0xFFF8D782), flagInk = Color(0xFF203C37),
    explosion = Color(0xFFBB4A43), explosionInk = Color.White,
    wrongFlag = Color(0xFFF7DCD4), wrongFlagInk = Color(0xFF972B27),
    mineInk = Color(0xFF203C37), outline = Color(0xFF286553),
    bevelLight = Color.White.copy(alpha = .4f), bevelShadow = Color.Black.copy(alpha = .2f),
    header = Color(0xFF203C37), headerInk = Color.White, headerMuted = Color(0xFFBBD7CB),
    headerAccent = Color(0xFFA7EABA), headerDivider = Color(0xFF45645C),
    mineHighlight = Color.White.copy(alpha = .7f),
    clues = listOf(Color.Transparent, Color(0xFF215E8A), Color(0xFF16614F), Color(0xFF9D302C),
        Color(0xFF674391), Color(0xFF80501E), Color(0xFF17665F), Color(0xFF203C37), Color(0xFF4E5F55))
)

val DarkBoardColors = BoardColors(
    frame = Color(0xFF111E1A), covered = Color(0xFF315E50), opened = Color(0xFF202E28),
    flag = Color(0xFFEAC46B), flagInk = Color(0xFF24362D),
    explosion = Color(0xFFAF3437), explosionInk = Color.White,
    wrongFlag = Color(0xFF542F32), wrongFlagInk = Color(0xFFFFB6AA),
    mineInk = Color(0xFFF0F6ED), outline = Color(0xFF78A38F),
    bevelLight = Color(0xFFB8F1D6).copy(alpha = .3f),
    bevelShadow = Color.Black.copy(alpha = .35f),
    header = Color(0xFF1E362D), headerInk = Color(0xFFF0F6ED), headerMuted = Color(0xFFB1CDBD),
    headerAccent = Color(0xFFA7EABA), headerDivider = Color(0xFF4A6758),
    mineHighlight = Color(0xFFB7DDCD),
    clues = listOf(Color.Transparent, Color(0xFF91CFFF), Color(0xFF8FE0B1), Color(0xFFFFABA3),
        Color(0xFFD8B5FF), Color(0xFFF2CF88), Color(0xFF8BDED9), Color(0xFFE4EEE6), Color(0xFFBDCCBD))
)

val LocalBoardColors = staticCompositionLocalOf { LightBoardColors }

private val LightScheme = lightColorScheme(
    primary = Color(0xFF16756A), onPrimary = Color.White,
    background = Color(0xFFF6F7F2), onBackground = Color(0xFF203C37),
    surface = Color(0xFFFAFCF6), onSurface = Color(0xFF203C37),
    onSurfaceVariant = Color(0xFF53685C),
    secondaryContainer = Color(0xFFE3EEE5), onSecondaryContainer = Color(0xFF203C37),
    error = Color(0xFFBB4A43)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF96D9BB), onPrimary = Color(0xFF10392A),
    background = Color(0xFF111B16), onBackground = Color(0xFFE4EEE6),
    surface = Color(0xFF1B2922), onSurface = Color(0xFFE4EEE6),
    surfaceVariant = Color(0xFF34483C), onSurfaceVariant = Color(0xFFBDCCBD),
    secondaryContainer = Color(0xFF294C3B), onSecondaryContainer = Color(0xFFC5F1D5),
    error = Color(0xFFFFB6AA), onError = Color(0xFF640E16),
    outline = Color(0xFF899C8D), surfaceContainer = Color(0xFF24382C),
    surfaceContainerHigh = Color(0xFF2A3E32)
)

fun themeBackground(mode: ThemeMode): Color =
    if (mode == ThemeMode.DARK) DarkScheme.background else LightScheme.background

@Composable
fun MinesweeperTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = mode == ThemeMode.DARK
    CompositionLocalProvider(LocalBoardColors provides if (dark) DarkBoardColors else LightBoardColors) {
        MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, content = content)
    }
}
