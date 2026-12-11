package com.majek.dabsh.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.majek.dabsh.utils.shareScore
import com.majek.dabsh.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(navController: NavController, viewModel: GameViewModel) {
    val context = LocalContext.current
    val winner = viewModel.getWinner()
    val loser = viewModel.players.minByOrNull { it.score }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(500)
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Reaching this screen with no winner means the state is gone (an old build lost it on
        // rotation or process death). It says so and offers the way out instead of "غير معروف".
        if (winner == null) {
            Text(
                text = "مفيش نتيجة محفوظة",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("result-empty")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("اللعبة اتقفلت أو اتمسحت، ابدأ لعبة جديدة.", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { navController.popBackStack("home", inclusive = false) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("back-home")
            ) { Text("↩ العودة للرئيسية", fontSize = 16.sp) }
            return@Column
        }

        AnimatedVisibility(visible = visible, enter = fadeIn() + scaleIn()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "نتيجة اللعبة",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "🏆 الفائز هو ${winner.name} بإجمالي ${winner.score} نقطة",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.testTag("winner")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (loser != null && loser != winner) {
                        Text(
                            text = "💔 الخاسر هو ${loser.name} بإجمالي ${loser.score} نقطة",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF44336)
                        )
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                    Button(
                        onClick = {
                            val text = buildString {
                                append("🏆 الفائز هو ${winner.name} بإجمالي ${winner.score} نقطة\n")
                                loser?.takeIf { it != winner }?.let {
                                    append("💔 الخاسر هو ${it.name} بإجمالي ${it.score} نقطة")
                                }
                            }
                            shareScore(context, text)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share-result"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) { Text("📤 شارك النتيجة", fontSize = 16.sp) }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { navController.popBackStack("home", inclusive = false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("back-home"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) { Text("↩ العودة للرئيسية", fontSize = 16.sp) }
                }
            }
        }
    }
}
