package com.g3tech.paceful.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.g3tech.paceful.domain.model.settings.AppSettings
import com.g3tech.paceful.domain.model.settings.NotificationLeadTime
import com.g3tech.paceful.domain.model.settings.ThemeMode
import com.g3tech.paceful.domain.repositories.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            val defaults = AppSettings()
            AppSettings(
                themeMode = prefs[THEME_KEY].toEnum(defaults.themeMode),
                studyLeadTime = prefs[STUDY_LEAD_KEY].toEnum(defaults.studyLeadTime),
                subjectLeadTime = prefs[SUBJECT_LEAD_KEY].toEnum(defaults.subjectLeadTime),
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode): Result<Unit> =
        write { it[THEME_KEY] = mode.name }

    override suspend fun setStudyLeadTime(leadTime: NotificationLeadTime): Result<Unit> =
        write { it[STUDY_LEAD_KEY] = leadTime.name }

    override suspend fun setSubjectLeadTime(leadTime: NotificationLeadTime): Result<Unit> =
        write { it[SUBJECT_LEAD_KEY] = leadTime.name }

    private suspend fun write(block: (MutablePreferences) -> Unit): Result<Unit> =
        runCatchingDb { dataStore.edit(block) }.map { }

    private inline fun <reified E : Enum<E>> String?.toEnum(default: E): E =
        enumValues<E>().firstOrNull { it.name == this } ?: default

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme_mode")
        val STUDY_LEAD_KEY = stringPreferencesKey("study_lead_time")
        val SUBJECT_LEAD_KEY = stringPreferencesKey("subject_lead_time")
    }
}
