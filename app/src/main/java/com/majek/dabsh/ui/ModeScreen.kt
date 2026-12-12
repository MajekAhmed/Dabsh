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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.majek.dabsh.R
import com.majek.dabsh.ui.components.AppFrame
import com.majek.dabsh.ui.components.CheckMark
import com.majek.dabsh.ui.components.DominoTile
import com.majek.dabsh.ui.components.PeopleMark
import com.majek.dabsh.ui.components.PrimaryButton
import com.majek.dabsh.ui.components.ScreenHeader
import com.majek.dabsh.ui.theme.Amber
import com.majek.dabsh.ui.theme.AmberSoft
import com.majek.dabsh.ui.theme.Cairo
import com.majek.dabsh.ui.theme.Navy
import com.majek.dabsh.ui.theme.White
import com.majek.dabsh.viewmodel.GameMode
import com.majek.dabsh.viewmodel.GameViewModel

/** Step one: solo or teams. The choice only decides the two setup screens that follow. */
@Composable
fun ModeScreen(vm: GameViewModel, onNext: () -> Unit, onPrivacy: () -> Unit) {
    AppFrame {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                kicker = stringResource(R.string.brand_name),
                title = stringResource(R.string.mode_title),
                subtitle = stringResource(R.string.mode_subtitle)
            )
            Spacer(Modifier.height(28.dp))

            ModeCard(
                title = stringResource(R.string.mode_solo),
                subtitle = stringResource(R.string.mode_solo_sub),
                selected = vm.draftMode == GameMode.Solo,
                onSelect = { vm.chooseMode(GameMode.Solo) },
                icon = { tint -> PeopleMark(tint = tint, size = 26.dp) },
                testTag = "mode-solo"
            )
            Spacer(Modifier.height(12.dp))
            ModeCard(
                title = stringResource(R.string.mode_teams),
                subtitle = stringResource(R.string.mode_teams_sub),
                selected = vm.draftMode == GameMode.Teams,
                onSelect = { vm.chooseMode(GameMode.Teams) },
                icon = { tint -> DominoTile(Modifier.size(26.dp), tile = tint, pip = Amber, rotation = 0f) },
                testTag = "mode-teams"
            )

            Spacer(Modifier.weight(1f))
            PrimaryButton(text = stringResource(R.string.action_next), onClick = onNext, modifier = Modifier.testTag("mode-next"))
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.action_privacy),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPrivacy() }
                    .testTag("privacy-link")
                    .padding(vertical = 6.dp),
                textAlign = TextAlign.Center,
                fontFamily = Cairo,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onSelect: () -> Unit,
    icon: @Composable (Color) -> Unit,
    testTag: String
) {
    val container = if (selected) Amber else MaterialTheme.colorScheme.surface
    val content = if (selected) Navy else MaterialTheme.colorScheme.onSurface
    val border = if (selected) Amber else MaterialTheme.colorScheme.outline

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(122.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(container)
            .border(1.dp, border, RoundedCornerShape(18.dp))
            .clickable { onSelect() }
            .testTag(testTag)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (selected) Navy else AmberSoft),
            contentAlignment = Alignment.Center
        ) {
            icon(if (selected) White else Navy)
        }
        Spacer(Modifier.size(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontFamily = Cairo,
                fontWeight = FontWeight.Black,
                fontSize = 26.sp,
                color = content
            )
            Text(
                text = subtitle,
                fontFamily = Cairo,
                fontSize = 13.sp,
                color = content.copy(alpha = 0.8f),
                textAlign = TextAlign.End
            )
            if (selected) {
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Navy),
                    contentAlignment = Alignment.Center
                ) {
                    CheckMark(tint = White, size = 14.dp, stroke = 2.dp)
                }
            }
        }
    }
}
