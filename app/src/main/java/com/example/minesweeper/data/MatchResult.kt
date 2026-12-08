package com.example.minesweeper.data

import com.example.minesweeper.game.Difficulty
import com.example.minesweeper.game.GameState
import com.example.minesweeper.game.GameStatus

data class MatchResult(val outcome: GameStatus, val seconds: Int, val completedAtMillis: Long)

internal const val RECENT_MATCH_LIMIT = 5

internal fun Map<Difficulty, List<MatchResult>>.recordCompletion(
    before: GameState,
    after: GameState,
    seconds: Int,
    completedAtMillis: Long
): Map<Difficulty, List<MatchResult>> {
    if (before.finished || !after.finished) return this
    val result = MatchResult(after.status, seconds, completedAtMillis)
    return this + (after.difficulty to (listOf(result) + get(after.difficulty).orEmpty()).take(RECENT_MATCH_LIMIT))
}
