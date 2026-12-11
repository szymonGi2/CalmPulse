package com.example.calmpulse.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calmpulse.R
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.ui.theme.AppTitle
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.DarkTerracottaInk
import com.example.calmpulse.ui.theme.HomeCharcoal
import com.example.calmpulse.ui.theme.MuteControlSurface
import com.example.calmpulse.ui.theme.MutedSage
import com.example.calmpulse.ui.theme.SoftTerracotta
import com.example.calmpulse.viewmodel.CalmPulseUiState
import com.example.calmpulse.viewmodel.CalmPulseViewModel


/** Stateful entry point: collects the UI state from the [viewModel] and passes it down. */
@Composable
fun HomeScreen(viewModel: CalmPulseViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(uiState = uiState)
}

/** Stateless screen - depends only on [uiState], so it can be previewed without a ViewModel. */
@Composable
fun HomeContent(uiState: CalmPulseUiState) {
    Scaffold(
        containerColor = HomeCharcoal,

        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 30.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "CalmPulse",
                    modifier = Modifier,
                    style = MaterialTheme.typography.titleLarge,
                    color = AppTitle
                )

                Button(
                    onClick = {},
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MuteControlSurface,
                        contentColor = MutedSage
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.unmuted_icon),
                        contentDescription = "unmuted",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },

        bottomBar = {
            Box(){
                Button(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 36.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 95.dp, vertical = 19.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftTerracotta,
                        contentColor = DarkTerracottaInk
                    )
                ) {
                    Text(
                        text = "Calm Me Down Now",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkTerracottaInk
                    )
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.padding(it).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SensitivityBlob(level = uiState.noiseLevel)
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    CalmPulseTheme {
        HomeContent(uiState = CalmPulseUiState(noiseLevel = NoiseLevel.CALM))
    }
}