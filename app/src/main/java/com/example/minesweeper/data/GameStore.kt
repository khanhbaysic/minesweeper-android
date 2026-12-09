package com.example.minesweeper.data

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import com.example.minesweeper.game.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class Record(val played: Int = 0, val won: Int = 0, val bestSeconds: Int? = null)
private data class SavedGame(val game: GameState, val seconds: Int)

internal data class SavedSession(
    val game: GameState,
    val seconds: Int,
    val records: Map<Difficulty, Record>,
    val recentMatches: Map<Difficulty, List<MatchResult>>
)

/** One atomic preference edit stores the board and its result, preventing duplicate records. */
class GameStore(context: Context) {
    private val preferences = context.getSharedPreferences("minesweeper", Context.MODE_PRIVATE)

    fun themeMode(): ThemeMode = runCatching {
        ThemeMode.valueOf(preferences.getString("theme_mode", null) ?: return ThemeMode.SYSTEM)
    }.getOrDefault(ThemeMode.SYSTEM)

    fun saveThemeMode(mode: ThemeMode) {
        preferences.edit().putString("theme_mode", mode.name).apply()
    }

    fun language(): AppLanguage = runCatching {
        val tag = preferences.getString("language", null)
        AppLanguage.entries.firstOrNull { it.tag == tag } ?: AppLanguage.ENGLISH
    }.getOrDefault(AppLanguage.ENGLISH)

    fun saveLanguage(language: AppLanguage) {
        preferences.edit().putString("language", language.tag).apply()
    }

    private fun records(): Map<Difficulty, Record> = Difficulty.entries.associateWith { difficulty ->
        val prefix = difficulty.name
        Record(
            preferences.getInt("${prefix}_played", 0),
            preferences.getInt("${prefix}_won", 0),
            preferences.getInt("${prefix}_best", -1).takeIf { it >= 0 }
        )
    }

    private fun recentMatches(): Map<Difficulty, List<MatchResult>> {
        val history = runCatching { JSONObject(preferences.getString("match_history", null) ?: return emptyMap()) }
            .getOrNull() ?: return emptyMap()
        return Difficulty.entries.associateWith { difficulty ->
            val entries = history.optJSONArray(difficulty.name) ?: return@associateWith emptyList()
            buildList {
                for (index in 0 until entries.length()) {
                    val row = entries.optJSONObject(index) ?: continue
                    val outcome = when (row.optString("outcome")) {
                        GameStatus.WON.name -> GameStatus.WON
                        GameStatus.LOST.name -> GameStatus.LOST
                        else -> continue
                    }
                    val seconds = row.optInt("seconds", -1)
                    val completedAt = row.optLong("completed_at", -1)
                    if (seconds < 0 || completedAt < 0) continue
                    add(MatchResult(outcome, seconds, completedAt))
                    if (size == RECENT_MATCH_LIMIT) break
                }
            }
        }
    }

    internal fun loadSession(): SavedSession {
        latestSession?.let { return it }
        val saved = load()
        return SavedSession(saved?.game ?: GameState(), saved?.seconds ?: 0, records(), recentMatches())
    }

    fun save(
        game: GameState,
        seconds: Int,
        records: Map<Difficulty, Record>,
        recentMatches: Map<Difficulty, List<MatchResult>>
    ) {
        enqueue(this, SavedSession(game, seconds, records, recentMatches))
    }

    @SuppressLint("ApplySharedPref") // The writer is already on IO and completes each edit in order.
    private fun writeSession(session: SavedSession) {
        val (game, seconds, records, recentMatches) = session
        val cells = JSONArray()
        game.cells.forEach { cell ->
            cells.put(JSONObject().put("mine", cell.mine).put("adjacent", cell.adjacent)
                .put("revealed", cell.revealed).put("flagged", cell.flagged))
        }
        val json = JSONObject().put("difficulty", game.difficulty.name)
            .put("status", game.status.name).put("exploded", game.explodedIndex)
            .put("seconds", seconds).put("cells", cells)
        val history = JSONObject()
        recentMatches.forEach { (difficulty, results) ->
            val entries = JSONArray()
            results.forEach { match ->
                entries.put(JSONObject().put("outcome", match.outcome.name)
                    .put("seconds", match.seconds).put("completed_at", match.completedAtMillis))
            }
            history.put(difficulty.name, entries)
        }
        val saved = preferences.edit().apply {
            putString("game", json.toString())
            putString("match_history", history.toString())
            records.forEach { (difficulty, record) ->
                putInt("${difficulty.name}_played", record.played)
                putInt("${difficulty.name}_won", record.won)
                putInt("${difficulty.name}_best", record.bestSeconds ?: -1)
            }
        }.commit()
        if (!saved) Log.w("GameStore", "Could not write Minesweeper session")
    }

    private fun load(): SavedGame? = runCatching {
        val json = JSONObject(preferences.getString("game", null) ?: return null)
        val difficulty = Difficulty.valueOf(json.getString("difficulty"))
        val array = json.getJSONArray("cells")
        require(difficulty.acceptsCellCount(array.length()))
        val cells = List(array.length()) { i ->
            val cell = array.getJSONObject(i)
            Cell(cell.getBoolean("mine"), cell.getInt("adjacent"), cell.getBoolean("revealed"), cell.getBoolean("flagged"))
        }
        SavedGame(GameState(difficulty, cells, GameStatus.valueOf(json.getString("status")), json.getInt("exploded")),
            json.getInt("seconds").coerceAtLeast(0))
    }.getOrNull()

    private companion object {
        private data class SaveRequest(val store: GameStore, val session: SavedSession)

        // Every snapshot includes the complete session, so a newer pending save can replace an older one.
        private val saves = Channel<SaveRequest>(Channel.CONFLATED)
        @Volatile private var latestSession: SavedSession? = null

        init {
            CoroutineScope(Dispatchers.IO).launch {
                for (request in saves) request.store.writeSession(request.session)
            }
        }

        @Synchronized
        private fun enqueue(store: GameStore, session: SavedSession) {
            latestSession = session
            saves.trySend(SaveRequest(store, session))
        }
    }
}
