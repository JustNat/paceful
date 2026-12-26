package com.g3tech.paceful.ui.study.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.ui.shared.OutlinedDatePicker
import com.g3tech.paceful.ui.theme.AppTheme
import java.time.LocalDate

@Composable
fun TopicDialog(
    onConfirm: (name: String, deadline: LocalDate?) -> Unit,
    onDismiss: () -> Unit,
    initialName: String = "",
    initialDeadline: LocalDate? = null,
    isEditing: Boolean = false,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var deadlineEpochDay by rememberSaveable { mutableStateOf(initialDeadline?.toEpochDay()) }
    val deadline = deadlineEpochDay?.let(LocalDate::ofEpochDay)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (isEditing) R.string.edit_topic else R.string.add_topic)) },
        text = {
            Column {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    label = { Text(stringResource(R.string.name)) },
                )
                Spacer(Modifier.height(8.dp))
                OutlinedDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    value = deadline,
                    label = "${stringResource(R.string.deadline)} (${stringResource(R.string.optional)})",
                    onSelectedDate = { deadlineEpochDay = it.toEpochDay() },
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name.trim(), deadline) },
            ) { Text(stringResource(if (isEditing) R.string.save else R.string.add_topic)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Preview
@Composable
private fun TopicDialogPreview() {
    AppTheme { TopicDialog(onConfirm = { _, _ -> }, onDismiss = {}) }
}
