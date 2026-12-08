package com.example.minesweeper.data

import com.example.minesweeper.game.Difficulty
import com.example.minesweeper.game.GameState
import com.example.minesweeper.game.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class MatchResultTest {
    @Test
    fun keepsFiveCompletionsPerDifficultyInInsertionOrder() {
        val medium = GameState(Difficulty.MEDIUM, status = GameStatus.PLAYING)
        val previous = MatchResult(GameStatus.WON, 11, 900)
        var history = mapOf(Difficulty.EASY to listOf(previous))

        for (seconds in 1..6) {
            val outcome = if (seconds == 6) GameStatus.WON else GameStatus.LOST
            history = history.recordCompletion(medium, medium.copy(status = outcome), seconds, 800)
        }

        assertEquals(listOf(previous), history[Difficulty.EASY])
        assertEquals(listOf(6, 5, 4, 3, 2), history[Difficulty.MEDIUM]?.map { it.seconds })
        assertEquals(GameStatus.WON, history[Difficulty.MEDIUM]?.first()?.outcome)
        assertEquals(GameStatus.LOST, history[Difficulty.MEDIUM]?.last()?.outcome)
    }

    @Test
    fun excludesAbandonedRoundsAndRepeatedFinishedState() {
        val playing = GameState(status = GameStatus.PLAYING)
        val lost = playing.copy(status = GameStatus.LOST)
        val empty = emptyMap<Difficulty, List<MatchResult>>()

        assertSame(empty, empty.recordCompletion(playing, GameState(), 20, 900))
        val history = empty.recordCompletion(playing, lost, 20, 900)
        assertSame(history, history.recordCompletion(lost, lost, 20, 900))
    }
}
