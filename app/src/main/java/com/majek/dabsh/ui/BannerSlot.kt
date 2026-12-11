package com.majek.dabsh.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds

/**
 * The one place an ad is allowed to appear: the bottom of the home and result screens.
 *
 * The owner's rules: never in the way, no video, nothing that interrupts a game. So this slot
 * never sits over content, never appears on the game screen, and it is an anchored adaptive
 * banner at the screen width, not a fixed-size rectangle.
 *
 * The height is held while the banner loads, so the screen does not jump when it arrives, and
 * the slot shrinks away with an animation when the load fails instead of leaving a hole.
 */
const val BANNERS_ENABLED = true

private enum class BannerState { Loading, Loaded, Failed }

@Composable
fun BannerSlot(modifier: Modifier = Modifier) {
    if (!BANNERS_ENABLED) return

    var state by remember { mutableStateOf(BannerState.Loading) }
    val widthDp = LocalConfiguration.current.screenWidthDp

    AnimatedVisibility(
        visible = state != BannerState.Failed,
        enter = expandVertically(),
        exit = shrinkVertically()
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("banner-slot")
        ) {
            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { context ->
                    // The SDK starts here, the first time a banner is actually needed, instead of
                    // on the main thread during activity start where nobody is waiting for it.
                    MobileAds.initialize(context) {}
                    AdView(context).apply {
                        adUnitId = AdsConfig.bannerUnitId
                        setAdSize(
                            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
                        )
                        adListener = object : AdListener() {
                            override fun onAdLoaded() {
                                state = BannerState.Loaded
                            }

                            override fun onAdFailedToLoad(error: LoadAdError) {
                                // No banner, no space: the slot collapses and the screen closes up.
                                state = BannerState.Failed
                            }
                        }
                        loadAd(AdRequest.Builder().build())
                    }
                }
            )
        }
    }
}
