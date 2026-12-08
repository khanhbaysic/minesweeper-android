package com.example.minesweeper.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
    val clues: List<Color>
)

val LightBoardColors = BoardColors(
    frame = Color(0xFFD7E0F5), covered = Color(0xFF3765E1), opened = Color(0xFFEBF0FA),
    flag = Color(0xFFFFD16D), flagInk = Color(0xFF2B220B),
    explosion = Color(0xFFC52D3F), explosionInk = Color.White,
    wrongFlag = Color(0xFFF7DCD4), wrongFlagInk = Color(0xFF972B27),
    mineInk = Color(0xFF182D5A), outline = Color(0xFF2851BD),
    clues = listOf(Color.Transparent, Color(0xFF215E8A), Color(0xFF16614F), Color(0xFF9D302C),
        Color(0xFF674391), Color(0xFF80501E), Color(0xFF17665F), Color(0xFF203C37), Color(0xFF4E5F55))
)

val DarkBoardColors = BoardColors(
    frame = Color(0xFF131C30), covered = Color(0xFF345DC9), opened = Color(0xFF1B253A),
    flag = Color(0xFFFFCC71), flagInk = Color(0xFF2B220B),
    explosion = Color(0xFFC0364D), explosionInk = Color.White,
    wrongFlag = Color(0xFF542F32), wrongFlagInk = Color(0xFFFFB6AA),
    mineInk = Color(0xFFE9EEFF), outline = Color(0xFF5079E2),
    clues = listOf(Color.Transparent, Color(0xFF91CFFF), Color(0xFF8FE0B1), Color(0xFFFFABA3),
        Color(0xFFD8B5FF), Color(0xFFF2CF88), Color(0xFF8BDED9), Color(0xFFE4EEE6), Color(0xFFBDCCBD))
)

val LocalBoardColors = staticCompositionLocalOf { LightBoardColors }

internal val LightScheme = lightColorScheme(
    primary = Color(0xFF234FD4), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE5FF), onPrimaryContainer = Color(0xFF102451),
    background = Color(0xFFF4F6FF), onBackground = Color(0xFF182540),
    surface = Color(0xFFFAFAFF), onSurface = Color(0xFF182540),
    surfaceVariant = Color(0xFFE0E7FB), onSurfaceVariant = Color(0xFF465571),
    secondaryContainer = Color(0xFFDCE5FF), onSecondaryContainer = Color(0xFF102451),
    surfaceContainer = Color(0xFFEBEFFC), surfaceContainerHigh = Color(0xFFE5EAFA),
    outline = Color(0xFF657492), error = Color(0xFFB22337)
)

internal val DarkScheme = darkColorScheme(
    primary = Color(0xFFA7BCFF), onPrimary = Color(0xFF14295D),
    primaryContainer = Color(0xFF233C7E), onPrimaryContainer = Color(0xFFE3EAFF),
    background = Color(0xFF111725), onBackground = Color(0xFFE8EEFF),
    surface = Color(0xFF192237), onSurface = Color(0xFFE8EEFF),
    surfaceVariant = Color(0xFF273451), onSurfaceVariant = Color(0xFFBCC9E6),
    secondaryContainer = Color(0xFF253C70), onSecondaryContainer = Color(0xFFDBE5FF),
    error = Color(0xFFFFB1BD), onError = Color(0xFF650F23),
    outline = Color(0xFF8999BC), surfaceContainer = Color(0xFF1D2942),
    surfaceContainerHigh = Color(0xFF26344F)
)

fun themeBackground(dark: Boolean): Color =
    if (dark) DarkScheme.background else LightScheme.background

@Composable
fun MinesweeperTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = mode.isDark(isSystemInDarkTheme())
    CompositionLocalProvider(LocalBoardColors provides if (dark) DarkBoardColors else LightBoardColors) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = MinesweeperTypography,
            content = content
        )
    }
}
