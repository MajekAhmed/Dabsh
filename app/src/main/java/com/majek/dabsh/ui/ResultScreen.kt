package com.majek.dabsh.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.majek.dabsh.utils.shareScore
import com.majek.dabsh.ui.theme.LocalHeadingColor
import com.majek.dabsh.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(navController: NavController, viewModel: GameViewModel) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val winner = viewModel.getWinner()
    val ranking = viewModel.players.sortedByDescending { it.score }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300)
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "نتيجة اللعبة",
            style = MaterialTheme.typography.headlineMedium,
            color = LocalHeadingColor.current,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        // Reaching this screen with no winner means the state is gone (an old build lost it on
        // rotation or process death). It says so and offers the way out instead of "غير معروف".
        if (winner == null) {
            Text(
                text = "مفيش نتيجة محفوظة",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag("result-empty")
            )
            Text(
                text = "اللعبة اتقفلت أو اتمسحت، ابدأ لعبة جديدة.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant
            )
            Button(
                onClick = { navController.popBackStack("home", inclusive = false) },
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("back-home")
            ) { Text("العودة للرئيسية", style = MaterialTheme.typography.labelLarge) }
            return@Column
        }

        AnimatedVisibility(visible = visible, enter = fadeIn() + scaleIn(initialScale = 0.94f)) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "الفائز",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondary
                    )
                    Text(
                        text = winner.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.onPrimary
                    )
                    Text(
                        text = "${winner.score}",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Black,
                        color = colors.secondary,
                        modifier = Modifier.testTag("winner")
                    )
                    Text(
                        text = "من هدف ${viewModel.targetScore}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimary.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Text(
            text = "الترتيب",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        ranking.forEachIndexed { index, player ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}. ${player.name}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "${player.score}",
                        style = MaterialTheme.typography.titleLarge,
                        color = LocalHeadingColor.current
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = {
                val text = buildString {
                    append("الفائز ${winner.name} بـ${winner.score} نقطة\n")
                    ranking.drop(1).forEach { append("${it.name}: ${it.score}\n") }
                }
                shareScore(context, text)
            },
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.secondary,
                contentColor = colors.onSecondary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("share-result")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null)
            Text("  شارك النتيجة", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = { navController.popBackStack("home", inclusive = false) },
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, colors.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("back-home")
        ) {
            Text(
                text = "العودة للرئيسية",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
        }

        BannerSlot()
    }
}
