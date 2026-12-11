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

    init {
        restore()
    }

    fun startGame(names: List<String>, target: Int) {
        players.clear()
        names.forEach { name ->
            players.add(Player(name = name.trim().ifBlank { "لاعب" }))
        }
        targetScore = target
        persist()
    }

    fun setTarget(target: Int) {
        targetScore = target
        persist()
    }

    /** A round can be zero (nobody scored) or negative (a correction), so only the range is checked. */
    fun addRound(index: Int, points: Int) {
        if (index in players.indices) {
            players[index].rounds.add(points)
            persist()
        }
    }

    fun removeRound(playerIndex: Int, roundIndex: Int) {
        if (playerIndex in players.indices) {
            val rounds = players[playerIndex].rounds
            if (roundIndex in rounds.indices) {
                rounds.removeAt(roundIndex)
                persist()
            }
        }
    }

    fun resetGame() {
        players.forEach { it.rounds.clear() }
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
        const val KEY_NAMES = "dabsh_names"
        const val KEY_ROUNDS = "dabsh_rounds"
        const val KEY_COUNTS = "dabsh_counts"
        const val KEY_TARGET = "dabsh_target"
    }
}
