package com.majek.dabsh.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.majek.dabsh.R
import com.majek.dabsh.ui.theme.Cairo
import com.majek.dabsh.ui.theme.PlayerSlot

/**
 * A small stand-in for the game board, so the setup screens show the split before the game
 * starts. It is built from the same number of sides and the same colours as the real board.
 */
@Composable
fun SplitPreview(
    names: List<String>,
    modifier: Modifier = Modifier,
    height: Dp = 190.dp,
    scoreSize: Int = 14
) {
    val separator = if (MaterialTheme.colorScheme.background.luminanceIsDark()) {
        androidx.compose.ui.graphics.Color.Black
    } else {
        androidx.compose.ui.graphics.Color.White
    }
    Column(modifier.fillMaxWidth().height(height)) {
        names.forEachIndexed { index, name ->
            val slot = PlayerSlot.of(index)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(slot.surface),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = name.ifBlank { stringResource(R.string.player_default_numbered, index + 1) },
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = slot.onSurface
                    )
                    Text(
                        text = "0",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Black,
                        fontSize = scoreSize.sp,
                        color = slot.onSurface
                    )
                }
            }
            if (index < names.lastIndex) {
                Spacer(Modifier.fillMaxWidth().height(2.dp).background(separator))
            }
        }
    }
}

internal fun androidx.compose.ui.graphics.Color.luminanceIsDark(): Boolean =
    (0.299 * red + 0.587 * green + 0.114 * blue) < 0.5
