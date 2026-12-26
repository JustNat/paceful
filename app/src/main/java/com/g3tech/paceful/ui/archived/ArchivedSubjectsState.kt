package com.g3tech.paceful.ui.archived

import com.g3tech.paceful.domain.model.SubjectSummary

data class ArchivedSubjectsState(
    val subjects: List<SubjectSummary> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val currentPage: Int = 0,
    val unarchiveFailed: Boolean = false,
)
