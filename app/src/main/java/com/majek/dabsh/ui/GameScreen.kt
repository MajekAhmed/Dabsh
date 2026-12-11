package com.majek.dabsh.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.majek.dabsh.utils.shareScore
import com.majek.dabsh.ui.theme.LocalHeadingColor
import com.majek.dabsh.viewmodel.GameViewModel

private const val MIN_ROUND = -9999
private const val MAX_ROUND = 9999
private val QUICK_POINTS = listOf(5, 10, 15, 20)

@Composable
fun GameScreen(navController: NavController, viewModel: GameViewModel) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val players = viewModel.players
    val winner = viewModel.getWinner()
    val leaderIndex = viewModel.leaderIndex()
    val target = viewModel.targetScore

    var showRoundDialog by rememberSaveable { mutableStateOf(false) }
    var selectedPlayerIndex by rememberSaveable { mutableIntStateOf(-1) }
    var roundText by rememberSaveable { mutableStateOf("") }
    var roundError by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(winner) {
        if (winner != null) {
            // The game is finished, so it leaves the back stack: navigating without this
            // stacked a new result screen every time and back walked through old results.
            navController.navigate("result") {
                popUpTo("game") { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "النقاط",
                style = MaterialTheme.typography.headlineMedium,
                color = LocalHeadingColor.current
            )
            Text(
                text = "الهدف $target",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }

        players.forEachIndexed { index, player ->
            val isLeader = index == leaderIndex
            val progress = (player.score.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)

            Surface(
                onClick = {
                    selectedPlayerIndex = index
                    roundText = ""
                    roundError = null
                    showRoundDialog = true
                },
                shape = MaterialTheme.shapes.large,
                color = colors.surface,
                border = BorderStroke(
                    width = if (isLeader) 2.dp else 1.dp,
                    color = if (isLeader) colors.secondary else colors.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player-$index")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = player.name,
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (isLeader) {
                                Text(
                                    text = "المتصدر",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.secondary,
                                    modifier = Modifier.testTag("leader-tag")
                                )
                            }
                        }
                        Text(
                            text = "${player.score}",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Black,
                            color = LocalHeadingColor.current
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = if (isLeader) colors.secondary else colors.primary,
                        trackColor = colors.surfaceVariant,
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (player.rounds.isEmpty()) {
                            "لسه مفيش جولات"
                        } else {
                            player.rounds.joinToString(" · ")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.resetGame() },
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.secondary,
                    contentColor = colors.onSecondary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("reset")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Text(
                    text = "  إعادة الجولة",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Button(
                onClick = {
                    val text = buildString {
                        players.forEach { append("${it.name}: ${it.score} نقطة\n") }
                    }
                    shareScore(context, text)
                },
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("share")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null)
                Text(
                    text = "  شارك",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    if (showRoundDialog && selectedPlayerIndex in players.indices) {
        AlertDialog(
            onDismissRequest = { showRoundDialog = false },
            shape = MaterialTheme.shapes.large,
            containerColor = colors.surface,
            title = {
                Text(
                    text = players[selectedPlayerIndex].name,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QUICK_POINTS.forEach { points ->
                            Surface(
                                onClick = {
                                    roundText = points.toString()
                                    roundError = null
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = colors.secondary.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick-$points")
                            ) {
                                Text(
                                    text = "+$points",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.secondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = roundText,
                        onValueChange = {
                            roundText = it
                            roundError = null
                        },
                        label = { Text("النقاط") },
                        singleLine = true,
                        isError = roundError != null,
                        supportingText = { Text(roundError ?: "صفر مسموح، والسالب تصحيح") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.testTag("round-input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val points = roundText.trim().toIntOrNull()
                        if (points == null || points < MIN_ROUND || points > MAX_ROUND) {
                            // Used to close the dialog and drop the round without a word.
                            roundError = "اكتب رقم صحيح"
                            return@TextButton
                        }
                        viewModel.addRound(selectedPlayerIndex, points)
                        showRoundDialog = false
                    },
                    modifier = Modifier.testTag("round-save")
                ) {
                    Text("حفظ", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRoundDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
