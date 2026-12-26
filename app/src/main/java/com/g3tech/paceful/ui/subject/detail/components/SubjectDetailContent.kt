package com.g3tech.paceful.ui.subject.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.ui.shared.DateRow
import com.g3tech.paceful.ui.shared.InlineEditableText
import com.g3tech.paceful.ui.subject.detail.SubjectDetailEvent
import com.g3tech.paceful.ui.subject.detail.SubjectDetailState
import com.g3tech.paceful.ui.subject.detail.SubjectField

@Composable
internal fun SubjectDetailContent(
    subject: SubjectSummary,
    state: SubjectDetailState,
    onEvent: (SubjectDetailEvent) -> Unit,
) {
    val editable = !state.readOnly
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        InlineEditableText(
            value = subject.name,
            placeholder = stringResource(R.string.name),
            textStyle = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 36.sp),
            isEditing = editable && state.editingField == SubjectField.NAME,
            onEditingChange = { onEvent(SubjectDetailEvent.EditingChanged(SubjectField.NAME, it)) },
            onCommit = { onEvent(SubjectDetailEvent.NameCommitted(it)) },
            singleLine = true,
        )
        if (state.nameError) {
            Text(
                text = stringResource(R.string.name_required),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }

    DateRow(
        date = subject.deadline,
        label = stringResource(R.string.deadline),
        highlightOverdue = true,
        enabled = editable,
        onClick = { onEvent(SubjectDetailEvent.EditingChanged(SubjectField.DEADLINE, true)) },
    )

    InlineEditableText(
        value = subject.description.orEmpty(),
        placeholder = stringResource(R.string.add_description),
        textStyle = MaterialTheme.typography.bodyMedium,
        isEditing = editable && state.editingField == SubjectField.DESCRIPTION,
        onEditingChange = { onEvent(SubjectDetailEvent.EditingChanged(SubjectField.DESCRIPTION, it)) },
        onCommit = { onEvent(SubjectDetailEvent.DescriptionCommitted(it)) },
        textColor = MaterialTheme.colorScheme.onSurface,
    )

    ProgressCard(subject)

    if (subject.totalStudies > 0 && editable) {
        FilledTonalButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onEvent(SubjectDetailEvent.ViewStudiesClick) },
        ) {
            Text(stringResource(R.string.view_studies))
        }
    }

    Spacer(Modifier.height(8.dp))
    if (state.readOnly) {
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onEvent(SubjectDetailEvent.UnarchiveClick) },
        ) {
            Text(text = stringResource(R.string.unarchive))
        }
    } else {
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onEvent(SubjectDetailEvent.ArchiveClick) },
        ) {
            Text(
                text = stringResource(R.string.archive_subject),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
