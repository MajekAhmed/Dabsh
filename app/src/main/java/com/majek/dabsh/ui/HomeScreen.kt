package com.majek.dabsh.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.majek.dabsh.ui.theme.LocalHeadingColor
import com.majek.dabsh.viewmodel.GameViewModel

private const val MIN_TARGET = 1
private const val MAX_TARGET = 9999
private const val MAX_PLAYERS = 4

@Composable
fun HomeScreen(navController: NavController, viewModel: GameViewModel) {
    val focusManager = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme

    // rememberSaveable, not remember: a rotation or a process death used to empty the names
    // and reset the target while the player was still typing them.
    var playerCount by rememberSaveable { mutableIntStateOf(2) }
    var targetText by rememberSaveable { mutableStateOf("101") }
    var targetError by rememberSaveable { mutableStateOf<String?>(null) }
    var names by rememberSaveable { mutableStateOf(arrayListOf("", "", "", "")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "دبش",
            style = MaterialTheme.typography.headlineLarge,
            color = LocalHeadingColor.current,
            modifier = Modifier.testTag("title")
        )
        Text(
            text = "عدّاد نقاط الدومينو",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )

        Text(
            text = "كم عدد اللاعبين؟",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        // Segmented control: one pill holding the three choices, the chosen one filled.
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = colors.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                (2..MAX_PLAYERS).forEach { count ->
                    val selected = playerCount == count
                    Surface(
                        onClick = {
                            playerCount = count
                            names = ArrayList(names.mapIndexed { index, name ->
                                if (index < count) name else ""
                            })
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) colors.primary else androidx.compose.ui.graphics.Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("players-$count")
                    ) {
                        Text(
                            text = "$count لاعبين",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }

        repeat(playerCount) { index ->
            OutlinedTextField(
                value = names[index],
                onValueChange = { value -> names = ArrayList(names).also { it[index] = value } },
                label = { Text("اسم اللاعب ${index + 1}") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name-$index")
            )
        }

        OutlinedTextField(
            value = targetText,
            onValueChange = {
                targetText = it
                targetError = null
            },
            label = { Text("النقاط اللازمة للفوز") },
            isError = targetError != null,
            supportingText = { targetError?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("target")
        )

        Button(
            onClick = {
                val target = targetText.trim().toIntOrNull()
                if (target == null || target < MIN_TARGET || target > MAX_TARGET) {
                    // Used to fall back to 101 in silence, so a typo started a game nobody asked for.
                    targetError = "اكتب رقم من ١ إلى ٩٩٩٩"
                    return@Button
                }
                targetError = null
                viewModel.startGame(names.take(playerCount), target)
                focusManager.clearFocus()
                navController.navigate("game")
            },
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start")
        ) {
            Text("ابدأ اللعب", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedButton(
            onClick = { navController.navigate("privacy") },
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, colors.outline),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("privacy-link")
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.onSurfaceVariant)
            Spacer(modifier = Modifier.height(0.dp))
            Text(
                text = "  سياسة الخصوصية",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant
            )
        }

        // Reserved for the future banner: at the bottom, never over content, and it only takes
        // space when a banner is actually there.
        BannerSlot()
    }
}
