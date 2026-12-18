package com.example.minesweeper.data

import android.content.Context
import android.content.SharedPreferences
import com.example.minesweeper.game.*
import org.json.JSONArray
import org.json.JSONObject

data class Record(val played: Int = 0, val won: Int = 0, val bestSeconds: Int? = null)
/** A zoom relative to fit and a normalized board point measured from the board center. */
data class BoardCamera(val scale: Float, val boardX: Float, val boardY: Float)

data class SavedGame(val game: GameState, val seconds: Int, val camera: BoardCamera?, val flagMode: Boolean)

private const val FLAG_MODE_KEY = "flag_mode"
private const val THEME_SNAPSHOT_KEY = "theme_catalog"

/** One atomic preference edit stores the board and its result, preventing duplicate records. */
class GameStore(context: Context) {
    private val preferences = context.getSharedPreferences("minesweeper", Context.MODE_PRIVATE)

    fun themeCatalog(): ThemeCatalog {
        if (!preferences.contains(THEME_SNAPSHOT_KEY)) {
            return decodeThemeSnapshot(null, runCatching { preferences.getString("theme_mode", null) }.getOrNull())
        }
        val snapshot = runCatching { preferences.getString(THEME_SNAPSHOT_KEY, null) }.getOrNull()
        return decodeThemeSnapshot(snapshot, null)
    }

    fun saveThemeCatalog(catalog: ThemeCatalog) {
        preferences.edit().putString(THEME_SNAPSHOT_KEY, catalog.encodeSnapshot()).apply()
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

    fun recentMatches(): Map<Difficulty, List<MatchResult>> {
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

    fun save(
        game: GameState,
        seconds: Int,
        records: Map<Difficulty, Record>,
        recentMatches: Map<Difficulty, List<MatchResult>>,
        camera: BoardCamera?,
        flagMode: Boolean
    ) {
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
        preferences.edit().apply {
            putString("game", json.toString())
            putString("match_history", history.toString())
            putBoolean(FLAG_MODE_KEY, flagMode)
            writeCamera(camera)
            records.forEach { (difficulty, record) ->
                putInt("${difficulty.name}_played", record.played)
                putInt("${difficulty.name}_won", record.won)
                putInt("${difficulty.name}_best", record.bestSeconds ?: -1)
            }
        }.apply()
    }

    fun saveCamera(camera: BoardCamera) {
        preferences.edit().writeCamera(camera).apply()
    }

    fun saveFlagMode(enabled: Boolean) {
        preferences.edit().putBoolean(FLAG_MODE_KEY, enabled).apply()
    }

    private fun SharedPreferences.Editor.writeCamera(camera: BoardCamera?) = apply {
        if (camera == null) {
            remove("camera_scale")
            remove("camera_board_x")
            remove("camera_board_y")
        } else {
            putFloat("camera_scale", camera.scale)
            putFloat("camera_board_x", camera.boardX)
            putFloat("camera_board_y", camera.boardY)
        }
    }

    private fun loadCamera(): BoardCamera? = runCatching {
        BoardCamera(
            preferences.getFloat("camera_scale", Float.NaN),
            preferences.getFloat("camera_board_x", Float.NaN),
            preferences.getFloat("camera_board_y", Float.NaN)
        ).takeIf { it.scale.isFinite() && it.scale > 0f && it.boardX.isFinite() && it.boardY.isFinite() }
    }.getOrNull()

    fun load(): SavedGame? = runCatching {
        val json = JSONObject(preferences.getString("game", null) ?: return null)
        val difficulty = Difficulty.valueOf(json.getString("difficulty"))
        val array = json.getJSONArray("cells")
        require(difficulty.acceptsCellCount(array.length()))
        val cells = List(array.length()) { i ->
            val cell = array.getJSONObject(i)
            Cell(cell.getBoolean("mine"), cell.getInt("adjacent"), cell.getBoolean("revealed"), cell.getBoolean("flagged"))
        }
        SavedGame(
            GameState(difficulty, cells, GameStatus.valueOf(json.getString("status")), json.getInt("exploded")),
            json.getInt("seconds").coerceAtLeast(0),
            loadCamera(),
            runCatching { preferences.getBoolean(FLAG_MODE_KEY, false) }.getOrDefault(false)
        )
    }.getOrNull()
}
