package com.example.calmpulse.ui.views

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calmpulse.R
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.model.Sensitivity
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.DarkTerracottaInk
import com.example.calmpulse.ui.theme.calmColors
import com.example.calmpulse.ui.theme.SoftTerracotta
import com.example.calmpulse.viewmodel.CalmPulseUiState
import com.example.calmpulse.viewmodel.CalmPulseViewModel
import androidx.compose.ui.res.stringResource


/** Stateful entry point: collects the UI state from the [viewModel] and passes it down. */
@Composable
fun HomeScreen(
    viewModel: CalmPulseViewModel,
    onCalmMeDown: () -> Unit,
    onFeelUnwellHere: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Microphone (and, on Android 13+, notification) permission is asked for when the user first taps the button.
    // The notification permission is optional: without it only the notification of the background service is hidden.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result[Manifest.permission.RECORD_AUDIO] == true) viewModel.startListening()
    }

    // Location is asked for only when the user wants to go to a quiet place (ADR-027). The list opens after any
    // answer: a refusal must never block the way to it.
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onFeelUnwellHere() }

    HomeContent(
        uiState = uiState,
        onCalmMeDown = onCalmMeDown,
        onFeelUnwellHere = {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) onFeelUnwellHere()
            else locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        },
        onOpenSettings = onOpenSettings,
        onSelectSensitivity = viewModel::setSensitivity,
        onToggleListening = {
            when {
                uiState.isListening -> viewModel.stopListening()
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED -> viewModel.startListening()
                else -> permissionLauncher.launch(
                    buildList {
                        add(Manifest.permission.RECORD_AUDIO)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }.toTypedArray()
                )
            }
        }
    )
}

/** Stateless screen - depends only on [uiState], so it can be previewed without a ViewModel. */
@Composable
fun HomeContent(
    uiState: CalmPulseUiState,
    onCalmMeDown: () -> Unit = {},
    onToggleListening: () -> Unit = {},
    onFeelUnwellHere: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onSelectSensitivity: (Sensitivity) -> Unit = {},
) {
    Scaffold(
        containerColor = MaterialTheme.calmColors.background,

        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // The title takes the space that is left, so a long status word or a large font never pushes the
                // buttons off the screen (it is cut with "..." as the last resort).
                Text(
                    stringResource(R.string.app_name),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.calmColors.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Right side: a short status word (so the icon is never the only hint), the mute button and the
                // settings button. Both buttons are the same round 48 dp buttons, 8 dp apart.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(if (uiState.isListening) R.string.home_status_listening else R.string.home_status_muted),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.calmColors.textSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(Modifier.width(10.dp))

                    // Tap to start listening, tap again to stop (the microphone is released and the icon shows "muted").
                    Button(
                        onClick = onToggleListening,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.calmColors.muteSurface,
                            contentColor = MaterialTheme.calmColors.muteIcon
                        )
                    ) {
                        Crossfade(
                            targetState = uiState.isListening,
                            animationSpec = tween(durationMillis = 400),
                            label = "listeningIcon"
                        ) { listening ->
                            Icon(
                                painter = painterResource(
                                    if (listening) R.drawable.unmuted_icon else R.drawable.muted_icon
                                ),
                                contentDescription = stringResource(if (listening) R.string.home_cd_listening else R.string.home_cd_muted),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    // Settings: language and the text about the microphone and notifications. Same round shape as the
                    // mute button, so the two look like a pair; the icon is quieter (secondary text color).
                    Button(
                        onClick = onOpenSettings,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.calmColors.muteSurface,
                            contentColor = MaterialTheme.calmColors.textSecondary
                        )
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.settings_icon),
                            contentDescription = stringResource(R.string.settings_open),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        },

        bottomBar = {
            Column {
                Button(
                    onClick = onCalmMeDown,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 19.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftTerracotta,
                        contentColor = DarkTerracottaInk
                    )
                ) {
                    Text(
                        text = stringResource(R.string.home_calm_me_down),
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkTerracottaInk
                    )
                }

                // Leads to the list of quiet places (LocationSelectScreen).
                OutlinedButton(
                    onClick = onFeelUnwellHere,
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
                        text = stringResource(R.string.home_feel_unwell),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.padding(it).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // The blob takes the space that is left and gets smaller on short screens.
            BoxWithConstraints(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                SensitivityBlob(level = uiState.noiseLevel, size = min(300.dp, min(maxWidth, maxHeight)))
            }
            SensitivitySelector(
                selected = uiState.sensitivity,
                onSelect = onSelectSensitivity,
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 16.dp)
            )
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    CalmPulseTheme {
        HomeContent(uiState = CalmPulseUiState(noiseLevel = NoiseLevel.MODERATE,))
    }
}