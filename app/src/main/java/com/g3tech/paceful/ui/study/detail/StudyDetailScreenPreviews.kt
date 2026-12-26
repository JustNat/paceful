package com.g3tech.paceful.ui.study.detail

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.g3tech.paceful.domain.model.Study
import com.g3tech.paceful.domain.model.StudyDetails
import com.g3tech.paceful.domain.model.StudyStatus
import com.g3tech.paceful.domain.model.Topic
import com.g3tech.paceful.domain.model.input.subject.PartialSubject
import com.g3tech.paceful.ui.theme.AppTheme
import java.time.LocalDate

private val previewDetails = StudyDetails(
    study = Study(
        id = 1,
        name = "Advanced Cognitive Psychology",
        status = StudyStatus.IN_PROGRESS,
        deadline = LocalDate.now().plusDays(6),
        startDate = LocalDate.now().minusDays(10),
    ),
    subject = PartialSubject(id = 1, name = "Psychology", description = null),
    topics = listOf(
        Topic(id = 1, name = "Neural pathways", deadline = LocalDate.now().plusDays(3)),
        Topic(id = 2, name = "Memory consolidation"),
    ),
)

@Composable
private fun Preview(state: StudyDetailState) {
    AppTheme { StudyDetailScreen(state, {}) }
}

@Preview(showBackground = true)
@Composable
private fun StudyDetailPreview() =
    Preview(StudyDetailState(study = previewDetails, isLoading = false))

@Preview(showBackground = true)
@Composable
private fun StudyDetailNoSubjectNoTopicsPreview() = Preview(
    StudyDetailState(study = previewDetails.copy(subject = null, topics = emptyList()), isLoading = false),
)

@Preview(showBackground = true)
@Composable
private fun StudyDetailOverduePreview() = Preview(
    StudyDetailState(
        study = previewDetails.copy(
            study = previewDetails.study.copy(deadline = LocalDate.now().minusDays(3)),
        ),
        isLoading = false,
    ),
)

@Preview(showBackground = true)
@Composable
private fun StudyDetailEditingPreview() = Preview(
    StudyDetailState(study = previewDetails, isLoading = false, editingField = StudyField.Name),
)

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, locale = "pt", showBackground = true)
@Composable
private fun StudyDetailDeleteDialogDarkPreview() = Preview(
    StudyDetailState(study = previewDetails, isLoading = false, isArchiveDialogVisible = true),
)
