package com.miguelrodriguez19.safecube

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.miguelrodriguez19.safecube.core.ui.R as CoreUiR
import com.miguelrodriguez19.safecube.core.ui.component.feedback.banner.SafeCubeBanner
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeBannerVariant
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButtonLoadingIndicator
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceSettings
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VaultHomeFeedbackComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bannerDismissActionIsOptionalAndAccessible() {
        val closeLabel = targetContext().getString(CoreUiR.string.design_system_dismiss_notice)
        var dismissCount = 0
        setFeedbackContent {
            SafeCubeBanner(
                message = "Synthetic sync notice",
                variant = SafeCubeBannerVariant.Warning,
                onDismiss = { dismissCount++ },
            )
        }

        composeRule.onNodeWithContentDescription(closeLabel)
            .assertIsDisplayed()
            .assertIsEnabled()
            .assertHasClickAction()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertEquals(1, dismissCount)
    }

    @Test
    fun bannerDismissActionStaysAtUpperRightAboveMessage() {
        val closeLabel = targetContext().getString(CoreUiR.string.design_system_dismiss_notice)
        setFeedbackContent {
            SafeCubeBanner(
                message = "A long message that wraps onto multiple lines so the close button " +
                    "must remain in the top row of the banner.",
                variant = SafeCubeBannerVariant.Warning,
                onDismiss = {},
                modifier = Modifier.testTag("dismissible_banner"),
            )
        }

        val closeBounds = composeRule.onNodeWithContentDescription(closeLabel)
            .getUnclippedBoundsInRoot()
        val messageBounds = composeRule.onNodeWithText(
            "A long message that wraps onto multiple lines so the close button " +
                "must remain in the top row of the banner.",
            useUnmergedTree = true,
        ).getUnclippedBoundsInRoot()
        val bannerBounds = composeRule.onNodeWithTag("dismissible_banner")
            .getUnclippedBoundsInRoot()

        assertTrue(
            "Close action must be placed above the message",
            closeBounds.top < messageBounds.top,
        )
        assertTrue(
            "Close action must remain inside the banner",
            closeBounds.right <= bannerBounds.right,
        )
        assertTrue(
            "Close action must be anchored to the right edge",
            closeBounds.right >= bannerBounds.right - 16.dp,
        )
    }

    @Test
    fun bannerWithoutDismissCallbackOmitsCloseAction() {
        val closeLabel = targetContext().getString(CoreUiR.string.design_system_dismiss_notice)
        setFeedbackContent {
            SafeCubeBanner(
                message = "Synthetic static notice",
                variant = SafeCubeBannerVariant.Info,
            )
        }
        composeRule.onNodeWithContentDescription(closeLabel).assertDoesNotExist()
    }

    @Test
    fun rotatingIconLoadingDisablesClickWithoutShowingProgressSpinner() {
        val loadingLabel = targetContext().getString(CoreUiR.string.design_system_loading)
        var clickCount = 0
        setFeedbackContent {
            SafeCubeIconButton(
                imageVector = Icons.Rounded.Sync,
                contentDescription = "Sync synthetic operation",
                onClick = { clickCount++ },
                loading = true,
                loadingIndicator = SafeCubeIconButtonLoadingIndicator.RotatingIcon,
            )
        }

        composeRule.onNodeWithContentDescription("Sync synthetic operation")
            .assertIsNotEnabled()
            .assertHasClickAction()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNode(
            SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription,
                loadingLabel,
            ),
        ).assertIsDisplayed()
        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
            useUnmergedTree = true,
        ).assertCountEquals(0)
        assertEquals(0, clickCount)
    }

    private fun setFeedbackContent(content: @Composable () -> Unit) {
        composeRule.setContent {
            SafeCubeTheme(appearance = AppearanceSettings(dynamicColorEnabled = false)) {
                content()
            }
        }
    }

    private fun targetContext() =
        InstrumentationRegistry.getInstrumentation().targetContext
}
