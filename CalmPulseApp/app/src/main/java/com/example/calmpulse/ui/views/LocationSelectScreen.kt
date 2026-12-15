package com.example.calmpulse.ui.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.viewmodel.CalmPulseViewModel

@Composable
fun LocationSelectScreenVm(viewModel: CalmPulseViewModel, onBack: () -> Unit){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LocationSelectScreen(onBack = onBack)
}

@Composable
fun LocationSelectScreen(onBack: () -> Unit){
    Scaffold(
        topBar = {
            Button(
                onClick = onBack,
                modifier = Modifier.clip(CircleShape)
            ) {
                Text("Back")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {

        }
    }
}

@Preview
@Composable
fun LocationSelectScreenPreview(){
    CalmPulseTheme {
        LocationSelectScreen(onBack = {})
    }
}