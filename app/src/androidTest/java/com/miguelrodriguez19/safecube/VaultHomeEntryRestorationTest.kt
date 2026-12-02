package com.miguelrodriguez19.safecube

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.miguelrodriguez19.safecube.app.testsupport.visual.VaultHomeVisualScenario
import com.miguelrodriguez19.safecube.app.testsupport.visual.VaultHomeVisualTheme
import com.miguelrodriguez19.safecube.app.testsupport.visual.vaultHomeVisualState
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.state.VaultHomeUiState
import com.miguelrodriguez19.safecube.feature.vault.testsupport.ResilienceVaultHomeContent
import java.time.Instant
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VaultHomeEntryRestorationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun returningFromEditorRestoresScrollPositionAndOffsetWithoutBanner() {
        assertEditorReturnRestoresPosition(hasExistingBanner = false)
    }

    @Test
    fun returningFromEditorDoesNotRevealAnAlreadyVisibleBannerOrResetScroll() {
        assertEditorReturnRestoresPosition(hasExistingBanner = true)
    }

    private fun assertEditorReturnRestoresPosition(hasExistingBanner: Boolean) {
        val routeHome = mutableStateOf(true)
        val observedListState = mutableStateOf<LazyListState?>(null)
        val scrollRequest = mutableStateOf<ScrollRequest?>(null)
        val state = thirtyItemState(hasExistingBanner)
        val targetItemId = state.items[15].logicalItemId
        val targetItemTag = "vault_home_item_$targetItemId"

        composeRule.setContent {
            VaultHomeVisualTheme(mode = com.miguelrodriguez19.safecube.core.ui.theme.AppearanceMode.Light) {
                HomeEntryHarness(
                    showHome = routeHome,
                    uiState = state,
                    scrollRequest = scrollRequest,
                    observedListState = observedListState,
                )
            }
        }

        val targetListIndex = 16 + if (hasExistingBanner) 1 else 0
        composeRule.runOnIdle {
            scrollRequest.value = ScrollRequest(targetListIndex, 43)
        }
        composeRule.waitForIdle()
        var beforeReturn = 0 to 0
        composeRule.runOnIdle {
            beforeReturn = observedListState.value!!.firstVisibleItemIndex to
                observedListState.value!!.firstVisibleItemScrollOffset
        }
        assertEquals(targetListIndex, beforeReturn.first)
        assertTrue("Test must exercise a non-zero list offset", beforeReturn.second > 0)

        composeRule.onNodeWithTag(targetItemTag).performClick()
        composeRule.onNodeWithTag(EDITOR_TAG).assertIsDisplayed()
        composeRule.onNodeWithTag(RETURN_TAG).performClick()
        composeRule.waitForIdle()

        var afterReturn = 0 to 0
        composeRule.runOnIdle {
            afterReturn = observedListState.value!!.firstVisibleItemIndex to
                observedListState.value!!.firstVisibleItemScrollOffset
        }
        assertEquals(beforeReturn, afterReturn)
        composeRule.onNodeWithTag(targetItemTag).assertIsDisplayed()
    }

    private fun thirtyItemState(hasExistingBanner: Boolean): VaultHomeUiState {
        val base = vaultHomeVisualState(
            if (hasExistingBanner) VaultHomeVisualScenario.OfflineRetryable
            else VaultHomeVisualScenario.Content,
        )
        val template = base.items.first()
        return base.copy(
            items = (0 until 30).map { index ->
                template.copy(
                    logicalItemId = UUID(0L, 100L + index),
                    displayHint = "synthetic-item-${index.toString().padStart(2, '0')}",
                    updatedAt = Instant.parse("2025-01-01T00:00:00Z"),
                )
            },
        )
    }

    private data class ScrollRequest(val index: Int, val offset: Int)

    @Composable
    private fun HomeEntryHarness(
        showHome: androidx.compose.runtime.MutableState<Boolean>,
        uiState: VaultHomeUiState,
        scrollRequest: androidx.compose.runtime.MutableState<ScrollRequest?>,
        observedListState: androidx.compose.runtime.MutableState<LazyListState?>,
    ) {
        val stateHolder = rememberSaveableStateHolder()
        if (showHome.value) {
            stateHolder.SaveableStateProvider(HOME_ENTRY_KEY) {
                val listState = rememberLazyListState()
                SideEffect { observedListState.value = listState }
                LaunchedEffect(scrollRequest.value) {
                    val request = scrollRequest.value ?: return@LaunchedEffect
                    listState.scrollToItem(request.index, request.offset)
                    scrollRequest.value = null
                }
                ResilienceVaultHomeContent(
                    uiState = uiState,
                    onCreatePassword = {},
                    onCreateNote = {},
                    onEditPassword = { showHome.value = false },
                    onEditNote = { showHome.value = false },
                    onVault = {},
                    onSettings = {},
                    onSyncNow = {},
                    listState = listState,
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Text("Synthetic editor", modifier = Modifier.testTag(EDITOR_TAG))
                Button(onClick = { showHome.value = true }, modifier = Modifier.testTag(RETURN_TAG)) {
                    Text("Return to Home")
                }
            }
        }
    }

    private companion object {
        const val HOME_ENTRY_KEY = "synthetic-home-entry"
        const val EDITOR_TAG = "synthetic_editor"
        const val RETURN_TAG = "synthetic_return_home"
    }
}
