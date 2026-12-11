package com.majek.dabsh.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
 * The board: one stripe per player or team.
 *
 * Portrait stacks the stripes; landscape puts them side by side, because four stripes in a
 * landscape phone left each one shorter than its own name and score. Every mode uses the same
 * stripe, so there is one layout here and not four. The panel inside a stripe is the touch
 * target that opens that side's points popup, and it carries the side's own colour.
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
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // The screen decides the split, never the number of players: a 2-player game in
            // portrait is one stripe above the other, and only a landscape screen puts them side
            // by side. (The first version asked the same question backwards and split portrait
            // games into two columns, which is what the owner saw on his phone.)
            val landscape = maxWidth > maxHeight
            val rows = boardRows(count, landscape)

            Column(Modifier.fillMaxSize()) {
                rows.forEachIndexed { rowIndex, row ->
                    Row(Modifier.fillMaxWidth().weight(1f)) {
                        row.forEachIndexed { cellIndex, sideIndex ->
                            val side = vm.sides.getOrNull(sideIndex)
                            if (side == null) {
                                Spacer(Modifier.weight(1f))
                            } else {
                                Stripe(
                                    side = side,
                                    index = sideIndex,
                                    teams = teams,
                                    nameSize = nameSize,
                                    scoreSize = scoreSize,
                                    onTap = { vm.openEditor(sideIndex) },
                                    onLongPress = { vm.openHistory(sideIndex) },
                                    isTurn = vm.turnIndex == sideIndex,
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                            }
                            if (cellIndex < row.lastIndex) {
                                Spacer(Modifier.width(2.dp).fillMaxHeight().background(separator))
                            }
                        }
                    }
                    if (rowIndex < rows.lastIndex) {
                        Spacer(Modifier.fillMaxWidth().height(2.dp).background(separator))
                    }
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

/**
 * Which stripes share a row, decided by the screen and not by how many players there are.
 *
 * Portrait: every stripe gets its own row, so they stack, whatever the count.
 * Landscape: two stripes per row, so three or four players make a 2x2 grid and the last cell is
 * left empty to keep every stripe the same size.
 */
internal fun boardRows(count: Int, landscape: Boolean): List<List<Int>> = when {
    count <= 0 -> emptyList()
    !landscape -> (0 until count).map { listOf(it) }
    count <= 2 -> listOf((0 until count).toList())
    else -> listOf((0 until 2).toList(), (2 until count).toList())
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Stripe(
    side: Side,
    index: Int,
    teams: Boolean,
    nameSize: Int,
    scoreSize: Int,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    isTurn: Boolean,
    modifier: Modifier = Modifier
) {
    val slot = PlayerSlot.of(index)
    val dark = androidx.compose.foundation.isSystemInDarkTheme()

    // A slow pulse on the side whose turn it is, so it is clear where the next round goes
    // without adding another element to the board.
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    }
    val transition = rememberInfiniteTransition(label = "turn")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "turn-pulse"
    )
    val glow = if (isTurn && !reduceMotion) pulse else if (isTurn) 1f else 0f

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

        BoxWithConstraints(
            modifier = panelModifier
                .background(slot.panel)
                .border(
                    width = if (isTurn) 2.dp else 1.dp,
                    color = if (isTurn) lerp(slot.panelBorder(dark), slot.onSurface, glow * 0.55f)
                    else slot.panelBorder(dark),
                    shape = RoundedCornerShape(if (teams) 15.dp else 11.dp)
                )
                .combinedClickable(
                    // The long press is the only way to the round history, so it carries a label
                    // of its own: without it TalkBack reads it as an unnamed long click.
                    onClickLabel = "أضف نقاط",
                    onLongClickLabel = "سجل الجولات",
                    onClick = onTap,
                    onLongClick = onLongPress
                )
                .semantics {
                    contentDescription = "${side.name}، ${side.score} نقطة"
                    if (isTurn) stateDescription = "دورك"
                }
                .testTag("player-$index"),
            contentAlignment = Alignment.Center
        ) {
            // A stripe in landscape can be shorter than the sizes the design table gives, so
            // both the name and the score are measured against the box they actually have.
            val heightFactor = (maxHeight / 150.dp).coerceIn(0.45f, 1f)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isTurn) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(slot.onSurface.copy(alpha = 0.35f + 0.65f * glow))
                            .testTag("turn-dot-$index")
                    )
                }
                AutoSizeText(
                    text = side.name.ifBlank { "لاعب ${index + 1}" },
                    style = TextStyle(
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Bold,
                        fontSize = (nameSize * heightFactor).sp,
                        color = slot.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(if (teams) 8.dp else 2.dp))
                AutoSizeText(
                    text = "${side.score}",
                    style = TextStyle(
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Black,
                        fontSize = (scoreSize * heightFactor).sp,
                        fontFeatureSettings = "tnum",
                        color = slot.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    minScale = 0.55f
                )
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
                lineHeight = 30.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "النتيجة هتتحفظ، وتقدر ترجع تكملها بعدين",
                fontFamily = Cairo,
                fontSize = 13.sp,
                lineHeight = 20.sp,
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
