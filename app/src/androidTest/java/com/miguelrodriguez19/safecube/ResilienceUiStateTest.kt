package com.miguelrodriguez19.safecube

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import com.miguelrodriguez19.safecube.core.network.domain.model.NetworkFailureClassifier
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceSettings
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import com.miguelrodriguez19.safecube.core.vault.domain.model.remote.result.SecureItemRemoteError
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemType
import com.miguelrodriguez19.safecube.core.vault.domain.model.sync.VaultSyncError
import com.miguelrodriguez19.safecube.core.vault.domain.model.sync.VaultSyncResult
import com.miguelrodriguez19.safecube.core.vault.domain.model.sync.pull.PullVaultDeltaError
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeContentState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeUiState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultItemSummaryUiModel
import com.miguelrodriguez19.safecube.feature.vault.presentation.recovery.action.RecoveryKeyUiAction
import com.miguelrodriguez19.safecube.feature.vault.presentation.recovery.state.RecoveryKeyUiState
import com.miguelrodriguez19.safecube.feature.vault.presentation.state.VaultUiOperationState
import com.miguelrodriguez19.safecube.feature.vault.testsupport.ResilienceRecoveryKeyContent
import com.miguelrodriguez19.safecube.feature.vault.testsupport.ResilienceVaultHomeContent
import java.time.Instant
import java.util.UUID
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@LargeTest
@RunWith(AndroidJUnit4::class)
class ResilienceUiStateTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pendingRecoveryKeyRemainsVisibleUntilExplicitConfirmation() {
        val recoveryKey = "test-recovery-key"
        val actions = mutableListOf<RecoveryKeyUiAction>()

        composeRule.setContent {
            SafeCubeTheme(appearance = AppearanceSettings(dynamicColorEnabled = false)) {
                ResilienceRecoveryKeyContent(
                    uiState = RecoveryKeyUiState(
                        recoveryKey = recoveryKey,
                        operationState = VaultUiOperationState.Success,
                    ),
                    onAction = actions::add,
                )
            }
        }

        composeRule.onNodeWithText(recoveryKey).assertIsDisplayed()
        composeRule.onNodeWithText("Continue").assertIsDisplayed().assertIsNotEnabled()
    }

    @Test
    fun retryableVaultHomeErrorKeepsLocalContentAndOffersRetry() {
        val displayHint = "Local item preserved"
        val retryableError = VaultSyncError.PullFailed(
            PullVaultDeltaError.RemoteListFailed(
                SecureItemRemoteError.HttpError(
                    NetworkFailureClassifier.fromHttpStatus(503),
                ),
            ),
        )

        composeRule.setContent {
            SafeCubeTheme(appearance = AppearanceSettings(dynamicColorEnabled = false)) {
                ResilienceVaultHomeContent(
                    uiState = VaultHomeUiState(
                        items = listOf(
                            VaultItemSummaryUiModel(
                                logicalItemId = UUID.randomUUID(),
                                displayHint = displayHint,
                                itemType = SecureItemType.PASSWORD,
                                updatedAt = Instant.EPOCH,
                                hasDraft = false,
                                draftType = null,
                                draftSyncStatus = null,
                                lastDraftError = null,
                            ),
                        ),
                        contentState = VaultHomeContentState.Content,
                        lastSyncResult = VaultSyncResult.Error(retryableError),
                        lastSyncError = retryableError,
                    ),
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

        composeRule.onNodeWithText(displayHint).assertIsDisplayed()
        composeRule.onNodeWithTag("vault_home_sync").assertIsDisplayed().assertIsEnabled()
        composeRule.onNodeWithTag("vault_home_sync_feedback").assertIsDisplayed()
    }

    @Test
    fun vaultHomeHidesSyncFeedbackWhileIdleAndSyncing() {
        val state = mutableStateOf(
            VaultHomeUiState(contentState = VaultHomeContentState.Content),
        )

        composeRule.setContent {
            SafeCubeTheme(appearance = AppearanceSettings(dynamicColorEnabled = false)) {
                ResilienceVaultHomeContent(
                    uiState = state.value,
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

        composeRule.onNodeWithTag("vault_home_sync_feedback").assertDoesNotExist()
        composeRule.runOnIdle {
            state.value = state.value.copy(isSyncing = true)
        }
        composeRule.onNodeWithTag("vault_home_sync_feedback").assertDoesNotExist()
    }
}
