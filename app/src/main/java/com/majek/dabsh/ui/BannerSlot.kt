package com.majek.dabsh.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * The place a banner will live, reserved now and empty until the ads arrive.
 *
 * The owner's rules for the ads: never in the way, no video, nothing that interrupts a game.
 * So the slot only exists at the bottom of the home and result screens, it is never drawn over
 * content, and it grows and shrinks with an animation so the screen never jumps when a banner
 * fills or fails to load.
 *
 * No ads SDK is wired yet: the App ID and the unit IDs have to come from the owner first, and
 * a half-wired SDK is worse than none. When they arrive, the box below holds the banner view.
 */
const val BANNER_SLOT_HEIGHT_DP = 56

/** Off until the real unit IDs arrive. Nothing renders while it is false. */
const val BANNERS_ENABLED = false

@Composable
fun BannerSlot(
    modifier: Modifier = Modifier,
    visible: Boolean = BANNERS_ENABLED
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(),
        exit = shrinkVertically()
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(BANNER_SLOT_HEIGHT_DP.dp)
                .padding(vertical = 8.dp)
                .animateContentSize()
                .testTag("banner-slot"),
            contentAlignment = Alignment.Center
        ) {
            // The banner view goes here. Until then the space is kept, not used.
            Text(
                text = "",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}
