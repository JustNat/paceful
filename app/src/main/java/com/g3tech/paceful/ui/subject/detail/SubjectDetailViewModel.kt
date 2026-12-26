package com.g3tech.paceful.ui.subject.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.domain.repositories.SubjectRepository
import com.g3tech.paceful.ui.navigation.Navigator
import com.g3tech.paceful.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class SubjectDetailViewModel(
    private val subjectId: Long,
    private val archived: Boolean,
    private val subjectRepository: SubjectRepository,
    private val navigator: Navigator<NavKey>,
) : ViewModel() {

    private val _state = MutableStateFlow(SubjectDetailState(readOnly = archived))
    val state = _state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _state.value)

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            subjectRepository.getSubject(subjectId, archived)
                .onSuccess { subject -> _state.update { it.copy(subject = subject, isLoading = false) } }
                .onFailure { _state.update { it.copy(isLoading = false, saveFailed = true) } }
        }
    }

    fun onEvent(event: SubjectDetailEvent) {
        if (archived && event.isEdit()) return
        when (event) {
            is SubjectDetailEvent.EditingChanged -> _state.update {
                when {
                    event.editing -> it.copy(editingField = event.field, nameError = false)
                    it.editingField == event.field -> it.copy(editingField = null)
                    else -> it
                }
            }

            is SubjectDetailEvent.NameCommitted -> commitName(event.name.trim())
            is SubjectDetailEvent.DescriptionCommitted ->
                commitDescription(event.description.trim().ifEmpty { null })

            is SubjectDetailEvent.DeadlineSelected -> commitDeadline(event.date)
            SubjectDetailEvent.ArchiveClick -> _state.update { it.copy(isArchiveDialogVisible = true) }
            SubjectDetailEvent.DismissArchiveDialog -> _state.update { it.copy(isArchiveDialogVisible = false) }
            is SubjectDetailEvent.ConfirmArchive -> archive(archiveStudies = !event.keepStudies)
            SubjectDetailEvent.UnarchiveClick -> unarchive()
            SubjectDetailEvent.ViewStudiesClick ->
                navigator.navigateTo(Routes.StudyScreen(subjectId = subjectId))

            SubjectDetailEvent.SaveFailedMessageShown -> _state.update { it.copy(saveFailed = false) }
            SubjectDetailEvent.GoBack -> navigator.goBack()
        }
    }

    private fun commitName(name: String) {
        val previous = _state.value.subject ?: return
        if (name.isEmpty()) {
            _state.update { it.copy(nameError = true) }
            return
        }
        if (name == previous.name) return
        applyEdit(
            optimistic = previous.copy(name = name),
            revert = { current -> current.copy(name = previous.name) },
        ) { subjectRepository.updateSubjectName(subjectId, name) }
    }

    private fun commitDescription(description: String?) {
        val previous = _state.value.subject ?: return
        if (description == previous.description) return
        applyEdit(
            optimistic = previous.copy(description = description),
            revert = { current -> current.copy(description = previous.description) },
        ) { subjectRepository.updateSubjectDescription(subjectId, description) }
    }

    private fun commitDeadline(deadline: LocalDate) {
        val previous = _state.value.subject ?: return
        if (deadline == previous.deadline) return
        applyEdit(
            optimistic = previous.copy(deadline = deadline),
            revert = { current -> current.copy(deadline = previous.deadline) },
        ) { subjectRepository.updateSubjectDeadline(subjectId, deadline) }
    }

    /** Optimistically updates the state, then persists; on failure reverts only the edited field. */
    private fun applyEdit(
        optimistic: SubjectSummary,
        revert: (SubjectSummary) -> SubjectSummary,
        save: suspend () -> Result<Unit>,
    ) {
        _state.update { it.copy(subject = optimistic) }
        viewModelScope.launch {
            save().onFailure {
                _state.update { state ->
                    state.copy(subject = state.subject?.let(revert), saveFailed = true)
                }
            }
        }
    }

    private fun SubjectDetailEvent.isEdit() = when (this) {
        is SubjectDetailEvent.EditingChanged,
        is SubjectDetailEvent.NameCommitted,
        is SubjectDetailEvent.DescriptionCommitted,
        is SubjectDetailEvent.DeadlineSelected,
        SubjectDetailEvent.ArchiveClick,
        is SubjectDetailEvent.ConfirmArchive,
        SubjectDetailEvent.ViewStudiesClick -> true
        else -> false
    }

    private fun unarchive() {
        viewModelScope.launch {
            subjectRepository.unarchiveSubject(subjectId)
                .onSuccess { navigator.goBack() }
                .onFailure { _state.update { it.copy(saveFailed = true) } }
        }
    }

    private fun archive(archiveStudies: Boolean) {
        _state.update { it.copy(isArchiveDialogVisible = false) }
        viewModelScope.launch {
            subjectRepository.archiveSubject(subjectId, archiveStudies)
                .onSuccess { navigator.goBack() }
                .onFailure { _state.update { it.copy(saveFailed = true) } }
        }
    }
}
