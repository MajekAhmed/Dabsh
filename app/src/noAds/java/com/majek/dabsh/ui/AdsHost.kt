package com.majek.dabsh.ui

import android.app.Activity
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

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
        // No banner, but the navigation bar still has to be kept off the content. The ads build
        // gets that from the spacer under its banner; without this line the ad-free build drew
        // its buttons under the system navigation bar (the benchmark walk found التالي at
        // y 2221-2358 with the navigation bar starting at 2274).
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }

    @Composable
    fun PrivacyOptions() {
        // Nothing to configure: there is no ad consent in this build.
    }
}
