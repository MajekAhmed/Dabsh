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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.majek.dabsh.ui.components.AppFrame
import com.majek.dabsh.ui.components.PrimaryButton
import com.majek.dabsh.ui.components.ScreenHeader
import com.majek.dabsh.ui.theme.Amber
import com.majek.dabsh.ui.theme.Cairo
import com.majek.dabsh.ui.theme.Grey
import com.majek.dabsh.ui.theme.Navy
import com.majek.dabsh.viewmodel.GameViewModel

/** Step three: the score the first side to reach ends the game. */
@Composable
fun TargetScreen(vm: GameViewModel, onStart: () -> Unit) {
    val steps = listOf(50, 75, 100, 150, 200)
    AppFrame {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(kicker = "آخر خطوة", title = "عدد النقاط", subtitle = "أول ما حد يوصلها الجولة تخلص")
            Spacer(Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, Grey, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "الهدف",
                        fontFamily = Cairo,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${vm.draftTarget}",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Black,
                        fontSize = 76.sp,
                        lineHeight = 84.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "نقطة",
                        fontFamily = Cairo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "اختار من السلم",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                fontFamily = Cairo,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 50 on the left through 200 on the right, as the design draws the ladder.
                steps.reversed().forEach { value ->
                    val active = vm.draftTarget == value
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) Amber else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { vm.chooseTarget(value) }
                            .testTag("target-$value"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$value",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (active) Navy else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            PrimaryButton(text = "ابدأ الجولة", onClick = onStart, modifier = Modifier.testTag("start"))
            Spacer(Modifier.height(16.dp))
        }
    }
}
