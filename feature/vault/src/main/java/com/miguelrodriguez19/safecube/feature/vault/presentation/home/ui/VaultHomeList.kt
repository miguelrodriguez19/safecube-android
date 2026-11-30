package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeBanner
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeBannerVariant
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeEmptyState
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeProgress
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeTextField
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemType
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeContentState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeUiState
import java.util.UUID
import com.miguelrodriguez19.safecube.core.ui.R as UiR
import com.miguelrodriguez19.safecube.feature.vault.R as VaultR

private val VaultHomeListMaxWidth = 640.dp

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
    val normalizedQuery = searchQuery.trim()
    val passwordLabel = stringResource(UiR.string.vault_item_type_password)
    val noteLabel = stringResource(UiR.string.vault_item_type_note)
    val filteredItems = uiState.items.filter { item ->
        normalizedQuery.isBlank() ||
            item.displayHint.contains(normalizedQuery, ignoreCase = true) ||
            when (item.itemType) {
                SecureItemType.PASSWORD -> passwordLabel.contains(normalizedQuery, ignoreCase = true)
                SecureItemType.NOTE -> noteLabel.contains(normalizedQuery, ignoreCase = true)
            }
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
                    SafeCubeTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = stringResource(VaultR.string.vault_home_search_label),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(VaultHomeTestTags.SEARCH),
                    )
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
