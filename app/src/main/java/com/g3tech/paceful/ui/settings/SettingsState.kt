package com.g3tech.paceful.ui.settings

import com.g3tech.paceful.domain.model.settings.AppLanguage
import com.g3tech.paceful.domain.model.settings.NotificationLeadTime
import com.g3tech.paceful.domain.model.settings.ThemeMode

enum class SettingsDialog { THEME, LANGUAGE, STUDY_LEAD_TIME, SUBJECT_LEAD_TIME }

data class SettingsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val isLanguageSupported: Boolean = true,
    val studyLeadTime: NotificationLeadTime = NotificationLeadTime.ONE_DAY,
    val subjectLeadTime: NotificationLeadTime = NotificationLeadTime.ONE_DAY,
    val versionName: String = "",
    val openDialog: SettingsDialog? = null,
    val languageUnsupportedMessage: Boolean = false,
)
