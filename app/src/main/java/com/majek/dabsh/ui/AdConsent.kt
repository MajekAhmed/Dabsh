package com.majek.dabsh.ui

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

/**
 * The ads consent gate.
 *
 * Personalized ads need the user's agreement in the EEA and the UK, and AdMob will not serve
 * there without it. The form comes from the AdMob console through Google's UMP SDK: this asks
 * once, at startup, and then remembers the answer itself.
 *
 * Nothing here is allowed to hold the app up. If the consent request fails, or no form has been
 * published in the AdMob console yet, the state moves to [AdConsentState.Ready] anyway and the
 * banner asks for a non-personalized ad.
 */
enum class AdConsentState { Pending, Ready }

class AdConsent {

    var state by mutableStateOf(AdConsentState.Pending)
        private set

    /** True when the user must be able to reopen their choice, which the EEA requires. */
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    private var asked = false

    /** Called from the activity once it is resumed: the form cannot be shown before that. */
    fun request(activity: Activity) {
        if (asked) return
        asked = true
        val information = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder().build()
        information.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    finish(activity)
                }
            },
            { finish(activity) }
        )
    }

    private fun finish(activity: Activity) {
        val information = UserMessagingPlatform.getConsentInformation(activity)
        privacyOptionsRequired = runCatching {
            information.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
        }.getOrDefault(false)
        state = AdConsentState.Ready
    }

    /** Reopens the form so the user can change their answer, as the EEA rules require. */
    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { }
    }
}

val LocalAdConsent = staticCompositionLocalOf { AdConsent() }
