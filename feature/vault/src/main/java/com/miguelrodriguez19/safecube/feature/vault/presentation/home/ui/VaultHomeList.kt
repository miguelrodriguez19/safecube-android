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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeBanner
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeBannerVariant
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeEmptyState
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeProgress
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
                -> items(
                    items = uiState.items,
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
                        modifier = Modifier.testTag(VaultHomeTestTags.item(item.logicalItemId)),
                    )
                }
            }
        }
    }
}
