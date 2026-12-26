package com.g3tech.paceful.ui.archived

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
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
import com.g3tech.paceful.domain.model.UnarchiveSubjectAction
import com.g3tech.paceful.ui.shared.ArchiveConfirmationDialog
import com.g3tech.paceful.ui.shared.ArchiveOption
import com.g3tech.paceful.ui.shared.DetailTopAppBar
import com.g3tech.paceful.ui.shared.SearchBar
import com.g3tech.paceful.ui.shared.SwipeActionBox
import com.g3tech.paceful.ui.study.studies.components.StudyListCard

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ArchivedStudiesScreen(
    state: ArchivedStudiesState,
    onEvent: (ArchivedStudiesEvent) -> Unit,
) {
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val failedMessage = stringResource(R.string.unarchive_failed)
    LaunchedEffect(state.unarchiveFailed) {
        if (state.unarchiveFailed) {
            snackbarHostState.showSnackbar(message = failedMessage)
            onEvent(ArchivedStudiesEvent.UnarchiveFailedMessageShown)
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

    // Returning from the detail screen (which may have unarchived the study) re-enters composition.
    LaunchedEffect(Unit) { onEvent(ArchivedStudiesEvent.Refresh) }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) onEvent(ArchivedStudiesEvent.LoadMore)
    }

    state.studyPendingSubjectChoice?.let { pending ->
        ArchiveConfirmationDialog(
            title = stringResource(R.string.unarchive_subject_title),
            message = stringResource(R.string.unarchive_subject_message, pending.study.name),
            options = listOf(
                ArchiveOption(stringResource(R.string.unarchive_remove_link), destructive = false) {
                    onEvent(ArchivedStudiesEvent.ConfirmUnarchive(UnarchiveSubjectAction.DETACH))
                },
                ArchiveOption(stringResource(R.string.unarchive_subject_also), destructive = false) {
                    onEvent(ArchivedStudiesEvent.ConfirmUnarchive(UnarchiveSubjectAction.UNARCHIVE_SUBJECT))
                },
            ),
            onDismiss = { onEvent(ArchivedStudiesEvent.DismissSubjectChoice) },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DetailTopAppBar(
                title = stringResource(R.string.archived_studies),
                onBack = { onEvent(ArchivedStudiesEvent.GoBack) },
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
                    onQueryChange = { onEvent(ArchivedStudiesEvent.SearchQueryChanged(it)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }

            if (state.studies.isEmpty() && !state.isLoading) {
                item {
                    ArchivedEmptyState(
                        message = stringResource(
                            if (state.searchQuery.isBlank()) R.string.no_archived_studies
                            else R.string.no_studies_in_section
                        ),
                        modifier = Modifier
                            .fillParentMaxHeight(0.6f)
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                    )
                }
            } else {
                items(items = state.studies, key = { it.study.id }) { summary ->
                    SwipeActionBox(
                        onDelete = null,
                        onEdit = { onEvent(ArchivedStudiesEvent.UnarchiveClick(summary)) },
                        editIcon = R.drawable.unarchive,
                        editLabel = R.string.unarchive,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        StudyListCard(
                            studySummary = summary,
                            onClick = { onEvent(ArchivedStudiesEvent.StudyClick(summary.study.id)) },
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
