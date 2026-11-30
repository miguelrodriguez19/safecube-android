package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import android.content.res.Configuration
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeFloatingActionButton
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeIconButtonLoadingIndicator
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeScaffold
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeTopAppBar
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemType
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeContentState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeUiState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultItemSummaryUiModel
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.viewmodel.VaultHomeViewModel
import com.miguelrodriguez19.safecube.feature.vault.presentation.shared.navigation.AppTab
import com.miguelrodriguez19.safecube.feature.vault.presentation.shared.navigation.NavigationBar
import com.miguelrodriguez19.safecube.feature.vault.presentation.shared.sync.VaultSyncUiErrorCategory
import java.time.Instant
import java.util.UUID
import com.miguelrodriguez19.safecube.core.ui.R as UiR
import com.miguelrodriguez19.safecube.feature.vault.R as VaultR

@Composable
fun VaultScreen(
    onVault: () -> Unit,
    onCreatePassword: () -> Unit,
    onCreateNote: () -> Unit,
    onEditPassword: (UUID) -> Unit,
    onEditNote: (UUID) -> Unit,
    onSettings: () -> Unit,
    viewModel: VaultHomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    DisposableEffect(viewModel) {
        viewModel.onVaultScreenShown()
        onDispose {
            viewModel.onVaultScreenHidden()
        }
    }

    VaultHomeContent(
        uiState = uiState,
        onCreatePassword = onCreatePassword,
        onCreateNote = onCreateNote,
        onEditPassword = onEditPassword,
        onEditNote = onEditNote,
        onVault = onVault,
        onSettings = onSettings,
        onSyncNow = viewModel::syncNow,
    )
}

@Composable
internal fun VaultHomeContent(
    uiState: VaultHomeUiState,
    onCreatePassword: () -> Unit,
    onCreateNote: () -> Unit,
    onEditPassword: (UUID) -> Unit,
    onEditNote: (UUID) -> Unit,
    onVault: () -> Unit,
    onSettings: () -> Unit,
    onSyncNow: () -> Unit,
    modifier: Modifier = Modifier,
    initialCreateSheetVisible: Boolean = false,
    listState: LazyListState = rememberLazyListState(),
) {
    val createSheetState = rememberVaultCreateSheetState(initialCreateSheetVisible)
    val syncFeedback = rememberVaultHomeSyncFeedback(uiState, onSyncNow)
    val syncFocusRequester = remember { FocusRequester() }
    val pageTitle = stringResource(UiR.string.vault_label)

    SafeCubeScaffold(
        modifier = modifier
            .semantics {
                paneTitle = pageTitle
                isTraversalGroup = true
            }
            .testTag(VaultHomeTestTags.SCREEN),
        topBar = {
            SafeCubeTopAppBar(
                title = pageTitle,
                actions = {
                    SafeCubeIconButton(
                        imageVector = SafeCubeIcons.Sync,
                        modifier = Modifier
                            .focusRequester(syncFocusRequester)
                            .focusProperties { canFocus = !uiState.isSyncing }
                            .testTag(VaultHomeTestTags.SYNC),
                        loading = uiState.isSyncing,
                        loadingIndicator = SafeCubeIconButtonLoadingIndicator.RotatingIcon,
                        enabled = !uiState.isSyncing,
                        onClick = syncFeedback.requestSync,
                        contentDescription = stringResource(
                            if (uiState.isSyncRetryable) VaultR.string.vault_home_retry_sync
                            else UiR.string.sync_now_action,
                        ),
                    )
                },
            )
        },
        bottomBar = {
            NavigationBar(
                selectedTab = AppTab.Vault,
                onTabSelected = { tab ->
                    when (tab) {
                        AppTab.Vault -> onVault()
                        AppTab.Settings -> onSettings()
                    }
                },
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = syncFeedback.snackbarHostState) { data ->
                val visuals = data.visuals as? VaultHomeSyncSnackbarVisuals
                if (visuals == null) {
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        actionColor = MaterialTheme.colorScheme.inversePrimary,
                        actionContentColor = MaterialTheme.colorScheme.inversePrimary,
                        dismissActionContentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.testTag(VaultHomeTestTags.SYNC_RESULT),
                    )
                } else {
                    VaultHomeSuccessSnackbar(
                        visuals = visuals,
                        modifier = Modifier.testTag(VaultHomeTestTags.SYNC_RESULT),
                    )
                }
            }
        },
        floatingActionButton = {
            SafeCubeFloatingActionButton(
                contentDescription = stringResource(VaultR.string.vault_home_create_action),
                onClick = createSheetState::open,
                modifier = Modifier
                    .focusRequester(createSheetState.triggerFocusRequester)
                    .testTag(VaultHomeTestTags.CREATE),
            )
        },
    ) {
        VaultHomeList(
            uiState = uiState,
            onEditPassword = onEditPassword,
            onEditNote = onEditNote,
            listState = listState,
            syncBanner = syncFeedback.banner,
            onDismissSyncBanner = {
                syncFeedback.dismissBanner()
                syncFocusRequester.requestFocus()
            },
        )
    }

    VaultCreateSheet(
        state = createSheetState,
        onCreatePassword = onCreatePassword,
        onCreateNote = onCreateNote,
    )
}

@Composable
private fun VaultHomeSuccessSnackbar(
    visuals: VaultHomeSyncSnackbarVisuals,
    modifier: Modifier = Modifier,
) {
    Snackbar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        actionContentColor = MaterialTheme.colorScheme.inversePrimary,
        dismissActionContentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
        ) {
            VaultHomeSyncSnackbarCount(
                icon = SafeCubeIcons.Upload,
                iconDescription = stringResource(
                    VaultR.string.vault_home_sync_uploaded_icon_description,
                ),
                label = visuals.uploadedLabel,
            )
            VaultHomeSyncSnackbarCount(
                icon = SafeCubeIcons.Download,
                iconDescription = stringResource(
                    VaultR.string.vault_home_sync_downloaded_icon_description,
                ),
                label = visuals.downloadedLabel,
            )
            visuals.conflictLabel?.let { label ->
                VaultHomeSyncSnackbarCount(
                    icon = SafeCubeIcons.SyncProblem,
                    iconDescription = stringResource(
                        VaultR.string.vault_home_sync_conflict_icon_description,
                    ),
                    label = label,
                )
            }
        }
    }
}

@Composable
private fun VaultHomeSyncSnackbarCount(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconDescription: String,
    label: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = iconDescription,
            modifier = Modifier.size(SafeCubeIconSize.Small),
        )
        androidx.compose.material3.Text(text = label)
    }
}

@Preview(
    name = "Home · Content · EN light", locale = "en", widthDp = 360, heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_NO, apiLevel = 36,
)
@Preview(
    name = "Home · Con datos · ES oscuro", locale = "es", widthDp = 360, heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_YES, apiLevel = 36,
)
@Composable
private fun VaultHomeWithDataPreview() {
    VaultHomePreview(
        VaultHomeUiState(
            contentState = VaultHomeContentState.Content,
            items = listOf(
                previewItem(1, "mail.example.test", SecureItemType.PASSWORD),
                previewItem(2, "Notas de viaje", SecureItemType.NOTE),
            ),
        ),
    )
}

@Preview(
    name = "Home · Empty · EN light", locale = "en", widthDp = 360, heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_NO, apiLevel = 36,
)
@Preview(
    name = "Home · Sin datos · ES oscuro", locale = "es", widthDp = 360, heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_YES, apiLevel = 36,
)
@Composable
private fun VaultHomeWithoutDataPreview() {
    VaultHomePreview(VaultHomeUiState(contentState = VaultHomeContentState.Empty))
}

@Preview(
    name = "Home · Sync error · EN light", locale = "en", widthDp = 360, heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_NO, apiLevel = 36,
)
@Preview(
    name = "Home · Error de sync · ES oscuro", locale = "es", widthDp = 360, heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_YES, apiLevel = 36,
)
@Composable
private fun VaultHomeWithSyncErrorPreview() {
    VaultHomePreview(
        VaultHomeUiState(
            contentState = VaultHomeContentState.Content,
            items = listOf(
                previewItem(1, "mail.example.test", SecureItemType.PASSWORD),
                previewItem(2, "Travel notes", SecureItemType.NOTE),
            ),
            syncErrorCategory = VaultSyncUiErrorCategory.OfflineOrTimeout,
        ),
    )
}

@Composable
private fun VaultHomePreview(state: VaultHomeUiState) {
    SafeCubeTheme {
        VaultHomeContent(
            uiState = state,
            onCreatePassword = {},
            onCreateNote = {},
            onEditPassword = {},
            onEditNote = {},
            onVault = {},
            onSettings = {},
            onSyncNow = {},
        )
    }
}

private fun previewItem(id: Long, title: String, type: SecureItemType) = VaultItemSummaryUiModel(
    logicalItemId = UUID(0, id),
    displayHint = title,
    itemType = type,
    updatedAt = Instant.parse("2025-01-15T12:00:00Z"),
    hasDraft = false,
    draftType = null,
    draftSyncStatus = null,
    lastDraftError = null,
)
