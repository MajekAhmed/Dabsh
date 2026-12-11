package com.majek.dabsh

import androidx.lifecycle.SavedStateHandle
import com.majek.dabsh.viewmodel.GameMode
import com.majek.dabsh.viewmodel.GamePhase
import com.majek.dabsh.viewmodel.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The new flow: two modes, an explicit phase, and a setup draft that survives a recreation. */
class GameFlowTest {

    @Test
    fun teamsModeBuildsTwoSidesWithTheTypedNames() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startTeams("الفهود", "النسور", 100)

        assertEquals(GameMode.Teams, vm.mode)
        assertEquals(2, vm.sides.size)
        assertEquals("الفهود", vm.sides[0].name)
        assertEquals("النسور", vm.sides[1].name)
        assertEquals(GamePhase.Playing, vm.phase)
    }

    @Test
    fun soloModeFillsBlankNamesInOrder() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("", "محمود", ""), 100)

        assertEquals(listOf("لاعب 1", "محمود", "لاعب 3"), vm.sides.map { it.name })
    }

    @Test
    fun reachingTheTargetFinishesTheGameAndTheWinnerIsTheTopScore() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("أحمد", "محمود"), 30)

        vm.addRound(0, 20)
        assertEquals(GamePhase.Playing, vm.phase)

        vm.addRound(1, 35)
        assertEquals(GamePhase.Finished, vm.phase)
        assertEquals("محمود", vm.winner()?.name)
    }

    @Test
    fun aRoundAboveTheTargetStillCountsAsAWin() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("أحمد", "محمود"), 50)
        vm.addRound(0, 65)

        assertEquals(GamePhase.Finished, vm.phase)
        assertEquals(65, vm.winner()?.score)
    }

    @Test
    fun theSetupDraftSurvivesANewViewModelOnTheSameState() {
        val state = SavedStateHandle()
        val first = GameViewModel(state)
        first.chooseMode(GameMode.Teams)
        first.setDraftTeam(0, "الفهود")
        first.setDraftTeam(1, "النسور")
        first.chooseTarget(150)

        val second = GameViewModel(state)

        assertEquals(GameMode.Teams, second.draftMode)
        assertEquals(listOf("الفهود", "النسور"), second.draftTeams.toList())
        assertEquals(150, second.draftTarget)
    }

    @Test
    fun startingFromTheDraftUsesWhatTheSetupScreensCollected() {
        val vm = GameViewModel(SavedStateHandle())
        vm.chooseMode(GameMode.Solo)
        vm.chooseCount(3)
        vm.setDraftName(0, "أحمد")
        vm.setDraftName(1, "محمود")
        vm.chooseTarget(75)

        vm.startFromDraft()

        assertEquals(3, vm.sides.size)
        assertEquals("لاعب 3", vm.sides[2].name)
        assertEquals(75, vm.targetScore)
        assertEquals(GamePhase.Playing, vm.phase)
    }

    @Test
    fun theTargetStaysInsideItsRange() {
        val vm = GameViewModel(SavedStateHandle())
        vm.chooseTarget(0)
        assertEquals(1, vm.draftTarget)
        vm.chooseTarget(50_000)
        assertEquals(9999, vm.draftTarget)
    }

    @Test
    fun aNewRoundClearsTheBoardAndGoesBackToSetup() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("أحمد", "محمود"), 30)
        vm.addRound(0, 30)
        assertEquals(GamePhase.Finished, vm.phase)

        vm.newRound()

        assertEquals(GamePhase.Setup, vm.phase)
        assertTrue(vm.sides.isEmpty())
        assertFalse(vm.hasGameInProgress())
        assertNull(vm.winner())
    }

    @Test
    fun anUnfinishedGameIsTheOneThatReopens() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("أحمد", "محمود"), 30)
        vm.addRound(0, 10)
        assertTrue(vm.hasGameInProgress())

        vm.addRound(1, 30)
        assertFalse(vm.hasGameInProgress())
    }

    @Test
    fun theEditorOpensOnlyForASideThatExists() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("أحمد", "محمود"), 30)

        vm.openEditor(5)
        assertNull(vm.editingSide)

        vm.openEditor(1)
        assertEquals(1, vm.editingSide)

        vm.closeEditor()
        assertNull(vm.editingSide)
    }

    @Test
    fun theTurnMovesToTheNextSideAndWrapsAround() {
        val vm = GameViewModel(SavedStateHandle())
        vm.startSolo(listOf("أحمد", "محمود", "سامح"), 100)

        assertEquals(0, vm.turnIndex)
        vm.nextTurn()
        vm.nextTurn()
        assertEquals(2, vm.turnIndex)
        vm.nextTurn()
        assertEquals(0, vm.turnIndex)
    }
}
