package com.g3tech.paceful.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.g3tech.paceful.BuildConfig
import com.g3tech.paceful.data.AppLanguageController
import com.g3tech.paceful.domain.repositories.SettingsRepository
import com.g3tech.paceful.ui.navigation.Navigator
import com.g3tech.paceful.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val languageController: AppLanguageController,
    private val navigator: Navigator<NavKey>,
) : ViewModel() {

    // Language lives in LocaleManager, not in the flow below; changing it recreates the activity
    // (and this ViewModel's screen), so reading it once at construction is enough.
    private val local = MutableStateFlow(
        SettingsState(
            language = languageController.current(),
            isLanguageSupported = languageController.isSupported,
            versionName = BuildConfig.VERSION_NAME,
        )
    )

    val state = combine(local, settingsRepository.settings) { local, settings ->
        local.copy(
            themeMode = settings.themeMode,
            studyLeadTime = settings.studyLeadTime,
            subjectLeadTime = settings.subjectLeadTime,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), local.value)

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.OpenDialog -> {
                if (event.dialog == SettingsDialog.LANGUAGE && !languageController.isSupported) {
                    local.update { it.copy(languageUnsupportedMessage = true) }
                } else {
                    local.update { it.copy(openDialog = event.dialog) }
                }
            }

            SettingsEvent.DismissDialog -> local.update { it.copy(openDialog = null) }

            is SettingsEvent.ThemeSelected -> {
                closeDialog()
                viewModelScope.launch { settingsRepository.setThemeMode(event.mode) }
            }

            is SettingsEvent.StudyLeadTimeSelected -> {
                closeDialog()
                viewModelScope.launch { settingsRepository.setStudyLeadTime(event.leadTime) }
            }

            is SettingsEvent.SubjectLeadTimeSelected -> {
                closeDialog()
                viewModelScope.launch { settingsRepository.setSubjectLeadTime(event.leadTime) }
            }

            is SettingsEvent.LanguageSelected -> {
                local.update { it.copy(openDialog = null, language = event.language) }
                languageController.set(event.language)
            }

            SettingsEvent.ArchivedStudiesClick -> navigator.navigateTo(Routes.ArchivedStudiesScreen)
            SettingsEvent.ArchivedSubjectsClick -> navigator.navigateTo(Routes.ArchivedSubjectsScreen)

            SettingsEvent.LanguageUnsupportedMessageShown ->
                local.update { it.copy(languageUnsupportedMessage = false) }
        }
    }

    private fun closeDialog() = local.update { it.copy(openDialog = null) }
}
