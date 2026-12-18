package com.example.minesweeper

import android.content.res.Configuration
import android.graphics.Color.TRANSPARENT
import android.graphics.drawable.ColorDrawable
import android.media.AudioAttributes
import android.os.Build
import android.os.Bundle
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.minesweeper.ui.MinesweeperApp
import com.example.minesweeper.ui.theme.DarkPalette
import com.example.minesweeper.ui.theme.LocalSystemPalette
import com.example.minesweeper.ui.theme.asThemeColors
import com.example.minesweeper.ui.theme.paletteForTheme
import com.example.minesweeper.ui.theme.prefersLightInk
import com.example.minesweeper.ui.theme.readSystemPalette
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val model by lazy { ViewModelProvider(this)[GameViewModel::class.java] }
    private val windowBackground = ColorDrawable()
    private var lightSystemBarIcons: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialTheme = model.state.value.themes.selected
        applyAppearance(paletteForTheme(initialTheme, readSystemPalette(this)).background)
        window.setBackgroundDrawable(windowBackground)
        setContent {
            val state = model.state.collectAsStateWithLifecycle().value
            val configuration = LocalConfiguration.current
            val systemPalette = remember(configuration) { readSystemPalette(this) }
            val localizedResources = remember(configuration, state.language) {
                val locale = Locale.forLanguageTag(state.language.tag)
                createConfigurationContext(Configuration().apply { setLocale(locale) }).resources
            }
            CompositionLocalProvider(
                LocalResources provides localizedResources,
                LocalLayoutDirection provides LayoutDirection.Ltr,
                LocalSystemPalette provides systemPalette
            ) {
                MinesweeperApp(
                    state = state,
                    onTap = { index ->
                        if (model.tap(index)) vibrateDetonation()
                    },
                    onFlag = model::flag,
                    onSelectFlagMode = model::selectFlagMode,
                    onNewGame = model::newGame,
                    onThemeSelected = model::selectTheme,
                    onThemeSaved = { id, colors, name ->
                        model.saveTheme(id, colors, name) { paletteForTheme(it, systemPalette).asThemeColors() }
                    },
                    onThemeDeleted = model::deleteTheme,
                    onThemeMoved = model::moveTheme,
                    onThemeBackgroundChanged = ::applyAppearance,
                    onLanguageSelected = model::selectLanguage,
                    onHome = model::showHome,
                    onResume = model::resumeRound,
                    onCameraCheckpoint = model::checkpointCamera
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrateDetonation() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else getSystemService(Vibrator::class.java)
        if (vibrator?.hasVibrator() != true) return

        val amplitude = if (vibrator.hasAmplitudeControl()) 255 else VibrationEffect.DEFAULT_AMPLITUDE
        val pulse = VibrationEffect.createOneShot(100, amplitude)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            vibrator.vibrate(pulse, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH))
        } else if (Settings.System.getInt(contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) != 0) {
            val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build()
            vibrator.vibrate(pulse, attributes)
        }
    }

    private fun applyAppearance(background: Color) {
        windowBackground.color = background.toArgb()
        val lightIcons = prefersLightInk(background)
        if (lightIcons == lightSystemBarIcons) return
        lightSystemBarIcons = lightIcons
        val style = if (lightIcons) SystemBarStyle.dark(TRANSPARENT)
            else SystemBarStyle.light(TRANSPARENT, DarkPalette.background.toArgb())
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    override fun onStart() { super.onStart(); model.setForeground(true) }
    override fun onStop() { model.setForeground(false); super.onStop() }
}
