package com.example.calmpulse.ui.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.Color
import com.example.calmpulse.R
import com.example.calmpulse.model.SoothingOption
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.DarkTerracottaInk
import com.example.calmpulse.ui.theme.calmColors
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
fun CalmDownScreenVM(viewModel: CalmPulseViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalmDownScreen(
        uiState = uiState,
        onBack = onBack,
        startBreathing = viewModel::startBreathing,
        stopBreathing = viewModel::stopBreathing,
        onSelectSoothing = viewModel::selectSoothing,
        onToggleSoothing = viewModel::toggleSoothing
    )
}

@Composable
fun CalmDownScreen(
    uiState: CalmPulseUiState,
    onBack: () -> Unit,
    startBreathing: () -> Unit,
    stopBreathing: () -> Unit,
    onSelectSoothing: (SoothingOption) -> Unit,
    onToggleSoothing: () -> Unit,
) {
    val soothingOptions = SoothingOption.entries
    val optionIcons = mapOf(
        SoothingOption.RAIN to R.drawable.cloud_icon,
        SoothingOption.VIBRATION to R.drawable.vibration_icon
    )
    val selected = uiState.selectedSoothing

    Scaffold(
        containerColor = MaterialTheme.calmColors.background,
        bottomBar = {
            Column{

                if (!uiState.isBreathing) {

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
                } else {
                    Button(
                        onClick = stopBreathing,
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
                            text = "Stop Breathing Exercises",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleLarge,
                            color = DarkTerracottaInk
                        )
                    }
                }

                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 36.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 19.dp),
                    border = BorderStroke(1.dp, MaterialTheme.calmColors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.calmColors.textSecondary)
                ) {
                    Text(
                        text = if (uiState.isBreathing) "I Feel Better (Exit)" else "Back",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // The two texts sit at the top of the screen...
            Text(
                text = uiState.calmingMessage.title,
                modifier = Modifier.padding(top = 24.dp),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.calmColors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = uiState.calmingMessage.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.calmColors.textSecondary,
                textAlign = TextAlign.Center
            )

            // ...and the circle with the sound options stays centered in the remaining space.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
            ) {
                BreathingExerciseCircle(
                    text = uiState.circleString,
                    breathScale = uiState.breathScale,
                    animationMillis = uiState.breathAnimMs
                )

                SingleChoiceSegmentedButtonRow {
                    soothingOptions.forEachIndexed { index, option ->
                        SegmentedButton(
                            modifier = Modifier.width(240.dp),
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = soothingOptions.size
                            ),
                            onClick = { onSelectSoothing(option) },
                            selected = option == selected,
                            // Decorative: the label already says what the option is.
                            icon = {
                                Icon(
                                    painter = painterResource(optionIcons.getValue(option)),
                                    contentDescription = null,
                                    modifier = Modifier.size(SegmentedButtonDefaults.IconSize)
                                )
                            },
                            label = {
                                Text(option.label)
                            }
                        )
                    }
                }

                // Start / Stop for the selected option. Disabled while the option is not available yet.
                OutlinedButton(
                    onClick = onToggleSoothing,
                    modifier = Modifier.heightIn(min = 48.dp), // comfortable touch target
                    enabled = selected.isAvailable,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
                    border = BorderStroke(1.dp, if (selected.isAvailable) MaterialTheme.calmColors.ring else MaterialTheme.calmColors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (uiState.isSoothingPlaying) MaterialTheme.calmColors.activeSurface else Color.Transparent,
                        contentColor = MaterialTheme.calmColors.textPrimary,
                        disabledContentColor = MaterialTheme.calmColors.textSecondary.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = soothingButtonText(selected, uiState.isSoothingPlaying),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}


private fun soothingButtonText(option: SoothingOption, playing: Boolean): String {
    val name = when (option) {
        SoothingOption.RAIN -> "rain sounds"
        SoothingOption.VIBRATION -> "vibration"
    }
    return if (playing) "Stop $name" else "Start $name"
}

@Preview(showBackground = true, backgroundColor = 0xFF121314, showSystemUi = true)
@Composable
private fun CalmDownScreenPreview() {
    CalmPulseTheme {
        CalmDownScreen(
            uiState = CalmPulseUiState(selectedSoothing = SoothingOption.VIBRATION), onBack = {}, startBreathing = {}, stopBreathing = {},
            onSelectSoothing = {}, onToggleSoothing = {}
        )
    }
}
