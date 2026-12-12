package com.majek.dabsh.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.majek.dabsh.R
import com.majek.dabsh.ui.theme.Amber
import com.majek.dabsh.ui.theme.Cairo
import com.majek.dabsh.ui.theme.Navy
import com.majek.dabsh.ui.theme.White

/**
 * The header every setup screen shares: a small kicker, the title, and one line of help.
 * All right-aligned, because the app reads right to left.
 */
@Composable
fun ScreenHeader(kicker: String, title: String, subtitle: String?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = kicker,
            fontFamily = Cairo,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = title,
            fontFamily = Cairo,
            fontWeight = FontWeight.Black,
            fontSize = 30.sp,
            lineHeight = 38.sp,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontFamily = Cairo,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End
            )
        }
    }
}

/** The one amber button, 52dp tall and 24dp from the sides, as the screens draw it. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) Amber else Amber.copy(alpha = 0.4f))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = Cairo,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Navy
        )
    }
}

/** The brand lockup: the wordmark with the domino under it. */
@Composable
fun DabshLogo(
    modifier: Modifier = Modifier,
    wordmark: androidx.compose.ui.graphics.Color = White,
    wordSize: Int = 44
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.brand_name),
            fontFamily = Cairo,
            fontWeight = FontWeight.Black,
            fontSize = wordSize.sp,
            color = wordmark
        )
        Spacer(Modifier.height(4.dp))
        DominoTile(modifier = Modifier.width(74.dp).height(44.dp))
    }
}

/** A quiet row used for the small print at the bottom of a screen. */
@Composable
fun MutedRow(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Text(
            text = text,
            fontFamily = Cairo,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Shared 40dp square that carries a player's number, in that player's colour. */
@Composable
fun NumberChip(index: Int, slot: com.majek.dabsh.ui.theme.PlayerSlot, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(slot.surface),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${index + 1}",
            fontFamily = Cairo,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = slot.onSurface
        )
    }
}
