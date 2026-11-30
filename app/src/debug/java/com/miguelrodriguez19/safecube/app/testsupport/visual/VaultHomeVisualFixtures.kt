package com.miguelrodriguez19.safecube.app.testsupport.visual

import android.content.res.Configuration
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.miguelrodriguez19.safecube.core.network.domain.model.NetworkFailureClassifier
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceMode
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceSettings
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import com.miguelrodriguez19.safecube.core.vault.domain.model.remote.result.SecureItemRemoteError
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftSyncStatus
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftType
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemType
import com.miguelrodriguez19.safecube.core.vault.domain.model.sync.VaultSyncError
import com.miguelrodriguez19.safecube.core.vault.domain.model.sync.VaultSyncResult
import com.miguelrodriguez19.safecube.core.vault.domain.model.sync.pull.PullVaultDeltaError
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeContentState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeLocalReadError
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeUiState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultItemSummaryUiModel
import com.miguelrodriguez19.safecube.feature.vault.presentation.shared.sync.VaultSyncUiErrorCategory
import com.miguelrodriguez19.safecube.feature.vault.testsupport.ResilienceVaultHomeContent
import com.miguelrodriguez19.safecube.feature.vault.testsupport.ResilienceVaultCreateSheetContent
import java.net.UnknownHostException
import java.time.Instant
import java.util.Locale
import java.util.UUID

private const val SYNTHETIC_DRAFT_DIAGNOSTIC = "fixture-only-draft-diagnostic-7d39"

/** Synthetic states shared by screenshot rendering and Compose semantic tests. */
enum class VaultHomeVisualScenario {
    Loading,
    Empty,
    Content,
    Syncing,
    OfflineRetryable,
    Terminal,
    MixedDraftTypes,
    UpdateFocus,
    DeleteFocus,
    ConflictFocus,
    LocalErrorWithoutItems,
    LocalErrorWithRetainedItems,
    CreateSheet,
}

/** Applies explicit locale and font scale while retaining the bundled SafeCube theme resources. */
@Composable
fun VaultHomeVisualTheme(
    mode: AppearanceMode,
    localeTag: String = "en",
    fontScale: Float = 1f,
    windowWidthDp: Int? = null,
    windowHeightDp: Int? = null,
    content: @Composable () -> Unit,
) {
    val configuration = Configuration(LocalConfiguration.current).apply {
        setLocale(Locale.forLanguageTag(localeTag))
        this.fontScale = fontScale
        windowWidthDp?.let { screenWidthDp = it }
        windowHeightDp?.let { screenHeightDp = it }
    }
    val context = LocalContext.current.createConfigurationContext(configuration)
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalConfiguration provides configuration,
        LocalContext provides context,
        LocalDensity provides Density(density.density, fontScale),
    ) {
        SafeCubeTheme(
            appearance = AppearanceSettings(
                mode = mode,
                dynamicColorEnabled = false,
            ),
            content = content,
        )
    }
}

/** Renders the production VaultHomeContent with deterministic synthetic states and no services. */
@Composable
fun VaultHomeVisualSurface(
    scenario: VaultHomeVisualScenario,
    modifier: Modifier = Modifier,
    initialCreateSheetVisible: Boolean = scenario == VaultHomeVisualScenario.CreateSheet,
) {
    if (scenario == VaultHomeVisualScenario.CreateSheet) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ResilienceVaultCreateSheetContent()
        }
        return
    }
    ResilienceVaultHomeContent(
        uiState = vaultHomeVisualState(scenario),
        onCreatePassword = {},
        onCreateNote = {},
        onEditPassword = {},
        onEditNote = {},
        onVault = {},
        onSettings = {},
        onSyncNow = {},
        modifier = modifier,
        initialCreateSheetVisible = initialCreateSheetVisible,
        listState = rememberLazyListState(
            initialFirstVisibleItemIndex = if (LocalDensity.current.fontScale >= 2f) 1 else 0,
        ),
    )
}

fun vaultHomeVisualState(scenario: VaultHomeVisualScenario): VaultHomeUiState = when (scenario) {
    VaultHomeVisualScenario.Loading -> VaultHomeUiState(
        contentState = VaultHomeContentState.InitialLoading,
    )

    VaultHomeVisualScenario.Empty -> VaultHomeUiState(
        contentState = VaultHomeContentState.Empty,
    )

    VaultHomeVisualScenario.Content,
    VaultHomeVisualScenario.CreateSheet
        -> VaultHomeUiState(
            items = localItems,
            contentState = VaultHomeContentState.Content,
        )

    VaultHomeVisualScenario.Syncing -> VaultHomeUiState(
        items = localItems,
        contentState = VaultHomeContentState.Content,
        isSyncing = true,
    )

    VaultHomeVisualScenario.OfflineRetryable -> VaultHomeUiState(
        items = localItems,
        contentState = VaultHomeContentState.Content,
        lastSyncResult = VaultSyncResult.Error(offlineSyncError),
        lastSyncError = offlineSyncError,
        syncErrorCategory = VaultSyncUiErrorCategory.OfflineOrTimeout,
    )

    VaultHomeVisualScenario.Terminal -> VaultHomeUiState(
        items = localItems,
        contentState = VaultHomeContentState.Content,
        lastSyncResult = VaultSyncResult.Error(terminalSyncError),
        lastSyncError = terminalSyncError,
        syncErrorCategory = VaultSyncUiErrorCategory.ProtocolIntegrity,
    )

    VaultHomeVisualScenario.MixedDraftTypes -> VaultHomeUiState(
        items = mixedDraftItems,
        contentState = VaultHomeContentState.Content,
        isDirty = true,
    )

    VaultHomeVisualScenario.UpdateFocus -> VaultHomeUiState(
        items = listOf(mixedDraftItems[1]),
        contentState = VaultHomeContentState.Content,
        isDirty = true,
    )
    VaultHomeVisualScenario.DeleteFocus -> VaultHomeUiState(
        items = listOf(mixedDraftItems[2]),
        contentState = VaultHomeContentState.Content,
        isDirty = true,
    )
    VaultHomeVisualScenario.ConflictFocus -> VaultHomeUiState(
        items = listOf(conflictItem) + localItems,
        contentState = VaultHomeContentState.Content,
        isDirty = true,
    )

    VaultHomeVisualScenario.LocalErrorWithoutItems -> VaultHomeUiState(
        contentState = VaultHomeContentState.Error,
        localReadError = VaultHomeLocalReadError.StorageOrCrypto,
    )

    VaultHomeVisualScenario.LocalErrorWithRetainedItems -> VaultHomeUiState(
        items = localItems,
        contentState = VaultHomeContentState.Error,
        localReadError = VaultHomeLocalReadError.StorageOrCrypto,
    )
}

private val offlineSyncError = VaultSyncError.PullFailed(
    PullVaultDeltaError.RemoteListFailed(
        SecureItemRemoteError.HttpError(
            NetworkFailureClassifier.fromThrowable(
                UnknownHostException("synthetic.example.test"),
            ),
        ),
    ),
)

private val terminalSyncError = VaultSyncError.PullFailed(
    PullVaultDeltaError.RemoteListFailed(
        SecureItemRemoteError.HttpError(NetworkFailureClassifier.fromHttpStatus(400)),
    ),
)

private val localItems = listOf(
    item(
        id = "00000000-0000-0000-0000-000000000101",
        displayHint = "mail.example.test",
        type = SecureItemType.PASSWORD,
        updatedAt = "2025-01-15T12:00:00Z",
    ),
    item(
        id = "00000000-0000-0000-0000-000000000102",
        displayHint = "Fixture travel notes",
        type = SecureItemType.NOTE,
        updatedAt = "2025-01-14T12:00:00Z",
    ),
)

private val mixedDraftItems = listOf(
    item(
        id = "00000000-0000-0000-0000-000000000201",
        displayHint = "created.example.test",
        type = SecureItemType.PASSWORD,
        updatedAt = "2025-01-17T12:00:00Z",
        draftType = SecureItemDraftType.CREATE,
    ),
    item(
        id = "00000000-0000-0000-0000-000000000202",
        displayHint = "updated.example.test",
        type = SecureItemType.PASSWORD,
        updatedAt = "2025-01-16T12:00:00Z",
        draftType = SecureItemDraftType.UPDATE,
        lastDraftError = SYNTHETIC_DRAFT_DIAGNOSTIC,
    ),
    item(
        id = "00000000-0000-0000-0000-000000000203",
        displayHint = "deleted.example.test",
        type = SecureItemType.NOTE,
        updatedAt = "2025-01-15T12:00:00Z",
        draftType = SecureItemDraftType.DELETE,
    ),
)

private val conflictItem = item(
    id = "00000000-0000-0000-0000-000000000204",
    displayHint = "conflict.example.test",
    type = SecureItemType.PASSWORD,
    updatedAt = "2025-01-14T12:00:00Z",
    draftType = SecureItemDraftType.UPDATE,
    draftSyncStatus = SecureItemDraftSyncStatus.CONFLICT,
)

private fun item(
    id: String,
    displayHint: String,
    type: SecureItemType,
    updatedAt: String,
    draftType: SecureItemDraftType? = null,
    draftSyncStatus: SecureItemDraftSyncStatus? = draftType?.let {
        SecureItemDraftSyncStatus.READY_TO_SYNC
    },
    lastDraftError: String? = null,
) = VaultItemSummaryUiModel(
    logicalItemId = UUID.fromString(id),
    displayHint = displayHint,
    itemType = type,
    updatedAt = Instant.parse(updatedAt),
    hasDraft = draftType != null,
    draftType = draftType,
    draftSyncStatus = draftSyncStatus,
    lastDraftError = lastDraftError,
)
