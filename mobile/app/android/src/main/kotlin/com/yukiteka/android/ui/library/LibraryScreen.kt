package com.yukiteka.android.ui.library

import android.content.ClipData
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yukiteka.R
import com.yukiteka.android.ui.formatPartialDate
import com.yukiteka.android.ui.labelResource
import com.yukiteka.android.ui.ratingLabel
import com.yukiteka.shared.model.CollectionProgress
import com.yukiteka.shared.model.Publication
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.query.PublicationSort
import com.yukiteka.shared.sync.ConflictReason
import com.yukiteka.shared.sync.PublicationConflict

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    state: LibraryUiState,
    modifier: Modifier = Modifier,
    onSearchChange: (String) -> Unit,
    onToggleType: (PublicationType) -> Unit,
    onToggleStatus: (ReadingStatus) -> Unit,
    onSortChange: (PublicationSort) -> Unit,
    onClearFilters: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onRetry: () -> Unit,
    onSync: () -> Unit = {},
    onClearSyncStatus: () -> Unit = {},
    onDriveSync: () -> Unit = {},
    onClearDriveSyncStatus: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.library_title)) },
                actions = {
                    if (state.canSyncDrive) {
                        TextButton(onClick = onDriveSync, enabled = !state.isDriveSyncing) {
                            Text(
                                stringResource(
                                    if (state.isDriveSyncing) R.string.action_sync_drive_connecting else R.string.action_sync_drive,
                                ),
                            )
                        }
                    }
                    if (state.canSync) {
                        TextButton(onClick = onSync, enabled = !state.isSyncing) {
                            Text(
                                stringResource(
                                    if (state.isSyncing) R.string.action_syncing else R.string.action_sync,
                                ),
                            )
                        }
                    }
                    SortMenu(current = state.query.sort, onSortChange = onSortChange)
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAdd) {
                Text(stringResource(R.string.action_add))
            }
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize(),
        ) {
            OutlinedTextField(
                value = state.query.search,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                label = { Text(stringResource(R.string.library_search_label)) },
                placeholder = { Text(stringResource(R.string.library_search_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                trailingIcon = {
                    if (state.query.search.isNotEmpty()) {
                        TextButton(onClick = { onSearchChange("") }) {
                            Text(stringResource(R.string.action_clear))
                        }
                    }
                },
            )

            state.driveSyncStatus?.let { status ->
                SyncStatusBanner(
                    status = status,
                    successMessage = stringResource(R.string.library_drive_sync_success, status.conflicts),
                    onClear = onClearDriveSyncStatus,
                )
            }

            state.syncStatus?.let { status ->
                SyncStatusBanner(
                    status = status,
                    successMessage = stringResource(R.string.library_sync_success, status.conflicts),
                    onClear = onClearSyncStatus,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MultiSelectMenu(
                    label = stringResource(R.string.library_filter_type),
                    options = PublicationType.entries.map { it to filterLabel(it) },
                    selected = state.query.types,
                    onToggle = onToggleType,
                )
                MultiSelectMenu(
                    label = stringResource(R.string.library_filter_status),
                    options = ReadingStatus.entries.map { it to filterLabel(it) },
                    selected = state.query.statuses,
                    onToggle = onToggleStatus,
                )
                if (state.hasActiveFilters) {
                    TextButton(onClick = onClearFilters) {
                        Text(stringResource(R.string.action_clear_filters))
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.isLoading && state.publications.isEmpty() -> LoadingState()
                    state.hasError -> MessageState(
                        title = stringResource(R.string.library_error),
                        message = null,
                        actionLabel = stringResource(R.string.action_retry),
                        onAction = onRetry,
                    )

                    state.publications.isEmpty() && state.hasActiveFilters -> MessageState(
                        title = stringResource(R.string.library_no_results_title),
                        message = stringResource(R.string.library_no_results_message),
                        actionLabel = stringResource(R.string.action_clear_filters),
                        onAction = onClearFilters,
                    )

                    state.publications.isEmpty() -> MessageState(
                        title = stringResource(R.string.library_empty_title),
                        message = stringResource(R.string.library_empty_message),
                        actionLabel = stringResource(R.string.action_add),
                        onAction = onAdd,
                    )

                    else -> PublicationList(
                        state = state,
                        onOpen = onOpen,
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncStatusBanner(
    status: SyncStatusMessage,
    successMessage: String,
    onClear: () -> Unit,
) {
    var conflictsExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val clipboardLabel = stringResource(R.string.app_name)
    val message = if (status.success) {
        successMessage
    } else {
        stringResource(failureMessage(status.failure))
    }
    val detail = status.detail.takeIf { !status.success && !it.isNullOrBlank() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (status.success) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                    if (detail != null) {
                        SelectionContainer {
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Column {
                    TextButton(onClick = onClear) {
                        Text(stringResource(R.string.action_clear))
                    }
                    if (detail != null) {
                        TextButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText(clipboardLabel, detail))
                            },
                        ) {
                            Text(stringResource(R.string.action_copy_error_detail))
                        }
                    }
                }
            }
            if (status.conflictDetails.isNotEmpty()) {
                TextButton(onClick = { conflictsExpanded = !conflictsExpanded }) {
                    Text(
                        stringResource(
                            if (conflictsExpanded) R.string.sync_conflicts_hide else R.string.sync_conflicts_show,
                            status.conflictDetails.size,
                        ),
                    )
                }
                if (conflictsExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        status.conflictDetails.forEach { conflict ->
                            Text(
                                text = stringResource(
                                    R.string.sync_conflict_item,
                                    conflict.keptTitle,
                                    conflict.conflictCopyTitle,
                                    stringResource(conflictReasonLabel(conflict.reason)),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun failureMessage(failure: SyncFailure): Int = when (failure) {
    SyncFailure.AUTHORIZATION -> R.string.sync_failure_authorization
    SyncFailure.REMOTE_CONFLICT -> R.string.sync_failure_remote_conflict
    SyncFailure.NETWORK -> R.string.sync_failure_network
    SyncFailure.INVALID_DATA -> R.string.sync_failure_invalid_data
    SyncFailure.UNKNOWN -> R.string.sync_failure_unknown
    SyncFailure.NONE -> R.string.library_sync_error
}

private fun conflictReasonLabel(reason: ConflictReason): Int = when (reason) {
    ConflictReason.BOTH_MODIFIED -> R.string.sync_conflict_reason_both_modified
    ConflictReason.LOCAL_MODIFIED_REMOTE_DELETED -> R.string.sync_conflict_reason_local_modified_remote_deleted
    ConflictReason.LOCAL_DELETED_REMOTE_MODIFIED -> R.string.sync_conflict_reason_local_deleted_remote_modified
    ConflictReason.NO_COMMON_BASE -> R.string.sync_conflict_reason_no_common_base
}

@Composable
private fun PublicationList(
    state: LibraryUiState,
    onOpen: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp,
            top = 8.dp,
            end = 16.dp,
            bottom = 96.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = pluralStringResource(
                    R.plurals.library_count,
                    state.publications.size,
                    state.publications.size,
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        items(state.publications, key = { it.id }) { publication ->
            PublicationCard(publication = publication, onOpen = onOpen)
        }
    }
}

@Composable
private fun PublicationCard(
    publication: Publication,
    onOpen: (String) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen(publication.id) },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = publication.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (publication.authors.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = publication.authors.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(publication.type.labelResource),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (publication.kind == PublicationKind.COLLECTION) {
                    Text(
                        text = stringResource(R.string.library_kind_collection),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else if (publication.collectionId != null) {
                    Text(
                        text = stringResource(R.string.library_kind_special),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = stringResource(publication.status.labelResource),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                publication.publicationDate?.let { date ->
                    Text(
                        text = formatPartialDate(date),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (publication.rating != null) {
                    Text(
                        text = ratingLabel(publication.rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            CollectionProgress.from(publication)?.let { progress ->
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.library_collection_progress,
                        progress.ownedMainUnitCount,
                        progress.totalPublished ?: progress.mainUnitCount,
                        progress.missingCount,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun MessageState(
    title: String,
    message: String?,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        if (message != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onAction) {
            Text(actionLabel)
        }
    }
}

@Composable
private fun <T> MultiSelectMenu(
    label: String,
    options: List<Pair<T, String>>,
    selected: Set<T>,
    onToggle: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) {
            Text(if (selected.isEmpty()) label else "$label (${selected.size})")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = { onToggle(value) },
                    trailingIcon = {
                        if (value in selected) {
                            Text("✓")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SortMenu(
    current: PublicationSort,
    onSortChange: (PublicationSort) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) {
            Text(stringResource(R.string.library_filter_sort))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            PublicationSort.entries.forEach { sort ->
                DropdownMenuItem(
                    text = { Text(stringResource(sort.labelResource)) },
                    onClick = {
                        onSortChange(sort)
                        expanded = false
                    },
                    trailingIcon = {
                        if (sort == current) {
                            Text("✓")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun filterLabel(value: Any): String = when (value) {
    is PublicationType -> stringResource(value.labelResource)
    is ReadingStatus -> stringResource(value.labelResource)
    else -> value.toString()
}
