package com.yukiteka.android.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yukiteka.R
import com.yukiteka.android.ui.formatInstant
import com.yukiteka.android.ui.formatPartialDate
import com.yukiteka.android.ui.labelResource
import com.yukiteka.android.ui.ratingLabel
import com.yukiteka.shared.model.Publication

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicationDetailScreen(
    state: DetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val publication = state.publication
    val snackbarHostState = remember { SnackbarHostState() }
    val deleteFailedMessage = stringResource(R.string.detail_delete_failed)

    LaunchedEffect(state.deleteFailed) {
        if (state.deleteFailed) {
            snackbarHostState.showSnackbar(deleteFailedMessage)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(stringResource(R.string.action_back))
                    }
                },
                actions = {
                    TextButton(
                        onClick = onEdit,
                        enabled = publication != null && publication.deletedAt == null,
                    ) {
                        Text(stringResource(R.string.action_edit))
                    }
                    TextButton(
                        onClick = { showDeleteDialog = true },
                        enabled = publication != null &&
                            publication.deletedAt == null &&
                            !state.isDeleting,
                    ) {
                        Text(stringResource(R.string.action_delete))
                    }
                },
            )
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize(),
        ) {
            when {
                state.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }

                state.hasError -> CenteredMessage(
                    title = stringResource(R.string.detail_error),
                    actionLabel = stringResource(R.string.action_retry),
                    onAction = onRetry,
                )

                publication == null -> CenteredMessage(
                    title = stringResource(R.string.detail_not_found),
                )

                else -> PublicationDetails(publication = publication)
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.detail_delete_title)) },
            text = { Text(stringResource(R.string.detail_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    },
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun PublicationDetails(publication: Publication) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = publication.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            if (publication.originalTitle != null) {
                Text(
                    text = publication.originalTitle.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            DetailField(
                label = stringResource(R.string.detail_authors),
                value = publication.authors.joinToString(", ").ifBlank { null },
            )
        }
        item {
            DetailField(
                label = stringResource(R.string.detail_type),
                value = stringResource(publication.type.labelResource),
            )
        }
        item {
            DetailField(
                label = stringResource(R.string.detail_status),
                value = stringResource(publication.status.labelResource),
            )
        }
        item {
            DetailField(
                label = stringResource(R.string.detail_rating),
                value = ratingLabel(publication.rating),
            )
        }
        publication.publicationDate?.let { date ->
            item {
                DetailField(
                    label = stringResource(R.string.detail_publication_date),
                    value = formatPartialDate(date),
                )
            }
        }
        item {
            DetailField(
                label = stringResource(R.string.detail_publisher),
                value = publication.publisher,
            )
        }
        item {
            DetailField(
                label = stringResource(R.string.detail_volume),
                value = publication.volume,
            )
        }
        item {
            DetailField(
                label = stringResource(R.string.detail_language),
                value = publication.language,
            )
        }
        item {
            DetailField(
                label = stringResource(R.string.detail_isbn),
                value = publication.isbn,
            )
        }
        item {
            DetailField(
                label = stringResource(R.string.detail_issn),
                value = publication.issn,
            )
        }
        item {
            DetailField(
                label = stringResource(R.string.detail_pages),
                value = publication.pageCount?.toString(),
            )
        }

        section(R.string.detail_section_bibliographic) {
            item {
                DetailField(
                    label = stringResource(R.string.detail_description),
                    value = publication.description,
                )
            }
        }

        section(R.string.detail_section_personal) {
            if (publication.tags.isNotEmpty()) {
                item {
                    DetailField(
                        label = stringResource(R.string.detail_tags),
                        value = publication.tags.joinToString(" · "),
                    )
                }
            }
            item {
                DetailField(
                    label = stringResource(R.string.detail_notes),
                    value = publication.notes,
                )
            }
            if (publication.customFields.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.detail_custom_fields),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                publication.customFields.forEach { (key, value) ->
                    item(key = "custom-$key") {
                        DetailField(label = key, value = value)
                    }
                }
            }
        }

        section(R.string.detail_section_metadata) {
            item {
                DetailField(
                    label = stringResource(R.string.detail_created),
                    value = formatInstant(publication.createdAt),
                )
            }
            item {
                DetailField(
                    label = stringResource(R.string.detail_updated),
                    value = formatInstant(publication.updatedAt),
                )
            }
            item {
                DetailField(
                    label = stringResource(R.string.detail_revision),
                    value = publication.revision.toString(),
                )
            }
            publication.deletedAt?.let { deletedAt ->
                item {
                    DetailField(
                        label = stringResource(R.string.detail_deleted),
                        value = formatInstant(deletedAt),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailField(label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun CenteredMessage(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.section(
    title: Int,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {
    item {
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
    content()
}
