package com.g3tech.paceful.ui.subject.subjects.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.ui.shared.Pill
import com.g3tech.paceful.ui.theme.AppTheme
import com.g3tech.paceful.ui.utils.getLocalizedDateFormatter
import java.time.LocalDate

@Composable
fun SubjectCard(
    summary: SubjectSummary,
    featured: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraLarge,
        color = if (featured) MaterialTheme.colorScheme.surfaceVariant
                else MaterialTheme.colorScheme.surface,
        border = if (featured) null
                 else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        if (featured) FeaturedContent(summary) else SmallContent(summary)
    }
}

@Composable
private fun FeaturedContent(summary: SubjectSummary) {
    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Pill(
            name = stringResource(R.string.priority),
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = summary.name,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 36.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!summary.description.isNullOrBlank()) {
                Text(
                    text = summary.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (summary.totalStudies == 0) {
            NoStudiesPill()
        } else {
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
                        text = "${(summary.progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                SubjectProgressBar(
                    progress = summary.progress,
                    height = 12.dp,
                    brush = Brush.horizontalGradient(
                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                    ),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip(R.drawable.pending_24, stringResource(R.string.pending_count, summary.pendingStudies))
                StatChip(R.drawable.study_24, stringResource(R.string.topics_count, summary.topicsCount))
            }

        }
    }
}

@Composable
private fun SmallContent(summary: SubjectSummary) {
    val formatter = getLocalizedDateFormatter()
    val progressColor = when {
        summary.progress < 0.34f -> MaterialTheme.colorScheme.tertiary
        summary.progress < 0.67f -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }
    val (statusIcon, statusText) = when {
        summary.totalStudies == 0 -> R.drawable.pending_24 to ""
        summary.pendingStudies == 0 -> R.drawable.check_24 to stringResource(R.string.subject_all_done)
        summary.nextStudyDeadline != null -> R.drawable.schedule_24 to
                stringResource(R.string.subject_next_deadline, summary.nextStudyDeadline.format(formatter))
        else -> R.drawable.warning_24 to stringResource(R.string.pending_count, summary.pendingStudies)
    }

    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = summary.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!summary.description.isNullOrBlank()) {
                    Text(
                        text = summary.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (summary.totalStudies > 0) {
                Text(
                    modifier = Modifier.padding(start = 12.dp),
                    text = "${(summary.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = progressColor,
                )
            }
        }
        if (summary.totalStudies == 0) {
            NoStudiesPill()
            return@Column
        }
        SubjectProgressBar(progress = summary.progress, height = 8.dp, brush = Brush.horizontalGradient(listOf(progressColor, progressColor)))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                modifier = Modifier.size(16.dp),
                imageVector = ImageVector.vectorResource(statusIcon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NoStudiesPill() {
    Pill(name = stringResource(R.string.subject_no_studies))
}

@Composable
internal fun SubjectProgressBar(progress: Float, height: androidx.compose.ui.unit.Dp, brush: Brush) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        if (progress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(brush),
            )
        }
    }
}

@Composable
internal fun StatChip(icon: Int, label: String) {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface, CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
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
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val previewSummary = SubjectSummary(
    id = 1, name = "Organic Chemistry", description = "Prof. Almeida · Room 204",
    deadline = LocalDate.now().plusDays(10), totalStudies = 5, doneStudies = 2,
    pendingStudies = 3, topicsCount = 12, nextStudyDeadline = LocalDate.now().plusDays(2),
)

@Preview(showBackground = true)
@Composable
private fun SubjectCardFeaturedPreview() {
    AppTheme { SubjectCard(previewSummary, featured = true, onClick = {}, modifier = Modifier.padding(16.dp)) }
}

@Preview(showBackground = true)
@Composable
private fun SubjectCardSmallPreview() {
    AppTheme { SubjectCard(previewSummary, featured = false, onClick = {}, modifier = Modifier.padding(16.dp)) }
}
