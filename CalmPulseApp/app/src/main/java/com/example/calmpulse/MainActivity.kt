package com.example.calmpulse

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.calmpulse.model.AppLocale
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.navigation.CalmPulseNavHost
import com.example.calmpulse.viewmodel.CalmPulseViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CalmPulseViewModel by viewModels()

    // Android 12 and older: applies the language chosen in Settings (Android 13+ does it by itself).
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalmPulseTheme {
                CalmPulseNavHost(viewModel = viewModel)
            }
        }
    }

    // Listening is started and stopped with the mute button on the Home screen (see HomeScreen). It runs in
    // NoiseMonitorService; when "run in background" is off, it ends as soon as the app is left.
    override fun onStop() {
        super.onStop()
        if (!viewModel.uiState.value.runInBackground) viewModel.stopListening()
        viewModel.stopSoothing() // vibration belongs to the screen the user is looking at
    }
}
