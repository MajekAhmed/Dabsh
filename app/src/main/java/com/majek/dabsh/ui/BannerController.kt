package com.majek.dabsh.ui

import android.content.Context
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds

enum class BannerState { Loading, Loaded, Failed }

/**
 * One banner for the whole app.
 *
 * It used to be built inside the screen: every navigation made a new [AdView], called
 * `MobileAds.initialize` again, and left the old view behind with no `destroy()`. One banner
 * owned here means one request per session, one view, and a single place to destroy it.
 */
class BannerController(private val appContext: Context) {

    var state by mutableStateOf(BannerState.Loading)
        private set

    private var adView: AdView? = null
    private var started = false

    /** Puts the shared banner into [host], creating and loading it the first time. */
    fun attach(host: FrameLayout, widthDp: Int) {
        val view = adView ?: build(widthDp) ?: return
        (view.parent as? ViewGroup)?.removeView(view)
        host.addView(
            view,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    /** Detaches without destroying: the same banner comes back on the next screen. */
    fun detach(host: FrameLayout) {
        adView?.let { view -> (view.parent as? ViewGroup)?.removeView(view) }
        host.removeAllViews()
    }

    private fun build(widthDp: Int): AdView? {
        if (!BANNERS_ENABLED) {
            state = BannerState.Failed
            return null
        }
        val context = appContext
        if (!started) {
            started = true
            // Started the first time a banner is actually needed, not on the main thread during
            // activity start.
            MobileAds.initialize(context) { }
        }
        val view = AdView(context).apply {
            adUnitId = AdsConfig.bannerUnitId
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp))
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    state = BannerState.Loaded
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    state = BannerState.Failed
                }
            }
            loadAd(AdRequest.Builder().build())
        }
        adView = view
        return view
    }

    /** Called when the activity is going away for good. */
    fun destroy() {
        adView?.destroy()
        adView = null
        started = false
    }
}

val LocalBannerController = staticCompositionLocalOf<BannerController?> { null }
