package com.majek.dabsh.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.majek.dabsh.model.Side
import com.majek.dabsh.ui.components.AppFrame
import com.majek.dabsh.ui.components.AutoSizeText
import com.majek.dabsh.ui.components.PrimaryButton
import com.majek.dabsh.ui.theme.Cairo
import com.majek.dabsh.ui.theme.PlayerSlot
import com.majek.dabsh.viewmodel.GameMode
import com.majek.dabsh.viewmodel.GameViewModel

/**
 * The board: one horizontal stripe per player or team, top to bottom.
 *
 * Every mode uses the same split, so there is one layout here and not four. The stripes divide
 * whatever height is left above the banner, which is why no stripe is ever clipped by it. The
 * panel inside a stripe is the touch target that opens that side's points popup, and it carries
 * the side's own colour, so a player taps their own colour.
 */
@Composable
fun GameBoardScreen(
    vm: GameViewModel,
    onExit: () -> Unit
) {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    var confirmExit by remember { mutableStateOf(false) }

    // Back on a live board asks first: leaving mid-game is easy to do by accident and there is
    // no undo for a half-played round.
    BackHandler(enabled = true) { confirmExit = true }

    val teams = vm.mode == GameMode.Teams
    val count = vm.sides.size
    val separator = if (dark) Color.Black else Color.White

    val nameSize = when {
        teams -> 19
        count == 2 -> 54
        count == 3 -> 23
        else -> 17
    }
    val scoreSize = when {
        teams -> 70
        count == 2 -> 89
        count == 3 -> 59
        else -> 44
    }

    AppFrame {
        Column(Modifier.fillMaxSize()) {
            vm.sides.forEachIndexed { index, side ->
                Stripe(
                    side = side,
                    index = index,
                    teams = teams,
                    nameSize = nameSize,
                    scoreSize = scoreSize,
                    onTap = { vm.openEditor(index) },
                    modifier = Modifier.weight(1f)
                )
                if (index < vm.sides.lastIndex) {
                    Spacer(Modifier.fillMaxWidth().height(2.dp).background(separator))
                }
            }
        }
    }

    if (confirmExit) {
        ExitDialog(
            onDismiss = { confirmExit = false },
            onExit = {
                confirmExit = false
                onExit()
            }
        )
    }
}

@Composable
private fun Stripe(
    side: Side,
    index: Int,
    teams: Boolean,
    nameSize: Int,
    scoreSize: Int,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slot = PlayerSlot.of(index)
    val dark = androidx.compose.foundation.isSystemInDarkTheme()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(slot.surface)
    ) {
        val panelModifier = if (teams) {
            Modifier
                .fillMaxWidth(0.867f)
                .fillMaxHeight(0.587f)
                .align(Alignment.Center)
                .clip(RoundedCornerShape(15.dp))
        } else {
            Modifier
                .fillMaxSize()
                .padding(12.dp)
                .clip(RoundedCornerShape(11.dp))
        }

        Box(
            modifier = panelModifier
                .background(slot.panel)
                .border(1.dp, slot.panelBorder(dark), RoundedCornerShape(if (teams) 15.dp else 11.dp))
                .clickable { onTap() }
                .testTag("player-$index"),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val density = LocalDensity.current
                val maxTextWidth = with(density) { (maxWidth - 60.dp).toPx() }.toInt()
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AutoSizeText(
                        text = side.name.ifBlank { "لاعب ${index + 1}" },
                        style = TextStyle(
                            fontFamily = Cairo,
                            fontWeight = FontWeight.Bold,
                            fontSize = nameSize.sp,
                            color = slot.onSurface
                        ),
                        maxWidthPx = maxTextWidth
                    )
                    Spacer(Modifier.height(if (teams) 8.dp else 2.dp))
                    Text(
                        text = "${side.score}",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Black,
                        fontSize = scoreSize.sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        color = slot.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ExitDialog(onDismiss: () -> Unit, onExit: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "تخرج من الجولة؟",
                fontFamily = Cairo,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "النتيجة هتتحفظ، وتقدر ترجع تكملها بعدين",
                fontFamily = Cairo,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth()) {
                Box(Modifier.weight(1f)) {
                    PrimaryButton(text = "اخرج", onClick = onExit)
                }
                Spacer(Modifier.size(12.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "كمّل",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
