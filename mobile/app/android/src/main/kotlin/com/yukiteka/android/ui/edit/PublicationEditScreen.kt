package com.yukiteka.android.ui.edit

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yukiteka.R
import com.yukiteka.android.ui.forField
import com.yukiteka.android.ui.labelResource
import com.yukiteka.android.ui.validationMessage
import com.yukiteka.shared.model.PublicationKind
import com.yukiteka.shared.model.PublicationType
import com.yukiteka.shared.model.ReadingStatus
import com.yukiteka.shared.model.UnitFormat
import com.yukiteka.shared.model.UnitType
import com.yukiteka.shared.validation.ValidationIssue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicationEditScreen(
    state: PublicationEditUiState,
    onFormChange: (PublicationForm) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val form = state.form
    val enabled = !state.isSaving && !state.isLoading && !state.loadFailed
    var showBulkAdd by remember { mutableStateOf(false) }
    var bulkCount by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (state.isNew) R.string.edit_title_new else R.string.edit_title_edit,
                        ),
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(stringResource(R.string.action_back))
                    }
                },
                actions = {
                    TextButton(onClick = onSave, enabled = enabled) {
                        Text(
                            text = stringResource(
                                if (state.isSaving) R.string.action_saving else R.string.action_save,
                            ),
                        )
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

                state.loadFailed -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.edit_load_error),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = onRetry) {
                        Text(stringResource(R.string.action_retry))
                    }
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FormTextField(
                        value = form.title,
                        onValueChange = { onFormChange(form.copy(title = it)) },
                        label = stringResource(R.string.edit_field_title),
                        issues = state.issues.forField("title"),
                        enabled = enabled,
                    )
                    FormTextField(
                        value = form.originalTitle,
                        onValueChange = { onFormChange(form.copy(originalTitle = it)) },
                        label = stringResource(R.string.edit_field_original_title),
                        issues = state.issues.forField("originalTitle"),
                        enabled = enabled,
                    )
                    FormTextField(
                        value = form.authors,
                        onValueChange = { onFormChange(form.copy(authors = it)) },
                        label = stringResource(R.string.edit_field_authors),
                        issues = state.issues.forField("authors"),
                        enabled = enabled,
                    )

                    SectionTitle(stringResource(R.string.edit_field_publication_date))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FormTextField(
                            value = form.year,
                            onValueChange = { onFormChange(form.copy(year = it)) },
                            label = stringResource(R.string.edit_field_year),
                            issues = state.issues.forField("publicationDate.year"),
                            enabled = enabled,
                            modifier = Modifier.weight(1.2f),
                            keyboardType = KeyboardType.Number,
                        )
                        FormTextField(
                            value = form.month,
                            onValueChange = { onFormChange(form.copy(month = it)) },
                            label = stringResource(R.string.edit_field_month),
                            issues = state.issues.forField("publicationDate.month"),
                            enabled = enabled,
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Number,
                        )
                        FormTextField(
                            value = form.day,
                            onValueChange = { onFormChange(form.copy(day = it)) },
                            label = stringResource(R.string.edit_field_day),
                            issues = state.issues.forField("publicationDate.day"),
                            enabled = enabled,
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Number,
                        )
                    }
                    DateIssues(issues = state.issues.forField("publicationDate"))

                    SectionTitle(stringResource(R.string.edit_field_type))
                    ChipRow {
                        PublicationType.entries.forEach { type ->
                            FilterChip(
                                selected = form.type == type,
                                onClick = { onFormChange(form.copy(type = type)) },
                                enabled = enabled,
                                label = { Text(stringResource(type.labelResource)) },
                            )
                        }
                    }

                    SectionTitle(stringResource(R.string.edit_field_kind))
                    ChipRow {
                        PublicationKind.entries.forEach { kind ->
                            FilterChip(
                                selected = form.kind == kind,
                                onClick = { onFormChange(form.withKind(kind)) },
                                enabled = enabled,
                                label = { Text(stringResource(kind.labelResource)) },
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.edit_kind_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (form.kind == PublicationKind.COLLECTION) {
                        FormTextField(
                            value = form.totalPublished,
                            onValueChange = { onFormChange(form.copy(totalPublished = it)) },
                            label = stringResource(R.string.edit_field_total_published),
                            issues = state.issues.forField("totalPublished"),
                            enabled = enabled,
                            keyboardType = KeyboardType.Number,
                        )
                    }

                    FormTextField(
                        value = form.publisher,
                        onValueChange = { onFormChange(form.copy(publisher = it)) },
                        label = stringResource(R.string.edit_field_publisher),
                        issues = state.issues.forField("publisher"),
                        enabled = enabled,
                    )
                    FormTextField(
                        value = form.volume,
                        onValueChange = { onFormChange(form.copy(volume = it)) },
                        label = stringResource(R.string.edit_field_volume),
                        issues = state.issues.forField("volume"),
                        enabled = enabled,
                    )
                    FormTextField(
                        value = form.language,
                        onValueChange = { onFormChange(form.copy(language = it)) },
                        label = stringResource(R.string.edit_field_language),
                        issues = state.issues.forField("language"),
                        enabled = enabled,
                    )
                    FormTextField(
                        value = form.isbn,
                        onValueChange = { onFormChange(form.copy(isbn = it)) },
                        label = stringResource(R.string.edit_field_isbn),
                        issues = state.issues.forField("isbn"),
                        enabled = enabled,
                    )
                    FormTextField(
                        value = form.issn,
                        onValueChange = { onFormChange(form.copy(issn = it)) },
                        label = stringResource(R.string.edit_field_issn),
                        issues = state.issues.forField("issn"),
                        enabled = enabled,
                    )
                    FormTextField(
                        value = form.pageCount,
                        onValueChange = { onFormChange(form.copy(pageCount = it)) },
                        label = stringResource(R.string.edit_field_page_count),
                        issues = state.issues.forField("pageCount"),
                        enabled = enabled,
                        keyboardType = KeyboardType.Number,
                    )
                    FormTextField(
                        value = form.description,
                        onValueChange = { onFormChange(form.copy(description = it)) },
                        label = stringResource(R.string.edit_field_description),
                        issues = state.issues.forField("description"),
                        enabled = enabled,
                        singleLine = false,
                    )
                    FormTextField(
                        value = form.notes,
                        onValueChange = { onFormChange(form.copy(notes = it)) },
                        label = stringResource(R.string.edit_field_notes),
                        issues = state.issues.forField("notes"),
                        enabled = enabled,
                        singleLine = false,
                    )
                    FormTextField(
                        value = form.coverUrl,
                        onValueChange = { onFormChange(form.copy(coverUrl = it)) },
                        label = stringResource(R.string.edit_field_cover_url),
                        issues = state.issues.forField("cover"),
                        enabled = enabled,
                    )
                    if (state.hasCover) {
                        FilterChip(
                            selected = form.removeCover,
                            onClick = { onFormChange(form.copy(removeCover = !form.removeCover)) },
                            enabled = enabled,
                            label = { Text(stringResource(R.string.edit_field_remove_cover)) },
                        )
                    }

                    if (form.kind == PublicationKind.COLLECTION) {
                        SectionTitle(stringResource(R.string.edit_collection_status))
                        Text(
                            text = stringResource(R.string.edit_collection_status_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ChipRow {
                            ReadingStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = form.units.isNotEmpty() &&
                                        form.units.all { it.status == status },
                                    onClick = {
                                        onFormChange(
                                            form.copy(
                                                status = status,
                                                units = form.units.map { it.copy(status = status) },
                                            ),
                                        )
                                    },
                                    enabled = enabled,
                                    label = { Text(stringResource(status.labelResource)) },
                                )
                            }
                        }

                        SectionTitle(stringResource(R.string.edit_units))
                        Text(
                            text = stringResource(R.string.edit_units_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        form.units.withIndex()
                            .sortedWith(compareBy(unitFormOrder) { it.value })
                            .forEach { (index, unit) ->
                                UnitEditor(
                                    index = index,
                                    unit = unit,
                                    issues = state.issues,
                                    enabled = enabled,
                                    onChange = { changed ->
                                        onFormChange(
                                            form.copy(
                                                units = form.units.toMutableList().apply {
                                                    this[index] = changed
                                                },
                                            ),
                                        )
                                    },
                                    onRemove = {
                                        onFormChange(
                                            form.copy(
                                                units = form.units.filterIndexed { at, _ -> at != index },
                                            ),
                                        )
                                    },
                                )
                            }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TextButton(
                                onClick = {
                                    onFormChange(
                                        form.copy(
                                            units = form.units + UnitForm(label = nextMainLabel(form.units)),
                                        ),
                                    )
                                },
                                enabled = enabled,
                            ) {
                                Text(stringResource(R.string.edit_add_unit))
                            }
                            TextButton(
                                onClick = {
                                    bulkCount = ""
                                    showBulkAdd = true
                                },
                                enabled = enabled,
                            ) {
                                Text(stringResource(R.string.edit_add_multiple_units))
                            }
                        }
                    } else {
                        SectionTitle(stringResource(R.string.edit_field_status))
                        ChipRow {
                            ReadingStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = form.status == status,
                                    onClick = { onFormChange(form.copy(status = status)) },
                                    enabled = enabled,
                                    label = { Text(stringResource(status.labelResource)) },
                                )
                            }
                        }

                        if (state.collections.isNotEmpty()) {
                            SectionTitle(stringResource(R.string.edit_collection_parent))
                            Text(
                                text = stringResource(R.string.edit_collection_parent_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            ChipRow {
                                FilterChip(
                                    selected = form.collectionId == null,
                                    onClick = { onFormChange(form.copy(collectionId = null)) },
                                    enabled = enabled,
                                    label = { Text(stringResource(R.string.edit_collection_none)) },
                                )
                                state.collections.forEach { collection ->
                                    FilterChip(
                                        selected = form.collectionId == collection.id,
                                        onClick = {
                                            onFormChange(form.copy(collectionId = collection.id))
                                        },
                                        enabled = enabled,
                                        label = {
                                            Text(
                                                text = collection.title,
                                                maxLines = 1,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }

                    SectionTitle(stringResource(R.string.edit_field_rating))
                    ChipRow {
                        FilterChip(
                            selected = form.rating == null,
                            onClick = { onFormChange(form.copy(rating = null)) },
                            enabled = enabled,
                            label = { Text(stringResource(R.string.rating_none)) },
                        )
                        (1..5).forEach { value ->
                            FilterChip(
                                selected = form.rating == value,
                                onClick = { onFormChange(form.copy(rating = value)) },
                                enabled = enabled,
                                label = { Text(value.toString()) },
                            )
                        }
                    }

                    FormTextField(
                        value = form.tags,
                        onValueChange = { onFormChange(form.copy(tags = it)) },
                        label = stringResource(R.string.edit_field_tags),
                        issues = state.issues.forField("tags"),
                        enabled = enabled,
                    )

                    if (state.hasCustomFields) {
                        Text(
                            text = stringResource(R.string.edit_field_custom_fields_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (state.saveFailed) {
                        Text(
                            text = stringResource(R.string.edit_save_error),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onSave,
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(
                                if (state.isSaving) R.string.action_saving else R.string.action_save,
                            ),
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showBulkAdd) {
        val count = bulkCount.trim().toIntOrNull()
        val validCount = count != null && count in 1..MAX_BULK_UNITS
        AlertDialog(
            onDismissRequest = { showBulkAdd = false },
            title = { Text(stringResource(R.string.edit_bulk_add_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(
                            R.string.edit_bulk_add_message,
                            nextMainLabel(form.units),
                        ),
                    )
                    OutlinedTextField(
                        value = bulkCount,
                        onValueChange = { value -> bulkCount = value.filter(Char::isDigit) },
                        modifier = Modifier.testTag(BULK_ADD_COUNT_TAG),
                        label = { Text(stringResource(R.string.edit_bulk_add_count)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    Text(
                        text = stringResource(R.string.edit_bulk_add_hint, MAX_BULK_UNITS),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (count != null && count in 1..MAX_BULK_UNITS) {
                            onFormChange(form.copy(units = addMainUnits(form.units, count)))
                            showBulkAdd = false
                            bulkCount = ""
                        }
                    },
                    enabled = enabled && validCount,
                ) {
                    Text(stringResource(R.string.edit_bulk_add_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkAdd = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

private const val MAX_BULK_UNITS = 500
private const val BULK_ADD_COUNT_TAG = "bulk-add-count"

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    issues: List<ValidationIssue>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val message = validationMessage(issues)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        isError = message != null,
        supportingText = if (message != null) {
            { Text(message) }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = if (singleLine) ImeAction.Next else ImeAction.Default,
        ),
    )
}

@Composable
private fun DateIssues(issues: List<ValidationIssue>) {
    val message = validationMessage(issues) ?: return
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content()
    }
}

@Composable
private fun UnitEditor(
    index: Int,
    unit: UnitForm,
    issues: List<ValidationIssue>,
    enabled: Boolean,
    onChange: (UnitForm) -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.edit_unit_number, unit.label),
                    style = MaterialTheme.typography.titleSmall,
                )
                TextButton(onClick = onRemove, enabled = enabled) {
                    Text(stringResource(R.string.action_remove))
                }
            }
            FormTextField(
                value = unit.label,
                onValueChange = { onChange(unit.copy(label = it)) },
                label = stringResource(R.string.edit_unit_label),
                issues = issues.forField("units[$index].label"),
                enabled = enabled,
            )
            ChipRow {
                UnitType.entries.forEach { type ->
                    FilterChip(
                        selected = unit.type == type,
                        onClick = { onChange(unit.copy(type = type)) },
                        enabled = enabled,
                        label = { Text(stringResource(type.labelResource)) },
                    )
                }
                FilterChip(
                    selected = unit.owned,
                    onClick = {
                        onChange(
                            unit.copy(
                                owned = !unit.owned,
                                formats = if (unit.owned) emptySet() else setOf(UnitFormat.PHYSICAL),
                            ),
                        )
                    },
                    enabled = enabled,
                    label = {
                        Text(
                            stringResource(
                                if (unit.owned) R.string.edit_unit_owned else R.string.edit_unit_missing,
                            ),
                        )
                    },
                )
            }
            if (unit.owned) {
                ChipRow {
                    UnitFormat.entries.forEach { format ->
                        FilterChip(
                            selected = format in unit.formats,
                            onClick = {
                                onChange(
                                    unit.copy(
                                        formats = if (format in unit.formats) {
                                            unit.formats - format
                                        } else {
                                            unit.formats + format
                                        },
                                    ),
                                )
                            },
                            enabled = enabled,
                            label = { Text(stringResource(format.labelResource)) },
                        )
                    }
                }
            }
            ChipRow {
                ReadingStatus.entries.forEach { status ->
                    FilterChip(
                        selected = unit.status == status,
                        onClick = { onChange(unit.copy(status = status)) },
                        enabled = enabled,
                        label = { Text(stringResource(status.labelResource)) },
                    )
                }
            }
            issues.forField("units[$index].formats").let { formatIssues ->
                validationMessage(formatIssues)?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            HorizontalDivider()
        }
    }
}

private fun PublicationForm.withKind(kind: PublicationKind): PublicationForm = when (kind) {
    PublicationKind.SINGLE -> copy(kind = kind, totalPublished = "", units = emptyList())
    PublicationKind.COLLECTION -> copy(
        kind = kind,
        collectionId = null,
        units = if (units.isEmpty()) listOf(UnitForm(label = "1")) else units,
    )
}
