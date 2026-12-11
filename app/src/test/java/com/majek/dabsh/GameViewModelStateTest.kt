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
        assertEquals("أحمد", second.winner()?.name)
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
    fun aBlankNameBecomesANumberedPlayerName() {
        val viewModel = GameViewModel(SavedStateHandle())
        viewModel.startGame(listOf("  ", "ب"), 100)
        assertEquals("لاعب 1", viewModel.players[0].name)
    }
}

class GameViewModelEditingTest {

    private fun game(players: List<String> = listOf("أ", "ب"), target: Int = 100) =
        GameViewModel(SavedStateHandle()).apply { startGame(players, target) }

    @Test
    fun blankNamesAreNumberedInsteadOfAllBeingTheSame() {
        val viewModel = game(listOf("", "  ", "ج", ""))
        assertEquals(listOf("لاعب 1", "لاعب 2", "ج", "لاعب 4"), viewModel.players.map { it.name })
    }

    @Test
    fun aRoundCanBeCorrectedInPlace() {
        val viewModel = game()
        viewModel.addRound(0, 30)
        assertTrue(viewModel.updateRound(0, 0, 25))
        assertEquals(listOf(25), viewModel.players[0].rounds.toList())
        assertEquals(25, viewModel.players[0].score)
    }

    @Test
    fun aRemovedRoundCanBePutBackWhereItWas() {
        val viewModel = game()
        viewModel.addRound(0, 10)
        viewModel.addRound(0, 20)
        viewModel.addRound(0, 30)

        assertTrue(viewModel.removeRound(0, 1))
        assertEquals(listOf(10, 30), viewModel.players[0].rounds.toList())

        assertTrue(viewModel.undoLastRemoval())
        assertEquals(listOf(10, 20, 30), viewModel.players[0].rounds.toList())
        // Undo is single use: there is nothing left to put back.
        assertTrue(!viewModel.undoLastRemoval())
    }

    @Test
    fun outOfRangeValuesAreRefusedAndChangeNothing() {
        val viewModel = game()
        assertTrue(!viewModel.addRound(0, 10_000))
        assertTrue(!viewModel.addRound(9, 5))
        assertTrue(viewModel.players[0].rounds.isEmpty())

        viewModel.addRound(0, 10)
        assertTrue(!viewModel.updateRound(0, 0, 99_999))
        assertEquals(listOf(10), viewModel.players[0].rounds.toList())
    }

    @Test
    fun theTargetIsClampedInsteadOfAcceptedAsAnything() {
        val viewModel = GameViewModel(SavedStateHandle())
        viewModel.startGame(listOf("أ"), 0)
        assertEquals(1, viewModel.targetScore)
        viewModel.setTarget(50_000)
        assertEquals(9999, viewModel.targetScore)
    }

    @Test
    fun theLastRoundCanBeRemovedDirectly() {
        val viewModel = game()
        viewModel.addRound(1, 5)
        viewModel.addRound(1, 7)
        assertTrue(viewModel.removeLastRound(1))
        assertEquals(listOf(5), viewModel.players[1].rounds.toList())
        assertTrue(!viewModel.removeLastRound(5))
    }
}
