package com.example.minesweeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.minesweeper.ui.MinesweeperApp
import com.example.minesweeper.data.GameStore
import com.example.minesweeper.data.ThemeMode
import com.example.minesweeper.ui.theme.themeBackground

class MainActivity : ComponentActivity() {
    private val model by lazy { ViewModelProvider(this)[GameViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyAppearance(GameStore(this).themeMode())
        setContent {
            val state = model.state.collectAsStateWithLifecycle().value
            LaunchedEffect(state.themeMode) { applyAppearance(state.themeMode) }
            MinesweeperApp(state, model::tap, model::flag, model::toggleMode, model::newGame,
                model::selectTheme)
        }
    }

    private fun applyAppearance(mode: ThemeMode) {
        val background = themeBackground(mode).toArgb()
        val style = if (mode == ThemeMode.DARK) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.rgb(32, 60, 55))
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(background))
    }

    override fun onStart() { super.onStart(); model.setForeground(true) }
    override fun onStop() { model.setForeground(false); super.onStop() }
}
