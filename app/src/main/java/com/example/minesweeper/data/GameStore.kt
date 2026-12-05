package com.example.minesweeper.data

import android.content.Context
import com.example.minesweeper.game.*
import org.json.JSONArray
import org.json.JSONObject

data class Record(val played: Int = 0, val won: Int = 0, val bestSeconds: Int? = null)
data class SavedGame(val game: GameState, val seconds: Int)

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

    fun records(): Map<Difficulty, Record> = Difficulty.entries.associateWith { difficulty ->
        val prefix = difficulty.name
        Record(
            preferences.getInt("${prefix}_played", 0),
            preferences.getInt("${prefix}_won", 0),
            preferences.getInt("${prefix}_best", -1).takeIf { it >= 0 }
        )
    }

    fun save(game: GameState, seconds: Int, records: Map<Difficulty, Record>) {
        val cells = JSONArray()
        game.cells.forEach { cell ->
            cells.put(JSONObject().put("mine", cell.mine).put("adjacent", cell.adjacent)
                .put("revealed", cell.revealed).put("flagged", cell.flagged))
        }
        val json = JSONObject().put("difficulty", game.difficulty.name)
            .put("status", game.status.name).put("exploded", game.explodedIndex)
            .put("seconds", seconds).put("cells", cells)
        preferences.edit().apply {
            putString("game", json.toString())
            records.forEach { (difficulty, record) ->
                putInt("${difficulty.name}_played", record.played)
                putInt("${difficulty.name}_won", record.won)
                putInt("${difficulty.name}_best", record.bestSeconds ?: -1)
            }
        }.apply()
    }

    fun load(): SavedGame? = runCatching {
        val json = JSONObject(preferences.getString("game", null) ?: return null)
        val difficulty = Difficulty.valueOf(json.getString("difficulty"))
        val array = json.getJSONArray("cells")
        require(array.length() == difficulty.rows * difficulty.columns)
        val cells = List(array.length()) { i ->
            val cell = array.getJSONObject(i)
            Cell(cell.getBoolean("mine"), cell.getInt("adjacent"), cell.getBoolean("revealed"), cell.getBoolean("flagged"))
        }
        SavedGame(GameState(difficulty, cells, GameStatus.valueOf(json.getString("status")), json.getInt("exploded")),
            json.getInt("seconds").coerceAtLeast(0))
    }.getOrNull()
}
