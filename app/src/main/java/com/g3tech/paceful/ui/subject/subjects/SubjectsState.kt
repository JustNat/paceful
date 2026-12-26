package com.g3tech.paceful.ui.subject.subjects

import com.g3tech.paceful.domain.model.SubjectSummary
import java.time.LocalDate

data class SubjectsState(
    val subjects: List<SubjectSummary> = emptyList(),
    val dueThisWeek: Int = 0,
    val searchQueryFilter: String = "",
    val startDateFilter: LocalDate? = null,
    val endDateFilter: LocalDate? = null,
    val isFilterSheetVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val currentPage: Int = 0,
    val subjectPendingArchive: SubjectSummary? = null,
    val archiveFailed: Boolean = false,
) {
    val hasActiveFilters: Boolean
        get() = searchQueryFilter.isNotBlank()
                || startDateFilter != null
                || endDateFilter != null
}
