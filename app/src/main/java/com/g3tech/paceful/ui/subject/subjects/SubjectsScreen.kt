package com.g3tech.paceful.ui.subject.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import com.g3tech.paceful.domain.model.SubjectSummary
import com.g3tech.paceful.ui.shared.SearchBar
import com.g3tech.paceful.ui.shared.SwipeActionBox
import com.g3tech.paceful.ui.subject.detail.components.ArchiveSubjectDialog
import com.g3tech.paceful.ui.subject.subjects.components.NoSubjectsContent
import com.g3tech.paceful.ui.subject.subjects.components.SubjectCard
import com.g3tech.paceful.ui.subject.subjects.components.TakeABreakCard
import com.g3tech.paceful.ui.theme.AppTheme
import com.g3tech.paceful.ui.utils.isInCurrentWeek
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SubjectsScreen(
    state: SubjectsState,
    onEvent: (SubjectsEvent) -> Unit,
) {
    val listState = rememberLazyListState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState = remember { SnackbarHostState() }
    val archiveFailedMessage = stringResource(R.string.subject_save_failed)
    LaunchedEffect(state.archiveFailed) {
        if (state.archiveFailed) {
            snackbarHostState.showSnackbar(message = archiveFailedMessage)
            onEvent(SubjectsEvent.ArchiveFailedMessageShown)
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

    // Returning from the detail screen re-enters composition: reload since cards may have changed.
    LaunchedEffect(Unit) { onEvent(SubjectsEvent.Refresh) }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) onEvent(SubjectsEvent.LoadMore)
    }

    if (state.isFilterSheetVisible) {
        SubjectsFilterSheet(
            state = state,
            sheetState = sheetState,
            onEvent = onEvent,
            onDismiss = { onEvent(SubjectsEvent.ToggleFilterSheet) },
        )
    }

    state.subjectPendingArchive?.let { pending ->
        ArchiveSubjectDialog(
            subject = pending,
            onConfirm = { keepStudies -> onEvent(SubjectsEvent.ConfirmArchive(keepStudies)) },
            onDismiss = { onEvent(SubjectsEvent.DismissArchive) },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.subjects)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                ),
                windowInsets = WindowInsets(0, 0, 0, 0),
                actions = {
                    IconButton(onClick = { onEvent(SubjectsEvent.ToggleFilterSheet) }) {
                        BadgedBox(badge = { if (state.hasActiveFilters) Badge() }) {
                            Icon(
                                imageVector = ImageVector.vectorResource(R.drawable.tune_24),
                                contentDescription = stringResource(R.string.filters),
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEvent(SubjectsEvent.NewSubjectClick) },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.add_24),
                    contentDescription = stringResource(R.string.new_subject),
                )
            }
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 88.dp),
        ) {
            item {
                if (state.isLoading) {
                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.your_subjects),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (state.dueThisWeek == 0) {
                            stringResource(R.string.subjects_due_this_week_none)
                        } else {
                            pluralStringResource(
                                R.plurals.subjects_due_this_week,
                                state.dueThisWeek,
                                state.dueThisWeek,
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                SearchBar(
                    query = state.searchQueryFilter,
                    onQueryChange = { onEvent(SubjectsEvent.SearchQueryChanged(it)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }

            if (state.subjects.isEmpty() && !state.isLoading) {
                item {
                    NoSubjectsContent(
                        hasActiveFilter = state.hasActiveFilters,
                        onAddSubject = { onEvent(SubjectsEvent.NewSubjectClick) },
                        modifier = Modifier
                            .fillParentMaxHeight(0.6f)
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                    )
                }
            } else {
                itemsIndexed(
                    items = state.subjects,
                    key = { _, subject -> subject.id },
                ) { index, subject ->
                    SwipeActionBox(
                        onDelete = { onEvent(SubjectsEvent.ArchiveSubjectClick(subject)) },
                        onEdit = { onEvent(SubjectsEvent.SubjectClick(subject.id)) },
                        dismissOnDelete = false,
                        deleteLabel = R.string.archive,
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        SubjectCard(
                            summary = subject,
                            featured = index == 0 && isInCurrentWeek(subject.deadline),
                            onClick = { onEvent(SubjectsEvent.SubjectClick(subject.id)) },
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

                if (!state.hasMore && state.subjects.isNotEmpty()) {
                    item {
                        TakeABreakCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SubjectsScreenPreview() {
    val base = SubjectSummary(
        id = 1, name = "Organic Chemistry", description = "Prof. Almeida · Room 204",
        deadline = LocalDate.now().plusDays(10), totalStudies = 5, doneStudies = 2,
        pendingStudies = 3, topicsCount = 12, nextStudyDeadline = LocalDate.now().plusDays(2),
    )
    AppTheme {
        SubjectsScreen(
            state = SubjectsState(
                subjects = listOf(
                    base,
                    base.copy(id = 2, name = "Calculus II", totalStudies = 0, doneStudies = 0, pendingStudies = 0, topicsCount = 0, nextStudyDeadline = null),
                ),
                dueThisWeek = 3,
                hasMore = false,
            ),
            onEvent = {},
        )
    }
}
