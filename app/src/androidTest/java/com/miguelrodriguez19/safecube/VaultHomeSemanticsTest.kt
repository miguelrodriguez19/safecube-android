package com.miguelrodriguez19.safecube

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.AccessibilityManager
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.miguelrodriguez19.safecube.app.testsupport.visual.VaultHomeVisualScenario
import com.miguelrodriguez19.safecube.app.testsupport.visual.VaultHomeVisualTheme
import com.miguelrodriguez19.safecube.app.testsupport.visual.vaultHomeVisualState
import com.miguelrodriguez19.safecube.core.ui.R as CoreUiR
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceMode
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeDarkColorScheme
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeLightColorScheme
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbarDefaults
import com.miguelrodriguez19.safecube.core.vault.domain.model.sync.VaultSyncResult
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftType
import com.miguelrodriguez19.safecube.core.vault.domain.model.secureitem.SecureItemDraftSyncStatus
import com.miguelrodriguez19.safecube.feature.vault.R as VaultR
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeUiState
import com.miguelrodriguez19.safecube.feature.vault.testsupport.ResilienceVaultHomeContent
import java.util.Locale
import java.util.UUID
import java.io.File
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val SCREEN_TAG = "vault_home_screen"
private const val SYNC_TAG = "vault_home_sync"
private const val CREATE_TAG = "vault_home_create"
private const val CREATE_SHEET_TAG = "vault_home_create_sheet"
private const val CREATE_PASSWORD_TAG = "vault_home_create_password"
private const val CREATE_NOTE_TAG = "vault_home_create_note"
private const val CLOSE_CREATE_SHEET_TAG = "vault_home_close_create_sheet"
private const val LOCAL_ERROR_TAG = "vault_home_local_error"
private const val SYNC_FEEDBACK_TAG = "vault_home_sync_feedback"
private const val SYNC_RESULT_TAG = "vault_home_sync_result"
private const val DRAFT_DIAGNOSTIC = "fixture-only-draft-diagnostic-7d39"
private val ITEM_TIMESTAMP_PATTERN = Regex(
    """(?:\b\d{1,4}[-/.]\d{1,2}[-/.]\d{1,4}\b|\b\d{1,2}:\d{2}\b)""",
)

private val PASSWORD_ITEM_TAG = itemTag("00000000-0000-0000-0000-000000000101")
private val NOTE_ITEM_TAG = itemTag("00000000-0000-0000-0000-000000000102")
private val CREATE_DRAFT_TAG = itemTag("00000000-0000-0000-0000-000000000201")
private val UPDATE_DRAFT_TAG = itemTag("00000000-0000-0000-0000-000000000202")
private val DELETE_DRAFT_TAG = itemTag("00000000-0000-0000-0000-000000000203")
private val CONFLICT_ITEM_TAG = itemTag("00000000-0000-0000-0000-000000000204")

@RunWith(AndroidJUnit4::class)
class VaultHomeSemanticsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeDistinguishesLoadingEmptyContentAndLocalReadError() {
        val state = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Loading))
        setVaultHomeContent(state)

        composeRule.onNodeWithTag(SCREEN_TAG).assertIsDisplayed()
        composeRule.onNodeWithText(targetContext().getString(CoreUiR.string.vault_home_loading))
            .assertIsDisplayed()

        composeRule.runOnIdle {
            state.value = vaultHomeVisualState(VaultHomeVisualScenario.Empty)
        }
        composeRule.onNodeWithText(targetContext().getString(VaultR.string.vault_home_empty_local_title))
            .assertIsDisplayed()

        composeRule.runOnIdle {
            state.value = vaultHomeVisualState(VaultHomeVisualScenario.Content)
        }
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).performScrollTo().assertIsDisplayed()

        composeRule.runOnIdle {
            state.value = vaultHomeVisualState(VaultHomeVisualScenario.LocalErrorWithoutItems)
        }
        composeRule.onNodeWithTag(LOCAL_ERROR_TAG).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).assertDoesNotExist()
    }

    @Test
    fun localReadErrorRetainsPreviouslyAvailableItems() {
        val state = mutableStateOf(
            vaultHomeVisualState(VaultHomeVisualScenario.LocalErrorWithRetainedItems),
        )
        setVaultHomeContent(state)

        composeRule.onNodeWithTag(LOCAL_ERROR_TAG).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(NOTE_ITEM_TAG).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun homeContentHasNoListHeadingsOrItemTimestamps() {
        setVaultHomeContent(
            uiState = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content)),
        )

        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(NOTE_ITEM_TAG).performScrollTo().assertIsDisplayed()
        composeRule.onAllNodes(isHeading()).assertCountEquals(1)
        composeRule.onAllNodes(
            isHeading() and hasAnyAncestor(hasTestTag("vault_home_list")),
            useUnmergedTree = true,
        ).assertCountEquals(0)

        listOf(PASSWORD_ITEM_TAG, NOTE_ITEM_TAG).forEach { itemTag ->
            val itemText = composeRule.onNodeWithTag(itemTag)
                .fetchSemanticsNode()
                .config[SemanticsProperties.Text]
                .joinToString(separator = " ") { it.text }
            assertFalse(ITEM_TIMESTAMP_PATTERN.containsMatchIn(itemText))
        }
    }

    @Test
    fun searchFiltersByVisibleNameOnlyAndCanBeClearedWhenThereAreNoMatches() {
        setVaultHomeContent(
            uiState = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content)),
        )
        val searchField = composeRule.onNodeWithTag("vault_home_search")

        searchField.performTextInput("mail")
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(NOTE_ITEM_TAG).assertDoesNotExist()

        searchField.performTextClearance()
        searchField.performTextInput("Password")
        composeRule.onNodeWithText(
            targetContext().getString(VaultR.string.vault_home_search_empty_title),
        ).assertIsDisplayed()

        searchField.performTextClearance()
        searchField.performTextInput("notes")
        composeRule.onNodeWithTag(NOTE_ITEM_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).assertDoesNotExist()

        searchField.performTextClearance()
        searchField.performTextInput("no match")
        composeRule.onNodeWithText(
            targetContext().getString(VaultR.string.vault_home_search_empty_title),
        ).assertIsDisplayed()
        composeRule.onNodeWithText(
            targetContext().getString(VaultR.string.vault_home_search_clear),
        ).performClick()
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(NOTE_ITEM_TAG).assertIsDisplayed()
    }

    @Test
    fun filterActionIsVisibleAndAccessibleBesideSearch() {
        setVaultHomeContent(
            uiState = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content)),
        )

        composeRule.onNodeWithTag("vault_home_filter")
            .assertIsDisplayed()
            .assertIsEnabled()
            .assertHasClickAction()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithContentDescription(
            targetContext().getString(VaultR.string.vault_home_filter_action),
        ).assertIsDisplayed()
    }

    @Test
    fun filterMenuCanLimitItemsBySecureItemType() {
        setVaultHomeContent(
            uiState = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content)),
        )

        composeRule.onNodeWithTag("vault_home_filter").performClick()
        composeRule.onNodeWithText(
            targetContext().getString(CoreUiR.string.vault_item_type_password),
        ).performClick()
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(NOTE_ITEM_TAG).assertDoesNotExist()

        composeRule.onNodeWithTag("vault_home_filter").performClick()
        composeRule.onNodeWithText(
            targetContext().getString(VaultR.string.vault_home_filter_all),
        ).performClick()
        composeRule.onNodeWithTag(NOTE_ITEM_TAG).assertIsDisplayed()
    }

    @Test
    fun retryUsesOneSyncActionAndIsBlockedWhileSyncing() {
        val state = mutableStateOf(
            vaultHomeVisualState(VaultHomeVisualScenario.OfflineRetryable),
        )
        val actions = mutableListOf<String>()
        setVaultHomeContent(state, onSyncNow = { actions += "sync" })

        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()
        composeRule.onAllNodesWithTag(SYNC_TAG).assertCountEquals(1)
        composeRule.onNodeWithTag(SYNC_TAG).assertIsEnabled().performClick()
        assertEquals(listOf("sync"), actions)
        composeRule.onNodeWithContentDescription(
            targetContext().getString(VaultR.string.vault_home_retry_sync),
        ).assertIsDisplayed()
        composeRule.onAllNodesWithText(
            targetContext().getString(VaultR.string.vault_home_retry_sync),
            useUnmergedTree = true,
        ).assertCountEquals(0)

        composeRule.runOnIdle {
            state.value = state.value.copy(isSyncing = true)
        }
        composeRule.onNodeWithTag(SYNC_TAG).assertIsNotEnabled()
        assertEquals(listOf("sync"), actions)

        composeRule.runOnIdle {
            state.value = vaultHomeVisualState(VaultHomeVisualScenario.Terminal)
        }
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()
        composeRule.onAllNodesWithTag(SYNC_TAG).assertCountEquals(1)
        composeRule.onNodeWithTag(SYNC_TAG).assertIsEnabled()
        composeRule.onNodeWithContentDescription(
            targetContext().getString(CoreUiR.string.sync_now_action),
        ).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(
            targetContext().getString(VaultR.string.vault_home_retry_sync),
        ).assertDoesNotExist()

    }

    @Test
    fun newSyncErrorBannerIsRevealedWithoutResettingLaterUserScroll() {
        val state = mutableStateOf(contentWithManyItems())
        val syncRequests = mutableListOf<Unit>()
        setVaultHomeContent(state, onSyncNow = { syncRequests += Unit })
        val lastItemTag = itemTag(state.value.items.last().logicalItemId.toString())
        scrollToLastItem(lastItemTag)

        val offline = vaultHomeVisualState(VaultHomeVisualScenario.OfflineRetryable)
        composeRule.runOnIdle {
            state.value = state.value.copy(
                lastSyncError = offline.lastSyncError,
                lastSyncResult = offline.lastSyncResult,
                syncErrorCategory = offline.syncErrorCategory,
            )
        }
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()

        scrollToLastItem(lastItemTag)
        composeRule.runOnIdle {
            state.value = state.value.copy(
                items = state.value.items.mapIndexed { index, item ->
                    if (index == 0) item.copy(displayHint = "Synthetic updated item") else item
                },
            )
        }
        composeRule.onNodeWithTag(lastItemTag).assertIsDisplayed()

        val terminal = vaultHomeVisualState(VaultHomeVisualScenario.Terminal)
        composeRule.runOnIdle {
            state.value = state.value.copy(
                lastSyncError = terminal.lastSyncError,
                lastSyncResult = terminal.lastSyncResult,
                syncErrorCategory = terminal.syncErrorCategory,
            )
        }
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()
        assertTrue(syncRequests.isEmpty())
    }

    @Test
    fun newPendingBannerAndRedisplayedBannerAreRevealedAfterScrolling() {
        val state = mutableStateOf(contentWithManyItems())
        setVaultHomeContent(state)
        val lastItemTag = itemTag(state.value.items.last().logicalItemId.toString())
        scrollToLastItem(lastItemTag)
        composeRule.runOnIdle {
            state.value = state.value.copy(
                isDirty = true,
                items = state.value.items.mapIndexed { index, item ->
                    if (index == state.value.items.lastIndex) {
                        item.copy(
                            hasDraft = true,
                            draftType = SecureItemDraftType.UPDATE,
                            draftSyncStatus = SecureItemDraftSyncStatus.READY_TO_SYNC,
                        )
                    } else item
                },
            )
        }
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(
            targetContext().getString(CoreUiR.string.design_system_dismiss_notice),
        ).performClick()
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertDoesNotExist()
        scrollToLastItem(lastItemTag)
        composeRule.runOnIdle { state.value = state.value.copy(isSyncing = true) }
        composeRule.runOnIdle { state.value = state.value.copy(isSyncing = false) }
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()
    }

    private fun scrollToLastItem(tag: String) {
        composeRule.onNodeWithTag("vault_home_list").performScrollToNode(hasTestTag(tag))
        composeRule.onNodeWithTag(tag).assertIsDisplayed()
    }

    private fun contentWithManyItems(): VaultHomeUiState {
        val content = vaultHomeVisualState(VaultHomeVisualScenario.Content)
        val item = content.items.first()
        return content.copy(
            items = List(30) { index ->
                item.copy(logicalItemId = UUID(0L, 1_000L + index), displayHint = "Synthetic item $index")
            },
        )
    }

    @Test
    fun syncErrorBannerTakesPriorityOverPendingChanges() {
        val state = mutableStateOf(
            vaultHomeVisualState(VaultHomeVisualScenario.OfflineRetryable).copy(isDirty = true),
        )
        setVaultHomeContent(state)

        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()
        composeRule.onNodeWithText(
            targetContext().getString(CoreUiR.string.sync_error_offline_timeout),
        ).assertIsDisplayed()
        composeRule.onNodeWithText(
            targetContext().getString(VaultR.string.vault_home_sync_pending_description),
        ).assertDoesNotExist()
    }

    @Test
    fun dismissingSyncErrorRestoresSyncFocusAndNextCycleRedisplaysIt() {
        val state = mutableStateOf(
            vaultHomeVisualState(VaultHomeVisualScenario.OfflineRetryable),
        )
        val dismissLabel = targetContext().getString(CoreUiR.string.design_system_dismiss_notice)
        setVaultHomeContent(state)

        composeRule.onNodeWithContentDescription(dismissLabel).assertIsDisplayed().performClick()
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertDoesNotExist()
        composeRule.onNodeWithTag(SYNC_TAG).assertIsFocused()

        composeRule.runOnIdle {
            state.value = state.value.copy(isSyncing = true)
        }
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertDoesNotExist()
        composeRule.runOnIdle {
            state.value = state.value.copy(isSyncing = false)
        }
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()
    }

    @Test
    fun changedPendingDraftIdentityRedisplaysDismissedBanner() {
        val state = mutableStateOf(
            vaultHomeVisualState(VaultHomeVisualScenario.MixedDraftTypes),
        )
        val dismissLabel = targetContext().getString(CoreUiR.string.design_system_dismiss_notice)
        setVaultHomeContent(state)

        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(dismissLabel).performClick()
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertDoesNotExist()

        composeRule.runOnIdle {
            state.value = state.value.copy(items = state.value.items.dropLast(1))
        }
        composeRule.onNodeWithTag(SYNC_FEEDBACK_TAG).assertIsDisplayed()
    }

    @Test
    fun spanishRetryActionHasLocalizedSyncLabel() {
        setVaultHomeContent(
            uiState = mutableStateOf(
                vaultHomeVisualState(VaultHomeVisualScenario.OfflineRetryable),
            ),
            localeTag = "es",
        )
        composeRule.onNodeWithContentDescription(
            targetContext().createConfigurationContext(
                android.content.res.Configuration(targetContext().resources.configuration).apply {
                    setLocale(Locale.forLanguageTag("es"))
                },
            ).getString(VaultR.string.vault_home_retry_sync),
        ).assertIsDisplayed()
    }

    @Test
    fun draftRowsExposeTypeAndConflictStateWithoutRawDiagnostic() {
        val state = mutableStateOf(
            vaultHomeVisualState(VaultHomeVisualScenario.MixedDraftTypes),
        )
        setVaultHomeContent(state)

        assertStateDescriptionContains(CREATE_DRAFT_TAG, "create")
        assertStateDescriptionContains(CREATE_DRAFT_TAG, "pending")
        assertStateDescriptionContains(UPDATE_DRAFT_TAG, "update")
        assertStateDescriptionContains(UPDATE_DRAFT_TAG, "pending")
        assertFalse(composeRule.onRoot(useUnmergedTree = true).printToString().contains(DRAFT_DIAGNOSTIC))
        assertStateDescriptionContains(DELETE_DRAFT_TAG, "delete")
        assertStateDescriptionContains(DELETE_DRAFT_TAG, "pending")

        composeRule.runOnIdle {
            state.value = vaultHomeVisualState(VaultHomeVisualScenario.ConflictFocus)
        }
        assertStateDescriptionContains(CONFLICT_ITEM_TAG, "conflict")
        val conflictStateDescription = composeRule.onNodeWithTag(CONFLICT_ITEM_TAG)
            .performScrollTo()
            .fetchSemanticsNode()
            .config[SemanticsProperties.StateDescription]
        assertTrue(conflictStateDescription.contains("update", ignoreCase = true))
        assertFalse(conflictStateDescription.contains("pending", ignoreCase = true))

        val semantics = composeRule.onRoot(useUnmergedTree = true).printToString()
        assertFalse(semantics.contains(DRAFT_DIAGNOSTIC))
    }

    @Test
    fun draftAndConflictChipsAreExclusiveAtTitleEndAndRowsRemainClickable() {
        val state = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.MixedDraftTypes))
        val actions = mutableListOf<String>()
        setVaultHomeContent(
            uiState = state,
            onEditPassword = { actions += "password:$it" },
            onEditNote = { actions += "note:$it" },
        )

        val draftRows = listOf(
            Triple(
                UUID.fromString("00000000-0000-0000-0000-000000000201"),
                CREATE_DRAFT_TAG,
                "password:00000000-0000-0000-0000-000000000201",
            ),
            Triple(
                UUID.fromString("00000000-0000-0000-0000-000000000202"),
                UPDATE_DRAFT_TAG,
                "password:00000000-0000-0000-0000-000000000202",
            ),
            Triple(
                UUID.fromString("00000000-0000-0000-0000-000000000203"),
                DELETE_DRAFT_TAG,
                "note:00000000-0000-0000-0000-000000000203",
            ),
        )
        draftRows.forEach { (id, itemTag, expectedAction) ->
            composeRule.onNodeWithTag(itemTag).performScrollTo()
            val itemAncestor = hasAnyAncestor(hasTestTag(itemTag))
            val draftChip = hasTestTag(itemDraftStatusTag(id)) and itemAncestor
            val conflictChip = hasTestTag(itemConflictStatusTag(id)) and itemAncestor
            composeRule.onAllNodes(draftChip, useUnmergedTree = true).assertCountEquals(1)
            composeRule.onAllNodes(conflictChip, useUnmergedTree = true).assertCountEquals(0)

            val chip = composeRule.onNode(draftChip, useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
            val subtitle = composeRule.onNodeWithTag(
                itemSubtitleTag(id),
                useUnmergedTree = true,
            ).performScrollTo()
            assertTrue(
                "Draft chip must stay above the subtitle",
                chip.fetchSemanticsNode().boundsInRoot.bottom <=
                    subtitle.fetchSemanticsNode().boundsInRoot.top,
            )
            assertFalse(chip.fetchSemanticsNode().config.contains(SemanticsActions.OnClick))

            composeRule.onNodeWithTag(itemTag).assertHasClickAction().performClick()
            assertEquals(expectedAction, actions.last())
        }

        composeRule.runOnIdle {
            state.value = vaultHomeVisualState(VaultHomeVisualScenario.ConflictFocus)
        }
        val conflictId = UUID.fromString("00000000-0000-0000-0000-000000000204")
        composeRule.onNodeWithTag(CONFLICT_ITEM_TAG).performScrollTo()
        val conflictAncestor = hasAnyAncestor(hasTestTag(CONFLICT_ITEM_TAG))
        val conflictChip = hasTestTag(itemConflictStatusTag(conflictId)) and
            conflictAncestor
        val draftChip = hasTestTag(itemDraftStatusTag(conflictId)) and
            conflictAncestor
        composeRule.onAllNodes(conflictChip, useUnmergedTree = true).assertCountEquals(1)
        composeRule.onAllNodes(draftChip, useUnmergedTree = true).assertCountEquals(0)

        val visibleConflictChip = composeRule.onNode(conflictChip, useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        val conflictSubtitle = composeRule.onNodeWithTag(
            itemSubtitleTag(conflictId),
            useUnmergedTree = true,
        ).performScrollTo()
        assertTrue(
            "Conflict chip must stay above the subtitle",
            visibleConflictChip.fetchSemanticsNode().boundsInRoot.bottom <=
                conflictSubtitle.fetchSemanticsNode().boundsInRoot.top,
        )
        assertFalse(visibleConflictChip.fetchSemanticsNode().config.contains(SemanticsActions.OnClick))
        composeRule.onNodeWithTag(CONFLICT_ITEM_TAG).assertHasClickAction().performClick()
        assertEquals("password:00000000-0000-0000-0000-000000000204", actions.last())

        composeRule.runOnIdle {
            state.value = vaultHomeVisualState(VaultHomeVisualScenario.Content)
        }
        val normalId = UUID.fromString("00000000-0000-0000-0000-000000000101")
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).performScrollTo()
        val normalAncestor = hasAnyAncestor(hasTestTag(PASSWORD_ITEM_TAG))
        composeRule.onAllNodes(
            hasTestTag(itemDraftStatusTag(normalId)) and normalAncestor,
            useUnmergedTree = true,
        ).assertCountEquals(0)
        composeRule.onAllNodes(
            hasTestTag(itemConflictStatusTag(normalId)) and normalAncestor,
            useUnmergedTree = true,
        ).assertCountEquals(0)
    }

    @Test
    fun longDraftTitleWrapsBesideChipAtTwoHundredPercent() {
        val state = vaultHomeVisualState(VaultHomeVisualScenario.MixedDraftTypes)
            .let { current ->
                current.copy(
                    items = current.items.map { item ->
                        if (item.logicalItemId.toString().endsWith("202")) {
                            item.copy(
                                displayHint = "Example account with a long title",
                            )
                        } else {
                            item
                        }
                    },
                )
            }
        val updatedId = UUID.fromString("00000000-0000-0000-0000-000000000202")
        setVaultHomeContent(
            uiState = mutableStateOf(state),
            localeTag = "es",
            fontScale = 2f,
            mediumWindowWidth = 320.dp,
        )

        composeRule.onNodeWithTag(itemTag(updatedId.toString())).performScrollTo()
        val title = composeRule.onNodeWithTag(
            itemTitleTag(updatedId),
            useUnmergedTree = true,
        ).assertIsDisplayed()
        val titleLayouts = mutableListOf<TextLayoutResult>()
        title.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(titleLayouts) }
        assertTrue("Long title must wrap at 200% font scale", titleLayouts.single().lineCount > 1)
        assertEquals(2, titleLayouts.single().lineCount)
        assertTrue("Truncated title must end with an ellipsis", titleLayouts.single().isLineEllipsized(1))

        val chip = composeRule.onNodeWithTag(
            itemDraftStatusTag(updatedId),
            useUnmergedTree = true,
        ).assertIsDisplayed()
        val subtitle = composeRule.onNodeWithTag(
            itemSubtitleTag(updatedId),
            useUnmergedTree = true,
        )
        assertTrue(
            "Draft chip must remain beside the title without overlap",
            title.fetchSemanticsNode().boundsInRoot.right <=
                chip.fetchSemanticsNode().boundsInRoot.left,
        )
        assertTrue(
            "Subtitle must follow both header elements",
            subtitle.fetchSemanticsNode().boundsInRoot.top >=
                maxOf(title.fetchSemanticsNode().boundsInRoot.bottom,
                    chip.fetchSemanticsNode().boundsInRoot.bottom),
        )
    }

    @Test
    fun selectingRowsDispatchesTheMatchingIdAndItemType() {
        val actions = mutableListOf<String>()
        setVaultHomeContent(
            uiState = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content)),
            onEditPassword = { actions += "password:$it" },
            onEditNote = { actions += "note:$it" },
        )

        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).performClick()
        composeRule.onNodeWithTag(NOTE_ITEM_TAG).performScrollTo().performClick()

        assertEquals(
            listOf(
                "password:00000000-0000-0000-0000-000000000101",
                "note:00000000-0000-0000-0000-000000000102",
            ),
            actions,
        )
    }

    @Test
    fun createSheetOpensClosesAndDispatchesEachCreateCallbackOnce() {
        val actions = mutableListOf<String>()
        setVaultHomeContent(
            uiState = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content)),
            onCreatePassword = { actions += "password" },
            onCreateNote = { actions += "note" },
        )

        composeRule.onNodeWithTag(CREATE_TAG)
            .performSemanticsAction(SemanticsActions.RequestFocus) { it() }
            .assertIsFocused()
            .performClick()
        composeRule.onNodeWithTag(CREATE_SHEET_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(CLOSE_CREATE_SHEET_TAG).performClick()
        composeRule.onNodeWithTag(CREATE_SHEET_TAG).assertDoesNotExist()
        waitForCreateActionFocus()

        composeRule.onNodeWithTag(CREATE_TAG).performClick()
        composeRule.onNodeWithTag(CREATE_PASSWORD_TAG).performClick()
        composeRule.waitUntil(5_000) { actions.size == 1 }
        assertEquals(listOf("password"), actions)
        composeRule.onNodeWithTag(CREATE_SHEET_TAG).assertDoesNotExist()

        composeRule.onNodeWithTag(CREATE_TAG).performClick()
        composeRule.onNodeWithTag(CREATE_NOTE_TAG).performClick()
        composeRule.waitUntil(5_000) { actions.size == 2 }
        assertEquals(listOf("password", "note"), actions)
        composeRule.onNodeWithTag(CREATE_SHEET_TAG).assertDoesNotExist()
    }

    @Test
    fun initiallyVisibleCreateSheetIsTheProductionPanelAndCanClose() {
        setVaultHomeContent(
            uiState = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.CreateSheet)),
            initialCreateSheetVisible = true,
        )

        composeRule.onNodeWithTag(CREATE_SHEET_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(CLOSE_CREATE_SHEET_TAG).performClick()
        composeRule.onNodeWithTag(CREATE_SHEET_TAG).assertDoesNotExist()
    }

    @Test
    fun backDismissesCreateSheetAndRestoresCreateActionFocus() {
        setVaultHomeContent(mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content)))
        composeRule.onNodeWithTag(CREATE_TAG).performClick()
        composeRule.onNodeWithTag(CREATE_SHEET_TAG).assertIsDisplayed()
        androidx.test.espresso.Espresso.pressBack()
        composeRule.onNodeWithTag(CREATE_SHEET_TAG).assertDoesNotExist()
        waitForCreateActionFocus()
    }

    @Test
    fun twoHundredPercentSpanishKeepsPrimaryActionsAndDraftRowsReachable() {
        setVaultHomeContent(
            uiState = mutableStateOf(
                vaultHomeVisualState(VaultHomeVisualScenario.MixedDraftTypes),
            ),
            localeTag = "es",
            fontScale = 2f,
        )

        composeRule.onNodeWithTag(SCREEN_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(CREATE_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(SYNC_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag("vault_home_list").performScrollToNode(hasTestTag(DELETE_DRAFT_TAG))
        composeRule.onNodeWithTag(DELETE_DRAFT_TAG).assertIsDisplayed()
    }

    @Test
    fun mediumWindowConfigurationKeepsSyncAndCreateActionsReachable() {
        setVaultHomeContent(
            uiState = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content)),
            mediumWindowWidth = 700.dp,
            mediumWindowHeight = 480.dp,
        )

        composeRule.onNodeWithTag(SCREEN_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(CREATE_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(SYNC_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(PASSWORD_ITEM_TAG).assertIsDisplayed()
    }

    @Test
    fun successSnackbarIsTransitionOnlyAndRepeatedSameResultIsShownAgain() {
        val success = VaultSyncResult.Success(
            uploadedCount = 1,
            downloadedCount = 2,
            conflictCount = 0,
        )
        val state = mutableStateOf(
            vaultHomeVisualState(VaultHomeVisualScenario.Content).copy(lastSyncResult = success),
        )
        val syncRequests = mutableListOf<Unit>()
        val compositionGeneration = mutableStateOf(0)
        val accessibilityManager = RecordingAccessibilityManager()
        setVaultHomeContent(
            uiState = state,
            onSyncNow = {
                syncRequests += Unit
                state.value = state.value.copy(isSyncing = true)
            },
            accessibilityManager = accessibilityManager,
            compositionGeneration = compositionGeneration,
        )

        composeRule.onNodeWithTag(SYNC_RESULT_TAG).assertDoesNotExist()
        runManualSyncAndComplete(state, success, syncRequests)
        assertEquals(1, syncRequests.size)
        composeRule.onNodeWithTag(SYNC_RESULT_TAG).assertIsDisplayed()
        composeRule.runOnIdle {
            assertTrue(accessibilityManager.requests.any { it.containsText })
        }

        val recommendedTimeout = accessibilityManager.requests.last().originalTimeoutMillis + 10_000L
        composeRule.mainClock.advanceTimeBy(accessibilityManager.requests.last().originalTimeoutMillis + 1_000L)
        composeRule.onNodeWithTag(SYNC_RESULT_TAG).assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(recommendedTimeout)
        composeRule.onNodeWithTag(SYNC_RESULT_TAG).assertDoesNotExist()
        composeRule.runOnIdle {
            compositionGeneration.value += 1
        }
        composeRule.onNodeWithTag(SYNC_RESULT_TAG).assertDoesNotExist()

        runManualSyncAndComplete(state, success, syncRequests)
        assertEquals(2, syncRequests.size)
        composeRule.onNodeWithTag(SYNC_RESULT_TAG).assertIsDisplayed()
        composeRule.onAllNodesWithTag(SYNC_RESULT_TAG).assertCountEquals(1)
        composeRule.runOnIdle { state.value = state.value.copy(isSyncing = true) }
        composeRule.runOnIdle { state.value = state.value.copy(isSyncing = false) }
        composeRule.onNodeWithTag(SYNC_RESULT_TAG).assertDoesNotExist()
    }

    @Test
    fun successSnackbarUsesReadableInverseColorsInDarkTheme() {
        val success = VaultSyncResult.Success(
            uploadedCount = 1,
            downloadedCount = 2,
            conflictCount = 0,
        )
        val state = mutableStateOf(
            vaultHomeVisualState(VaultHomeVisualScenario.Content).copy(lastSyncResult = success),
        )
        val syncRequests = mutableListOf<Unit>()
        var expectedContentColor = Color.Unspecified
        val layouts = mutableListOf<TextLayoutResult>()

        composeRule.setContent {
            VaultHomeVisualTheme(mode = AppearanceMode.Dark) {
                expectedContentColor = SafeCubeDarkColorScheme.inverseOnSurface
                ResilienceVaultHomeContent(
                    uiState = state.value,
                    onCreatePassword = {},
                    onCreateNote = {},
                    onEditPassword = {},
                    onEditNote = {},
                    onVault = {},
                    onSettings = {},
                    onSyncNow = {
                        syncRequests += Unit
                        state.value = state.value.copy(isSyncing = true)
                    },
                    modifier = Modifier,
                )
            }
        }

        runManualSyncAndComplete(state, success, syncRequests)

        val successMessage = targetContext().getString(VaultR.string.vault_home_sync_completed)
        composeRule.onNodeWithText(successMessage).performSemanticsAction(
            SemanticsActions.GetTextLayoutResult,
        ) { action -> action(layouts) }
        assertTrue("Snackbar text must expose its rendered layout", layouts.isNotEmpty())
        layouts.forEach { layout ->
            assertEquals(expectedContentColor, layout.layoutInput.style.color)
        }
    }

    @Test
    fun successSnackbarUsesLightBackgroundAndDarkTextWhenFollowingSystemDarkMode() {
        val success = VaultSyncResult.Success(1, 2, 0)
        val state = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content))
        val requests = mutableListOf<Unit>()
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                VaultHomeVisualTheme(mode = AppearanceMode.System) {
                    ResilienceVaultHomeContent(
                        uiState = state.value,
                        onCreatePassword = {}, onCreateNote = {},
                        onEditPassword = {}, onEditNote = {},
                        onVault = {}, onSettings = {},
                        onSyncNow = {
                            requests += Unit
                            state.value = state.value.copy(isSyncing = true)
                        },
                    )
                }
            }
        }
        runManualSyncAndComplete(state, success, requests)

        val successMessage = targetContext().getString(VaultR.string.vault_home_sync_completed)
        composeRule.onNodeWithText(successMessage).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
            action -> action(layouts)
        }
        val scheme = SafeCubeDarkColorScheme
        assertTrue(layouts.isNotEmpty())
        layouts.forEach { assertEquals(scheme.inverseOnSurface, it.layoutInput.style.color) }
        val contrast = (scheme.inverseSurface.luminance() + 0.05f) /
            (scheme.inverseOnSurface.luminance() + 0.05f)
        assertTrue("The inverse snackbar pair must retain AA text contrast", contrast >= 4.5f)

        val image = composeRule.onNodeWithTag(SYNC_RESULT_TAG).captureToImage()
        val pixels = IntArray(image.width * image.height).also { image.readPixels(it) }
        assertTrue("Snackbar must render its light inverse surface", pixels.contains(scheme.inverseSurface.toArgb()))
        assertTrue("Snackbar content must render dark foreground pixels", pixels.contains(scheme.inverseOnSurface.toArgb()))
    }

    @Test
    fun syncSnackbarFitsContentAndKeepsMessageCentered() {
        val state = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content))
        val requests = mutableListOf<Unit>()
        setVaultHomeContent(
            uiState = state,
            onSyncNow = {
                requests += Unit
                state.value = state.value.copy(isSyncing = true)
            },
            localeTag = "es",
            mode = AppearanceMode.Dark,
            fontScale = 2f,
        )
        val configuration = Configuration(targetContext().resources.configuration).apply {
            setLocale(Locale.forLanguageTag("es"))
        }
        val resources = targetContext().createConfigurationContext(configuration).resources
        runManualSyncAndComplete(state, VaultSyncResult.Success(0, 0, 0), requests)

        val screen = composeRule.onNodeWithTag(SCREEN_TAG).fetchSemanticsNode().boundsInRoot
        val shortSnackbar = composeRule.onNodeWithTag(SYNC_RESULT_TAG).fetchSemanticsNode().boundsInRoot
        val successMessage = composeRule.onNodeWithText(resources.getString(VaultR.string.vault_home_sync_completed))
            .fetchSemanticsNode().boundsInRoot
        assertTrue("Short feedback should shrink to content", shortSnackbar.width < screen.width * 0.8f)
        assertTrue(abs(shortSnackbar.center.x - screen.center.x) <= 2f)
        assertTrue(abs(successMessage.center.x - shortSnackbar.center.x) <= 2f)
        saveSnackbarSizingEvidence("m143-snackbar-short.png")

        runManualSyncAndComplete(state, VaultSyncResult.Success(1, 2, 1), requests)
        val snackbar = composeRule.onNodeWithTag(SYNC_RESULT_TAG).fetchSemanticsNode().boundsInRoot
        assertTrue(snackbar.width > shortSnackbar.width)
        assertTrue(snackbar.left >= screen.left && snackbar.right <= screen.right)
        val conflictMessage = composeRule.onNodeWithText(
            resources.getString(VaultR.string.vault_home_sync_review_conflicts),
        ).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(abs(conflictMessage.center.x - snackbar.center.x) <= 2f)
        saveSnackbarSizingEvidence("m143-snackbar-wrapped.png")
    }

    private fun saveSnackbarSizingEvidence(name: String) {
        val image = composeRule.onNodeWithTag(SCREEN_TAG).captureToImage().asAndroidBitmap()
        File(targetContext().cacheDir, name).outputStream().use {
            image.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test
    fun syncSnackbarUsesOnlyTwoMessagesInEnglish() {
        assertSyncSnackbarMessages(localeTag = "en", mode = AppearanceMode.Light)
    }

    @Test
    fun syncSnackbarUsesOnlyTwoMessagesInSpanishDarkTheme() {
        assertSyncSnackbarMessages(localeTag = "es", mode = AppearanceMode.Dark)
    }

    private fun assertSyncSnackbarMessages(localeTag: String, mode: AppearanceMode) {
        val state = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content))
        val requests = mutableListOf<Unit>()
        setVaultHomeContent(
            uiState = state,
            onSyncNow = {
                requests += Unit
                state.value = state.value.copy(isSyncing = true)
            },
            localeTag = localeTag,
            mode = mode,
        )
        val configuration = Configuration(targetContext().resources.configuration).apply {
            setLocale(Locale.forLanguageTag(localeTag))
        }
        val resources = targetContext().createConfigurationContext(configuration).resources
        val results = listOf(
            VaultSyncResult.Success(0, 0, 0),
            VaultSyncResult.Success(2, 0, 0),
            VaultSyncResult.Success(0, 2, 0),
            VaultSyncResult.Success(0, 0, 2),
            VaultSyncResult.Success(1, 2, 0),
            VaultSyncResult.Success(1, 0, 2),
            VaultSyncResult.Success(0, 1, 2),
            VaultSyncResult.Success(1, 2, 3),
        )
        results.forEach { result ->
            runManualSyncAndComplete(state, result, requests)
            composeRule.onNodeWithTag(SYNC_RESULT_TAG).assertIsDisplayed()
            val expectedMessage = if (result.conflictCount > 0) {
                resources.getString(VaultR.string.vault_home_sync_review_conflicts)
            } else {
                resources.getString(VaultR.string.vault_home_sync_completed)
            }
            composeRule.onNodeWithText(expectedMessage).assertIsDisplayed()
            val hiddenMessage = if (result.conflictCount > 0) {
                resources.getString(VaultR.string.vault_home_sync_completed)
            } else {
                resources.getString(VaultR.string.vault_home_sync_review_conflicts)
            }
            composeRule.onNodeWithText(hiddenMessage).assertDoesNotExist()
            listOf(
                CoreUiR.plurals.sync_uploaded_count,
                CoreUiR.plurals.sync_downloaded_count,
                CoreUiR.plurals.sync_conflict_count,
            ).forEach { plural ->
                composeRule.onNodeWithText(resources.getQuantityString(plural, 1, 1)).assertDoesNotExist()
            }
        }
        assertEquals(results.size, requests.size)
    }

    @Test
    fun conflictSnackbarMessageAndIconUseReadableErrorColorInLightTheme() {
        assertSnackbarConflictColors(AppearanceMode.Light)
    }

    @Test
    fun conflictSnackbarMessageAndIconUseReadableErrorColorInDarkTheme() {
        assertSnackbarConflictColors(AppearanceMode.Dark)
    }

    private fun assertSnackbarConflictColors(mode: AppearanceMode) {
        val state = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content))
        val requests = mutableListOf<Unit>()
        var expectedError = Color.Unspecified
        var expectedBackground = Color.Unspecified
        composeRule.setContent {
            VaultHomeVisualTheme(mode = mode) {
                expectedError = SafeCubeSnackbarDefaults.errorContentColor
                expectedBackground = MaterialTheme.colorScheme.inverseSurface
                ResilienceVaultHomeContent(
                    uiState = state.value,
                    onCreatePassword = {}, onCreateNote = {},
                    onEditPassword = {}, onEditNote = {},
                    onVault = {}, onSettings = {},
                    onSyncNow = {
                        requests += Unit
                        state.value = state.value.copy(isSyncing = true)
                    },
                )
            }
        }
        runManualSyncAndComplete(state, VaultSyncResult.Success(1, 2, 1), requests)

        val errorLayouts = mutableListOf<TextLayoutResult>()
        val conflict = targetContext().getString(VaultR.string.vault_home_sync_review_conflicts)
        composeRule.onNodeWithText(conflict).performSemanticsAction(SemanticsActions.GetTextLayoutResult) {
            action -> action(errorLayouts)
        }
        val approvedError = if (mode == AppearanceMode.Dark) {
            SafeCubeLightColorScheme.error
        } else {
            SafeCubeDarkColorScheme.error
        }
        assertEquals(approvedError, expectedError)
        assertTrue(errorLayouts.isNotEmpty())
        errorLayouts.forEach { assertEquals(expectedError, it.layoutInput.style.color) }
        val luminances = listOf(expectedError.luminance(), expectedBackground.luminance())
        assertTrue((luminances.max() + 0.05f) / (luminances.min() + 0.05f) >= 4.5f)

        val snackbarImage = composeRule.onNodeWithTag(SYNC_RESULT_TAG).captureToImage()
        val pixels = IntArray(snackbarImage.width * snackbarImage.height).also { snackbarImage.readPixels(it) }
        assertTrue("Conflict icon must use the same error tint as its label", pixels.contains(expectedError.toArgb()))
    }

    @Test
    fun ignoredManualRequestDoesNotAnnounceALaterAutomaticSync() {
        val state = mutableStateOf(vaultHomeVisualState(VaultHomeVisualScenario.Content))
        setVaultHomeContent(state)
        composeRule.onNodeWithTag(SYNC_TAG).performClick()
        composeRule.mainClock.advanceTimeBy(64)
        composeRule.runOnIdle { state.value = state.value.copy(isSyncing = true) }
        composeRule.runOnIdle {
            state.value = state.value.copy(
                isSyncing = false,
                lastSyncResult = VaultSyncResult.Success(1, 0, 0),
            )
        }
        composeRule.onNodeWithTag(SYNC_RESULT_TAG).assertDoesNotExist()
    }

    private fun assertStateDescriptionContains(tag: String, expected: String) {
        composeRule.onNodeWithTag("vault_home_list").performScrollToNode(hasTestTag(tag))
        val stateDescription = composeRule.onNodeWithTag(tag)
            .performScrollTo()
            .fetchSemanticsNode()
            .config[SemanticsProperties.StateDescription]
        assertTrue(
            "Expected $tag stateDescription '$stateDescription' to contain '$expected'",
            stateDescription.contains(expected, ignoreCase = true),
        )
    }

    private fun runManualSyncAndComplete(
        state: androidx.compose.runtime.MutableState<VaultHomeUiState>,
        result: VaultSyncResult,
        syncRequests: MutableList<Unit>,
    ) {
        val expectedRequestCount = syncRequests.size + 1
        composeRule.onNodeWithTag(SYNC_TAG).performClick()
        composeRule.runOnIdle {
            state.value = state.value.copy(isSyncing = true)
        }
        composeRule.runOnIdle {
            state.value = state.value.copy(isSyncing = false, lastSyncResult = result)
        }
        assertEquals(expectedRequestCount, syncRequests.size)
    }

    private fun setVaultHomeContent(
        uiState: State<VaultHomeUiState>,
        onCreatePassword: () -> Unit = {},
        onCreateNote: () -> Unit = {},
        onEditPassword: (UUID) -> Unit = {},
        onEditNote: (UUID) -> Unit = {},
        onSyncNow: () -> Unit = {},
        initialCreateSheetVisible: Boolean = false,
        localeTag: String = "en",
        mode: AppearanceMode = AppearanceMode.Light,
        fontScale: Float = 1f,
        mediumWindowWidth: Dp? = null,
        mediumWindowHeight: Dp? = null,
        accessibilityManager: AccessibilityManager? = null,
        compositionGeneration: State<Int>? = null,
    ) {
        composeRule.setContent {
            VaultHomeVisualTheme(
                mode = mode,
                localeTag = localeTag,
                fontScale = fontScale,
                windowWidthDp = mediumWindowWidth?.value?.toInt(),
                windowHeightDp = mediumWindowHeight?.value?.toInt(),
            ) {
                val renderContent: @Composable () -> Unit = {
                    ResilienceVaultHomeContent(
                        uiState = uiState.value,
                        onCreatePassword = onCreatePassword,
                        onCreateNote = onCreateNote,
                        onEditPassword = onEditPassword,
                        onEditNote = onEditNote,
                        onVault = {},
                        onSettings = {},
                        onSyncNow = onSyncNow,
                        modifier = Modifier,
                        initialCreateSheetVisible = initialCreateSheetVisible,
                    )
                }
                val providedContent: @Composable () -> Unit = {
                    if (accessibilityManager == null) {
                        renderContent()
                    } else {
                        CompositionLocalProvider(
                            LocalAccessibilityManager provides accessibilityManager,
                            content = renderContent,
                        )
                    }
                }
                key(compositionGeneration?.value ?: 0) { providedContent() }
            }
        }
    }

    private fun waitForCreateActionFocus() {
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onNodeWithTag(CREATE_TAG)
                .fetchSemanticsNode()
                .config[SemanticsProperties.Focused]
        }
        composeRule.onNodeWithTag(CREATE_TAG).assertIsFocused()
    }

    private fun targetContext() =
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext

}

private data class TimeoutRequest(
    val originalTimeoutMillis: Long,
    val containsIcons: Boolean,
    val containsText: Boolean,
    val containsControls: Boolean,
)

private class RecordingAccessibilityManager : AccessibilityManager {
    val requests = mutableListOf<TimeoutRequest>()

    override fun calculateRecommendedTimeoutMillis(
        originalTimeoutMillis: Long,
        containsIcons: Boolean,
        containsText: Boolean,
        containsControls: Boolean,
    ): Long {
        requests += TimeoutRequest(
            originalTimeoutMillis = originalTimeoutMillis,
            containsIcons = containsIcons,
            containsText = containsText,
            containsControls = containsControls,
        )
        return originalTimeoutMillis + 10_000L
    }
}

private fun itemTag(id: String) = "vault_home_item_$id"
private fun itemTitleTag(id: UUID) = "vault_home_item_title_$id"
private fun itemSubtitleTag(id: UUID) = "vault_home_item_subtitle_$id"
private fun itemDraftStatusTag(id: UUID) = "vault_home_item_draft_status_$id"
private fun itemConflictStatusTag(id: UUID) = "vault_home_item_conflict_status_$id"
