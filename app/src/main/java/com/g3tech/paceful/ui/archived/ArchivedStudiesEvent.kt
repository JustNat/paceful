package com.g3tech.paceful.ui.archived

import com.g3tech.paceful.domain.model.StudySummary
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction

sealed interface ArchivedStudiesEvent {
    data class SearchQueryChanged(val query: String) : ArchivedStudiesEvent
    data class StudyClick(val studyId: Long) : ArchivedStudiesEvent
    data class UnarchiveClick(val summary: StudySummary) : ArchivedStudiesEvent
    data class ConfirmUnarchive(val subjectAction: UnarchiveSubjectAction) : ArchivedStudiesEvent
    data object DismissSubjectChoice : ArchivedStudiesEvent
    data object UnarchiveFailedMessageShown : ArchivedStudiesEvent
    data object LoadMore : ArchivedStudiesEvent
    data object Refresh : ArchivedStudiesEvent
    data object GoBack : ArchivedStudiesEvent
}
