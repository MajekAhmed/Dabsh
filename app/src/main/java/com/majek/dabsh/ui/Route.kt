package com.majek.dabsh.ui

/**
 * Every destination in the app, in one place.
 *
 * The old code passed the same string literals to NavHost and to every navigate() call, so a
 * typo was a crash at runtime and a missing destination was a blank screen. A new screen is
 * added here once and cannot drift.
 */
sealed class Route(val path: String) {
    data object Splash : Route("splash")
    data object Mode : Route("mode")
    data object PlayerNames : Route("names")
    data object TeamNames : Route("teams")
    data object Target : Route("target")
    data object Game : Route("game")
    data object Privacy : Route("privacy")

    companion object {
        val all: List<Route> = listOf(Splash, Mode, PlayerNames, TeamNames, Target, Game, Privacy)
    }
}
