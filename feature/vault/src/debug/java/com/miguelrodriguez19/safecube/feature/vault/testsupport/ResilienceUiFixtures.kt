package com.miguelrodriguez19.safecube.feature.vault.testsupport

import androidx.compose.runtime.Composable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Modifier
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeUiState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui.VaultHomeContent
import com.miguelrodriguez19.safecube.feature.vault.presentation.recovery.action.RecoveryKeyUiAction
import com.miguelrodriguez19.safecube.feature.vault.presentation.recovery.state.RecoveryKeyUiState
import com.miguelrodriguez19.safecube.feature.vault.presentation.recovery.ui.RecoveryKeyContent
import java.util.UUID

/** Debug-only rendering bridge for instrumented resilience assertions. */
@Composable
fun ResilienceVaultHomeContent(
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
    VaultHomeContent(
        uiState = uiState,
        onCreatePassword = onCreatePassword,
        onCreateNote = onCreateNote,
        onEditPassword = onEditPassword,
        onEditNote = onEditNote,
        onVault = onVault,
        onSettings = onSettings,
        onSyncNow = onSyncNow,
        modifier = modifier,
        initialCreateSheetVisible = initialCreateSheetVisible,
        listState = listState,
    )
}

/** Debug-only rendering bridge for the pending-recovery state. */
@Composable
fun ResilienceRecoveryKeyContent(
    uiState: RecoveryKeyUiState,
    onAction: (RecoveryKeyUiAction) -> Unit,
) {
    RecoveryKeyContent(
        uiState = uiState,
        onAction = onAction,
    )
}
