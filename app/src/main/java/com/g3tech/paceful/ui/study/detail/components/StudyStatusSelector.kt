package com.g3tech.paceful.ui.study.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.StudyStatus
import com.g3tech.paceful.ui.shared.FilterPill
import com.g3tech.paceful.ui.theme.AppTheme
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StudyStatusSelector(
    selected: StudyStatus,
    onSelected: (StudyStatus) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StudyStatus.entries.forEach { status ->
            FilterPill(
                label = when (status) {
                    StudyStatus.PENDING -> stringResource(R.string.pending_title)
                    StudyStatus.IN_PROGRESS -> stringResource(R.string.in_progress_title)
                    StudyStatus.SCHEDULED -> stringResource(R.string.scheduled_title)
                    StudyStatus.DONE -> stringResource(R.string.done_title)
                },
                selected = status == selected,
                onClick = { if (enabled) onSelected(status) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StudyStatusSelectorPreview() {
    AppTheme { StudyStatusSelector(selected = StudyStatus.IN_PROGRESS, onSelected = {}) }
}
