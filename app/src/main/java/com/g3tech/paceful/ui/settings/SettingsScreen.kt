package com.g3tech.paceful.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.settings.AppLanguage
import com.g3tech.paceful.domain.model.settings.NotificationLeadTime
import com.g3tech.paceful.domain.model.settings.ThemeMode
import com.g3tech.paceful.ui.settings.components.SettingsRow
import com.g3tech.paceful.ui.settings.components.SettingsSection
import com.g3tech.paceful.ui.shared.SingleChoiceDialog
import com.g3tech.paceful.ui.theme.AppTheme

@Composable
private fun ThemeMode.label(): String = stringResource(
    when (this) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }
)

@Composable
private fun AppLanguage.label(): String = stringResource(
    when (this) {
        AppLanguage.SYSTEM -> R.string.language_system
        AppLanguage.PORTUGUESE -> R.string.language_portuguese
        AppLanguage.ENGLISH -> R.string.language_english
    }
)

@Composable
private fun NotificationLeadTime.label(): String = when (this) {
    NotificationLeadTime.OFF -> stringResource(R.string.lead_time_off)
    NotificationLeadTime.SAME_DAY -> stringResource(R.string.lead_time_same_day)
    NotificationLeadTime.ONE_WEEK -> stringResource(R.string.lead_time_one_week)
    else -> pluralStringResource(R.plurals.lead_time_days_before, days!!, days)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsState,
    onEvent: (SettingsEvent) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val unsupportedMessage = stringResource(R.string.language_requires_android_13)
    LaunchedEffect(state.languageUnsupportedMessage) {
        if (state.languageUnsupportedMessage) {
            snackbarHostState.showSnackbar(message = unsupportedMessage)
            onEvent(SettingsEvent.LanguageUnsupportedMessageShown)
        }
    }

    val dismiss = { onEvent(SettingsEvent.DismissDialog) }
    when (state.openDialog) {
        SettingsDialog.THEME -> SingleChoiceDialog(
            title = stringResource(R.string.settings_theme),
            options = ThemeMode.entries,
            selected = state.themeMode,
            label = { it.label() },
            onSelect = { onEvent(SettingsEvent.ThemeSelected(it)) },
            onDismiss = dismiss,
        )

        SettingsDialog.LANGUAGE -> SingleChoiceDialog(
            title = stringResource(R.string.settings_language),
            options = AppLanguage.entries,
            selected = state.language,
            label = { it.label() },
            onSelect = { onEvent(SettingsEvent.LanguageSelected(it)) },
            onDismiss = dismiss,
        )

        SettingsDialog.STUDY_LEAD_TIME -> SingleChoiceDialog(
            title = stringResource(R.string.settings_study_lead_time),
            options = NotificationLeadTime.entries,
            selected = state.studyLeadTime,
            label = { it.label() },
            onSelect = { onEvent(SettingsEvent.StudyLeadTimeSelected(it)) },
            onDismiss = dismiss,
        )

        SettingsDialog.SUBJECT_LEAD_TIME -> SingleChoiceDialog(
            title = stringResource(R.string.settings_subject_lead_time),
            options = NotificationLeadTime.entries,
            selected = state.subjectLeadTime,
            label = { it.label() },
            onSelect = { onEvent(SettingsEvent.SubjectLeadTimeSelected(it)) },
            onDismiss = dismiss,
        )

        null -> Unit
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                ),
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            SettingsSection(
                title = stringResource(R.string.settings_appearance),
                rows = listOf(
                    {
                        SettingsRow(
                            title = stringResource(R.string.settings_theme),
                            value = state.themeMode.label(),
                            onClick = { onEvent(SettingsEvent.OpenDialog(SettingsDialog.THEME)) },
                        )
                    },
                    {
                        SettingsRow(
                            title = stringResource(R.string.settings_language),
                            value = state.language.label(),
                            enabled = state.isLanguageSupported,
                            onClick = { onEvent(SettingsEvent.OpenDialog(SettingsDialog.LANGUAGE)) },
                        )
                    },
                ),
            )
            SettingsSection(
                title = stringResource(R.string.settings_notifications),
                rows = listOf(
                    {
                        SettingsRow(
                            title = stringResource(R.string.settings_study_lead_time),
                            value = state.studyLeadTime.label(),
                            onClick = { onEvent(SettingsEvent.OpenDialog(SettingsDialog.STUDY_LEAD_TIME)) },
                        )
                    },
                    {
                        SettingsRow(
                            title = stringResource(R.string.settings_subject_lead_time),
                            value = state.subjectLeadTime.label(),
                            onClick = { onEvent(SettingsEvent.OpenDialog(SettingsDialog.SUBJECT_LEAD_TIME)) },
                        )
                    },
                ),
            )
            SettingsSection(
                title = stringResource(R.string.settings_archived),
                rows = listOf(
                    {
                        SettingsRow(
                            title = stringResource(R.string.studies),
                            value = "",
                            onClick = { onEvent(SettingsEvent.ArchivedStudiesClick) },
                        )
                    },
                    {
                        SettingsRow(
                            title = stringResource(R.string.subjects),
                            value = "",
                            onClick = { onEvent(SettingsEvent.ArchivedSubjectsClick) },
                        )
                    },
                ),
            )
            SettingsSection(
                title = stringResource(R.string.settings_about),
                rows = listOf(
                    {
                        SettingsRow(
                            title = stringResource(R.string.settings_version),
                            value = state.versionName,
                        )
                    },
                ),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    AppTheme {
        SettingsScreen(state = SettingsState(versionName = "1.0"), onEvent = {})
    }
}
