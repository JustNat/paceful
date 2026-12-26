package com.g3tech.paceful.ui.archived

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.domain.model.input.GetSubjectsQueryParams
import com.g3tech.paceful.domain.repositories.SubjectRepository
import com.g3tech.paceful.ui.navigation.Navigator
import com.g3tech.paceful.ui.navigation.Routes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ArchivedSubjectsViewModel(
    private val subjectRepository: SubjectRepository,
    private val navigator: Navigator<NavKey>,
) : ViewModel() {

    private val _state = MutableStateFlow(ArchivedSubjectsState())
    val state = _state
        .onStart { loadSubjects(resetPage = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ArchivedSubjectsState())

    private var loadJob: Job? = null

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
                    searchQuery = current.searchQuery,
                    page = current.currentPage,
                    pageSize = PAGE_SIZE,
                    archived = true,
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

    fun onEvent(event: ArchivedSubjectsEvent) {
        when (event) {
            is ArchivedSubjectsEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
                loadSubjects(resetPage = true)
            }

            is ArchivedSubjectsEvent.SubjectClick ->
                navigator.navigateTo(Routes.SubjectDetailScreen(subjectId = event.subjectId, archived = true))

            is ArchivedSubjectsEvent.UnarchiveClick -> unarchive(event.subject)

            ArchivedSubjectsEvent.UnarchiveFailedMessageShown ->
                _state.update { it.copy(unarchiveFailed = false) }

            ArchivedSubjectsEvent.LoadMore -> {
                val s = _state.value
                if (s.hasMore && !s.isLoadingMore && !s.isLoading) loadSubjects(resetPage = false)
            }

            ArchivedSubjectsEvent.Refresh -> {
                if (!_state.value.isLoading) loadSubjects(resetPage = true)
            }

            ArchivedSubjectsEvent.GoBack -> navigator.goBack()
        }
    }

    private fun unarchive(subject: SubjectSummary) {
        val id = subject.id
        val index = _state.value.subjects.indexOfFirst { it.id == id }
        _state.update { it.copy(subjects = it.subjects.filterNot { s -> s.id == id }) }
        viewModelScope.launch {
            subjectRepository.unarchiveSubject(id).onFailure {
                _state.update { state ->
                    val list = state.subjects.toMutableList()
                    if (list.none { s -> s.id == id }) {
                        list.add(index.coerceIn(0, list.size), subject)
                    }
                    state.copy(subjects = list, unarchiveFailed = true)
                }
            }
        }
    }

    companion object {
        private const val PAGE_SIZE = 20
    }
}
