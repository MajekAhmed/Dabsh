package com.majek.dabsh.model

import androidx.compose.runtime.mutableStateListOf

/**
 * One scoring side in a game: a single player in solo mode, a team in teams mode.
 *
 * The old model was a flat list of players, which could not express two teams with several
 * players each without special cases in every screen. A side carries its own name, the names
 * of the people on it, and its rounds; solo mode is simply one player per side, so scoring,
 * the leader, and the share card use the same code in both modes.
 */
data class Side(
    val name: String,
    val members: List<String> = emptyList(),
    val rounds: MutableList<Int> = mutableStateListOf()
) {
    val score: Int get() = rounds.sum()

    /** The name to show: the team name, or the player's own name in solo mode. */
    val displayName: String get() = name.ifBlank { members.joinToString(" و ") }
}
