package com.majek.dabsh.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.majek.dabsh.model.Side

/** Where the game is, as a fact rather than something inferred from a score. */
enum class GamePhase { Setup, Playing, Finished }

/** Solo: one player per side. Teams: two sides, each with its own players. */
enum class GameMode { Solo, Teams }

/**
 * The whole game, in one place, written into the saved state on every change.
 *
 * Two things used to lose a game: the activity built a new view model on every recreation, so
 * a rotation wiped every round, and nothing survived process death. Both are handled here, and
 * the phase is now explicit, so "is there a game to resume?" is a question with an answer.
 */
class GameViewModel(private val state: SavedStateHandle) : ViewModel() {

    val sides = mutableStateListOf<Side>()

    /** The current screens still read this name; a side and a player are the same thing in solo. */
    val players: List<Side> get() = sides

    var mode by mutableStateOf(GameMode.Solo)
        private set

    var phase by mutableStateOf(GamePhase.Setup)
        private set

    var targetScore by mutableStateOf(101)
        private set

    /** Whose turn it is to enter a round; the points popup opens in that side's colour. */
    var turnIndex by mutableIntStateOf(0)
        private set

    var lastRemoval: Removal? = null
        private set

    // ---- setup draft -------------------------------------------------------------------
    // Held here rather than in the screens: the three setup steps are separate destinations,
    // so anything remembered inside one of them is gone the moment the user moves on, and a
    // rotation in the middle of typing used to lose every name.
    val draftNames = mutableStateListOf("", "", "", "")
    val draftTeams = mutableStateListOf("", "")
    var draftCount by mutableIntStateOf(2)
        private set
    var draftMode by mutableStateOf(GameMode.Solo)
        private set
    var draftTarget by mutableIntStateOf(100)
        private set

    /** The side whose points popup is open, if any. */
    var editingSide by mutableStateOf<Int?>(null)
        private set

    fun chooseMode(mode: GameMode) {
        draftMode = mode
        persistDraft()
    }

    fun chooseCount(count: Int) {
        draftCount = count.coerceIn(2, 4)
        persistDraft()
    }

    fun setDraftName(index: Int, name: String) {
        if (index in draftNames.indices) {
            draftNames[index] = name.take(MAX_NAME_LENGTH)
            persistDraft()
        }
    }

    fun setDraftTeam(index: Int, name: String) {
        if (index in draftTeams.indices) {
            draftTeams[index] = name.take(MAX_NAME_LENGTH)
            persistDraft()
        }
    }

    fun chooseTarget(target: Int) {
        draftTarget = target.coerceIn(MIN_TARGET, MAX_TARGET)
        persistDraft()
    }

    /** Starts from what the setup screens collected, then leaves the draft alone for next time. */
    fun startFromDraft() {
        if (draftMode == GameMode.Teams) {
            startTeams(draftTeams[0], draftTeams[1], draftTarget)
        } else {
            startSolo(draftNames.take(draftCount), draftTarget)
        }
    }

    fun openEditor(index: Int) {
        if (index in sides.indices) {
            editingSide = index
            editingRound = null
        }
    }

    /** Opens the keypad on an existing round so it can be corrected in place. */
    fun beginEditRound(side: Int, round: Int) {
        if (side in sides.indices && round in sides[side].rounds.indices) {
            editingSide = side
            editingRound = round
        }
    }

    fun closeEditor() {
        editingSide = null
        editingRound = null
    }

    /**
     * Puts back whatever was last removed or corrected. The bar that offers this lives for two
     * seconds on the board, so a mistaken tap costs one tap to fix instead of a lost round.
     */
    fun undoLastAction(): Boolean {
        val action = lastAction ?: return false
        val restored = when (action) {
            is UndoAction.Removed -> {
                val rounds = sides.getOrNull(action.side)?.rounds ?: return false
                rounds.add(action.index.coerceIn(0, rounds.size), action.points)
                true
            }
            is UndoAction.Edited -> {
                val rounds = sides.getOrNull(action.side)?.rounds ?: return false
                if (action.index !in rounds.indices) return false
                rounds[action.index] = action.previous
                true
            }
        }
        if (!restored) return false
        lastAction = null
        lastRemoval = null
        phase = if (sides.any { it.score >= targetScore }) GamePhase.Finished else GamePhase.Playing
        persist()
        return true
    }

    data class Removal(val playerIndex: Int, val roundIndex: Int, val points: Int)

    /** The last change to a round that can be put back, for the undo bar on the board. */
    sealed interface UndoAction {
        val side: Int
        data class Removed(override val side: Int, val index: Int, val points: Int) : UndoAction
        data class Edited(override val side: Int, val index: Int, val previous: Int) : UndoAction
    }

    var lastAction by mutableStateOf<UndoAction?>(null)
        private set

    /** The side whose round history is open, if any. */
    var historySide by mutableStateOf<Int?>(null)
        private set

    fun openHistory(index: Int) {
        if (index in sides.indices) historySide = index
    }

    fun closeHistory() {
        historySide = null
    }

    /** The round being corrected inside the points popup, or null when a new round is entered. */
    var editingRound by mutableStateOf<Int?>(null)
        private set

    init {
        restore()
    }

    fun startSolo(names: List<String>, target: Int) {
        val cleaned = names.map { it.trim() }
        begin(GameMode.Solo, cleaned.map { Side(name = it, members = listOf(it)) }, target)
    }

    fun startTeams(first: String, second: String, target: Int) {
        begin(
            GameMode.Teams,
            listOf(Side(name = first.trim()), Side(name = second.trim())),
            target
        )
    }

    /** Kept for the current setup screen; same behaviour as solo. */
    fun startGame(names: List<String>, target: Int) = startSolo(names, target)

    private fun begin(newMode: GameMode, newSides: List<Side>, target: Int) {
        mode = newMode
        sides.clear()
        newSides.forEachIndexed { index, side ->
            // A blank name used to become "لاعب" for everyone, so four players were all "لاعب".
            sides.add(
                side.copy(name = side.name.ifBlank { "لاعب ${index + 1}" })
            )
        }
        targetScore = target.coerceIn(MIN_TARGET, MAX_TARGET)
        phase = GamePhase.Playing
        turnIndex = 0
        lastRemoval = null
        persist()
    }

    fun setTarget(target: Int) {
        targetScore = target.coerceIn(MIN_TARGET, MAX_TARGET)
        persist()
    }

    /** True when a game was left unfinished, so the app can reopen straight into it. */
    fun hasGameInProgress(): Boolean = phase == GamePhase.Playing && sides.isNotEmpty()

    fun nextTurn() {
        if (sides.isNotEmpty()) {
            turnIndex = (turnIndex + 1) % sides.size
            persist()
        }
    }

    /**
     * A round can be zero (nobody scored) or negative (a correction), so only the range is
     * checked here as well as in the dialog: the view model is the last place that can refuse
     * a value that would corrupt a score.
     */
    fun addRound(index: Int, points: Int): Boolean {
        if (index !in sides.indices || points !in MIN_ROUND..MAX_ROUND) return false
        sides[index].rounds.add(points)
        lastRemoval = null
        lastAction = null
        phase = if (sides.any { it.score >= targetScore }) GamePhase.Finished else GamePhase.Playing
        persist()
        return true
    }

    /** Corrects a round that was typed wrong, instead of adding a compensating round. */
    fun updateRound(playerIndex: Int, roundIndex: Int, points: Int): Boolean {
        if (playerIndex !in sides.indices || points !in MIN_ROUND..MAX_ROUND) return false
        val rounds = sides[playerIndex].rounds
        if (roundIndex !in rounds.indices) return false
        lastAction = UndoAction.Edited(playerIndex, roundIndex, rounds[roundIndex])
        rounds[roundIndex] = points
        phase = if (sides.any { it.score >= targetScore }) GamePhase.Finished else GamePhase.Playing
        persist()
        return true
    }

    fun removeRound(playerIndex: Int, roundIndex: Int): Boolean {
        if (playerIndex !in sides.indices) return false
        val rounds = sides[playerIndex].rounds
        if (roundIndex !in rounds.indices) return false
        // Kept so a removal can be undone: the screen can offer "تراجع" without a second copy
        // of the game state anywhere.
        lastRemoval = Removal(playerIndex, roundIndex, rounds.removeAt(roundIndex))
        lastAction = UndoAction.Removed(playerIndex, roundIndex, lastRemoval!!.points)
        phase = if (sides.any { it.score >= targetScore }) GamePhase.Finished else GamePhase.Playing
        persist()
        return true
    }

    /** Puts the last removed round back where it was. Returns false when there is nothing to undo. */
    fun undoLastRemoval(): Boolean {
        val removal = lastRemoval ?: return false
        if (removal.playerIndex !in sides.indices) return false
        val rounds = sides[removal.playerIndex].rounds
        val at = removal.roundIndex.coerceIn(0, rounds.size)
        rounds.add(at, removal.points)
        lastRemoval = null
        lastAction = null
        persist()
        return true
    }

    fun removeLastRound(playerIndex: Int): Boolean {
        if (playerIndex !in sides.indices) return false
        return removeRound(playerIndex, sides[playerIndex].rounds.lastIndex)
    }

    fun resetGame() {
        sides.forEach { it.rounds.clear() }
        lastRemoval = null
        phase = if (sides.isEmpty()) GamePhase.Setup else GamePhase.Playing
        turnIndex = 0
        persist()
    }

    fun clearAllPlayers() {
        sides.clear()
        phase = GamePhase.Setup
        persist()
    }

    /** Clears the board for a new game and sends the player back to the mode choice. */
    fun newRound() {
        sides.clear()
        editingSide = null
        lastRemoval = null
        turnIndex = 0
        phase = GamePhase.Setup
        persist()
    }

    /** Ends the game on purpose, so reopening the app starts a fresh setup. */
    fun finishGame() {
        phase = GamePhase.Finished
        persist()
    }

    fun getWinner(): Side? = sides.firstOrNull { it.score >= targetScore }

    /** The side that actually won, used by the victory popup and the share card. */
    fun winner(): Side? = sides.maxByOrNull { it.score }

    /** Everyone except the winner, in the order they were added. */
    fun others(winnerIndex: Int): List<Side> =
        sides.filterIndexed { index, _ -> index != winnerIndex }

    /**
     * The leader is one player, not everyone whose score equals the top: two players with the
     * same numbers were equal as data classes, and at 0–0 the whole board was "المتصدر".
     */
    fun leaderIndex(): Int {
        val best = sides.maxOfOrNull { it.score } ?: return -1
        if (best <= 0) return -1
        return sides.indexOfFirst { it.score == best }
    }

    private fun persist() {
        val names = ArrayList<String>()
        val members = ArrayList<String>()
        val memberCounts = ArrayList<Int>()
        val rounds = ArrayList<Int>()
        val roundCounts = ArrayList<Int>()
        sides.forEach { side ->
            names.add(side.name)
            memberCounts.add(side.members.size)
            side.members.forEach { members.add(it) }
            roundCounts.add(side.rounds.size)
            side.rounds.forEach { rounds.add(it) }
        }
        state[KEY_NAMES] = names
        state[KEY_MEMBERS] = members
        state[KEY_MEMBER_COUNTS] = memberCounts
        state[KEY_ROUNDS] = rounds
        state[KEY_ROUND_COUNTS] = roundCounts
        state[KEY_TARGET] = targetScore
        state[KEY_MODE] = mode.name
        state[KEY_PHASE] = phase.name
        state[KEY_TURN] = turnIndex
        persistDraft()
    }

    private fun persistDraft() {
        state[KEY_DRAFT_NAMES] = ArrayList(draftNames)
        state[KEY_DRAFT_TEAMS] = ArrayList(draftTeams)
        state[KEY_DRAFT_COUNT] = draftCount
        state[KEY_DRAFT_MODE] = draftMode.name
        state[KEY_DRAFT_TARGET] = draftTarget
        state[KEY_EDITING] = editingSide
    }

    private fun restore() {
        // The setup draft is restored first and on its own: it exists before any game does, so
        // it must not depend on a saved board.
        state.get<ArrayList<String>>(KEY_DRAFT_NAMES)?.let { saved ->
            draftNames.indices.forEach { i -> if (i < saved.size) draftNames[i] = saved[i] }
        }
        state.get<ArrayList<String>>(KEY_DRAFT_TEAMS)?.let { saved ->
            draftTeams.indices.forEach { i -> if (i < saved.size) draftTeams[i] = saved[i] }
        }
        draftCount = state.get<Int>(KEY_DRAFT_COUNT) ?: 2
        draftMode = runCatching { GameMode.valueOf(state.get<String>(KEY_DRAFT_MODE) ?: "") }
            .getOrDefault(GameMode.Solo)
        draftTarget = state.get<Int>(KEY_DRAFT_TARGET) ?: 100
        editingSide = state.get<Int>(KEY_EDITING)

        val names = state.get<ArrayList<String>>(KEY_NAMES) ?: return
        val rounds = state.get<ArrayList<Int>>(KEY_ROUNDS) ?: ArrayList()
        val roundCounts = state.get<ArrayList<Int>>(KEY_ROUND_COUNTS) ?: ArrayList()
        val members = state.get<ArrayList<String>>(KEY_MEMBERS) ?: ArrayList()
        val memberCounts = state.get<ArrayList<Int>>(KEY_MEMBER_COUNTS) ?: ArrayList()

        targetScore = state.get<Int>(KEY_TARGET) ?: 101
        mode = runCatching { GameMode.valueOf(state.get<String>(KEY_MODE) ?: "") }
            .getOrDefault(GameMode.Solo)
        phase = runCatching { GamePhase.valueOf(state.get<String>(KEY_PHASE) ?: "") }
            .getOrDefault(if (names.isEmpty()) GamePhase.Setup else GamePhase.Playing)
        turnIndex = state.get<Int>(KEY_TURN) ?: 0

        sides.clear()
        var roundCursor = 0
        var memberCursor = 0
        names.forEachIndexed { index, name ->
            val side = Side(name = name)
            val memberCount = memberCounts.getOrElse(index) { 0 }
            repeat(memberCount) {
                if (memberCursor < members.size) side.members + members[memberCursor]
                memberCursor += 1
            }
            val roundCount = roundCounts.getOrElse(index) { 0 }
            repeat(roundCount) {
                if (roundCursor < rounds.size) side.rounds.add(rounds[roundCursor])
                roundCursor += 1
            }
            sides.add(side)
        }
    }

    private companion object {
        const val MIN_TARGET = 1
        const val MAX_TARGET = 9999
        const val MIN_ROUND = -9999
        const val MAX_ROUND = 9999
        const val KEY_NAMES = "dabsh_names"
        const val KEY_MEMBERS = "dabsh_members"
        const val KEY_MEMBER_COUNTS = "dabsh_member_counts"
        const val KEY_ROUNDS = "dabsh_rounds"
        const val KEY_ROUND_COUNTS = "dabsh_round_counts"
        const val KEY_TARGET = "dabsh_target"
        const val KEY_MODE = "dabsh_mode"
        const val KEY_PHASE = "dabsh_phase"
        const val KEY_TURN = "dabsh_turn"
        const val KEY_DRAFT_NAMES = "dabsh_draft_names"
        const val KEY_DRAFT_TEAMS = "dabsh_draft_teams"
        const val KEY_DRAFT_COUNT = "dabsh_draft_count"
        const val KEY_DRAFT_MODE = "dabsh_draft_mode"
        const val KEY_DRAFT_TARGET = "dabsh_draft_target"
        const val KEY_EDITING = "dabsh_editing"
        const val MAX_NAME_LENGTH = 24
    }
}
