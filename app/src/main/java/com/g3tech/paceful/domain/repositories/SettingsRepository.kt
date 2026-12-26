package com.g3tech.paceful.domain.repositories

import com.g3tech.paceful.domain.model.settings.AppSettings
import com.g3tech.paceful.domain.model.settings.NotificationLeadTime
import com.g3tech.paceful.domain.model.settings.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setThemeMode(mode: ThemeMode): Result<Unit>
    suspend fun setStudyLeadTime(leadTime: NotificationLeadTime): Result<Unit>
    suspend fun setSubjectLeadTime(leadTime: NotificationLeadTime): Result<Unit>
}
