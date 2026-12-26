package com.g3tech.paceful.ui.subject.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.g3tech.paceful.domain.model.input.GetSubjectsQueryParams
import com.g3tech.paceful.domain.repositories.SubjectRepository
import com.g3tech.paceful.ui.navigation.Navigator
import com.g3tech.paceful.ui.navigation.Routes
import com.g3tech.paceful.ui.utils.endOfCurrentWeek
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class SubjectsViewModel(
    private val subjectRepository: SubjectRepository,
    private val navigator: Navigator<NavKey>,
) : ViewModel() {

    private val _state = MutableStateFlow(SubjectsState())
    val state = _state
        .onStart {
            loadDueThisWeek()
            loadSubjects(resetPage = true)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SubjectsState())

    private var loadJob: Job? = null

    private fun loadDueThisWeek() {
        viewModelScope.launch {
            val today = LocalDate.now()
            subjectRepository.getSubjectsDueCount(today, endOfCurrentWeek(today)).onSuccess { count ->
                _state.update { it.copy(dueThisWeek = count) }
            }
        }
    }

    private fun loadSubjects(resetPage: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (resetPage) {
                _state.update {
                    it.copy(isLoading = true, subjects = emptyList(), currentPage = 0, hasMore = true)
                }
            } else {
                _state.update { it.copy(isLoadingMore = true) }
            }

            val current = _state.value
            subjectRepository.getSubjects(
                GetSubjectsQueryParams(
                    searchQuery = current.searchQueryFilter,
                    startDate = current.startDateFilter,
                    endDate = current.endDateFilter,
                    page = current.currentPage,
                    pageSize = PAGE_SIZE,
                )
            ).onSuccess { newSubjects ->
                _state.update { state ->
                    state.copy(
                        subjects = state.subjects + newSubjects,
                        currentPage = state.currentPage + 1,
                        hasMore = newSubjects.size >= PAGE_SIZE,
                        isLoading = false,
                        isLoadingMore = false,
                    )
                }
            }.onFailure {
                _state.update { it.copy(isLoading = false, isLoadingMore = false) }
            }
        }
    }

    fun onEvent(event: SubjectsEvent) {
        when (event) {
            is SubjectsEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQueryFilter = event.query) }
                loadSubjects(resetPage = true)
            }

            is SubjectsEvent.ApplyFilters -> {
                _state.update {
                    it.copy(
                        searchQueryFilter = event.searchQuery,
                        startDateFilter = event.startDate,
                        endDateFilter = event.endDate,
                        isFilterSheetVisible = false,
                    )
                }
                loadSubjects(resetPage = true)
            }

            SubjectsEvent.ToggleFilterSheet ->
                _state.update { it.copy(isFilterSheetVisible = !it.isFilterSheetVisible) }

            SubjectsEvent.LoadMore -> {
                val s = _state.value
                if (s.hasMore && !s.isLoadingMore && !s.isLoading) {
                    loadSubjects(resetPage = false)
                }
            }

            SubjectsEvent.Refresh -> {
                if (!_state.value.isLoading) {
                    loadDueThisWeek()
                    loadSubjects(resetPage = true)
                }
            }

            is SubjectsEvent.ArchiveSubjectClick ->
                _state.update { it.copy(subjectPendingArchive = event.subject) }

            SubjectsEvent.DismissArchive ->
                _state.update { it.copy(subjectPendingArchive = null) }

            SubjectsEvent.ArchiveFailedMessageShown ->
                _state.update { it.copy(archiveFailed = false) }

            is SubjectsEvent.ConfirmArchive -> confirmArchive(archiveStudies = !event.keepStudies)

            SubjectsEvent.NewSubjectClick -> navigator.navigateTo(Routes.CreateSubjectScreen)

            is SubjectsEvent.SubjectClick ->
                navigator.navigateTo(Routes.SubjectDetailScreen(subjectId = event.subjectId))
        }
    }

    private fun confirmArchive(archiveStudies: Boolean) {
        val subject = _state.value.subjectPendingArchive ?: return
        val id = subject.id
        val index = _state.value.subjects.indexOfFirst { it.id == id }
        _state.update {
            it.copy(
                subjectPendingArchive = null,
                subjects = it.subjects.filterNot { s -> s.id == id },
            )
        }
        viewModelScope.launch {
            subjectRepository.archiveSubject(id, archiveStudies)
                .onSuccess { loadDueThisWeek() }
                .onFailure {
                    _state.update { state ->
                        val list = state.subjects.toMutableList()
                        if (list.none { s -> s.id == id }) {
                            list.add(index.coerceIn(0, list.size), subject)
                        }
                        state.copy(subjects = list, archiveFailed = true)
                    }
                }
        }
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
