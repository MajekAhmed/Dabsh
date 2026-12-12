package com.majek.dabsh.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.majek.dabsh.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The privacy policy, in full, inside the app.
 *
 * The text is the same policy as the hosted page (https://majekahmed.github.io/Dabsh/), kept
 * here word for word in meaning so the screen still tells the truth with no connection and
 * nothing to load. There is no link to open: an earlier version built an ACTION_VIEW intent
 * and never started it, which left a dead link on a screen that Play reviews.
 */
@Composable
fun PrivacyPolicyScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("privacy-screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.privacy_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(R.string.privacy_meta),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.privacy_intro),
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 26.sp
        )

        PolicySection(
            title = stringResource(R.string.privacy_s1_title),
            body = stringResource(R.string.privacy_s1_body)
        )
        PolicySection(
            title = stringResource(R.string.privacy_s2_title),
            body = stringResource(R.string.privacy_s2_body)
        )
        PolicySection(
            title = stringResource(R.string.privacy_s3_title),
            body = stringResource(R.string.privacy_s3_body)
        )
        PolicySection(
            title = stringResource(R.string.privacy_s4_title),
            body = stringResource(R.string.privacy_s4_body)
        )
        PolicySection(
            title = stringResource(R.string.privacy_s5_title),
            body = stringResource(R.string.privacy_s5_body)
        )
        PolicySection(
            title = stringResource(R.string.privacy_s6_title),
            body = stringResource(R.string.privacy_s6_body)
        )
        PolicySection(
            title = stringResource(R.string.privacy_s7_title),
            body = stringResource(R.string.privacy_s7_body)
        )
        PolicySection(
            title = stringResource(R.string.privacy_s8_title),
            body = stringResource(R.string.privacy_s8_body)
        )
        PolicySection(
            title = stringResource(R.string.privacy_s9_title),
            body = stringResource(R.string.privacy_s9_body)
        )
        PolicySection(
            title = stringResource(R.string.privacy_s10_title),
            body = stringResource(R.string.privacy_s10_body)
        )

        // Rendered by the ads build only, and only where the consent rules ask for it.
        AdsHost.PrivacyOptions()

        Text(
            text = stringResource(R.string.privacy_online),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PolicySection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 26.sp
        )
    }
}
