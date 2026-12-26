package com.g3tech.paceful.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.g3tech.paceful.domain.model.settings.AppSettings
import com.g3tech.paceful.domain.model.settings.NotificationLeadTime
import com.g3tech.paceful.domain.model.settings.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SettingsRepositoryImplTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private lateinit var file: File
    private val scopes = mutableListOf<CoroutineScope>()

    @Before
    fun setUp() {
        file = File(tmp.newFolder(), "settings.preferences_pb")
    }

    @After
    fun tearDown() = scopes.forEach { it.cancel() }

    // Each repository gets its own scope so it can be cancelled before a second instance opens the same file.
    private fun newRepo(): Pair<SettingsRepositoryImpl, CoroutineScope> {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scopes += scope
        val store = PreferenceDataStoreFactory.create(scope = scope) { file }
        return SettingsRepositoryImpl(store) to scope
    }

    @Test
    fun defaultsAreSystemAndOneDay() = runBlocking {
        val (repo, _) = newRepo()
        assertEquals(AppSettings(ThemeMode.SYSTEM, NotificationLeadTime.ONE_DAY, NotificationLeadTime.ONE_DAY),
            repo.settings.first())
    }

    @Test
    fun settersPersistAcrossInstances() = runBlocking {
        val (repo, scope) = newRepo()
        assertTrue(repo.setThemeMode(ThemeMode.DARK).isSuccess)
        assertTrue(repo.setStudyLeadTime(NotificationLeadTime.ONE_WEEK).isSuccess)
        assertTrue(repo.setSubjectLeadTime(NotificationLeadTime.OFF).isSuccess)
        assertEquals(ThemeMode.DARK, repo.settings.first().themeMode)

        scope.cancel()
        val (reopened, _) = newRepo()
        assertEquals(AppSettings(ThemeMode.DARK, NotificationLeadTime.ONE_WEEK, NotificationLeadTime.OFF),
            reopened.settings.first())
    }
}
