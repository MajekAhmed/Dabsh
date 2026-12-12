package com.majek.dabsh.ui

/**
 * The ad unit ids, in one place.
 *
 * The real unit is not live until AdMob finishes reviewing the app, and the owner's rule is
 * that the build he tries on his phone carries no real ads yet. So the switch stays false and
 * every build, including the release one, asks for Google's test banner. Flip [USE_REAL_UNITS]
 * to true only after AdMob shows the app and the unit as active.
 *
 * A test unit is also what the emulator walkthrough runs against, so the real unit never takes
 * a click that nobody meant.
 */
object AdsConfig {
    const val USE_REAL_UNITS = false


    private const val TEST_BANNER_UNIT = "ca-app-pub-3940256099942544/9214589741"
    private const val REAL_BANNER_UNIT = "ca-app-pub-7808408145006791/4173280653"

    val bannerUnitId: String get() = if (USE_REAL_UNITS) REAL_BANNER_UNIT else TEST_BANNER_UNIT
}
