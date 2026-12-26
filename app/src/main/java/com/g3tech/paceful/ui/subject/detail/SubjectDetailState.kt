package com.g3tech.paceful.ui.subject.detail

import com.g3tech.paceful.domain.model.SubjectSummary

enum class SubjectField { NAME, DEADLINE, DESCRIPTION }

data class SubjectDetailState(
    val subject: SubjectSummary? = null,
    val isLoading: Boolean = true,
    val editingField: SubjectField? = null,
    val isArchiveDialogVisible: Boolean = false,
    val saveFailed: Boolean = false,
    val nameError: Boolean = false,
    /** Archived subject: shown without editing, only "unarchive" is available. */
    val readOnly: Boolean = false,
)
