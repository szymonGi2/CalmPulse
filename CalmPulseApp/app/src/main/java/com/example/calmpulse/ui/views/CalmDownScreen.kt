package com.example.calmpulse.ui.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calmpulse.R
import com.example.calmpulse.ui.theme.BreathingPrimaryText
import com.example.calmpulse.ui.theme.BreathingSecondaryText
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.DarkTerracottaInk
import com.example.calmpulse.ui.theme.HomeCharcoal
import com.example.calmpulse.ui.theme.QuietOutline
import com.example.calmpulse.ui.theme.SoftTerracotta
import com.example.calmpulse.viewmodel.CalmPulseUiState
import com.example.calmpulse.viewmodel.CalmPulseViewModel

/**
 * Quiet mode screen. For now it only shows a short calming text and a way back; the breathing animation
 * and Do Not Disturb come later.
 *
 * [onBack] is called when the user taps the exit button (the system back gesture works as well).
 */

@Composable
fun CalmDownScreenVM(viewModel: CalmPulseViewModel, onBack: () -> Unit, startBreathing: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalmDownScreen(uiState = uiState, onBack = onBack, startBreathing = startBreathing)
}

@Composable
fun CalmDownScreen(uiState: CalmPulseUiState, onBack: () -> Unit, startBreathing: () -> Unit) {

    val soothingOptions = listOf("Rain Sounds", "Gentle Vibration")
    val optionIcons = listOf(R.drawable.cloud_icon, R.drawable.vibration_icon)
    var selectedIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = HomeCharcoal,
        bottomBar = {
            Column{
                Button(
                    onClick = startBreathing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 6.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 95.dp, vertical = 19.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftTerracotta,
                        contentColor = DarkTerracottaInk
                    ),
                ) {
                    Text(
                        text = "Start breathing exercises",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                        color = DarkTerracottaInk
                    )
                }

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
                        text = "Back",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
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

            BreathingExerciseCircle(text = uiState.circleString)

            SingleChoiceSegmentedButtonRow {
                soothingOptions.forEachIndexed { index, label ->
                    SegmentedButton(
                        modifier = Modifier.width(240.dp),
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = soothingOptions.size
                        ),
                        onClick = { selectedIndex = index },
                        selected = index == selectedIndex,
                        // Decorative: the label already says what the option is.
                        icon = {
                            Icon(
                                painter = painterResource(optionIcons[index]),
                                contentDescription = null,
                                modifier = Modifier.size(SegmentedButtonDefaults.IconSize)
                            )
                        },
                        label = {
                            Text(label)
                        }
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFF121314, showSystemUi = true)
@Composable
private fun CalmDownScreenPreview() {
    CalmPulseTheme {
        CalmDownScreen(uiState = CalmPulseUiState(), onBack = {}, startBreathing = {})
    }
}
