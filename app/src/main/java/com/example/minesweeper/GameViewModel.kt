package com.example.minesweeper

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.minesweeper.data.AppLanguage
import com.example.minesweeper.data.GameStore
import com.example.minesweeper.data.Record
import com.example.minesweeper.data.ThemeMode
import com.example.minesweeper.game.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GameUiState(
    val game: GameState = GameState(),
    val seconds: Int = 0,
    val flagMode: Boolean = false,
    val records: Map<Difficulty, Record> = emptyMap(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val roundId: Int = 0
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = MinesweeperGame()
    private val store = GameStore(application)
    private val saved = store.load()
    private val mutableState = MutableStateFlow(GameUiState(
        game = saved?.game ?: GameState(), seconds = saved?.seconds ?: 0, records = store.records(),
        themeMode = store.themeMode(), language = store.language()
    ))
    val state = mutableState.asStateFlow()
    private var foreground = false
    private var ticker: Job? = null
    private var lastTick = 0L
    private var remainderMillis = 0L

    fun setForeground(value: Boolean) {
        if (foreground == value) return
        if (!value) { updateClock(); persist() }
        foreground = value
        updateTicker()
    }

    fun selectFlagMode(enabled: Boolean) {
        mutableState.value = state.value.copy(flagMode = enabled)
    }

    fun selectTheme(mode: ThemeMode) {
        if (mode == state.value.themeMode) return
        mutableState.value = state.value.copy(themeMode = mode)
        store.saveThemeMode(mode)
    }

    fun selectLanguage(language: AppLanguage) {
        if (language == state.value.language) return
        mutableState.value = state.value.copy(language = language)
        store.saveLanguage(language)
    }

    fun tap(index: Int) {
        val current = state.value
        if (current.flagMode && !current.game.cells[index].revealed) flag(index)
        else changeBoard(engine.reveal(current.game, index))
    }

    fun flag(index: Int) { changeBoard(engine.toggleFlag(state.value.game, index)) }

    fun newGame(difficulty: Difficulty = state.value.game.difficulty) {
        updateClock()
        ticker?.cancel()
        ticker = null
        remainderMillis = 0
        val current = state.value
        mutableState.value = current.copy(
            game = engine.newGame(difficulty), seconds = 0, flagMode = false, roundId = current.roundId + 1
        )
        persist()
    }

    private fun changeBoard(game: GameState) {
        if (game == state.value.game) return
        updateClock()
        val before = state.value
        var records = before.records
        // Count a game when its first cell is opened; unfinished games count as attempts.
        if (before.game.status == GameStatus.READY && game.status != GameStatus.READY) {
            val record = records.getValue(game.difficulty)
            records = records + (game.difficulty to record.copy(played = record.played + 1))
        }
        if (!before.game.finished && game.status == GameStatus.WON) {
            val record = records.getValue(game.difficulty)
            records = records + (game.difficulty to record.copy(won = record.won + 1,
                bestSeconds = record.bestSeconds?.let { minOf(it, before.seconds) } ?: before.seconds))
        }
        mutableState.value = before.copy(game = game, records = records)
        updateTicker()
        persist()
    }

    private fun updateTicker() {
        val shouldRun = foreground && state.value.game.status == GameStatus.PLAYING
        if (!shouldRun) { ticker?.cancel(); ticker = null; return }
        if (ticker?.isActive == true) return
        lastTick = SystemClock.elapsedRealtime()
        ticker = viewModelScope.launch {
            while (true) {
                delay(250)
                updateClock()
            }
        }
    }

    private fun updateClock() {
        if (ticker?.isActive != true) return
        val now = SystemClock.elapsedRealtime()
        remainderMillis += now - lastTick
        lastTick = now
        val seconds = (remainderMillis / 1000).toInt()
        if (seconds > 0) {
            remainderMillis %= 1000
            mutableState.value = state.value.copy(seconds = state.value.seconds + seconds)
        }
    }

    private fun persist() = store.save(state.value.game, state.value.seconds, state.value.records)
}
