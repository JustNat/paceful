package com.g3tech.paceful.ui.subject.detail.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.ui.shared.DeleteConfirmationDialog
import com.g3tech.paceful.ui.shared.DeleteOption
import com.g3tech.paceful.ui.subject.detail.SubjectDetailEvent

@Composable
internal fun DeleteSubjectDialog(subject: SubjectSummary, onEvent: (SubjectDetailEvent) -> Unit) {
    val hasStudies = subject.totalStudies > 0
    val options = if (hasStudies) {
        listOf(
            DeleteOption(stringResource(R.string.delete_subject_keep_studies), destructive = false) {
                onEvent(SubjectDetailEvent.ConfirmDelete(keepStudies = true))
            },
            DeleteOption(stringResource(R.string.delete_subject_with_studies), destructive = true) {
                onEvent(SubjectDetailEvent.ConfirmDelete(keepStudies = false))
            },
        )
    } else {
        listOf(
            DeleteOption(stringResource(R.string.delete), destructive = true) {
                onEvent(SubjectDetailEvent.ConfirmDelete(keepStudies = true))
            },
        )
    }
    DeleteConfirmationDialog(
        title = stringResource(R.string.delete_subject_title),
        message = if (hasStudies) {
            pluralStringResource(
                R.plurals.delete_subject_message_with_studies,
                subject.totalStudies,
                subject.name,
                subject.totalStudies,
            )
        } else {
            stringResource(R.string.delete_subject_message, subject.name)
        },
        options = options,
        onDismiss = { onEvent(SubjectDetailEvent.DismissDeleteDialog) },
    )
}
