package com.g3tech.paceful.ui.subject.subjects

import com.g3tech.paceful.domain.model.SubjectSummary
import java.time.LocalDate

sealed interface SubjectsEvent {
    data class SearchQueryChanged(val query: String) : SubjectsEvent
    data class ApplyFilters(
        val searchQuery: String,
        val startDate: LocalDate?,
        val endDate: LocalDate?,
    ) : SubjectsEvent
    data class SubjectClick(val subjectId: Long) : SubjectsEvent
    data class ArchiveSubjectClick(val subject: SubjectSummary) : SubjectsEvent
    data class ConfirmArchive(val keepStudies: Boolean) : SubjectsEvent
    data object DismissArchive : SubjectsEvent
    data object ArchiveFailedMessageShown : SubjectsEvent
    data object ToggleFilterSheet : SubjectsEvent
    data object Refresh : SubjectsEvent
    data object LoadMore : SubjectsEvent
    data object NewSubjectClick : SubjectsEvent
}
