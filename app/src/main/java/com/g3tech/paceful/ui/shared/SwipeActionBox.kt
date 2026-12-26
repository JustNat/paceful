package com.g3tech.paceful.ui.shared

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.ui.theme.AppTheme

/**
 * Wraps [content] with swipe actions: end to start deletes ([onDelete], when not null), start to end
 * edits ([onEdit], when not null; [editIcon]/[editLabel] can restyle it, e.g. as unarchive). A colored background with an icon is revealed progressively while
 * dragging. Actions only fire once the finger is lifted past the threshold, never while dragging;
 * the edit swipe springs back after firing. With [dismissOnDelete] false the delete swipe also
 * springs back (use when a confirmation dialog decides the deletion).
 */
@Composable
fun SwipeActionBox(
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
    shape: Shape = CardDefaults.shape,
    dismissOnDelete: Boolean = true,
    @StringRes deleteLabel: Int = R.string.delete,
    @DrawableRes editIcon: Int = R.drawable.edit_24,
    @StringRes editLabel: Int = R.string.edit,
    content: @Composable () -> Unit,
) {
    val currentOnDelete by rememberUpdatedState(onDelete)
    val currentOnEdit by rememberUpdatedState(onEdit)
    val state = rememberSwipeToDismissBoxState(
        initialValue = SwipeToDismissBoxValue.Settled,
        positionalThreshold = SwipeToDismissBoxDefaults.positionalThreshold,
    )

    // settledValue only changes once the finger is lifted and the swipe passed the threshold.
    LaunchedEffect(state) {
        snapshotFlow { state.settledValue }.collect { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> {
                    currentOnDelete?.invoke()
                    if (!dismissOnDelete) state.reset()
                }
                SwipeToDismissBoxValue.StartToEnd -> {
                    currentOnEdit?.invoke()
                    state.reset()
                }
                SwipeToDismissBoxValue.Settled -> Unit
            }
        }
    }

    SwipeToDismissBox(
        modifier = modifier,
        state = state,
        enableDismissFromStartToEnd = onEdit != null,
        enableDismissFromEndToStart = onDelete != null,
        backgroundContent = {
            val direction = state.dismissDirection
            val isEdit = direction == SwipeToDismissBoxValue.StartToEnd
            val swiping = direction != SwipeToDismissBoxValue.Settled
            val progress = if (swiping) state.progress.coerceIn(0f, 1f) else 0f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(
                        when {
                            !swiping -> Color.Transparent
                            isEdit -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.errorContainer
                        }
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = if (isEdit) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                Icon(
                    modifier = Modifier.graphicsLayer {
                        alpha = progress
                        scaleX = 0.6f + 0.4f * progress
                        scaleY = 0.6f + 0.4f * progress
                    },
                    imageVector = ImageVector.vectorResource(
                        if (isEdit) editIcon else R.drawable.archive
                    ),
                    contentDescription = stringResource(if (isEdit) editLabel else deleteLabel),
                    tint = if (isEdit) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun SwipeActionBoxPreview() {
    AppTheme {
        SwipeActionBox(onDelete = {}, onEdit = {}, modifier = Modifier.padding(16.dp)) {
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) { Text("Topic") } }
        }
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SwipeActionBoxDarkPreview() {
    AppTheme(darkTheme = true) {
        SwipeActionBox(onDelete = {}, onEdit = {}, modifier = Modifier.padding(16.dp)) {
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) { Text("Topic") } }
        }
    }
}
