package com.g3tech.paceful.ui.archived

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.ui.shared.DetailTopAppBar
import com.g3tech.paceful.ui.shared.SearchBar
import com.g3tech.paceful.ui.shared.SwipeActionBox
import com.g3tech.paceful.ui.subject.subjects.components.SubjectCard

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ArchivedSubjectsScreen(
    state: ArchivedSubjectsState,
    onEvent: (ArchivedSubjectsEvent) -> Unit,
) {
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val failedMessage = stringResource(R.string.unarchive_failed)
    LaunchedEffect(state.unarchiveFailed) {
        if (state.unarchiveFailed) {
            snackbarHostState.showSnackbar(message = failedMessage)
            onEvent(ArchivedSubjectsEvent.UnarchiveFailedMessageShown)
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val total = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            total > 1 && lastVisible >= (total * 0.8f).toInt()
        }
    }

    // Returning from the detail screen (which may have unarchived the subject) re-enters composition.
    LaunchedEffect(Unit) { onEvent(ArchivedSubjectsEvent.Refresh) }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) onEvent(ArchivedSubjectsEvent.LoadMore)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DetailTopAppBar(
                title = stringResource(R.string.archived_subjects),
                onBack = { onEvent(ArchivedSubjectsEvent.GoBack) },
                onDelete = null,
                deleteContentDescription = "",
            )
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item {
                if (state.isLoading) {
                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                SearchBar(
                    query = state.searchQuery,
                    onQueryChange = { onEvent(ArchivedSubjectsEvent.SearchQueryChanged(it)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }

            if (state.subjects.isEmpty() && !state.isLoading) {
                item {
                    ArchivedEmptyState(
                        message = stringResource(
                            if (state.searchQuery.isBlank()) R.string.no_archived_subjects
                            else R.string.no_subjects_in_filter
                        ),
                        modifier = Modifier
                            .fillParentMaxHeight(0.6f)
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                    )
                }
            } else {
                items(items = state.subjects, key = { it.id }) { subject ->
                    SwipeActionBox(
                        onDelete = null,
                        onEdit = { onEvent(ArchivedSubjectsEvent.UnarchiveClick(subject)) },
                        editIcon = R.drawable.unarchive,
                        editLabel = R.string.unarchive,
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        SubjectCard(
                            summary = subject,
                            featured = false,
                            onClick = { onEvent(ArchivedSubjectsEvent.SubjectClick(subject.id)) },
                        )
                    }
                }

                if (state.isLoadingMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}
