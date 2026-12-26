package com.g3tech.paceful.ui.subject.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.ui.shared.OutlinedDatePicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectsFilterSheet(
    state: SubjectsState,
    sheetState: SheetState,
    onEvent: (SubjectsEvent) -> Unit,
    onDismiss: () -> Unit,
) {
    var draftSearchQuery by rememberSaveable { mutableStateOf(state.searchQueryFilter) }
    var draftStartDate by rememberSaveable { mutableStateOf(state.startDateFilter) }
    var draftEndDate by rememberSaveable { mutableStateOf(state.endDateFilter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.filters),
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = draftSearchQuery,
                onValueChange = { draftSearchQuery = it },
                label = { Text(stringResource(R.string.search)) },
                singleLine = true,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.date_range),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    value = draftStartDate,
                    label = stringResource(R.string.start_date),
                    allowAnyDate = true,
                    onSelectedDate = { draftStartDate = it },
                )
                OutlinedDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    value = draftEndDate,
                    label = stringResource(R.string.end_date),
                    allowAnyDate = true,
                    onSelectedDate = { draftEndDate = it },
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        draftSearchQuery = ""
                        draftStartDate = null
                        draftEndDate = null
                    },
                ) {
                    Text(stringResource(R.string.reset))
                }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onEvent(
                            SubjectsEvent.ApplyFilters(
                                searchQuery = draftSearchQuery,
                                startDate = draftStartDate,
                                endDate = draftEndDate,
                            )
                        )
                    },
                ) {
                    Text(stringResource(R.string.apply_filters))
                }
            }
        }
    }
}
