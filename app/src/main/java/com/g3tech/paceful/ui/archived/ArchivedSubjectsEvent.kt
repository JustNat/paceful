package com.g3tech.paceful.ui.archived

import com.g3tech.paceful.domain.model.SubjectSummary

sealed interface ArchivedSubjectsEvent {
    data class SearchQueryChanged(val query: String) : ArchivedSubjectsEvent
    data class SubjectClick(val subjectId: Long) : ArchivedSubjectsEvent
    data class UnarchiveClick(val subject: SubjectSummary) : ArchivedSubjectsEvent
    data object UnarchiveFailedMessageShown : ArchivedSubjectsEvent
    data object LoadMore : ArchivedSubjectsEvent
    data object Refresh : ArchivedSubjectsEvent
    data object GoBack : ArchivedSubjectsEvent
}
