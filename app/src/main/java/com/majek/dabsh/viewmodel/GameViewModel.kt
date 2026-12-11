package com.majek.dabsh.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.majek.dabsh.model.Player

/**
 * The whole game lives here, and it is written into the saved state on every change.
 *
 * Two things used to lose the game: the activity built a new view model on every recreation,
 * so a rotation wiped every round, and nothing was kept across process death at all. The
 * players and the target now survive both, because the state goes through [SavedStateHandle]
 * the moment it changes. Plain lists, not JSON: the handle is a Bundle, and a Bundle already
 * carries an ArrayList of strings and an ArrayList of ints.
 */
class GameViewModel(private val state: SavedStateHandle) : ViewModel() {

    val players = mutableStateListOf<Player>()

    var targetScore by mutableStateOf(101)
        private set

    /** What the last removal took, so it can be put back. */
    var lastRemoval: Removal? = null
        private set

    data class Removal(val playerIndex: Int, val roundIndex: Int, val points: Int)

    init {
        restore()
    }

    fun startGame(names: List<String>, target: Int) {
        players.clear()
        names.forEachIndexed { index, name ->
            // A blank name used to become "لاعب" for everyone, so four players were all "لاعب".
            val cleaned = name.trim()
            players.add(Player(name = cleaned.ifBlank { "لاعب ${index + 1}" }))
        }
        targetScore = target.coerceIn(MIN_TARGET, MAX_TARGET)
        lastRemoval = null
        persist()
    }

    fun setTarget(target: Int) {
        targetScore = target.coerceIn(MIN_TARGET, MAX_TARGET)
        persist()
    }

    /**
     * A round can be zero (nobody scored) or negative (a correction), so only the range is
     * checked here as well as in the dialog: the view model is the last place that can refuse
     * a value that would corrupt a score.
     */
    fun addRound(index: Int, points: Int): Boolean {
        if (index !in players.indices || points !in MIN_ROUND..MAX_ROUND) return false
        players[index].rounds.add(points)
        lastRemoval = null
        persist()
        return true
    }

    /** Corrects a round that was typed wrong, instead of adding a compensating round. */
    fun updateRound(playerIndex: Int, roundIndex: Int, points: Int): Boolean {
        if (playerIndex !in players.indices || points !in MIN_ROUND..MAX_ROUND) return false
        val rounds = players[playerIndex].rounds
        if (roundIndex !in rounds.indices) return false
        rounds[roundIndex] = points
        persist()
        return true
    }

    fun removeRound(playerIndex: Int, roundIndex: Int): Boolean {
        if (playerIndex !in players.indices) return false
        val rounds = players[playerIndex].rounds
        if (roundIndex !in rounds.indices) return false
        // Kept so a removal can be undone: the screen can offer "تراجع" without a second copy
        // of the game state anywhere.
        lastRemoval = Removal(playerIndex, roundIndex, rounds.removeAt(roundIndex))
        persist()
        return true
    }

    /** Puts the last removed round back where it was. Returns false when there is nothing to undo. */
    fun undoLastRemoval(): Boolean {
        val removal = lastRemoval ?: return false
        if (removal.playerIndex !in players.indices) return false
        val rounds = players[removal.playerIndex].rounds
        val at = removal.roundIndex.coerceIn(0, rounds.size)
        rounds.add(at, removal.points)
        lastRemoval = null
        persist()
        return true
    }

    fun removeLastRound(playerIndex: Int): Boolean {
        if (playerIndex !in players.indices) return false
        return removeRound(playerIndex, players[playerIndex].rounds.lastIndex)
    }

    fun resetGame() {
        players.forEach { it.rounds.clear() }
        lastRemoval = null
        persist()
    }

    fun clearAllPlayers() {
        players.clear()
        persist()
    }

    fun getWinner(): Player? = players.firstOrNull { it.score >= targetScore }

    /**
     * The leader is one player, not everyone whose score equals the top: two players with the
     * same numbers were equal as data classes, and at 0–0 the whole board was "المتصدر".
     */
    fun leaderIndex(): Int {
        val best = players.maxOfOrNull { it.score } ?: return -1
        if (best <= 0) return -1
        return players.indexOfFirst { it.score == best }
    }

    private fun persist() {
        val names = ArrayList<String>()
        val rounds = ArrayList<Int>()
        val counts = ArrayList<Int>()
        players.forEach { player ->
            names.add(player.name)
            counts.add(player.rounds.size)
            player.rounds.forEach { rounds.add(it) }
        }
        state[KEY_NAMES] = names
        state[KEY_ROUNDS] = rounds
        state[KEY_COUNTS] = counts
        state[KEY_TARGET] = targetScore
    }

    private fun restore() {
        val names = state.get<ArrayList<String>>(KEY_NAMES) ?: return
        val rounds = state.get<ArrayList<Int>>(KEY_ROUNDS) ?: ArrayList()
        val counts = state.get<ArrayList<Int>>(KEY_COUNTS) ?: ArrayList()
        targetScore = state.get<Int>(KEY_TARGET) ?: 101

        players.clear()
        var cursor = 0
        names.forEachIndexed { index, name ->
            val player = Player(name = name)
            val count = counts.getOrElse(index) { 0 }
            repeat(count) {
                if (cursor < rounds.size) player.rounds.add(rounds[cursor])
                cursor += 1
            }
            players.add(player)
        }
    }

    private companion object {
        const val MIN_TARGET = 1
        const val MAX_TARGET = 9999
        const val MIN_ROUND = -9999
        const val MAX_ROUND = 9999
        const val KEY_NAMES = "dabsh_names"
        const val KEY_ROUNDS = "dabsh_rounds"
        const val KEY_COUNTS = "dabsh_counts"
        const val KEY_TARGET = "dabsh_target"
    }
}
