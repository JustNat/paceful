package com.g3tech.paceful.ui.subject.subjects

import java.time.LocalDate

sealed interface SubjectsEvent {
    data class SearchQueryChanged(val query: String) : SubjectsEvent
    data class ApplyFilters(
        val searchQuery: String,
        val startDate: LocalDate?,
        val endDate: LocalDate?,
    ) : SubjectsEvent
    data class SubjectClick(val subjectId: Long) : SubjectsEvent
    data object ToggleFilterSheet : SubjectsEvent
    data object Refresh : SubjectsEvent
    data object LoadMore : SubjectsEvent
    data object NewSubjectClick : SubjectsEvent
}
