package com.majek.dabsh.ui

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.majek.dabsh.model.Side
import com.majek.dabsh.ui.components.CheckMark
import com.majek.dabsh.ui.components.CrossMark
import com.majek.dabsh.ui.components.TrophyMark
import com.majek.dabsh.ui.theme.Amber
import com.majek.dabsh.ui.theme.Cairo
import com.majek.dabsh.ui.theme.Grey
import com.majek.dabsh.ui.theme.Navy
import com.majek.dabsh.ui.theme.PlayerSlot
import com.majek.dabsh.ui.theme.White
import com.majek.dabsh.utils.ShareCardData
import com.majek.dabsh.utils.shareCard
import com.majek.dabsh.viewmodel.GamePhase
import com.majek.dabsh.viewmodel.GameViewModel
import kotlin.random.Random

/**
 * The two popups live above everything, including the ad strip, because the scrim is meant to
 * cover the whole screen. They are hosted here, at the root, so they can do that.
 */
@Composable
fun GameOverlays(vm: GameViewModel, onNewRound: () -> Unit) {
    PointsHost(vm)
    VictoryHost(vm, onNewRound)
}

@Composable
private fun PointsHost(vm: GameViewModel) {
    var visible by remember { mutableStateOf(false) }
    var index by remember { mutableIntStateOf(0) }

    LaunchedEffect(vm.editingSide) {
        val editing = vm.editingSide
        if (editing != null) {
            index = editing
            visible = true
        } else {
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.8f)),
        exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.96f, animationSpec = tween(160))
    ) {
        val side = vm.sides.getOrNull(index) ?: return@AnimatedVisibility
        PointsPopup(side = side, index = index, vm = vm)
    }
}

@Composable
private fun PointsPopup(side: Side, index: Int, vm: GameViewModel) {
    val slot = PlayerSlot.of(index)
    val haptics = LocalHapticFeedback.current
    var input by remember(index) { mutableStateOf("") }
    val tick = { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable { vm.closeEditor() }
            .testTag("points-popup"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(slot.surface)
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "الجولة ${side.rounds.size + 1}",
                    fontFamily = Cairo,
                    fontSize = 11.sp,
                    color = slot.onSurface.copy(alpha = 0.7f)
                )
                Text(
                    text = side.name,
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Black,
                    fontSize = 26.sp,
                    color = slot.onSurface
                )
                Text(
                    text = "النتيجة الحالية ${side.score}",
                    fontFamily = Cairo,
                    fontSize = 12.sp,
                    color = slot.onSurface.copy(alpha = 0.75f)
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = input.ifEmpty { "0" },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("round-value"),
                textAlign = TextAlign.Center,
                fontFamily = Cairo,
                fontWeight = FontWeight.Black,
                fontSize = 60.sp,
                lineHeight = 68.sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
                color = slot.onSurface
            )
            Text(
                text = "نقاط الجولة",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontFamily = Cairo,
                fontSize = 11.sp,
                color = slot.onSurface.copy(alpha = 0.75f)
            )

            Spacer(Modifier.height(16.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("clear", "0", "ok")
            )
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        Key(
                            key = key,
                            slot = slot,
                            onPress = {
                                tick()
                                when (key) {
                                    "clear" -> input = ""
                                    "ok" -> {
                                        vm.addRound(index, input.toIntOrNull() ?: 0)
                                        vm.nextTurn()
                                        vm.closeEditor()
                                    }
                                    else -> if (input.length < 4) input += key
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, slot.onSurface.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .clickable { vm.closeEditor() }
                    .testTag("popup-cancel"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "إلغاء",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = slot.onSurface
                )
            }
        }
    }
}

@Composable
private fun Key(key: String, slot: PlayerSlot, onPress: () -> Unit, modifier: Modifier = Modifier) {
    val isOk = key == "ok"
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isOk) slot.onSurface else slot.raised)
            .clickable { onPress() }
            .testTag(if (isOk) "key-ok" else "key-$key"),
        contentAlignment = Alignment.Center
    ) {
        when (key) {
            "clear" -> CrossMark(tint = slot.onSurface, size = 20.dp, stroke = 2.5.dp)
            "ok" -> CheckMark(tint = slot.surface, size = 22.dp, stroke = 3.dp)
            else -> Text(
                text = key,
                fontFamily = Cairo,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = slot.onSurface
            )
        }
    }
}

@Composable
private fun VictoryHost(vm: GameViewModel, onNewRound: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    var winnerIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(vm.phase) {
        if (vm.phase == GamePhase.Finished) {
            winnerIndex = vm.sides.indexOfFirst { it == vm.winner() }.coerceAtLeast(0)
            visible = true
        } else {
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + scaleIn(initialScale = 1.04f, animationSpec = spring(dampingRatio = 0.72f)),
        exit = fadeOut(tween(160))
    ) {
        val winner = vm.sides.getOrNull(winnerIndex) ?: return@AnimatedVisibility
        VictoryPopup(vm = vm, winner = winner, winnerIndex = winnerIndex, onNewRound = onNewRound)
    }
}

@Composable
private fun VictoryPopup(vm: GameViewModel, winner: Side, winnerIndex: Int, onNewRound: () -> Unit) {
    val slot = PlayerSlot.of(winnerIndex)
    val context = LocalContext.current
    val runnerUp = vm.sides.filterIndexed { i, _ -> i != winnerIndex }.maxByOrNull { it.score }

    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f))) {
        Confetti(Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(slot.surface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(slot.onSurface.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                TrophyMark(tint = slot.onSurface, size = 30.dp)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "الفائز",
                fontFamily = Cairo,
                fontSize = 12.sp,
                color = slot.onSurface.copy(alpha = 0.75f)
            )
            Text(
                text = winner.name,
                fontFamily = Cairo,
                fontWeight = FontWeight.Black,
                fontSize = 30.sp,
                color = slot.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${winner.score}",
                fontFamily = Cairo,
                fontWeight = FontWeight.Black,
                fontSize = 64.sp,
                lineHeight = 72.sp,
                style = TextStyle(fontFeatureSettings = "tnum"),
                color = slot.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(slot.onSurface.copy(alpha = 0.25f)))
            Spacer(Modifier.height(10.dp))
            if (runnerUp != null) {
                Text(
                    text = "${runnerUp.name} ${runnerUp.score}",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = slot.onSurface.copy(alpha = 0.85f)
                )
            }
            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(slot.onSurface)
                    .clickable {
                        shareCard(
                            context = context,
                            data = ShareCardData(
                                winnerName = winner.name,
                                winnerScore = winner.score,
                                opponentName = runnerUp?.name ?: "",
                                opponentScore = runnerUp?.score ?: 0
                            )
                        )
                    }
                    .testTag("share-card"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "شارك كارت الفوز",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = slot.surface
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, slot.onSurface.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .clickable {
                        vm.newRound()
                        onNewRound()
                    }
                    .testTag("new-round"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "جولة جديدة",
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = slot.onSurface
                )
            }
        }
    }
}

private data class Piece(
    val x: Float,
    val delay: Float,
    val size: Float,
    val rotation: Float,
    val spin: Float,
    val colour: Color,
    val circle: Boolean
)

/** Confetti in the brand colours. It falls once and settles; with reduce-motion it is still. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val reduceMotion = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val pieces = remember {
        val random = Random(7)
        val palette = listOf(Amber, White, Grey, Color(0xFFB3BCCC))
        List(90) {
            Piece(
                x = random.nextFloat(),
                delay = random.nextFloat() * 0.45f,
                size = 6f + random.nextFloat() * 12f,
                rotation = random.nextFloat() * 360f,
                spin = -180f + random.nextFloat() * 360f,
                colour = palette[random.nextInt(palette.size)],
                circle = random.nextBoolean()
            )
        }
    }
    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (!reduceMotion) progress.animateTo(1f, tween(1400))
    }

    Canvas(modifier) {
        pieces.forEach { piece ->
            val local = ((progress.value - piece.delay) / (1f - piece.delay)).coerceIn(0f, 1f)
            if (local <= 0f) return@forEach
            val x = piece.x * size.width
            val y = -40f + local * (size.height + 80f)
            rotate(piece.rotation + piece.spin * local, Offset(x, y)) {
                if (piece.circle) {
                    drawCircle(piece.colour, piece.size / 2f, Offset(x, y))
                } else {
                    drawRoundRect(
                        color = piece.colour,
                        topLeft = Offset(x - piece.size / 2f, y - piece.size / 4f),
                        size = Size(piece.size, piece.size / 2f),
                        cornerRadius = CornerRadius(2f)
                    )
                }
            }
        }
    }
}
