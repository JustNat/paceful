package com.g3tech.paceful.ui.study.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.StudyDetails
import com.g3tech.paceful.domain.model.StudyStatus
import com.g3tech.paceful.ui.shared.DateRow
import com.g3tech.paceful.ui.shared.InlineEditableText
import com.g3tech.paceful.ui.shared.SubjectsDropdown
import com.g3tech.paceful.ui.study.detail.StudyDetailEvent
import com.g3tech.paceful.ui.study.detail.StudyDetailState
import com.g3tech.paceful.ui.study.detail.StudyField
import java.time.LocalDate

@Composable
internal fun StudyDetailContent(
    details: StudyDetails,
    state: StudyDetailState,
    onEvent: (StudyDetailEvent) -> Unit,
) {
    val study = details.study
    val editable = !state.readOnly
    var subjectMenuExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        InlineEditableText(
            value = study.name,
            placeholder = stringResource(R.string.name),
            textStyle = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 36.sp),
            isEditing = editable && state.editingField == StudyField.Name,
            onEditingChange = { onEvent(StudyDetailEvent.EditingChanged(StudyField.Name, it)) },
            onCommit = { onEvent(StudyDetailEvent.NameCommitted(it)) },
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

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.status),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        StudyStatusSelector(
            selected = study.status,
            onSelected = { onEvent(StudyDetailEvent.StatusSelected(it)) },
            enabled = editable,
        )
    }

    SubjectsDropdown(
        isExpanded = subjectMenuExpanded,
        onExpandedChange = { subjectMenuExpanded = it },
        selectedSubject = null,
        selectedSubjectName = details.subject?.name,
        subjects = state.subjectOptions,
        label = stringResource(R.string.subject),
        onSubjectSelected = { onEvent(StudyDetailEvent.SubjectSelected(it)) },
        enabled = editable,
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DateColumn(
            modifier = Modifier.weight(1f),
            caption = stringResource(R.string.start_date),
        ) {
            DateRow(
                date = study.startDate,
                label = stringResource(R.string.start_date),
                enabled = editable,
                onClick = { onEvent(StudyDetailEvent.EditingChanged(StudyField.StartDate, true)) },
            )
        }
        DateColumn(
            modifier = Modifier.weight(1f),
            caption = stringResource(R.string.deadline),
        ) {
            DateRow(
                date = study.deadline,
                label = stringResource(R.string.deadline),
                highlightOverdue = study.status != StudyStatus.DONE,
                enabled = editable,
                onClick = { onEvent(StudyDetailEvent.EditingChanged(StudyField.Deadline, true)) },
            )
        }
    }

    StudyTopicsSection(
        topics = details.topics,
        editingField = state.editingField,
        onEvent = onEvent,
        readOnly = state.readOnly,
    )

    Spacer(Modifier.height(8.dp))
    if (state.readOnly) {
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onEvent(StudyDetailEvent.UnarchiveClick) },
        ) {
            Text(text = stringResource(R.string.unarchive))
        }
    } else {
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onEvent(StudyDetailEvent.ArchiveClick) },
        ) {
            Text(text = stringResource(R.string.archive_study), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun DateColumn(
    caption: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        Text(
            text = caption.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}
