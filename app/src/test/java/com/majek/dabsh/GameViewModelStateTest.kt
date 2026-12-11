package com.majek.dabsh

import androidx.lifecycle.SavedStateHandle
import com.majek.dabsh.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A game has to survive the app being killed in the background. The view model writes the
 * whole game into the saved state, so a second instance built on the same state must see the
 * same players, the same rounds and the same target.
 */
class GameViewModelStateTest {

    @Test
    fun aNewViewModelOnTheSameStateSeesTheSameGame() {
        val state = SavedStateHandle()
        val first = GameViewModel(state)
        first.startGame(listOf("أحمد", "محمود"), 51)
        first.addRound(0, 20)
        first.addRound(0, -5)
        first.addRound(1, 0)

        // The process died: a brand new view model, the same saved state.
        val second = GameViewModel(state)

        assertEquals(2, second.players.size)
        assertEquals("أحمد", second.players[0].name)
        assertEquals(listOf(20, -5), second.players[0].rounds.toList())
        assertEquals(listOf(0), second.players[1].rounds.toList())
        assertEquals(15, second.players[0].score)
        assertEquals(51, second.targetScore)
        assertNull(second.getWinner())
    }

    @Test
    fun theLeaderIsOnePlayerAndNobodyAtZero() {
        val viewModel = GameViewModel(SavedStateHandle())
        viewModel.startGame(listOf("أ", "ب", "ج"), 100)

        assertEquals("مفيش متصدر وكل النقاط صفر", -1, viewModel.leaderIndex())

        viewModel.addRound(1, 10)
        assertEquals(1, viewModel.leaderIndex())

        // A tie marks one leader, not both: the old check compared players as data classes.
        viewModel.addRound(2, 10)
        assertEquals(1, viewModel.leaderIndex())
    }

    @Test
    fun resetKeepsPlayersAndClearsRounds() {
        val viewModel = GameViewModel(SavedStateHandle())
        viewModel.startGame(listOf("أ", "ب"), 100)
        viewModel.addRound(0, 30)
        viewModel.resetGame()

        assertEquals(2, viewModel.players.size)
        assertTrue(viewModel.players.all { it.rounds.isEmpty() })
    }

    @Test
    fun aBlankNameBecomesAPlayerName() {
        val viewModel = GameViewModel(SavedStateHandle())
        viewModel.startGame(listOf("  ", "ب"), 100)
        assertEquals("لاعب", viewModel.players[0].name)
    }
}
