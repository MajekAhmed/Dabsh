package com.majek.dabsh.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.majek.dabsh.viewmodel.GameViewModel

private const val MIN_TARGET = 1
private const val MAX_TARGET = 9999
private const val MAX_PLAYERS = 4

@Composable
fun HomeScreen(navController: NavController, viewModel: GameViewModel) {
    val focusManager = LocalFocusManager.current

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
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "🎲 تطبيق دبش 🎲",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("title")
        )

        Text("كم عدد اللاعبين؟", fontSize = 18.sp)

        androidx.compose.foundation.layout.Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            (2..MAX_PLAYERS).forEach { count ->
                Button(
                    onClick = {
                        playerCount = count
                        names = ArrayList(names.mapIndexed { index, name ->
                            if (index < count) name else ""
                        })
                    },
                    modifier = Modifier.testTag("players-$count"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (playerCount == count) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    )
                ) {
                    Text("$count لاعبين")
                }
            }
        }

        repeat(playerCount) { index ->
            OutlinedTextField(
                value = names[index],
                onValueChange = { value ->
                    names = ArrayList(names).also { it[index] = value }
                },
                label = { Text("اسم اللاعب ${index + 1}") },
                singleLine = true,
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
            modifier = Modifier
                .fillMaxWidth()
                .testTag("start"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("ابدأ اللعب", fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // مدخل سياسة الخصوصية. شاشة الإعدادات اتشالت: كانت فيها مفاتيح مظهر ولغة
        // مش بتعمل حاجة، ومفتاح مش شغال في تطبيق منشور مشكلة أكبر من غيابه.
        OutlinedButton(
            onClick = { navController.navigate("privacy") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("privacy-link")
        ) {
            Text("🔒 سياسة الخصوصية")
        }
    }
}
