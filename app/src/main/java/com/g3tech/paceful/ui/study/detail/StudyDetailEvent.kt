package com.g3tech.paceful.ui.study.detail

import com.g3tech.paceful.domain.model.StudyStatus
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction
import com.g3tech.paceful.domain.model.input.subject.SubjectToSelect
import java.time.LocalDate

sealed interface StudyDetailEvent {
    data class EditingChanged(val field: StudyField, val editing: Boolean) : StudyDetailEvent
    data class NameCommitted(val name: String) : StudyDetailEvent
    data class DeadlineSelected(val date: LocalDate) : StudyDetailEvent
    data class StartDateSelected(val date: LocalDate) : StudyDetailEvent
    data class StatusSelected(val status: StudyStatus) : StudyDetailEvent
    data class SubjectSelected(val subject: SubjectToSelect?) : StudyDetailEvent

    data class AddTopic(val name: String, val deadline: LocalDate?) : StudyDetailEvent
    data class TopicNameCommitted(val topicId: Long, val name: String) : StudyDetailEvent
    data class TopicDeadlineSelected(val topicId: Long, val date: LocalDate?) : StudyDetailEvent
    data class RemoveTopic(val topicId: Long) : StudyDetailEvent

    data object ArchiveClick : StudyDetailEvent
    data object UnarchiveClick : StudyDetailEvent
    data class ConfirmUnarchive(val subjectAction: UnarchiveSubjectAction) : StudyDetailEvent
    data object DismissSubjectChoice : StudyDetailEvent
    data object DismissArchiveDialog : StudyDetailEvent
    data object ConfirmArchive : StudyDetailEvent
    data object SaveFailedMessageShown : StudyDetailEvent
    data object GoBack : StudyDetailEvent
}
