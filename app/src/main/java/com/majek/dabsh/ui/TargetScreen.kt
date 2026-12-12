package com.majek.dabsh.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.majek.dabsh.R
import com.majek.dabsh.ui.components.AppFrame
import com.majek.dabsh.ui.components.PrimaryButton
import com.majek.dabsh.ui.components.ScreenHeader
import com.majek.dabsh.ui.components.fittedTextSize
import com.majek.dabsh.ui.theme.Amber
import com.majek.dabsh.ui.theme.Cairo
import com.majek.dabsh.ui.theme.Grey
import com.majek.dabsh.ui.theme.Navy
import com.majek.dabsh.viewmodel.GameViewModel

/**
 * Step three: the score the first side to reach ends the game.
 *
 * The target is typed, not picked: a group that plays to 102 or 205 could not say so on the old
 * 50/75/100/150/200 ladder. The big card is the field itself, so the number the user types is
 * the number the card shows, and the start button stays off until it holds a real target.
 */
@Composable
fun TargetScreen(vm: GameViewModel, onStart: () -> Unit) {
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val scroll = rememberScrollState()
    val valid = vm.draftTargetIsValid
    val text = vm.draftTargetText

    // The keyboard covers the start button on a short screen. As soon as the number is one the
    // game can start with, the screen scrolls to the button so it is reachable without guessing.
    LaunchedEffect(valid) {
        if (valid) runCatching { scroll.animateScrollTo(scroll.maxValue) }
    }

    AppFrame {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(kicker = stringResource(R.string.target_kicker), title = stringResource(R.string.target_title), subtitle = stringResource(R.string.target_rule))
            Spacer(Modifier.height(20.dp))

            // The card grows with the text instead of holding a fixed 230dp: at a large system
            // font the number used to be cut off by the card's own edge.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = if (valid) 1.dp else 2.dp,
                        color = if (valid) Grey else MaterialTheme.colorScheme.error,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { focus.requestFocus() }
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .testTag("target-card"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.target_label),
                        fontFamily = Cairo,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    TargetNumberField(
                        value = text,
                        onValueChange = { vm.typeTarget(it) },
                        focus = focus,
                        onDone = { focusManager.clearFocus() }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.unit_point),
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = when {
                    text.isEmpty() -> stringResource(R.string.target_hint_empty)
                    !valid -> stringResource(R.string.target_hint_invalid)
                    else -> stringResource(R.string.target_hint_ok)
                },
                modifier = Modifier.fillMaxWidth().testTag("target-hint"),
                textAlign = TextAlign.End,
                fontFamily = Cairo,
                fontSize = 12.sp,
                color = if (valid) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
            )

            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(R.string.action_start_round),
                onClick = onStart,
                enabled = valid,
                modifier = Modifier.testTag("start")
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

/**
 * The big number, typed in place.
 *
 * It is a text field, not a Text, so tapping the card starts the keyboard; the size is measured
 * against the space it has, so four digits and a large system font still fit instead of running
 * off the card.
 */
@Composable
private fun TargetNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    focus: FocusRequester,
    onDone: () -> Unit
) {
    val style = TextStyle(
        fontFamily = Cairo,
        fontWeight = FontWeight.Black,
        fontSize = 76.sp,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }.toInt()
        val size = fittedTextSize(text = value.ifEmpty { "0" }, style = style, maxWidthPx = widthPx)

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = style.copy(fontSize = size, lineHeight = size * 1.2f),
            cursorBrush = SolidColor(if (MaterialTheme.colorScheme.background.luminanceIsLight()) Navy else Amber),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focus)
                .testTag("target-field"),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text(
                            text = "0",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.Black,
                            fontSize = size,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        )
                    }
                    inner()
                }
            }
        )
    }
}

internal fun androidx.compose.ui.graphics.Color.luminanceIsLight(): Boolean =
    (0.299 * red + 0.587 * green + 0.114 * blue) >= 0.5
