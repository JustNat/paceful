package com.g3tech.paceful.ui.study.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.g3tech.paceful.domain.model.StudyDetails
import com.g3tech.paceful.domain.model.StudyStatus
import com.g3tech.paceful.domain.model.Topic
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction
import com.g3tech.paceful.domain.model.input.CreateTopic
import com.g3tech.paceful.domain.model.input.subject.PartialSubject
import com.g3tech.paceful.domain.model.input.subject.SubjectToSelect
import com.g3tech.paceful.domain.repositories.StudyRepository
import com.g3tech.paceful.domain.repositories.SubjectRepository
import com.g3tech.paceful.ui.navigation.Navigator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class StudyDetailViewModel(
    private val studyId: Long,
    private val archived: Boolean,
    private val studyRepository: StudyRepository,
    private val subjectRepository: SubjectRepository,
    private val navigator: Navigator<NavKey>,
) : ViewModel() {

    private val _state = MutableStateFlow(StudyDetailState(readOnly = archived))
    val state = _state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _state.value)

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            studyRepository.getStudy(studyId, archived)
                .onSuccess { study -> _state.update { it.copy(study = study, isLoading = false) } }
                .onFailure { _state.update { it.copy(isLoading = false, saveFailed = true) } }
        }
        if (archived) return
        viewModelScope.launch {
            subjectRepository.getSubjectsToSelect()
                .onSuccess { subjects -> _state.update { it.copy(subjectOptions = subjects) } }
        }
    }

    fun onEvent(event: StudyDetailEvent) {
        if (archived && event.isEdit()) return
        when (event) {
            is StudyDetailEvent.EditingChanged -> _state.update {
                when {
                    event.editing -> it.copy(editingField = event.field, nameError = false)
                    it.editingField == event.field -> it.copy(editingField = null)
                    else -> it
                }
            }

            is StudyDetailEvent.NameCommitted -> commitName(event.name.trim())
            is StudyDetailEvent.DeadlineSelected -> commitDeadline(event.date)
            is StudyDetailEvent.StartDateSelected -> commitStartDate(event.date)
            is StudyDetailEvent.StatusSelected -> commitStatus(event.status)
            is StudyDetailEvent.SubjectSelected -> commitSubject(event.subject)


            is StudyDetailEvent.AddTopic -> addTopic(event.name, event.deadline)
            is StudyDetailEvent.TopicNameCommitted -> commitTopicName(event.topicId, event.name.trim())
            is StudyDetailEvent.TopicDeadlineSelected -> commitTopicDeadline(event.topicId, event.date)
            is StudyDetailEvent.RemoveTopic -> removeTopic(event.topicId)

            StudyDetailEvent.ArchiveClick -> _state.update { it.copy(isArchiveDialogVisible = true) }
            StudyDetailEvent.DismissArchiveDialog -> _state.update { it.copy(isArchiveDialogVisible = false) }
            StudyDetailEvent.ConfirmArchive -> archive()
            StudyDetailEvent.UnarchiveClick -> {
                if (_state.value.study?.subject?.archived == true) {
                    _state.update { it.copy(isSubjectChoiceDialogVisible = true) }
                } else {
                    unarchive(UnarchiveSubjectAction.NONE)
                }
            }
            is StudyDetailEvent.ConfirmUnarchive -> {
                _state.update { it.copy(isSubjectChoiceDialogVisible = false) }
                unarchive(event.subjectAction)
            }
            StudyDetailEvent.DismissSubjectChoice ->
                _state.update { it.copy(isSubjectChoiceDialogVisible = false) }
            StudyDetailEvent.SaveFailedMessageShown -> _state.update { it.copy(saveFailed = false) }
            StudyDetailEvent.GoBack -> navigator.goBack()
        }
    }

    private fun commitName(name: String) {
        val previous = _state.value.study ?: return
        if (name.isEmpty()) {
            _state.update { it.copy(nameError = true) }
            return
        }
        if (name == previous.study.name) return
        applyEdit(
            optimistic = previous.copy(study = previous.study.copy(name = name)),
            revert = { it.copy(study = it.study.copy(name = previous.study.name)) },
        ) { studyRepository.updateStudyName(studyId, name) }
    }

    private fun commitDeadline(deadline: LocalDate) {
        val previous = _state.value.study ?: return
        if (deadline == previous.study.deadline) return
        applyEdit(
            optimistic = previous.copy(study = previous.study.copy(deadline = deadline)),
            revert = { it.copy(study = it.study.copy(deadline = previous.study.deadline)) },
        ) { studyRepository.updateStudyDeadline(studyId, deadline) }
    }

    private fun commitStartDate(startDate: LocalDate) {
        val previous = _state.value.study ?: return
        if (startDate == previous.study.startDate) return
        applyEdit(
            optimistic = previous.copy(study = previous.study.copy(startDate = startDate)),
            revert = { it.copy(study = it.study.copy(startDate = previous.study.startDate)) },
        ) { studyRepository.updateStudyStartDate(studyId, startDate) }
    }

    private fun commitStatus(status: StudyStatus) {
        val previous = _state.value.study ?: return
        if (status == previous.study.status) return
        applyEdit(
            optimistic = previous.copy(study = previous.study.copy(status = status)),
            revert = { it.copy(study = it.study.copy(status = previous.study.status)) },
        ) { studyRepository.updateStudyStatus(studyId, status) }
    }

    private fun commitSubject(subject: SubjectToSelect?) {
        val previous = _state.value.study ?: return
        if (subject?.id == previous.subject?.id) return
        val newSubject = subject?.let { PartialSubject(id = it.id, name = it.name, description = null) }
        applyEdit(
            optimistic = previous.copy(subject = newSubject),
            revert = { it.copy(subject = previous.subject) },
        ) { studyRepository.updateStudySubject(studyId, subject?.id) }
    }

    private fun commitTopicName(topicId: Long, name: String) {
        val previous = _state.value.study?.topics?.find { it.id == topicId } ?: return
        if (name.isEmpty() || name == previous.name) return
        applyEdit(
            optimistic = _state.value.study!!.updateTopic(topicId) { it.copy(name = name) },
            revert = { it.updateTopic(topicId) { topic -> topic.copy(name = previous.name) } },
        ) { studyRepository.updateTopicName(topicId, name) }
    }

    private fun commitTopicDeadline(topicId: Long, deadline: LocalDate?) {
        val previous = _state.value.study?.topics?.find { it.id == topicId } ?: return
        if (deadline == previous.deadline) return
        applyEdit(
            optimistic = _state.value.study!!.updateTopic(topicId) { it.copy(deadline = deadline) },
            revert = { it.updateTopic(topicId) { topic -> topic.copy(deadline = previous.deadline) } },
        ) { studyRepository.updateTopicDeadline(topicId, deadline) }
    }

    private fun addTopic(rawName: String, deadline: LocalDate?) {
        val name = rawName.trim()
        if (_state.value.study == null || name.isEmpty()) return
        val topic = CreateTopic(name = name, deadline = deadline)
        viewModelScope.launch {
            studyRepository.addTopic(studyId, topic)
                .onSuccess { created ->
                    _state.update { state ->
                        state.copy(
                            study = state.study?.let { it.copy(topics = it.topics + created) },
                        )
                    }
                }
                .onFailure { _state.update { it.copy(saveFailed = true) } }
        }
    }

    private fun removeTopic(topicId: Long) {
        val topics = _state.value.study?.topics ?: return
        val index = topics.indexOfFirst { it.id == topicId }
        if (index < 0) return
        val removed = topics[index]
        applyEdit(
            optimistic = _state.value.study!!.copy(topics = topics.filterNot { it.id == topicId }),
            revert = { details ->
                if (details.topics.any { it.id == topicId }) details
                else details.copy(
                    topics = details.topics.toMutableList().apply { add(index.coerceAtMost(size), removed) },
                )
            },
        ) { studyRepository.deleteTopic(topicId) }
    }

    private fun StudyDetails.updateTopic(topicId: Long, transform: (Topic) -> Topic) =
        copy(topics = topics.map { if (it.id == topicId) transform(it) else it })

    /** Optimistically updates the state, then persists; on failure reverts only the edited field. */
    private fun applyEdit(
        optimistic: StudyDetails,
        revert: (StudyDetails) -> StudyDetails,
        save: suspend () -> Result<Unit>,
    ) {
        _state.update { it.copy(study = optimistic) }
        viewModelScope.launch {
            save().onFailure {
                _state.update { state ->
                    state.copy(study = state.study?.let(revert), saveFailed = true)
                }
            }
        }
    }

    private fun StudyDetailEvent.isEdit() = when (this) {
        is StudyDetailEvent.EditingChanged,
        is StudyDetailEvent.NameCommitted,
        is StudyDetailEvent.DeadlineSelected,
        is StudyDetailEvent.StartDateSelected,
        is StudyDetailEvent.StatusSelected,
        is StudyDetailEvent.SubjectSelected,
        is StudyDetailEvent.AddTopic,
        is StudyDetailEvent.TopicNameCommitted,
        is StudyDetailEvent.TopicDeadlineSelected,
        is StudyDetailEvent.RemoveTopic,
        StudyDetailEvent.ArchiveClick,
        StudyDetailEvent.ConfirmArchive -> true
        else -> false
    }

    private fun unarchive(subjectAction: UnarchiveSubjectAction) {
        viewModelScope.launch {
            studyRepository.unarchiveStudy(studyId, subjectAction)
                .onSuccess { navigator.goBack() }
                .onFailure { _state.update { it.copy(saveFailed = true) } }
        }
    }

    private fun archive() {
        _state.update { it.copy(isArchiveDialogVisible = false) }
        viewModelScope.launch {
            studyRepository.archiveStudy(studyId)
                .onSuccess { navigator.goBack() }
                .onFailure { _state.update { it.copy(saveFailed = true) } }
        }
    }
}
