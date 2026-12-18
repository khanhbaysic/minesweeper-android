package com.example.minesweeper

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.minesweeper.data.AppLanguage
import com.example.minesweeper.data.BoardCamera
import com.example.minesweeper.data.GameStore
import com.example.minesweeper.data.MatchResult
import com.example.minesweeper.data.Record
import com.example.minesweeper.data.ThemeCatalog
import com.example.minesweeper.data.ThemeChoice
import com.example.minesweeper.data.ThemeColors
import com.example.minesweeper.data.recordCompletion
import com.example.minesweeper.game.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CellReveal(val origin: Int, val isFirst: Boolean)

data class GameUiState(
    val game: GameState = GameState(),
    val seconds: Int = 0,
    val flagMode: Boolean = false,
    val records: Map<Difficulty, Record> = emptyMap(),
    val themes: ThemeCatalog = ThemeCatalog.defaults(),
    val language: AppLanguage = AppLanguage.ENGLISH,
    val roundId: Int = 0,
    val boardOpen: Boolean = false,
    val recentMatches: Map<Difficulty, List<MatchResult>> = emptyMap(),
    val cellReveal: CellReveal? = null,
    val camera: BoardCamera? = null
) {
    val canResume: Boolean
        get() = game.status == GameStatus.PLAYING || (game.status == GameStatus.READY && game.flags > 0)
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = MinesweeperGame()
    private val store = GameStore(application)
    private val saved = store.load()
    private val mutableState = MutableStateFlow(GameUiState(
        game = saved?.game ?: GameState(), seconds = saved?.seconds ?: 0, flagMode = saved?.flagMode ?: false,
        records = store.records(),
        themes = store.themeCatalog(), language = store.language(), recentMatches = store.recentMatches(),
        camera = saved?.camera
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
        val current = state.value
        if (!current.boardOpen || current.game.finished || current.flagMode == enabled) return
        mutableState.value = current.copy(flagMode = enabled)
        store.saveFlagMode(enabled)
    }

    fun showHome() {
        if (!state.value.boardOpen) return
        updateClock()
        mutableState.value = state.value.copy(boardOpen = false)
        updateTicker()
        persist()
    }

    fun resumeRound() {
        if (!state.value.canResume) return
        mutableState.value = state.value.copy(boardOpen = true)
        updateTicker()
    }

    fun checkpointCamera(roundId: Int, camera: BoardCamera) {
        val current = state.value
        if (roundId != current.roundId || !current.boardOpen || !current.canResume || camera == current.camera) return
        mutableState.value = current.copy(camera = camera)
        store.saveCamera(camera)
    }

    fun selectTheme(id: String) = updateThemes { it.select(id) }

    fun saveTheme(id: String?, colors: ThemeColors, name: String?, colorsOf: (ThemeChoice) -> ThemeColors): String? {
        val current = state.value.themes
        val next = current.save(id, colors, name, colorsOf)
        if (next == current) return null
        updateThemes { next }
        return id ?: next.selectedId
    }

    fun deleteTheme(id: String) = updateThemes { it.delete(id) }

    fun moveTheme(id: String, destination: Int) = updateThemes { it.move(id, destination) }

    private inline fun updateThemes(change: (ThemeCatalog) -> ThemeCatalog) {
        val current = state.value
        val themes = change(current.themes)
        if (themes == current.themes) return
        store.saveThemeCatalog(themes)
        mutableState.value = current.copy(themes = themes)
    }

    fun selectLanguage(language: AppLanguage) {
        if (language == state.value.language) return
        mutableState.value = state.value.copy(language = language)
        store.saveLanguage(language)
    }

    fun tap(index: Int): Boolean {
        val current = state.value
        val game = current.game
        if (!current.boardOpen || game.finished || index !in game.cells.indices) return false
        if (current.flagMode && !game.cells[index].revealed) {
            flag(index)
            return false
        }
        val next = engine.reveal(game, index)
        changeBoard(next, revealOrigin = index)
        return next.status == GameStatus.LOST
    }

    fun flag(index: Int) { changeBoard(engine.toggleFlag(state.value.game, index)) }

    fun newGame(difficulty: Difficulty = state.value.game.difficulty) {
        updateClock()
        ticker?.cancel()
        ticker = null
        remainderMillis = 0
        val current = state.value
        mutableState.value = current.copy(
            game = engine.newGame(difficulty), seconds = 0, flagMode = false,
            roundId = current.roundId + 1, boardOpen = true, cellReveal = null, camera = null
        )
        persist()
    }

    private fun changeBoard(game: GameState, revealOrigin: Int? = null) {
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
        val history = before.recentMatches.recordCompletion(before.game, game, before.seconds, System.currentTimeMillis())
        mutableState.value = before.copy(
            game = game, records = records, recentMatches = history,
            cellReveal = revealOrigin?.let { CellReveal(it, before.game.status == GameStatus.READY) }
                ?: before.cellReveal
        )
        updateTicker()
        persist()
    }

    private fun updateTicker() {
        val current = state.value
        val shouldRun = foreground && current.boardOpen && current.game.status == GameStatus.PLAYING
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

    private fun persist() = with(state.value) {
        store.save(game, seconds, records, recentMatches, camera.takeIf { canResume }, flagMode && canResume)
    }
}
