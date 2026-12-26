package com.g3tech.paceful.ui.archived

import com.g3tech.paceful.domain.model.StudySummary

data class ArchivedStudiesState(
    val studies: List<StudySummary> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val currentPage: Int = 0,
    /** Study whose subject is still archived: the user must choose what to do with the subject. */
    val studyPendingSubjectChoice: StudySummary? = null,
    val unarchiveFailed: Boolean = false,
)
