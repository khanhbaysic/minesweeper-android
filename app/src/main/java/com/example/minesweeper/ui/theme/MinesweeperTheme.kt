package com.example.minesweeper.ui.theme

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.util.lerp
import com.example.minesweeper.data.ThemeMode

private const val DARK_TEXT_ACCENT_TINT = .40f
private const val LIGHT_TEXT_ACCENT_TINT = .25f

internal data class MinesweeperPalette(
    val accent: Color,
    val background: Color,
    val baseText: Color,
    val onAccent: Color
) {
    // Dark text needs a stronger blend for the hue to show on a bright surface.
    private val textAccentTint = lerp(DARK_TEXT_ACCENT_TINT, LIGHT_TEXT_ACCENT_TINT, baseText.luminance())
    val text: Color = Color(
        red = lerp(baseText.red, accent.red, textAccentTint),
        green = lerp(baseText.green, accent.green, textAccentTint),
        blue = lerp(baseText.blue, accent.blue, textAccentTint),
        alpha = baseText.alpha
    )
    val flaggedCellBackground: Color = lerp(background, accent, .24f)
    val panelBackground: Color get() = background.copy(alpha = .88f)
    val victoryOutline: Color? = background.takeIf { contrastRatio(text, accent) < 3f }
    val settingsTitleColor: Color
        get() {
            val minimumContrast = 4.5f
            if (contrastRatio(accent, background) >= minimumContrast) return accent

            val neutral = if (prefersLightInk(background)) Color.White else Color.Black
            var low = 0f
            var high = 1f
            repeat(8) {
                val blend = (low + high) / 2f
                if (contrastRatio(lerp(accent, neutral, blend), background) >= minimumContrast) {
                    high = blend
                } else {
                    low = blend
                }
            }
            return lerp(accent, neutral, high)
        }
}

private val LightBackground = Color(0xFFF6F6F4)
private val DarkBackground = Color(0xFF101720)
internal val detonationBackground = Color(0xFFC52D3F)
internal val detonationInk = Color.White

internal val LightPalette = MinesweeperPalette(
    accent = Color(0xFF7EA9BE),
    background = LightBackground,
    baseText = Color.Black,
    onAccent = Color.Black
)

internal val DarkPalette = MinesweeperPalette(
    accent = Color(0xFF3D9CBD),
    background = DarkBackground,
    baseText = Color.White,
    onAccent = DarkBackground
)

internal val LocalPalette = staticCompositionLocalOf<State<MinesweeperPalette>> { mutableStateOf(LightPalette) }
internal val LocalSystemPalette = compositionLocalOf { LightPalette }
private val LocalThemeScheme = staticCompositionLocalOf<State<ColorScheme>> {
    mutableStateOf(ThemeSchemes.getValue(ThemeMode.LIGHT))
}

private val themeColorTween = tween<Color>(durationMillis = 400)

private fun colorPreset(accent: Long, background: Long, dark: Boolean): MinesweeperPalette {
    val surface = Color(background)
    return MinesweeperPalette(
        accent = Color(accent),
        background = surface,
        baseText = if (dark) Color(0xFFF7F7F7) else Color(0xFF111111),
        onAccent = surface
    )
}

internal val ThemePalettes = mapOf(
    ThemeMode.LIGHT to LightPalette,
    ThemeMode.DARK to DarkPalette,
    ThemeMode.IRIS to colorPreset(0xFF5B5BD6, 0xFFF8F8FF, dark = false),
    ThemeMode.ROSE to colorPreset(0xFFC2298A, 0xFFFEF7FB, dark = false),
    ThemeMode.COPPER to colorPreset(0xFFF76B15, 0xFF17120E, dark = true),
    ThemeMode.MINT to colorPreset(0xFF86EAD4, 0xFF0E1515, dark = true),
    ThemeMode.GALAXY to colorPreset(0xFFFF4FD8, 0xFF291F43, dark = true),
    ThemeMode.SEABED to colorPreset(0xFF7DFF3A, 0xFF0D2847, dark = true)
)

internal val ThemeSchemes = ThemePalettes.mapValues { (_, palette) -> palette.colorScheme() }

internal fun readSystemPalette(context: Context): MinesweeperPalette {
    val nightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    val dark = nightMode == Configuration.UI_MODE_NIGHT_YES
    val fallback = ThemePalettes.getValue(ThemeMode.SYSTEM.resolved(dark))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return fallback

    val scheme = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    return fallback.copy(
        accent = scheme.primary,
        background = scheme.surface,
        baseText = scheme.onSurface,
        onAccent = scheme.onPrimary
    )
}

internal fun paletteForTheme(mode: ThemeMode, system: MinesweeperPalette): MinesweeperPalette =
    if (mode == ThemeMode.SYSTEM) system else ThemePalettes.getValue(mode)

internal fun contrastRatio(first: Color, second: Color): Float {
    val a = first.luminance()
    val b = second.luminance()
    return (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
}

internal fun prefersLightInk(background: Color) = background.luminance() < .179f

// Map all Material roles so defaults from other palettes cannot leak into controls.
private fun MinesweeperPalette.colorScheme() = lightColorScheme(
    primary = accent,
    onPrimary = onAccent,
    primaryContainer = accent,
    onPrimaryContainer = onAccent,
    inversePrimary = accent,
    secondary = accent,
    onSecondary = onAccent,
    secondaryContainer = accent,
    onSecondaryContainer = onAccent,
    tertiary = accent,
    onTertiary = onAccent,
    tertiaryContainer = accent,
    onTertiaryContainer = onAccent,
    background = background,
    onBackground = text,
    surface = background,
    onSurface = text,
    surfaceVariant = background,
    onSurfaceVariant = text,
    surfaceTint = text,
    inverseSurface = text,
    inverseOnSurface = background,
    error = text,
    onError = background,
    errorContainer = background,
    onErrorContainer = text,
    outline = text.copy(alpha = .45f),
    outlineVariant = text.copy(alpha = .19f),
    scrim = onAccent,
    surfaceBright = background,
    surfaceDim = background,
    surfaceContainer = background,
    surfaceContainerHigh = background,
    surfaceContainerHighest = background,
    surfaceContainerLow = background,
    surfaceContainerLowest = background,
    primaryFixed = accent,
    primaryFixedDim = accent,
    onPrimaryFixed = onAccent,
    onPrimaryFixedVariant = onAccent,
    secondaryFixed = accent,
    secondaryFixedDim = accent,
    onSecondaryFixed = onAccent,
    onSecondaryFixedVariant = onAccent,
    tertiaryFixed = accent,
    tertiaryFixedDim = accent,
    onTertiaryFixed = onAccent,
    onTertiaryFixedVariant = onAccent
)

@Composable
internal fun ProvideAnimatedPalette(
    mode: ThemeMode,
    onBackgroundChanged: (Color) -> Unit,
    content: @Composable () -> Unit
) {
    val target = paletteForTheme(mode, LocalSystemPalette.current)
    val transition = updateTransition(target, label = "Theme")
    val accent = transition.animateColor({ themeColorTween }, label = "Accent") { it.accent }
    val background = transition.animateColor({ themeColorTween }, label = "Background") {
        it.background
    }
    val baseText = transition.animateColor({ themeColorTween }, label = "Base text") { it.baseText }
    val onAccent = transition.animateColor({ themeColorTween }, label = "Text on accent") {
        it.onAccent
    }
    val palette = remember(accent, background, baseText, onAccent) {
        derivedStateOf {
            MinesweeperPalette(accent.value, background.value, baseText.value, onAccent.value)
        }
    }
    val scheme = remember(palette) { derivedStateOf { palette.value.colorScheme() } }
    val boardRipple = remember(palette) { ripple(ColorProducer { palette.value.text }) }
    UpdateWindowBackground(background, onBackgroundChanged)
    CompositionLocalProvider(
        LocalPalette provides palette,
        LocalThemeScheme provides scheme,
        LocalIndication provides boardRipple,
        content = content
    )
}

@Composable
private fun UpdateWindowBackground(background: State<Color>, onBackgroundChanged: (Color) -> Unit) {
    val color = background.value
    SideEffect { onBackgroundChanged(color) }
}

// Keep Material's changing color scheme around the controls, outside the board subtree.
@Composable
internal fun PaletteMaterialTheme(content: @Composable () -> Unit) {
    val scheme = LocalThemeScheme.current.value
    MaterialTheme(colorScheme = scheme, typography = MinesweeperTypography) {
        CompositionLocalProvider(LocalContentColor provides scheme.onBackground, content = content)
    }
}
