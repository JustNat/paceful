package com.g3tech.paceful.ui.study.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.Topic
import com.g3tech.paceful.domain.model.input.CreateTopic
import com.g3tech.paceful.ui.shared.SwipeActionBox
import com.g3tech.paceful.ui.study.createstudy.components.CreateTopicCard
import com.g3tech.paceful.ui.study.components.AddTopicButton
import com.g3tech.paceful.ui.study.components.TopicDialog
import com.g3tech.paceful.ui.study.detail.StudyDetailEvent
import com.g3tech.paceful.ui.study.detail.StudyField
import com.g3tech.paceful.ui.theme.AppTheme
import java.time.LocalDate

@Composable
internal fun StudyTopicsSection(
    topics: List<Topic>,
    editingField: StudyField?,
    onEvent: (StudyDetailEvent) -> Unit,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.topics), style = MaterialTheme.typography.titleLarge)

        var showDialog by rememberSaveable { mutableStateOf(false) }
        var editingTopicId by rememberSaveable { mutableStateOf<Long?>(null) }
        if (!readOnly) AddTopicButton(onClick = {
            editingTopicId = null
            showDialog = true
        })
        if (showDialog && !readOnly) {
            val editingTopic = topics.find { it.id == editingTopicId }
            TopicDialog(
                isEditing = editingTopic != null,
                initialName = editingTopic?.name ?: "",
                initialDeadline = editingTopic?.deadline,
                onConfirm = { name, deadline ->
                    if (editingTopic != null) {
                        onEvent(StudyDetailEvent.TopicNameCommitted(editingTopic.id, name))
                        onEvent(StudyDetailEvent.TopicDeadlineSelected(editingTopic.id, deadline))
                    } else {
                        onEvent(StudyDetailEvent.AddTopic(name, deadline))
                    }
                    showDialog = false
                    editingTopicId = null
                },
                onDismiss = {
                    showDialog = false
                    editingTopicId = null
                },
            )
        }

        if (topics.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    modifier = Modifier.size(32.dp),
                    imageVector = ImageVector.vectorResource(R.drawable.chat_bubble_off_24),
                    contentDescription = stringResource(R.string.no_topics),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.no_topics),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    ),
                )
            }
        } else {
            topics.forEach { topic ->
                key(topic.id) {
                    val openEdit = {
                        editingTopicId = topic.id
                        showDialog = true
                    }
                    val card = @Composable {
                        CreateTopicCard(
                            topic = CreateTopic(name = topic.name, deadline = topic.deadline),
                            onClick = if (readOnly) ({}) else openEdit,
                        )
                    }
                    if (readOnly) {
                        card()
                    } else {
                        SwipeActionBox(
                            onDelete = { onEvent(StudyDetailEvent.RemoveTopic(topic.id)) },
                            onEdit = openEdit,
                            deleteLabel = R.string.delete,
                        ) { card() }
                    }
                }
            }
        }
    }
}

private val previewTopics = listOf(
    Topic(id = 1, name = "Neural pathways", deadline = LocalDate.now().plusDays(4)),
    Topic(id = 2, name = "Memory consolidation"),
)

@Preview(showBackground = true)
@Composable
private fun StudyTopicsSectionPreview() {
    AppTheme {
        StudyTopicsSection(previewTopics, null, {}, Modifier.padding(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun StudyTopicsSectionEmptyPreview() {
    AppTheme {
        StudyTopicsSection(emptyList(), null, {}, Modifier.padding(16.dp))
    }
}
