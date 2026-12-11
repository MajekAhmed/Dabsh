package com.majek.dabsh.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.majek.dabsh.utils.shareScore
import com.majek.dabsh.viewmodel.GameViewModel

private const val MIN_ROUND = -9999
private const val MAX_ROUND = 9999

@Composable
fun GameScreen(navController: NavController, viewModel: GameViewModel) {
    val context = LocalContext.current
    val players = viewModel.players
    val winner = viewModel.getWinner()
    val leaderIndex = viewModel.leaderIndex()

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
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "🎯 النقاط",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "الهدف: ${viewModel.targetScore} نقطة",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        players.forEachIndexed { index, player ->
            val isLeader = index == leaderIndex
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .border(
                        width = 2.dp,
                        color = if (isLeader) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        shape = MaterialTheme.shapes.medium
                    )
                    .clickable {
                        selectedPlayerIndex = index
                        roundText = ""
                        roundError = null
                        showRoundDialog = true
                    }
                    .testTag("player-$index"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(player.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        if (isLeader) {
                            Text(
                                text = "🔥 المتصدر",
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("leader-tag")
                            )
                        }
                    }
                    Text("${player.score}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("📊 جدول الجولات", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        players.forEach { player ->
            Text(
                text = if (player.rounds.isEmpty()) {
                    "${player.name}: —"
                } else {
                    "${player.name}: ${player.rounds.joinToString(" + ")} = ${player.score}"
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { viewModel.resetGame() },
                modifier = Modifier.testTag("reset"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("إعادة الجولة")
            }

            Button(
                onClick = {
                    val text = buildString {
                        players.forEach { append("${it.name}: ${it.score} نقطة\n") }
                    }
                    shareScore(context, text)
                },
                modifier = Modifier.testTag("share"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("شارك النتيجة")
            }
        }
    }

    if (showRoundDialog && selectedPlayerIndex in players.indices) {
        AlertDialog(
            onDismissRequest = { showRoundDialog = false },
            title = { Text("إضافة نقاط الجولة") },
            text = {
                Column {
                    OutlinedTextField(
                        value = roundText,
                        onValueChange = {
                            roundText = it
                            roundError = null
                        },
                        label = { Text("النقاط") },
                        singleLine = true,
                        isError = roundError != null,
                        supportingText = {
                            Text(roundError ?: "صفر مسموح، والسالب تصحيح")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRoundDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
