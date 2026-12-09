package com.example.minesweeper

import android.content.res.Configuration
import android.graphics.Color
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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.minesweeper.ui.MinesweeperApp
import com.example.minesweeper.data.GameStore
import com.example.minesweeper.ui.theme.themeBackground
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val model by lazy { ViewModelProvider(this)[GameViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val systemDark = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES
        applyAppearance(GameStore(this).themeMode().isDark(systemDark))
        setContent {
            val boardUpdates = remember(model) { model.state.map { it.copy(seconds = 0) }.distinctUntilChanged() }
            val clockUpdates = remember(model) { model.state.map { it.seconds }.distinctUntilChanged() }
            val state = boardUpdates.collectAsStateWithLifecycle(model.state.value.copy(seconds = 0)).value
            val elapsedSeconds = clockUpdates.collectAsStateWithLifecycle(model.state.value.seconds)
            val dark = state.themeMode.isDark(isSystemInDarkTheme())
            LaunchedEffect(dark) { applyAppearance(dark) }
            val configuration = LocalConfiguration.current
            val localizedResources = remember(configuration, state.language) {
                val locale = Locale.forLanguageTag(state.language.tag)
                createConfigurationContext(Configuration().apply { setLocale(locale) }).resources
            }
            CompositionLocalProvider(
                LocalResources provides localizedResources,
                LocalLayoutDirection provides LayoutDirection.Ltr
            ) {
                MinesweeperApp(
                    state = state,
                    elapsedSeconds = elapsedSeconds,
                    onTap = { index ->
                        if (model.tap(index)) vibrateDetonation()
                    },
                    onFlag = model::flag,
                    onSelectFlagMode = model::selectFlagMode,
                    onNewGame = model::newGame,
                    onThemeSelected = model::selectTheme,
                    onLanguageSelected = model::selectLanguage,
                    onHome = model::showHome,
                    onResume = model::resumeRound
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

    private fun applyAppearance(dark: Boolean) {
        val background = themeBackground(dark).toArgb()
        val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
            else SystemBarStyle.light(Color.TRANSPARENT, themeBackground(dark = true).toArgb())
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        window.setBackgroundDrawable(ColorDrawable(background))
    }

    override fun onStart() { super.onStart(); model.setForeground(true) }
    override fun onStop() { model.setForeground(false); super.onStop() }
}
