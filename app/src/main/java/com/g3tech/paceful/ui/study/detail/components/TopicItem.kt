package com.g3tech.paceful.ui.study.detail.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.Topic
import com.g3tech.paceful.ui.shared.DateRow
import com.g3tech.paceful.ui.shared.InlineEditableText
import com.g3tech.paceful.ui.theme.AppTheme
import java.time.LocalDate

@Composable
internal fun TopicItem(
    topic: Topic,
    isEditingName: Boolean,
    onNameEditingChange: (Boolean) -> Unit,
    onNameCommit: (String) -> Unit,
    onDeadlineClick: () -> Unit,
    onDeadlineClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                InlineEditableText(
                    value = topic.name,
                    placeholder = stringResource(R.string.name),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    isEditing = isEditingName,
                    onEditingChange = onNameEditingChange,
                    onCommit = onNameCommit,
                    singleLine = true,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DateRow(
                        modifier = Modifier.padding(start = 12.dp),
                        date = topic.deadline,
                        label = stringResource(R.string.deadline),
                        placeholder = stringResource(R.string.add_deadline),
                        highlightOverdue = false,
                        onClick = onDeadlineClick,
                    )
                    if (topic.deadline != null) {
                        TextButton(onClick = onDeadlineClear) {
                            Text(stringResource(R.string.clear_deadline))
                        }
                    }
                }
            }
        }
    }
}

private val previewTopic = Topic(id = 1, name = "Neural pathways", deadline = LocalDate.now().plusDays(4))

@Preview(showBackground = true)
@Composable
private fun TopicItemPreview() {
    AppTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TopicItem(previewTopic, false, {}, {}, {}, {})
            TopicItem(previewTopic.copy(deadline = null), false, {}, {}, {}, {})
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TopicItemDarkPreview() {
    AppTheme(darkTheme = true) {
        Column(Modifier.padding(16.dp)) { TopicItem(previewTopic, false, {}, {}, {}, {}) }
    }
}
