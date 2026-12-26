package com.g3tech.paceful.ui.archived

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.g3tech.paceful.domain.model.StudySummary
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction
import com.g3tech.paceful.domain.model.input.GetStudiesQueryParams
import com.g3tech.paceful.domain.repositories.StudyRepository
import com.g3tech.paceful.ui.navigation.Navigator
import com.g3tech.paceful.ui.navigation.Routes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ArchivedStudiesViewModel(
    private val studyRepository: StudyRepository,
    private val navigator: Navigator<NavKey>,
) : ViewModel() {

    private val _state = MutableStateFlow(ArchivedStudiesState())
    val state = _state
        .onStart { loadStudies(resetPage = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ArchivedStudiesState())

    private var loadJob: Job? = null

    private fun loadStudies(resetPage: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (resetPage) {
                _state.update {
                    it.copy(isLoading = true, studies = emptyList(), currentPage = 0, hasMore = true)
                }
            } else {
                _state.update { it.copy(isLoadingMore = true) }
            }

            val current = _state.value
            studyRepository.getStudies(
                GetStudiesQueryParams(
                    searchQuery = current.searchQuery,
                    page = current.currentPage,
                    pageSize = PAGE_SIZE,
                    archived = true,
                )
            ).onSuccess { newStudies ->
                _state.update { state ->
                    state.copy(
                        studies = state.studies + newStudies,
                        currentPage = state.currentPage + 1,
                        hasMore = newStudies.size >= PAGE_SIZE,
                        isLoading = false,
                        isLoadingMore = false,
                    )
                }
            }.onFailure {
                _state.update { it.copy(isLoading = false, isLoadingMore = false) }
            }
        }
    }

    fun onEvent(event: ArchivedStudiesEvent) {
        when (event) {
            is ArchivedStudiesEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
                loadStudies(resetPage = true)
            }

            is ArchivedStudiesEvent.StudyClick ->
                navigator.navigateTo(Routes.StudyDetailScreen(studyId = event.studyId, archived = true))

            is ArchivedStudiesEvent.UnarchiveClick ->
                if (event.summary.subject?.archived == true) {
                    _state.update { it.copy(studyPendingSubjectChoice = event.summary) }
                } else {
                    unarchive(event.summary, UnarchiveSubjectAction.NONE)
                }

            is ArchivedStudiesEvent.ConfirmUnarchive -> {
                val summary = _state.value.studyPendingSubjectChoice ?: return
                _state.update { it.copy(studyPendingSubjectChoice = null) }
                unarchive(summary, event.subjectAction)
            }

            ArchivedStudiesEvent.DismissSubjectChoice ->
                _state.update { it.copy(studyPendingSubjectChoice = null) }

            ArchivedStudiesEvent.UnarchiveFailedMessageShown ->
                _state.update { it.copy(unarchiveFailed = false) }

            ArchivedStudiesEvent.LoadMore -> {
                val s = _state.value
                if (s.hasMore && !s.isLoadingMore && !s.isLoading) loadStudies(resetPage = false)
            }

            ArchivedStudiesEvent.Refresh -> {
                if (!_state.value.isLoading) loadStudies(resetPage = true)
            }

            ArchivedStudiesEvent.GoBack -> navigator.goBack()
        }
    }

    private fun unarchive(summary: StudySummary, subjectAction: UnarchiveSubjectAction) {
        val id = summary.study.id
        val index = _state.value.studies.indexOfFirst { it.study.id == id }
        _state.update { it.copy(studies = it.studies.filterNot { s -> s.study.id == id }) }
        viewModelScope.launch {
            studyRepository.unarchiveStudy(id, subjectAction).onFailure {
                _state.update { state ->
                    val list = state.studies.toMutableList()
                    if (list.none { s -> s.study.id == id }) {
                        list.add(index.coerceIn(0, list.size), summary)
                    }
                    state.copy(studies = list, unarchiveFailed = true)
                }
            }
        }
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
