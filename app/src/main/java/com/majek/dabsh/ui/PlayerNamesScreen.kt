package com.majek.dabsh.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.majek.dabsh.utils.NameMemory
import com.majek.dabsh.R
import com.majek.dabsh.ui.components.AppFrame
import com.majek.dabsh.ui.components.NumberChip
import com.majek.dabsh.ui.components.PrimaryButton
import com.majek.dabsh.ui.components.ScreenHeader
import com.majek.dabsh.ui.components.SplitPreview
import com.majek.dabsh.ui.theme.Amber
import com.majek.dabsh.ui.theme.Cairo
import com.majek.dabsh.ui.theme.Grey
import com.majek.dabsh.ui.theme.Navy
import com.majek.dabsh.ui.theme.PlayerSlot
import com.majek.dabsh.viewmodel.GameViewModel

/** Step two in solo mode: how many players, and what to call them. */
@Composable
fun PlayerNamesScreen(vm: GameViewModel, onNext: () -> Unit) {
    val count = vm.draftCount
    val context = LocalContext.current

    // Names typed last time come back, but only into fields that are still empty: a game the
    // system restored keeps the names it was played with.
    LaunchedEffect(Unit) {
        if (vm.draftNames.all { it.isBlank() }) {
            NameMemory.solo(context).forEachIndexed { index, name ->
                if (index < vm.draftNames.size) vm.setDraftName(index, name)
            }
        }
    }
    AppFrame {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(kicker = stringResource(R.string.mode_solo), title = stringResource(R.string.players_title), subtitle = stringResource(R.string.players_subtitle))
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = stringResource(R.string.players_count),
                    fontFamily = Cairo,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(10.dp))
                CountSegment(selected = count, onSelect = { vm.chooseCount(it) })
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                repeat(count) { index ->
                    NameField(
                        value = vm.draftNames[index],
                        onValueChange = { vm.setDraftName(index, it) },
                        index = index,
                        slot = PlayerSlot.of(index)
                    )
                    Spacer(Modifier.height(10.dp))
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.split_label),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    fontFamily = Cairo,
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                SplitPreview(names = vm.draftNames.take(count))
            }

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = stringResource(R.string.action_next),
                onClick = {
                    NameMemory.saveSolo(context, vm.draftNames.take(count))
                    onNext()
                },
                modifier = Modifier.testTag("names-next")
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CountSegment(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        // The design reads 2, 3, 4 from left to right, so the row is fed in reverse under RTL.
        listOf(4, 3, 2).forEach { value ->
            val active = value == selected
            Box(
                modifier = Modifier
                    // 48dp square: the smallest target a finger hits reliably.
                    .width(48.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (active) Amber else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onSelect(value) }
                    .testTag("players-$value"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$value",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (active) Navy else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun NameField(
    value: String,
    onValueChange: (String) -> Unit,
    index: Int,
    slot: PlayerSlot,
    label: String = stringResource(R.string.player_default)
) {
    // The height is a minimum, not a fixed 64dp: with a large system font the label and the name
    // together were taller than the box, and the bottom of the name was cut off by the border.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, Grey, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = label,
                fontFamily = Cairo,
                fontSize = 10.sp,
                // An explicit line height keeps the box taller than Cairo's Arabic glyphs; without
                // it the descenders were drawn outside the label and the card below painted over them.
                lineHeight = 16.sp,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 30.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.End
                ),
                cursorBrush = SolidColor(Navy),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name-$index"),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterEnd) {
                        if (value.isEmpty()) {
                            Text(
                                text = stringResource(R.string.player_name_label),
                                fontFamily = Cairo,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                lineHeight = 30.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                        inner()
                    }
                }
            )
        }
        Spacer(Modifier.width(12.dp))
        NumberChip(index = index, slot = slot)
    }
}
