package com.g3tech.paceful.ui.subject.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.ui.shared.Pill
import com.g3tech.paceful.ui.subject.subjects.components.StatChip
import com.g3tech.paceful.ui.subject.subjects.components.SubjectProgressBar
import com.g3tech.paceful.ui.utils.getLocalizedDateFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProgressCard(subject: SubjectSummary) {
    val formatter = getLocalizedDateFormatter()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (subject.totalStudies == 0) {
                Pill(name = stringResource(R.string.subject_no_studies))
                return@Column
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.progress).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${(subject.progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                SubjectProgressBar(
                    progress = subject.progress,
                    height = 12.dp,
                    brush = Brush.horizontalGradient(
                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                    ),
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatChip(R.drawable.check_24, stringResource(R.string.done_count, subject.doneStudies))
                StatChip(R.drawable.pending_24, stringResource(R.string.pending_count, subject.pendingStudies))
                StatChip(R.drawable.study_24, stringResource(R.string.topics_count, subject.topicsCount))
            }
            val (icon, text) = when {
                subject.pendingStudies == 0 ->
                    R.drawable.check_24 to stringResource(R.string.subject_all_done)
                subject.nextStudyDeadline != null ->
                    R.drawable.schedule_24 to stringResource(
                        R.string.subject_next_deadline, subject.nextStudyDeadline.format(formatter)
                    )
                else -> R.drawable.warning_24 to stringResource(R.string.pending_count, subject.pendingStudies)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    modifier = Modifier.size(16.dp),
                    imageVector = ImageVector.vectorResource(icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
