package com.g3tech.paceful.di

import android.content.Context
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.room.Room
import androidx.datastore.preferences.preferencesDataStore
import com.g3tech.paceful.data.AppLanguageController
import com.g3tech.paceful.data.AppLanguageControllerImpl
import com.g3tech.paceful.data.SettingsRepositoryImpl
import com.g3tech.paceful.data.StudyRepositoryImpl
import com.g3tech.paceful.data.SubjectRepositoryImpl
import com.g3tech.paceful.data.db.AppDatabase
import com.g3tech.paceful.data.db.MIGRATION_1_2
import com.g3tech.paceful.data.db.MIGRATION_2_3
import com.g3tech.paceful.data.db.callbacks.PrepopulateStudyStatusCallback
import com.g3tech.paceful.data.db.daos.SubjectDao
import com.g3tech.paceful.domain.repositories.SettingsRepository
import com.g3tech.paceful.domain.repositories.StudyRepository
import com.g3tech.paceful.domain.repositories.SubjectRepository
import com.g3tech.paceful.ui.archived.ArchivedStudiesViewModel
import com.g3tech.paceful.ui.archived.ArchivedSubjectsViewModel
import com.g3tech.paceful.ui.home.HomeViewModel
import com.g3tech.paceful.ui.navigation.Navigator
import com.g3tech.paceful.ui.navigation.NavigatorImpl
import com.g3tech.paceful.ui.settings.SettingsViewModel
import com.g3tech.paceful.ui.study.createstudy.CreateStudyViewModel
import com.g3tech.paceful.ui.study.detail.StudyDetailViewModel
import com.g3tech.paceful.ui.study.studies.StudiesViewModel
import com.g3tech.paceful.ui.subject.CreateSubjectViewModel
import com.g3tech.paceful.ui.subject.detail.SubjectDetailViewModel
import com.g3tech.paceful.ui.subject.subjects.SubjectsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import java.time.LocalDate

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

val appModule = module {
    single<AppDatabase> {
        val callback =
            PrepopulateStudyStatusCallback(studyStatusDaoProvider = { get<AppDatabase>().studyStatusDao() })
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "paceful_database"
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).addCallback(callback).build()
    }

    single<Navigator<NavKey>> { NavigatorImpl() }

    single<SubjectDao> {
        get<AppDatabase>().subjectDao()
    }
    single<StudyRepository> {
        StudyRepositoryImpl(get<AppDatabase>().studyDao(), get<SubjectDao>())
    }
    single<SubjectRepository> {
        SubjectRepositoryImpl(get<SubjectDao>())
    }

    single<SettingsRepository> { SettingsRepositoryImpl(androidContext().settingsDataStore) }
    single<AppLanguageController> { AppLanguageControllerImpl(androidContext()) }

    viewModelOf(::HomeViewModel)
    viewModelOf(::CreateSubjectViewModel)
    viewModelOf(::CreateStudyViewModel)
    viewModelOf(::SubjectsViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::ArchivedStudiesViewModel)
    viewModelOf(::ArchivedSubjectsViewModel)
    viewModel { params ->
        SubjectDetailViewModel(
            subjectId = params.get<Long>(),
            archived = params.get<Boolean>(),
            subjectRepository = get(),
            navigator = get()
        )
    }
    viewModel { params ->
        StudyDetailViewModel(
            studyId = params.get<Long>(),
            archived = params.get<Boolean>(),
            studyRepository = get(),
            subjectRepository = get(),
            navigator = get()
        )
    }
    viewModel { params ->
        StudiesViewModel(
            subjectId = params.getOrNull(),
            studyStatuses = params.getOrNull() ?: emptySet(),
            startDate = params.get(i = 2),
            endDate = params.get(i = 3),
            studyRepository = get(),
            subjectRepository = get(),
            navigator = get()
        )
    }
}