package com.majek.dabsh.ui

import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.majek.dabsh.ui.theme.Cairo

/**
 * The one place an ad is allowed to appear: a 56dp strip under every screen but the splash.
 *
 * The owner's rules: never in the way, no video, nothing that interrupts a game. The strip is
 * part of the bottom bar, so the screen above it is measured against what is left and nothing
 * is ever covered. The height is held while the banner loads so the layout does not jump, and
 * the strip collapses when the load fails instead of leaving a labelled hole.
 *
 * The banner itself belongs to [BannerController], which lives as long as the activity: this
 * composable only puts it on screen, so moving between screens no longer makes a new request.
 */
const val BANNERS_ENABLED = true

private val BannerLight = Color(0xFFE5E5E5)
private val BannerDark = Color(0xFF0A0F19)
private val BannerLine = Color(0xFF2A3A55)

@Composable
fun BannerSlot(modifier: Modifier = Modifier) {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val controller = LocalBannerController.current
    val consent = LocalAdConsent.current
    val background = if (dark) BannerDark else BannerLight
    val widthDp = LocalConfiguration.current.screenWidthDp
    val state = controller?.state ?: BannerState.Failed
    // No ad request goes out before the consent gate has answered one way or the other.
    val waitingForConsent = consent.state == AdConsentState.Pending
    val visible = BANNERS_ENABLED && state != BannerState.Failed && controller != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (visible) background else MaterialTheme.colorScheme.background)
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(Modifier.fillMaxWidth().background(background)) {
                if (dark) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(BannerLine))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("banner-slot"),
                    contentAlignment = Alignment.Center
                ) {
                    if (state == BannerState.Loading || waitingForConsent) {
                        Text(
                            text = "مساحة إعلان",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = if (dark) Color(0xFF8A93A5) else Color(0xFF8A8F99)
                        )
                    }
                    if (controller != null && !waitingForConsent) {
                        AndroidView(
                            modifier = Modifier.fillMaxWidth(),
                            factory = { context ->
                                FrameLayout(context).also { host ->
                                    controller.attach(host, widthDp)
                                }
                            },
                            onRelease = { host -> controller.detach(host) }
                        )
                    }
                }
            }
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}
