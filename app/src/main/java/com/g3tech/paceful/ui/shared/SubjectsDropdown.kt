package com.g3tech.paceful.ui.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.input.subject.SubjectToSelect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectsDropdown(
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    selectedSubject: SubjectToSelect?,
    subjects: List<SubjectToSelect>,
    onSubjectSelected: (SubjectToSelect?) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "${stringResource(R.string.subject)} (${stringResource(R.string.optional)})",
    selectedSubjectName: String? = selectedSubject?.name,
    enabled: Boolean = true,
) {
    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = isExpanded,
        onExpandedChange = onExpandedChange,
    ) {
        val hintText = selectedSubjectName
            ?: stringResource(R.string.no_subject_selected)

        OutlinedTextField(
            modifier = Modifier
                .menuAnchor(
                    ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                    enabled = enabled
                )
                .fillMaxWidth(),
            value = hintText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
        )

        ExposedDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            val nullOptionText =
                if (subjects.isEmpty()) stringResource(R.string.no_subjects_registered)
                else stringResource(R.string.no_subject)
            DropdownMenuItem(
                text = { Text(nullOptionText) },
                onClick = {
                    onSubjectSelected(null)
                    onExpandedChange(false)
                }
            )

            subjects.forEach { subject ->
                val contentColor = if (subject.isDueDateNear) MaterialTheme.colorScheme.error
                                   else MaterialTheme.colorScheme.onSurface
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = subject.name,
                                color = contentColor,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            if (subject.deadline != null) {
                                Text(
                                    text = subject.deadline,
                                    color = contentColor,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    },
                    onClick = {
                        onSubjectSelected(subject)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}
