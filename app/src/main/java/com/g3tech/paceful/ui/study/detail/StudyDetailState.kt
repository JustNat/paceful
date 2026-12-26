package com.g3tech.paceful.ui.study.detail

import com.g3tech.paceful.domain.model.StudyDetails
import com.g3tech.paceful.domain.model.input.subject.SubjectToSelect

/** Field of the study (or of one of its topics) that is currently being edited. */
sealed interface StudyField {
    data object Name : StudyField
    data object Deadline : StudyField
    data object StartDate : StudyField
    data class TopicName(val topicId: Long) : StudyField
    data class TopicDeadline(val topicId: Long) : StudyField
}

data class StudyDetailState(
    val study: StudyDetails? = null,
    val isLoading: Boolean = true,
    val editingField: StudyField? = null,
    val isArchiveDialogVisible: Boolean = false,
    val saveFailed: Boolean = false,
    val nameError: Boolean = false,
    val subjectOptions: List<SubjectToSelect> = emptyList(),
    /** Archived study: shown without editing, only "unarchive" is available. */
    val readOnly: Boolean = false,
    val isSubjectChoiceDialogVisible: Boolean = false,
)
