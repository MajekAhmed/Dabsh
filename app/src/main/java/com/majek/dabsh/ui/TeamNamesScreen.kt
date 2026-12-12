package com.majek.dabsh.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import com.majek.dabsh.ui.components.PrimaryButton
import com.majek.dabsh.ui.components.ScreenHeader
import com.majek.dabsh.ui.components.SplitPreview
import com.majek.dabsh.ui.theme.Cairo
import com.majek.dabsh.ui.theme.Grey
import com.majek.dabsh.ui.theme.Navy
import com.majek.dabsh.ui.theme.PlayerSlot
import com.majek.dabsh.viewmodel.GameViewModel

/** Step two in teams mode: a name for each of the two teams. */
@Composable
fun TeamNamesScreen(vm: GameViewModel, onNext: () -> Unit) {
    val labels = listOf(stringResource(R.string.team_one), stringResource(R.string.team_two))
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (vm.draftNames.all { it.isBlank() }) {
            NameMemory.teams(context).forEachIndexed { index, name ->
                if (index < vm.draftNames.size) vm.setDraftName(index, name)
            }
        }
    }
    val colourNames = listOf(stringResource(R.string.color_navy), stringResource(R.string.color_amber))

    AppFrame {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(kicker = stringResource(R.string.mode_teams), title = stringResource(R.string.teams_title), subtitle = stringResource(R.string.teams_subtitle))
            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                repeat(2) { index ->
                    TeamCard(
                        label = labels[index],
                        colourName = colourNames[index],
                        value = vm.draftTeams[index],
                        onValueChange = { vm.setDraftTeam(index, it) },
                        slot = PlayerSlot.of(index),
                        index = index
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.height(12.dp))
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
                SplitPreview(names = vm.draftTeams.toList(), height = 220.dp, scoreSize = 18)
            }

            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                text = stringResource(R.string.action_next),
                onClick = {
                    NameMemory.saveTeams(context, vm.draftNames)
                    onNext()
                },
                modifier = Modifier.testTag("teams-next")
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TeamCard(
    label: String,
    colourName: String,
    value: String,
    onValueChange: (String) -> Unit,
    slot: PlayerSlot,
    index: Int
) {
    // Minimum height, not fixed: at a large system font the team name was taller than the card
    // and its bottom was cut off. The colour strip is drawn over the card's edge from a Box so it
    // follows whatever height the card ends up with.
    Box(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 104.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, Grey, RoundedCornerShape(14.dp))
                .padding(end = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = label,
                    fontFamily = Cairo,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp,
                        lineHeight = 34.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.End
                    ),
                    cursorBrush = SolidColor(Navy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("team-$index"),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterEnd) {
                            if (value.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.team_name_label),
                                    fontFamily = Cairo,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 24.sp,
                                    lineHeight = 34.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                            inner()
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(slot.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = colourName,
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = slot.onSurface
                    )
                }
            }
        }
        // The team's own colour runs down the edge of the card, so the name is already tied to
        // the stripe it will get on the board.
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(6.dp)
                .fillMaxHeight()
                .background(slot.surface)
        )
    }
}
