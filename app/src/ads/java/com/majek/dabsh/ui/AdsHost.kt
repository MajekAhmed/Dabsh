package com.majek.dabsh.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * The one door the rest of the app uses to reach anything about ads.
 *
 * Two source sets answer it: `src/ads` for the build that carries the ad SDK, and `src/noads`
 * for the build that carries none. The Gradle property `dabshAds` picks which one is compiled
 * and whether the SDK dependency exists at all, so the closed build has no ad code to run, no
 * SDK to initialise, no consent dialog, and no internet permission in its manifest.
 */
object AdsHost {

    const val available: Boolean = true

    private var controller: BannerController? = null
    private val consent = AdConsent()

    /** Called from the activity once it is resumed: the consent form needs a resumed activity. */
    fun onResumed(activity: Activity) {
        if (controller == null) controller = BannerController(activity.applicationContext)
        consent.request(activity)
    }

    /** The 56dp strip under the content, or nothing at all when ads are off. */
    @Composable
    fun Strip() {
        val context = LocalContext.current
        val banner = controller ?: BannerController(context.applicationContext).also { controller = it }
        BannerSlot(controller = banner, consent = consent)
    }

    /** The EEA "privacy settings" button, shown only when the consent rules require it. */
    @Composable
    fun PrivacyOptions() {
        if (!consent.privacyOptionsRequired) return
        val activity = LocalContext.current as? Activity ?: return
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { consent.showPrivacyOptions(activity) }
                .testTag("privacy-options"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "إعدادات الخصوصية",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
