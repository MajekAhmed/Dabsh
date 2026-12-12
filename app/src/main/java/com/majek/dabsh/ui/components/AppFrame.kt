package com.majek.dabsh.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.majek.dabsh.ui.AdsHost

/**
 * The frame every screen except the splash sits in: content on top, the ad strip under it,
 * and the system navigation bar under that.
 *
 * The content is measured against what is left after the strip, which is exactly what the
 * design asks for on the game screen: the stripes divide the space above the banner, so no
 * stripe is ever covered by it.
 */
@Composable
fun AppFrame(
    modifier: Modifier = Modifier,
    banner: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding(),
            content = content
        )
        if (banner) {
            // One call, two answers: the ads build draws its 56dp strip here, the ads-off build
            // draws nothing and reserves no space at all.
            AdsHost.Strip()
        } else {
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}
