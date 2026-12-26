package com.example.calmpulse.ui.views

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.annotation.DrawableRes
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.location.LocationManagerCompat
import com.example.calmpulse.R
import com.example.calmpulse.model.QuietPlaces
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.calmColors
import com.example.calmpulse.viewmodel.CalmPulseViewModel
import androidx.compose.ui.res.stringResource

/** Stateful entry point: tapping a place asks the [viewModel] to open Google Maps with a search for it. */
@Composable
fun LocationSelectScreenVm(viewModel: CalmPulseViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var isLocationOff by remember { mutableStateOf(false) }

    // Checked again whenever the window gets the focus back, so the card disappears after the user turns location on
    // in the system settings or in the quick settings panel.
    val isWindowFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isWindowFocused) {
        isLocationOff = !isDeviceLocationOn(context)
    }

    LocationSelectScreen(
        onBack = onBack,
        onPlaceSelected = viewModel::openQuietPlace,
        isLocationOff = isLocationOff,
        onTurnOnLocation = { openLocationSettings(context) },
    )
}

/** Whether location is switched on in the phone (needs no permission). Without the service we do not nag. */
private fun isDeviceLocationOn(context: Context): Boolean {
    val manager = context.getSystemService(LocationManager::class.java) ?: return true
    return LocationManagerCompat.isLocationEnabled(manager)
}

/** Opens the system screen with the location switch, so the user does not have to look for it. */
private fun openLocationSettings(context: Context) {
    try {
        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
    } catch (_: ActivityNotFoundException) {
        // No such settings screen on this device; the places can still be opened.
    }
}

/**
 * "Where do you want to go?" - a short list of quiet places. Each one opens Google Maps with a search for the
 * nearest places of that kind. [onPlaceSelected] is called with the chosen place.
 *
 * When [isLocationOff] is true, a short note with a "Turn on location" button is shown under the list. The places
 * stay usable either way.
 */
@Composable
fun LocationSelectScreen(
    onBack: () -> Unit,
    onPlaceSelected: (QuietPlaces) -> Unit = {},
    isLocationOff: Boolean = false,
    onTurnOnLocation: () -> Unit = {},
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
                Text(text = stringResource(R.string.back), style = MaterialTheme.typography.bodyLarge)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()), // small screens or large font sizes
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.location_title),
                modifier = Modifier
                    .padding(top = 24.dp, bottom = 12.dp)
                    .fillMaxWidth(),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.calmColors.textPrimary,
                textAlign = TextAlign.Center
            )

            QuietPlaces.entries.forEach { place ->
                PlaceCard(place = place, onClick = { onPlaceSelected(place) })
            }

            if (isLocationOff) {
                LocationOffNote(onTurnOnLocation)
            }
        }
    }
}

/** A calm, inline note instead of a popup: it does not cover the list and does not have to be dismissed. */
@Composable
private fun LocationOffNote(onTurnOnLocation: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.calmColors.outline)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.location_off_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.calmColors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.location_off_text),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.calmColors.textSecondary,
                textAlign = TextAlign.Center
            )
            OutlinedButton(
                onClick = onTurnOnLocation,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.calmColors.ring),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.calmColors.textPrimary)
            ) {
                Text(text = stringResource(R.string.location_turn_on), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

/** Decorative icon of each place (the title already names it). */
@DrawableRes
private fun QuietPlaces.iconRes(): Int = when (this) {
    QuietPlaces.LIBRARY -> R.drawable.library_icon
    QuietPlaces.PARK -> R.drawable.park_icon
    QuietPlaces.QUIET_CAFE -> R.drawable.cafe_icon
    QuietPlaces.MUSEUM -> R.drawable.museum_icon
    QuietPlaces.BOTANICAL_GARDEN -> R.drawable.garden_icon
}

/** One tappable card: icon in a round badge, the name, a short description and an arrow. */
@Composable
private fun PlaceCard(place: QuietPlaces, onClick: () -> Unit) {
    val colors = MaterialTheme.calmColors
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp),
        shape = RoundedCornerShape(28.dp),
        color = colors.muteSurface,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.ring),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.activeSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(place.iconRes()),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = colors.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(place.labelRes),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = stringResource(place.descriptionRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            // Decorative arrow hinting that the card opens something.
            Text(
                text = "\u203A",
                modifier = Modifier.clearAndSetSemantics { },
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textSecondary
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LocationSelectScreenPreview() {
    CalmPulseTheme {
        LocationSelectScreen(onBack = {}, isLocationOff = true)
    }
}
