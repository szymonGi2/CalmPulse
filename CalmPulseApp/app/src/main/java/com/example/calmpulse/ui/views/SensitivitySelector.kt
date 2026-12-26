package com.example.calmpulse.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.calmpulse.R
import com.example.calmpulse.model.Sensitivity
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.calmColors

/** "Sensitivity" with a Low / Medium / High switch (the middle of the main screen in the Figma mock-up). */
@Composable
fun SensitivitySelector(
    selected: Sensitivity,
    onSelect: (Sensitivity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.calmColors
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.sensitivity_label),
            style = MaterialTheme.typography.labelLarge,
            color = colors.textSecondary
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            Sensitivity.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = Sensitivity.entries.size),
                    modifier = Modifier.heightIn(min = 48.dp), // comfortable touch target
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = colors.activeSurface,
                        activeContentColor = colors.textPrimary,
                        activeBorderColor = colors.ring,
                        inactiveContainerColor = Color.Transparent,
                        inactiveContentColor = colors.textSecondary,
                        inactiveBorderColor = colors.outline
                    ),
                    label = {
                        Text(stringResource(option.labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SensitivitySelectorPreview() {
    CalmPulseTheme { SensitivitySelector(selected = Sensitivity.MEDIUM, onSelect = {}) }
}
