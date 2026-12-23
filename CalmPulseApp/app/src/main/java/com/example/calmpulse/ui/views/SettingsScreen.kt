package com.example.calmpulse.ui.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.calmpulse.R
import com.example.calmpulse.model.AppLanguage
import com.example.calmpulse.model.AppLocale
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.calmColors

/**
 * Stateful entry point: the language is kept by Android (see [AppLocale]), so no ViewModel is needed. After a
 * change Android recreates the screen in the new language; the list then shows the new choice.
 */
@Composable
fun SettingsScreenRoute(onOpenPrivacy: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf(AppLocale.current(context)) }
    SettingsScreen(
        selectedLanguage = selected,
        onSelectLanguage = {
            selected = it
            AppLocale.set(context, it)
        },
        onOpenPrivacy = onOpenPrivacy,
        onBack = onBack,
    )
}

/**
 * Settings: a card that opens the text about the microphone and notifications, and the list of languages
 * ("system default" and the languages of the app). [selectedLanguage] is marked in the list.
 */
@Composable
fun SettingsScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenPrivacy: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.calmColors
    Scaffold(
        containerColor = colors.background,
        bottomBar = { BackButton(onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()), // small screens or large font sizes
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                modifier = Modifier
                    .padding(top = 24.dp, bottom = 12.dp)
                    .fillMaxWidth()
                    .semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            // Where the user can read what the app does with the microphone and notifications.
            Surface(
                onClick = onOpenPrivacy,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp),
                shape = RoundedCornerShape(28.dp),
                color = colors.muteSurface,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.ring),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.settings_privacy_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.settings_privacy_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    // Decorative arrow: the card opens another screen.
                    Text(
                        text = "\u203A",
                        modifier = Modifier.clearAndSetSemantics { },
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textSecondary
                    )
                }
            }

            Text(
                text = stringResource(R.string.settings_language_title),
                modifier = Modifier
                    .padding(top = 12.dp, start = 8.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                color = colors.textSecondary
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { language ->
                    LanguageRow(
                        language = language,
                        selected = language == selectedLanguage,
                        onClick = { onSelectLanguage(language) }
                    )
                }
            }
        }
    }
}

/** One language: its name and, when it is the chosen one, a check mark. The whole row is one radio button. */
@Composable
private fun LanguageRow(language: AppLanguage, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.calmColors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        shape = CircleShape,
        color = if (selected) colors.activeSurface else colors.muteSurface,
        contentColor = colors.textPrimary,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.ring else colors.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(language.nameRes),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            // The check mark is the visual sign; for screen readers the row itself says "selected".
            Box(modifier = Modifier.size(24.dp)) {
                if (selected) {
                    Icon(
                        painter = painterResource(R.drawable.check_icon),
                        contentDescription = null,
                        tint = colors.textPrimary
                    )
                }
            }
        }
    }
}

/** The "Back" button at the bottom of the secondary screens. */
@Composable
internal fun BackButton(onBack: () -> Unit) {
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

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    CalmPulseTheme {
        SettingsScreen(AppLanguage.POLISH, onSelectLanguage = {}, onOpenPrivacy = {}, onBack = {})
    }
}
