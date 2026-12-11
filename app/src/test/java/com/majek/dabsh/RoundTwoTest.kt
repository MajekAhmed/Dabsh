package com.majek.dabsh

import androidx.lifecycle.SavedStateHandle
import com.majek.dabsh.ui.boardRows
import com.majek.dabsh.viewmodel.GamePhase
import com.majek.dabsh.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The second round of suggestions, each one with the case that used to be wrong. */
class RoundTwoTest {

    @Test
    fun aRestoredGameKeepsTheNamesOfThePlayersOnEachSide() {
        val state = SavedStateHandle()
        val first = GameViewModel(state)
        first.startSolo(listOf("أحمد", "محمود"), 100)

        // The process died and the app came back on the same saved state.
        val second = GameViewModel(state)

        assertEquals(listOf("أحمد"), second.sides[0].members)
        assertEquals(listOf("محمود"), second.sides[1].members)
    }

    @Test
    fun oneWinnerRulePicksTheHighestScoreEvenWhenItJumpedPastTheTarget() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("أحمد", "محمود"), 100)
        vm.addRound(0, 120)
        vm.addRound(1, 140)

        // The old second rule would have called أحمد the winner for crossing the target first.
        assertEquals(1, vm.winnerIndex())
        assertEquals("محمود", vm.winner()?.name)
    }

    @Test
    fun aTieGoesToTheSideThatWasAddedFirst() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("أحمد", "محمود"), 100)
        vm.addRound(0, 40)
        vm.addRound(1, 40)

        assertEquals(0, vm.winnerIndex())
    }

    @Test
    fun theTargetIsTypedAndAnythingThatIsNotATargetIsRefused() {
        val vm = GameViewModel(SavedStateHandle())

        vm.typeTarget("10a2")
        assertEquals("102", vm.draftTargetText)
        assertTrue(vm.draftTargetIsValid)
        assertEquals(102, vm.draftTarget)

        vm.typeTarget("")
        assertFalse(vm.draftTargetIsValid)

        vm.typeTarget("0")
        assertFalse(vm.draftTargetIsValid)

        vm.typeTarget("123456")
        assertEquals("1234", vm.draftTargetText)
        assertTrue(vm.draftTargetIsValid)
    }

    @Test
    fun theTargetTextSurvivesANewViewModelOnTheSameState() {
        val state = SavedStateHandle()
        GameViewModel(state).typeTarget("102")

        assertEquals("102", GameViewModel(state).draftTargetText)
    }

    @Test
    fun aRematchKeepsThePlayersAndClearsTheRounds() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("أحمد", "محمود"), 30)
        vm.addRound(0, 30)
        assertEquals(GamePhase.Finished, vm.phase)

        assertTrue(vm.rematch())

        assertEquals(GamePhase.Playing, vm.phase)
        assertEquals(listOf("أحمد", "محمود"), vm.sides.map { it.name })
        assertEquals(0, vm.sides[0].score)
        assertEquals(0, vm.sides[1].score)
        assertEquals(0, vm.turnIndex)
    }

    @Test
    fun portraitStacksEveryStripeWhateverThePlayerCount() {
        assertEquals(listOf(listOf(0), listOf(1)), boardRows(2, landscape = false))
        assertEquals(listOf(listOf(0), listOf(1), listOf(2)), boardRows(3, landscape = false))
        assertEquals(listOf(listOf(0), listOf(1), listOf(2), listOf(3)), boardRows(4, landscape = false))
    }

    @Test
    fun landscapePutsTwoStripesInEachRow() {
        assertEquals(listOf(listOf(0, 1)), boardRows(2, landscape = true))
        assertEquals(listOf(listOf(0, 1), listOf(2)), boardRows(3, landscape = true))
        assertEquals(listOf(listOf(0, 1), listOf(2, 3)), boardRows(4, landscape = true))
    }
}
