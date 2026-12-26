package com.example.calmpulse.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.calmpulse.R
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.calmColors

/**
 * Plain-language text about what the app does with the microphone, location and notifications. It is only reading
 * material (a scrolling column and a way back), so it needs no state.
 */
@Composable
fun PrivacyInfoScreen(onBack: () -> Unit) {
    val colors = MaterialTheme.calmColors
    Scaffold(
        containerColor = colors.background,
        bottomBar = { BackButton(onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_privacy_title),
                modifier = Modifier
                    .padding(top = 24.dp, bottom = 16.dp)
                    .fillMaxWidth()
                    .semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Section(R.string.privacy_mic_heading, R.string.privacy_mic_text)
            Section(R.string.privacy_location_heading, R.string.privacy_location_text)
            Section(R.string.privacy_notif_heading, R.string.privacy_notif_text)
        }
    }
}

@Composable
private fun Section(headingRes: Int, textRes: Int) {
    val colors = MaterialTheme.calmColors
    Text(
        text = stringResource(headingRes),
        modifier = Modifier
            .padding(top = 16.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
        color = colors.textPrimary
    )
    Text(
        text = stringResource(textRes),
        modifier = Modifier.padding(bottom = 8.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = colors.textSecondary
    )
}

@Preview(showBackground = true)
@Composable
private fun PrivacyInfoScreenPreview() {
    CalmPulseTheme { PrivacyInfoScreen(onBack = {}) }
}
