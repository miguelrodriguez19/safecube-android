package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeBannerVariant
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftSyncStatus
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftType
import com.miguelrodriguez19.safecube.core.vault.domain.model.sync.VaultSyncResult
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeUiState
import com.miguelrodriguez19.safecube.feature.vault.presentation.shared.sync.VaultSyncUiErrorCategory
import com.miguelrodriguez19.safecube.feature.vault.presentation.shared.sync.asUiLabel
import com.miguelrodriguez19.safecube.feature.vault.presentation.shared.sync.toUiCategory
import java.util.UUID
import kotlinx.coroutines.launch
import com.miguelrodriguez19.safecube.core.ui.R as UiR
import com.miguelrodriguez19.safecube.feature.vault.R as VaultR

internal data class VaultHomeSyncBanner(
    val message: String,
    val variant: SafeCubeBannerVariant,
)

internal data class VaultHomeSyncFeedback(
    val snackbarHostState: SnackbarHostState,
    val requestSync: () -> Unit,
    val banner: VaultHomeSyncBanner?,
    val dismissBanner: () -> Unit,
)

private data class PendingDraftIdentity(
    val itemId: UUID,
    val type: SecureItemDraftType?,
    val status: SecureItemDraftSyncStatus?,
)

private data class BannerIdentity(
    val error: VaultSyncUiErrorCategory?,
    val drafts: List<PendingDraftIdentity> = emptyList(),
)

@Composable
internal fun rememberVaultHomeSyncFeedback(
    uiState: VaultHomeUiState,
    onSyncNow: () -> Unit,
): VaultHomeSyncFeedback {
    var manualSyncRequestPending by remember { mutableStateOf(false) }
    var manualSyncWasObserved by remember { mutableStateOf(false) }
    var dismissedBanner by remember { mutableStateOf<BannerIdentity?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val latestIsSyncing by rememberUpdatedState(uiState.isSyncing)
    val manualSuccessMessage = (uiState.lastSyncResult as? VaultSyncResult.Success)
        ?.toManualSnackbarMessage(isDirty = uiState.isDirty)
    val error = uiState.syncErrorCategory
        ?: uiState.lastSyncError?.toUiCategory()
        ?: (uiState.lastSyncResult as? VaultSyncResult.Error)?.reason?.toUiCategory()
    val identity = when {
        error != null -> BannerIdentity(error)
        uiState.isDirty -> BannerIdentity(
            error = null,
            drafts = uiState.items.filter { it.hasDraft }.map {
                PendingDraftIdentity(it.logicalItemId, it.draftType, it.draftSyncStatus)
            },
        )
        else -> null
    }
    val banner = when {
        uiState.isSyncing || identity == null || identity == dismissedBanner -> null
        error != null -> VaultHomeSyncBanner(
            message = error.asUiLabel(),
            variant = if (error == VaultSyncUiErrorCategory.OfflineOrTimeout) {
                SafeCubeBannerVariant.Offline
            } else {
                SafeCubeBannerVariant.Error
            },
        )
        else -> VaultHomeSyncBanner(
            message = stringResource(VaultR.string.vault_home_sync_pending_description),
            variant = SafeCubeBannerVariant.Draft,
        )
    }

    LaunchedEffect(uiState.isSyncing) {
        if (uiState.isSyncing) {
            dismissedBanner = null
            if (manualSyncRequestPending) {
                manualSyncRequestPending = false
                manualSyncWasObserved = true
            }
        } else if (manualSyncWasObserved) {
            manualSyncWasObserved = false
            manualSuccessMessage?.let { message ->
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }

    val requestSync = {
        if (!uiState.isSyncing) {
            manualSyncRequestPending = true
            onSyncNow()
            coroutineScope.launch {
                // Do not attribute a later automatic operation to an ignored/unobserved tap.
                withFrameNanos { }
                withFrameNanos { }
                if (manualSyncRequestPending && !latestIsSyncing) {
                    manualSyncRequestPending = false
                }
            }
        }
    }

    return VaultHomeSyncFeedback(
        snackbarHostState = snackbarHostState,
        requestSync = requestSync,
        banner = banner,
        dismissBanner = { dismissedBanner = identity },
    )
}

@Composable
private fun VaultSyncResult.Success.toManualSnackbarMessage(isDirty: Boolean): String {
    val uploadedLabel = pluralStringResource(
        UiR.plurals.sync_uploaded_count,
        uploadedCount,
        uploadedCount,
    )
    val downloadedLabel = pluralStringResource(
        UiR.plurals.sync_downloaded_count,
        downloadedCount,
        downloadedCount,
    )
    val conflictLabel = pluralStringResource(
        UiR.plurals.sync_conflict_count,
        conflictCount,
        conflictCount,
    )
    val resultResource = if (isDirty || conflictCount > 0) {
        VaultR.string.vault_home_sync_result_counts
    } else {
        VaultR.string.vault_home_sync_complete_counts
    }
    return stringResource(resultResource, uploadedLabel, downloadedLabel, conflictLabel)
}
