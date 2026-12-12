package com.majek.dabsh.ui

import android.app.Activity
import androidx.compose.runtime.Composable

/**
 * The ads-off build: the same door as `src/ads`, with nothing behind it.
 *
 * There is no AdMob SDK on the classpath for this build, no UMP consent SDK, no internet
 * permission in the manifest, and nothing that reserves space at the bottom of a screen. The
 * functions exist only so the rest of the app compiles unchanged.
 */
object AdsHost {

    const val available: Boolean = false

    fun onResumed(activity: Activity) {
        // Nothing to start: this build carries no ads SDK and no consent form.
    }

    @Composable
    fun Strip() {
        // No strip, no spacer, no reserved height: the screen keeps the whole window.
    }

    @Composable
    fun PrivacyOptions() {
        // Nothing to configure: there is no ad consent in this build.
    }
}
