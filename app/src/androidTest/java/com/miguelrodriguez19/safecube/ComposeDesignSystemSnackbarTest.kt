package com.miguelrodriguez19.safecube

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbarHost
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbar
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbarWidth
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComposeDesignSystemSnackbarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun actionOnNewLineKeepsLeftAlignedMessageAndCloseReachableAtTwoHundredPercent() {
        val host = SnackbarHostState()
        val results = mutableListOf<SnackbarResult>()
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                SafeCubeTheme {
                    Box(Modifier.width(240.dp).height(500.dp).testTag("snackbar_options_window")) {
                        SafeCubeSnackbarHost(host) { data ->
                            SafeCubeSnackbar(
                                snackbarData = data,
                                modifier = Modifier.testTag("snackbar_options_surface"),
                                actionOnNewLine = true,
                                textAlign = TextAlign.Left,
                                widthMode = SafeCubeSnackbarWidth.Screen,
                            )
                        }
                    }
                    LaunchedEffect(host) {
                        results += host.showSnackbar(
                            message = "Saved",
                            actionLabel = "Review synthetic result",
                            withDismissAction = true,
                            duration = SnackbarDuration.Indefinite,
                        )
                    }
                }
            }
        }
        val message = composeRule.onNodeWithText("Saved").assertIsDisplayed()
        val surface = composeRule.onNodeWithTag("snackbar_options_surface").fetchSemanticsNode().boundsInRoot
        val messageBounds = message.fetchSemanticsNode().boundsInRoot
        val layouts = mutableListOf<TextLayoutResult>()
        message.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertTrue(layouts.isNotEmpty())
        layouts.forEach { assertEquals(TextAlign.Left, it.layoutInput.style.textAlign) }
        assertTrue(messageBounds.center.x < surface.center.x)
        val action = composeRule.onNodeWithText("Review synthetic result")
            .assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        assertTrue(action.fetchSemanticsNode().boundsInRoot.top >= messageBounds.bottom)
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val close = composeRule.onNodeWithContentDescription(
            context.getString(com.miguelrodriguez19.safecube.core.ui.R.string.design_system_dismiss_notice),
        ).assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        val closeBounds = close.fetchSemanticsNode().boundsInRoot
        assertTrue(closeBounds.left >= surface.left && closeBounds.right <= surface.right)
        assertTrue(closeBounds.bottom <= surface.bottom)
        close.performClick()
        composeRule.runOnIdle { assertEquals(listOf(SnackbarResult.Dismissed), results) }
    }

    @Test
    fun sharedHostPreservesMessageActionAndAccessibleDismissal() {
        val host = SnackbarHostState()
        val results = mutableListOf<SnackbarResult>()
        composeRule.setContent {
            SafeCubeTheme {
                SafeCubeSnackbarHost(hostState = host)
                LaunchedEffect(host) {
                    results += host.showSnackbar(
                        message = "Synthetic operation completed",
                        actionLabel = "Review synthetic result",
                        duration = SnackbarDuration.Indefinite,
                    )
                    results += host.showSnackbar(
                        message = "Second synthetic operation",
                        withDismissAction = true,
                        duration = SnackbarDuration.Indefinite,
                    )
                }
            }
        }

        composeRule.onNodeWithText("Synthetic operation completed").assertIsDisplayed()
        composeRule.onNodeWithText("Review synthetic result").performClick()
        composeRule.onNodeWithText("Second synthetic operation").assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(listOf(SnackbarResult.ActionPerformed), results) }
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss))
            .performSemanticsAction(SemanticsActions.Dismiss)
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(listOf(SnackbarResult.ActionPerformed, SnackbarResult.Dismissed), results)
        }
    }
}
