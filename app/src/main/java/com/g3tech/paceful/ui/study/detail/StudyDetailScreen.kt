package com.g3tech.paceful.ui.study.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction
import com.g3tech.paceful.ui.shared.DatePickerDialogContent
import com.g3tech.paceful.ui.shared.ArchiveConfirmationDialog
import com.g3tech.paceful.ui.shared.ArchiveOption
import com.g3tech.paceful.ui.shared.DetailTopAppBar
import com.g3tech.paceful.ui.study.detail.components.StudyDetailContent

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StudyDetailScreen(
    state: StudyDetailState,
    onEvent: (StudyDetailEvent) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val saveFailedMessage = stringResource(R.string.study_save_failed)
    LaunchedEffect(state.saveFailed) {
        if (state.saveFailed) {
            snackbarHostState.showSnackbar(message = saveFailedMessage)
            onEvent(StudyDetailEvent.SaveFailedMessageShown)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DetailTopAppBar(
                title = stringResource(R.string.study_details),
                onBack = { onEvent(StudyDetailEvent.GoBack) },
                onDelete = if (state.study != null && !state.readOnly) {
                    { onEvent(StudyDetailEvent.ArchiveClick) }
                } else null,
                deleteContentDescription = stringResource(R.string.archive_study),
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (state.isLoading) {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            val details = state.study
            if (details != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    StudyDetailContent(details, state, onEvent)
                }
            }
        }
    }

    val details = state.study
    val dismissPicker = { field: StudyField ->
        onEvent(StudyDetailEvent.EditingChanged(field, false))
    }
    if (details != null) {
        when (val field = state.editingField) {
            StudyField.Deadline -> DatePickerDialogContent(
                value = details.study.deadline,
                pickerTitle = stringResource(R.string.select_deadline),
                allowAnyDate = true,
                onSelectedDate = { onEvent(StudyDetailEvent.DeadlineSelected(it)) },
                onDismiss = { dismissPicker(field) },
            )

            StudyField.StartDate -> DatePickerDialogContent(
                value = details.study.startDate,
                pickerTitle = stringResource(R.string.select_start_date),
                allowAnyDate = true,
                onSelectedDate = { onEvent(StudyDetailEvent.StartDateSelected(it)) },
                onDismiss = { dismissPicker(field) },
            )

            is StudyField.TopicDeadline -> DatePickerDialogContent(
                value = details.topics.find { it.id == field.topicId }?.deadline,
                pickerTitle = stringResource(R.string.select_deadline),
                allowAnyDate = true,
                onSelectedDate = { onEvent(StudyDetailEvent.TopicDeadlineSelected(field.topicId, it)) },
                onDismiss = { dismissPicker(field) },
            )

            else -> Unit
        }
    }

    if (state.isSubjectChoiceDialogVisible && details != null) {
        ArchiveConfirmationDialog(
            title = stringResource(R.string.unarchive_subject_title),
            message = stringResource(R.string.unarchive_subject_message, details.study.name),
            options = listOf(
                ArchiveOption(stringResource(R.string.unarchive_remove_link), destructive = false) {
                    onEvent(StudyDetailEvent.ConfirmUnarchive(UnarchiveSubjectAction.DETACH))
                },
                ArchiveOption(stringResource(R.string.unarchive_subject_also), destructive = false) {
                    onEvent(StudyDetailEvent.ConfirmUnarchive(UnarchiveSubjectAction.UNARCHIVE_SUBJECT))
                },
            ),
            onDismiss = { onEvent(StudyDetailEvent.DismissSubjectChoice) },
        )
    }

    if (state.isArchiveDialogVisible && details != null) {
        ArchiveConfirmationDialog(
            title = stringResource(R.string.archive_study_title),
            message = stringResource(R.string.archive_study_message, details.study.name),
            options = listOf(
                ArchiveOption(stringResource(R.string.archive), destructive = true) {
                    onEvent(StudyDetailEvent.ConfirmArchive)
                },
            ),
            onDismiss = { onEvent(StudyDetailEvent.DismissArchiveDialog) },
        )
    }
}
