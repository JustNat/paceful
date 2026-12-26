package com.g3tech.paceful.ui.subject.detail.components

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
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.ui.shared.Pill
import com.g3tech.paceful.ui.utils.getLocalizedDateFormatter
import java.time.LocalDate

@Composable
internal fun DeadlineRow(deadline: LocalDate, onClick: () -> Unit) {
    val formatter = getLocalizedDateFormatter()
    val today = LocalDate.now()
    val text = when (deadline) {
        today -> stringResource(R.string.today)
        today.plusDays(1) -> stringResource(R.string.tomorrow)
        else -> deadline.format(formatter)
    }
    val isOverdue = deadline.isBefore(today)
    val color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            imageVector = ImageVector.vectorResource(R.drawable.date_range_24),
            contentDescription = stringResource(R.string.deadline),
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
