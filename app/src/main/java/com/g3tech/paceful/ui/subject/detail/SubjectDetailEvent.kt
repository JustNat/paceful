package com.g3tech.paceful.ui.subject.detail

import java.time.LocalDate

sealed interface SubjectDetailEvent {
    data class EditingChanged(val field: SubjectField, val editing: Boolean) : SubjectDetailEvent
    data class NameCommitted(val name: String) : SubjectDetailEvent
    data class DescriptionCommitted(val description: String) : SubjectDetailEvent
    data class DeadlineSelected(val date: LocalDate) : SubjectDetailEvent
    data object ArchiveClick : SubjectDetailEvent
    data object UnarchiveClick : SubjectDetailEvent
    data object DismissArchiveDialog : SubjectDetailEvent
    data class ConfirmArchive(val keepStudies: Boolean) : SubjectDetailEvent
    data object ViewStudiesClick : SubjectDetailEvent
    data object SaveFailedMessageShown : SubjectDetailEvent
    data object GoBack : SubjectDetailEvent
}
