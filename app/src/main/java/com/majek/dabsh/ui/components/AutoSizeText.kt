package com.majek.dabsh.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * A name that shrinks to fit instead of being cut.
 *
 * The design rule: a name is never truncated while it can still be read. It starts at the size
 * the stripe table gives, steps down until it fits the box it is given, stops at 60% of that
 * size, and only then falls back to an ellipsis. The composable measures its own width, so the
 * caller only has to hand it the space with fillMaxWidth.
 */
@Composable
fun AutoSizeText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    minScale: Float = 0.6f
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current

    BoxWithConstraints(modifier) {
        val widthPx = with(density) { maxWidth.toPx() }.toInt()
        val fitted = remember(text, style, widthPx) {
            if (widthPx <= 0 || text.isEmpty()) {
                style.fontSize
            } else {
                var size: TextUnit = style.fontSize
                val floor = (style.fontSize.value * minScale).sp
                while (size > floor) {
                    val result = measurer.measure(
                        AnnotatedString(text),
                        style.copy(fontSize = size),
                        maxLines = 1
                    )
                    if (result.size.width <= widthPx) break
                    size = (size.value * 0.94f).sp
                }
                size
            }
        }
        BasicText(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            style = style.copy(fontSize = fitted, textAlign = TextAlign.Center),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
