package com.majek.dabsh.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
 * the stripe table gives, steps down until it fits the panel, stops at 60% of that size, and
 * only then falls back to an ellipsis.
 */
@Composable
fun AutoSizeText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxWidthPx: Int = Int.MAX_VALUE,
    minScale: Float = 0.6f
) {
    val measurer = rememberTextMeasurer()
    val fitted = remember(text, style, maxWidthPx) {
        if (maxWidthPx == Int.MAX_VALUE || text.isEmpty()) {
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
                if (result.size.width <= maxWidthPx) break
                size = (size.value * 0.95f).sp
            }
            size
        }
    }
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(fontSize = fitted, textAlign = TextAlign.Center),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
