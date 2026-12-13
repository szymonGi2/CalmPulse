package com.example.calmpulse.ui.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.calmpulse.ui.theme.BreathingCharcoal
import com.example.calmpulse.ui.theme.BreathingPrimaryText
import com.example.calmpulse.ui.theme.BreathingSecondaryText
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.QuietOutline

/**
 * Quiet mode screen. For now it only shows a short calming text and a way back; the breathing animation
 * and Do Not Disturb come later.
 *
 * [onBack] is called when the user taps the exit button (the system back gesture works as well).
 */
@Composable
fun CalmDownScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = BreathingCharcoal,

        bottomBar = {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 36.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 19.dp),
                border = BorderStroke(1.dp, QuietOutline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BreathingSecondaryText)
            ) {
                Text(
                    text = "I Feel Better (Exit)",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 32.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "Take a slow breath",
                style = MaterialTheme.typography.headlineLarge,
                color = BreathingPrimaryText,
                textAlign = TextAlign.Center
            )
            Text(
                text = "You are safe. Nothing is needed from you right now.",
                style = MaterialTheme.typography.bodyMedium,
                color = BreathingSecondaryText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121314, showSystemUi = true)
@Composable
private fun CalmDownScreenPreview() {
    CalmPulseTheme {
        CalmDownScreen(onBack = {})
    }
}
