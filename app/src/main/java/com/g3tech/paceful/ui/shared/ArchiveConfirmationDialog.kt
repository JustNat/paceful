package com.g3tech.paceful.ui.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.Color
import com.g3tech.paceful.R
import com.g3tech.paceful.ui.theme.AppTheme

data class ArchiveOption(
    val label: String,
    val destructive: Boolean,
    val onClick: () -> Unit,
)

/** Confirmation dialog with one or more [options] stacked above a cancel button. */
@Composable
fun ArchiveConfirmationDialog(
    title: String,
    message: String,
    options: List<ArchiveOption>,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
            ) {
                options.forEach { option ->
                    TextButton(onClick = option.onClick) {
                        Text(
                            text = option.label,
                            color = if (option.destructive) MaterialTheme.colorScheme.error else Color.Unspecified,
                        )
                    }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun DeleteConfirmationDialogPreview() {
    AppTheme {
        ArchiveConfirmationDialog(
            title = "Delete subject?",
            message = "\"Chemistry\" will be deleted.",
            options = listOf(
                ArchiveOption("Keep studies without subject", destructive = false) {},
                ArchiveOption("Delete subject and studies", destructive = true) {},
            ),
            onDismiss = {},
        )
    }
}
