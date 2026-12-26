package com.g3tech.paceful.ui.shared

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.ui.theme.AppTheme
import com.g3tech.paceful.ui.utils.getLocalizedDateFormatter
import java.time.LocalDate

/**
 * Tappable row showing a date next to a calendar icon.
 *
 * @param label used as the icon's content description.
 * @param placeholder shown instead of a date when [date] is null.
 * @param highlightOverdue paints past dates in the error color and adds an "Overdue" pill.
 */
@Composable
fun DateRow(
    date: LocalDate?,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = label,
    highlightOverdue: Boolean = false,
    enabled: Boolean = true,
) {
    val today = LocalDate.now()
    val isOverdue = highlightOverdue && date != null && date.isBefore(today)
    val color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
    val formatter = getLocalizedDateFormatter()
    val text = when (date) {
        null -> placeholder
        today -> stringResource(R.string.today)
        today.plusDays(1) -> stringResource(R.string.tomorrow)
        else -> date.format(formatter)
    }

    Row(
        modifier = modifier
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            imageVector = ImageVector.vectorResource(R.drawable.date_range_24),
            contentDescription = label,
            tint = color,
        )
        Text(text = text, style = MaterialTheme.typography.bodyLarge, color = color)
        if (isOverdue) {
            Pill(
                name = stringResource(R.string.overdue),
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DateRowPreview() {
    AppTheme {
        androidx.compose.foundation.layout.Column(Modifier.padding(16.dp)) {
            DateRow(LocalDate.now().plusDays(10), "Deadline", {})
            DateRow(LocalDate.now().minusDays(3), "Deadline", {}, highlightOverdue = true)
            DateRow(null, "Deadline", {}, placeholder = "Add deadline")
        }
    }
}
