package com.miguelrodriguez19.safecube

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeFloatingActionButton
import com.miguelrodriguez19.safecube.core.ui.component.layout.SafeCubeScaffold
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceMode
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceSettings
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import com.miguelrodriguez19.safecube.feature.vault.presentation.shared.navigation.AppTab
import com.miguelrodriguez19.safecube.feature.vault.presentation.shared.navigation.NavigationBar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VaultHomeShellSemanticsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun floatingActionButtonIsAccessibleFocusedAndAboveBottomNavigation() {
        val focusRequester = FocusRequester()
        var clickCount = 0

        composeRule.setContent {
            SafeCubeTheme(
                appearance = AppearanceSettings(
                    mode = AppearanceMode.Light,
                    dynamicColorEnabled = false,
                ),
            ) {
                SafeCubeScaffold(
                    bottomBar = {
                        Box(modifier = Modifier.fillMaxWidth().testTag(NAVIGATION_TAG)) {
                            NavigationBar(
                                selectedTab = AppTab.Vault,
                                onTabSelected = {},
                            )
                        }
                    },
                    floatingActionButton = {
                        SafeCubeFloatingActionButton(
                            contentDescription = CREATE_ITEM_LABEL,
                            onClick = { clickCount += 1 },
                            modifier = Modifier
                                .testTag(FAB_TAG)
                                .focusRequester(focusRequester),
                        )
                    },
                ) { }
            }
        }

        val buttonRole = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
        composeRule.onNodeWithContentDescription(CREATE_ITEM_LABEL)
            .assertIsDisplayed()
            .assert(buttonRole)
            .assert(hasClickAction())
        composeRule.runOnIdle { focusRequester.requestFocus() }
        composeRule.onNodeWithTag(FAB_TAG).assertIsFocused()
        composeRule.onNodeWithTag(FAB_TAG).performClick()

        val fabBounds = composeRule.onNodeWithTag(FAB_TAG).fetchSemanticsNode().boundsInRoot
        val navigationBounds = composeRule.onNodeWithTag(NAVIGATION_TAG)
            .fetchSemanticsNode()
            .boundsInRoot
        val minimumTargetSize = with(composeRule.density) { 48.dp.toPx() }

        assertTrue("FAB width must meet the 48dp target", fabBounds.width >= minimumTargetSize)
        assertTrue("FAB height must meet the 48dp target", fabBounds.height >= minimumTargetSize)
        assertTrue(
            "FAB must remain above bottom navigation",
            fabBounds.bottom <= navigationBounds.top,
        )
        assertEquals(1, clickCount)
    }

    @Test
    fun disabledFloatingActionButtonDoesNotInvokeCallback() {
        var clickCount = 0

        composeRule.setContent {
            SafeCubeTheme(
                appearance = AppearanceSettings(
                    mode = AppearanceMode.Light,
                    dynamicColorEnabled = false,
                ),
            ) {
                SafeCubeFloatingActionButton(
                    contentDescription = CREATE_ITEM_LABEL,
                    onClick = { clickCount += 1 },
                    enabled = false,
                )
            }
        }

        composeRule.onNodeWithContentDescription(CREATE_ITEM_LABEL)
            .assertIsNotEnabled()
            .performTouchInput { click() }

        assertEquals(0, clickCount)
    }

    private companion object {
        const val CREATE_ITEM_LABEL = "Create item"
        const val FAB_TAG = "vault-home-fab"
        const val NAVIGATION_TAG = "vault-home-navigation"
    }
}
