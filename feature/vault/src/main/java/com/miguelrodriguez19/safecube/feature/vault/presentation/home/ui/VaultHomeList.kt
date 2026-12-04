package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import android.content.res.Configuration
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftType
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftSyncStatus
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultItemSummaryUiModel
import java.time.Instant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.miguelrodriguez19.safecube.core.ui.component.feedback.banner.SafeCubeBanner
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeBannerVariant
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeEmptyState
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeProgress
import com.miguelrodriguez19.safecube.core.ui.component.input.SafeCubeSearchBar
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemType
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeContentState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeUiState
import java.util.UUID
import com.miguelrodriguez19.safecube.core.ui.R as UiR
import com.miguelrodriguez19.safecube.feature.vault.R as VaultR

private val VaultHomeListMaxWidth = 640.dp

@Preview(name = "List · Content · EN light", locale = "en", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Lista · Con datos · ES oscuro", locale = "es", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VaultHomeListWithDataPreview() {
    val items = (1..3).map { index ->
        VaultItemSummaryUiModel(
            logicalItemId = UUID(0L, index.toLong()),
            displayHint = "example-$index.test",
            itemType = if (index == 2) SecureItemType.NOTE else SecureItemType.PASSWORD,
            updatedAt = Instant.parse("2025-01-01T00:00:00Z"),
            hasDraft = index > 1,
            draftType = if (index > 1) SecureItemDraftType.UPDATE else null,
            draftSyncStatus = when (index) {
                2 -> SecureItemDraftSyncStatus.READY_TO_SYNC
                3 -> SecureItemDraftSyncStatus.CONFLICT
                else -> null
            },
            lastDraftError = null,
        )
    }
    VaultHomeListPreview(VaultHomeUiState(items = items, contentState = VaultHomeContentState.Content))
}

@Preview(name = "List · Empty · EN light", locale = "en", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Lista · Sin datos · ES oscuro", locale = "es", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VaultHomeListWithoutDataPreview() {
    VaultHomeListPreview(VaultHomeUiState(contentState = VaultHomeContentState.Empty))
}

@Composable
private fun VaultHomeListPreview(state: VaultHomeUiState) {
    SafeCubeTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            VaultHomeList(
                uiState = state,
                onEditPassword = {},
                onEditNote = {},
                listState = rememberLazyListState(),
                syncBanner = null,
                onDismissSyncBanner = {},
            )
        }
    }
}

@Composable
internal fun VaultHomeList(
    uiState: VaultHomeUiState,
    onEditPassword: (UUID) -> Unit,
    onEditNote: (UUID) -> Unit,
    listState: LazyListState,
    syncBanner: VaultHomeSyncBanner?,
    onDismissSyncBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var filterMenuExpanded by remember { mutableStateOf(false) }
    var selectedTypeFilter by rememberSaveable { mutableStateOf<SecureItemType?>(null) }
    val normalizedQuery = searchQuery.trim()
    val passwordLabel = stringResource(UiR.string.vault_item_type_password)
    val noteLabel = stringResource(UiR.string.vault_item_type_note)
    val filteredItems = uiState.items.filter { item ->
        (selectedTypeFilter == null || item.itemType == selectedTypeFilter) &&
            (normalizedQuery.isBlank() || item.displayHint.contains(normalizedQuery, ignoreCase = true))
    }

    var previouslyObservedBanner by remember { mutableStateOf(syncBanner) }
    LaunchedEffect(syncBanner, listState) {
        if (syncBanner != null && syncBanner != previouslyObservedBanner) {
            listState.animateScrollToItem(index = 0)
        }
        previouslyObservedBanner = syncBanner
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .testTag("vault_home_list")
                .widthIn(max = VaultHomeListMaxWidth)
                .fillMaxSize()
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                bottom = SafeCubeSpacing.Huge +
                    SafeCubeSpacing.TouchTarget +
                    SafeCubeSpacing.Large,
            ),
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Medium),
        ) {
            if (syncBanner != null) {
                item(key = "sync_feedback") {
                    SafeCubeBanner(
                        message = syncBanner.message,
                        variant = syncBanner.variant,
                        onDismiss = onDismissSyncBanner,
                        modifier = Modifier.testTag(VaultHomeTestTags.SYNC_FEEDBACK),
                    )
                }
            }
            if (uiState.items.isNotEmpty()) {
                item(key = "search") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SafeCubeSearchBar(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = stringResource(VaultR.string.vault_home_search_label),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            modifier = Modifier
                                .weight(1f)
                                .testTag(VaultHomeTestTags.SEARCH),
                        )
                        Box {
                            SafeCubeIconButton(
                                imageVector = SafeCubeIcons.Filter,
                                contentDescription = stringResource(
                                    VaultR.string.vault_home_filter_action,
                                ),
                                onClick = { filterMenuExpanded = true },
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = CircleShape,
                                    )
                                    .testTag(VaultHomeTestTags.FILTER),
                            )
                            DropdownMenu(
                                expanded = filterMenuExpanded,
                                onDismissRequest = { filterMenuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(VaultR.string.vault_home_filter_all)) },
                                    onClick = {
                                        selectedTypeFilter = null
                                        filterMenuExpanded = false
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(passwordLabel) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = SafeCubeIcons.Password,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        selectedTypeFilter = SecureItemType.PASSWORD
                                        filterMenuExpanded = false
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text(noteLabel) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = SafeCubeIcons.Note,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        selectedTypeFilter = SecureItemType.NOTE
                                        filterMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            }
            if (uiState.contentState == VaultHomeContentState.Error) {
                item(key = "local_error") {
                    SafeCubeBanner(
                        message = stringResource(UiR.string.vault_home_local_read_error),
                        variant = SafeCubeBannerVariant.Error,
                        modifier = Modifier.testTag(VaultHomeTestTags.LOCAL_ERROR),
                    )
                }
            }

            when (uiState.contentState) {
                VaultHomeContentState.InitialLoading -> item(key = "initial_loading") {
                    SafeCubeProgress(
                        message = stringResource(UiR.string.vault_home_loading),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                VaultHomeContentState.Empty -> item(key = "empty_state") {
                    SafeCubeEmptyState(
                        title = stringResource(VaultR.string.vault_home_empty_local_title),
                        message = stringResource(VaultR.string.vault_home_empty_local_description),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                VaultHomeContentState.Content,
                VaultHomeContentState.Error,
                -> {
                    if (filteredItems.isEmpty() && uiState.items.isNotEmpty()) {
                        item(key = "search_empty") {
                            SafeCubeEmptyState(
                                title = stringResource(VaultR.string.vault_home_search_empty_title),
                                message = stringResource(
                                    VaultR.string.vault_home_search_empty_description,
                                ),
                                actionLabel = stringResource(VaultR.string.vault_home_search_clear),
                                onAction = { searchQuery = "" },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    } else {
                        items(
                            items = filteredItems,
                            key = { it.logicalItemId },
                        ) { item ->
                            VaultItemCard(
                                item = item,
                                onClick = {
                                    when (item.itemType) {
                                        SecureItemType.PASSWORD -> onEditPassword(item.logicalItemId)
                                        SecureItemType.NOTE -> onEditNote(item.logicalItemId)
                                    }
                                },
                                modifier = Modifier.testTag(
                                    VaultHomeTestTags.item(item.logicalItemId),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
