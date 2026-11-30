package com.miguelrodriguez19.safecube

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeSnackbarHost
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComposeDesignSystemSnackbarTest {
    @get:Rule
    val composeRule = createComposeRule()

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
