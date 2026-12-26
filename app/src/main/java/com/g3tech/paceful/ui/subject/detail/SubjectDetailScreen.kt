package com.g3tech.paceful.ui.subject.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.ui.shared.DatePickerDialogContent
import com.g3tech.paceful.ui.subject.detail.components.DeleteSubjectDialog
import com.g3tech.paceful.ui.subject.detail.components.SubjectDetailContent
import com.g3tech.paceful.ui.theme.AppTheme
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SubjectDetailScreen(
    state: SubjectDetailState,
    onEvent: (SubjectDetailEvent) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val saveFailedMessage = stringResource(R.string.study_save_failed)
    LaunchedEffect(state.saveFailed) {
        if (state.saveFailed) {
            snackbarHostState.showSnackbar(message = saveFailedMessage)
            onEvent(SubjectDetailEvent.SaveFailedMessageShown)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.subject_details)) },
                navigationIcon = {
                    IconButton(onClick = { onEvent(SubjectDetailEvent.GoBack) }) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.close_24),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    if (state.subject != null) {
                        IconButton(onClick = { onEvent(SubjectDetailEvent.DeleteClick) }) {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.delete_24),
                                contentDescription = stringResource(R.string.delete_subject),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (state.isLoading) {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            val subject = state.subject
            if (subject != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SubjectDetailContent(subject, state, onEvent)
                }
            }
        }
    }

    if (state.editingField == SubjectField.DEADLINE && state.subject != null) {
        DatePickerDialogContent(
            value = state.subject.deadline,
            pickerTitle = stringResource(R.string.select_deadline),
            onSelectedDate = { onEvent(SubjectDetailEvent.DeadlineSelected(it)) },
            onDismiss = { onEvent(SubjectDetailEvent.EditingChanged(SubjectField.DEADLINE, false)) },
        )
    }

    if (state.isDeleteDialogVisible && state.subject != null) {
        DeleteSubjectDialog(state.subject, onEvent)
    }
}

private val previewSubject = SubjectSummary(
    id = 1, name = "Organic Chemistry", description = "Prof. Almeida · Room 204",
    deadline = LocalDate.now().plusDays(10), totalStudies = 5, doneStudies = 2,
    pendingStudies = 3, topicsCount = 12, nextStudyDeadline = LocalDate.now().plusDays(2),
)

@Preview(showBackground = true)
@Composable
private fun SubjectDetailWithStudiesPreview() {
    AppTheme { SubjectDetailScreen(SubjectDetailState(subject = previewSubject, isLoading = false), {}) }
}

@Preview(showBackground = true)
@Composable
private fun SubjectDetailNoStudiesPreview() {
    AppTheme {
        SubjectDetailScreen(
            SubjectDetailState(
                subject = previewSubject.copy(
                    description = null, totalStudies = 0, doneStudies = 0, pendingStudies = 0,
                    topicsCount = 0, nextStudyDeadline = null,
                ),
                isLoading = false,
            ),
            {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SubjectDetailOverduePreview() {
    AppTheme {
        SubjectDetailScreen(
            SubjectDetailState(
                subject = previewSubject.copy(deadline = LocalDate.now().minusDays(3)),
                isLoading = false,
            ),
            {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SubjectDetailEditingPreview() {
    AppTheme {
        SubjectDetailScreen(
            SubjectDetailState(
                subject = previewSubject, isLoading = false,
                editingField = SubjectField.DESCRIPTION,
            ),
            {},
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, locale = "en", showBackground = true)
@Composable
private fun SubjectDetailDeleteDialogDarkPreview() {
    AppTheme {
        SubjectDetailScreen(
            SubjectDetailState(subject = previewSubject, isLoading = false, isDeleteDialogVisible = true),
            {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SubjectDetailDeleteDialogLightPreview() {
    AppTheme {
        SubjectDetailScreen(
            SubjectDetailState(subject = previewSubject, isLoading = false, isDeleteDialogVisible = true),
            {},
        )
    }
}
