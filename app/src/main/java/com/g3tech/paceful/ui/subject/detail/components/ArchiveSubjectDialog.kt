package com.g3tech.paceful.ui.subject.detail.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.ui.shared.ArchiveConfirmationDialog
import com.g3tech.paceful.ui.shared.ArchiveOption

@Composable
fun ArchiveSubjectDialog(
    subject: SubjectSummary,
    onConfirm: (keepStudies: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val hasStudies = subject.totalStudies > 0
    val options = if (hasStudies) {
        listOf(
            ArchiveOption(stringResource(R.string.archive_subject_keep_studies), destructive = false) {
                onConfirm(true)
            },
            ArchiveOption(stringResource(R.string.archive_subject_with_studies), destructive = true) {
                onConfirm(false)
            },
        )
    } else {
        listOf(
            ArchiveOption(stringResource(R.string.archive), destructive = true) {
                onConfirm(true)
            },
        )
    }
    ArchiveConfirmationDialog(
        title = stringResource(R.string.archive_subject_title),
        message = if (hasStudies) {
            pluralStringResource(
                R.plurals.archive_subject_message_with_studies,
                subject.totalStudies,
                subject.name,
                subject.totalStudies,
            )
        } else {
            stringResource(R.string.archive_subject_message, subject.name)
        },
        options = options,
        onDismiss = onDismiss,
    )
}
