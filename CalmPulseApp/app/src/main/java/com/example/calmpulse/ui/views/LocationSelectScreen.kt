package com.example.calmpulse.ui.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import com.example.calmpulse.model.QuietPlaces
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.calmColors
import com.example.calmpulse.viewmodel.CalmPulseViewModel

/** Stateful entry point: tapping a place asks the [viewModel] to open Google Maps with a search for it. */
@Composable
fun LocationSelectScreenVm(viewModel: CalmPulseViewModel, onBack: () -> Unit) {
    LocationSelectScreen(onBack = onBack, onPlaceSelected = viewModel::openQuietPlace)
}

/**
 * "Where do you want to go?" - a short list of quiet places. Each one opens Google Maps with a search for the
 * nearest places of that kind. [onPlaceSelected] is called with the chosen place.
 */
@Composable
fun LocationSelectScreen(
    onBack: () -> Unit,
    onPlaceSelected: (QuietPlaces) -> Unit = {},
) {
    Scaffold(
        containerColor = MaterialTheme.calmColors.background,
        bottomBar = {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 36.dp)
                    .heightIn(min = 48.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 19.dp),
                border = BorderStroke(1.dp, MaterialTheme.calmColors.outline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.calmColors.textSecondary)
            ) {
                Text(text = "Back", style = MaterialTheme.typography.bodyLarge)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Where do you want to go?",
                modifier = Modifier
                    .padding(top = 24.dp, bottom = 12.dp)
                    .fillMaxWidth(),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.calmColors.textPrimary,
                textAlign = TextAlign.Center
            )

            QuietPlaces.entries.forEach { place ->
                OutlinedButton(
                    onClick = { onPlaceSelected(place) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.calmColors.ring),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.calmColors.muteSurface,
                        contentColor = MaterialTheme.calmColors.textPrimary
                    )
                ) {
                    Text(text = place.label, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationSelectScreenPreview() {
    CalmPulseTheme {
        LocationSelectScreen(onBack = {})
    }
}
