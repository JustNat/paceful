package com.g3tech.paceful.ui.settings

import com.g3tech.paceful.domain.model.settings.AppLanguage
import com.g3tech.paceful.domain.model.settings.NotificationLeadTime
import com.g3tech.paceful.domain.model.settings.ThemeMode

sealed interface SettingsEvent {
    data class OpenDialog(val dialog: SettingsDialog) : SettingsEvent
    data object DismissDialog : SettingsEvent
    data class ThemeSelected(val mode: ThemeMode) : SettingsEvent
    data class LanguageSelected(val language: AppLanguage) : SettingsEvent
    data class StudyLeadTimeSelected(val leadTime: NotificationLeadTime) : SettingsEvent
    data class SubjectLeadTimeSelected(val leadTime: NotificationLeadTime) : SettingsEvent
    data object LanguageUnsupportedMessageShown : SettingsEvent
    data object ArchivedStudiesClick : SettingsEvent
    data object ArchivedSubjectsClick : SettingsEvent
}
