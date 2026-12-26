package com.g3tech.paceful.ui.subject.detail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.ui.subject.detail.SubjectDetailEvent

@Composable
internal fun DeleteSubjectDialog(subject: SubjectSummary, onEvent: (SubjectDetailEvent) -> Unit) {
    val hasStudies = subject.totalStudies > 0
    val dismiss = { onEvent(SubjectDetailEvent.DismissDeleteDialog) }
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(stringResource(R.string.delete_subject_title)) },
        text = {
            Text(
                if (hasStudies) {
                    pluralStringResource(
                        R.plurals.delete_subject_message_with_studies,
                        subject.totalStudies,
                        subject.name,
                        subject.totalStudies,
                    )
                } else {
                    stringResource(R.string.delete_subject_message, subject.name)
                }
            )
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                if (hasStudies) {
                    TextButton(onClick = { onEvent(SubjectDetailEvent.ConfirmDelete(keepStudies = true)) }) {
                        Text(stringResource(R.string.delete_subject_keep_studies))
                    }
                    TextButton(onClick = { onEvent(SubjectDetailEvent.ConfirmDelete(keepStudies = false)) }) {
                        Text(
                            text = stringResource(R.string.delete_subject_with_studies),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                } else {
                    TextButton(onClick = { onEvent(SubjectDetailEvent.ConfirmDelete(keepStudies = true)) }) {
                        Text(
                            text = stringResource(R.string.delete),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                TextButton(onClick = dismiss) { Text(stringResource(R.string.cancel)) }
            }
        },
    )
}
