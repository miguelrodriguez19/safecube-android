package com.miguelrodriguez19.safecube

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButton
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButtonVariant
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeRetryableError
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeTerminalError
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceMode
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceSettings
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.ceil
import kotlin.math.roundToInt

@RunWith(AndroidJUnit4::class)
class ErrorOutlinedButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun errorOutlinedButtonUsesOnErrorAndTransparentErrorSurfaceInLightAndDarkThemes() {
        val mode = mutableStateOf(AppearanceMode.Light)
        var expectedOnError = Color.Unspecified
        var expectedError = Color.Unspecified
        var density = 1f

        composeRule.setContent {
            SafeCubeTheme(
                appearance = AppearanceSettings(mode = mode.value, dynamicColorEnabled = false),
            ) {
                expectedOnError = MaterialTheme.colorScheme.onError
                expectedError = MaterialTheme.colorScheme.error
                density = LocalDensity.current.density
                Surface(
                    color = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ) {
                    SafeCubeButton(
                        text = "Retry synthetic action",
                        onClick = {},
                        variant = SafeCubeButtonVariant.ErrorOutlined,
                        modifier = Modifier.testTag(ERROR_BUTTON_TAG),
                    )
                }
            }
        }

        assertButtonAppearance(expectedOnError, expectedError, density)
        composeRule.runOnIdle { mode.value = AppearanceMode.Dark }
        composeRule.waitForIdle()
        assertButtonAppearance(expectedOnError, expectedError, density)
    }

    @Test
    fun errorOutlinedButtonInvokesItsActionOnce() {
        var clickCount = 0
        setErrorContent {
            SafeCubeButton(
                text = "Retry synthetic action",
                onClick = { clickCount++ },
                variant = SafeCubeButtonVariant.ErrorOutlined,
            )
        }

        composeRule.onNodeWithText("Retry synthetic action")
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()

        assertEquals(1, clickCount)
    }

    @Test
    fun loadingAndDisabledErrorOutlinedButtonsRejectClicksAndKeepSpinnerOnError() {
        var loadingClickCount = 0
        var disabledClickCount = 0
        var expectedOnError = Color.Unspecified
        val loadingLabel = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.design_system_loading)

        composeRule.setContent {
            SafeCubeTheme(appearance = fixedAppearance(AppearanceMode.Dark)) {
                expectedOnError = MaterialTheme.colorScheme.onError
                Surface(
                    color = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ) {
                    Column {
                        SafeCubeButton(
                            text = "Retrying synthetic action",
                            onClick = { loadingClickCount++ },
                            variant = SafeCubeButtonVariant.ErrorOutlined,
                            loading = true,
                        )
                        SafeCubeButton(
                            text = "Disabled synthetic action",
                            onClick = { disabledClickCount++ },
                            variant = SafeCubeButtonVariant.ErrorOutlined,
                            enabled = false,
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithText("Retrying synthetic action")
            .assertIsNotEnabled()
            .assertHeightIsAtLeast(38.dp)
            .performSemanticsAction(SemanticsActions.OnClick) { it.invoke() }
        composeRule.onNodeWithText("Disabled synthetic action")
            .assertIsNotEnabled()
            .assertHeightIsAtLeast(38.dp)
            .performSemanticsAction(SemanticsActions.OnClick) { it.invoke() }
        composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, loadingLabel),
        ).assertIsDisplayed()

        val spinner = composeRule.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
            useUnmergedTree = true,
        ).captureToImage().toPixelMap()
        val spinnerUsesOnError = (0 until spinner.height).any { y ->
            (0 until spinner.width).any { x -> spinner[x, y].toArgb() == expectedOnError.toArgb() }
        }

        assertTrue("The loading indicator must use onError", spinnerUsesOnError)
        assertEquals(0, loadingClickCount)
        assertEquals(0, disabledClickCount)
    }

    @Test
    fun retryableErrorRunsRetryOnceWithContrastingActionText() {
        val retryLabel = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.design_system_feedback_retry)
        var retryCount = 0
        var expectedOnError = Color.Unspecified
        var expectedError = Color.Unspecified

        composeRule.setContent {
            SafeCubeTheme(appearance = fixedAppearance(AppearanceMode.Light)) {
                expectedOnError = MaterialTheme.colorScheme.onError
                expectedError = MaterialTheme.colorScheme.error
                SafeCubeRetryableError(
                    title = "Synthetic retryable error",
                    message = "This synthetic operation can be retried.",
                    onRetry = { retryCount++ },
                    modifier = Modifier.testTag(RETRYABLE_ERROR_TAG),
                )
            }
        }

        composeRule.onNodeWithText("Synthetic retryable error").assertIsDisplayed()
        assertActionTextContrast(retryLabel, expectedOnError, expectedError)
        composeRule.onNodeWithText(retryLabel)
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(38.dp)
            .performClick()

        assertEquals(1, retryCount)
    }

    @Test
    fun terminalErrorRunsCorrectiveActionOnceWithContrastingActionText() {
        val actionLabel = "Open synthetic settings"
        var actionCount = 0
        var expectedOnError = Color.Unspecified
        var expectedError = Color.Unspecified

        composeRule.setContent {
            SafeCubeTheme(appearance = fixedAppearance(AppearanceMode.Dark)) {
                expectedOnError = MaterialTheme.colorScheme.onError
                expectedError = MaterialTheme.colorScheme.error
                SafeCubeTerminalError(
                    title = "Synthetic terminal error",
                    message = "This synthetic issue needs a corrective action.",
                    actionLabel = actionLabel,
                    onAction = { actionCount++ },
                    modifier = Modifier.testTag(TERMINAL_ERROR_TAG),
                )
            }
        }

        composeRule.onNodeWithText("Synthetic terminal error").assertIsDisplayed()
        assertActionTextContrast(actionLabel, expectedOnError, expectedError)
        composeRule.onNodeWithText(actionLabel)
            .assertIsDisplayed()
            .assertHasClickAction()
            .assertHeightIsAtLeast(38.dp)
            .performClick()

        assertEquals(1, actionCount)
    }

    private fun assertButtonAppearance(expectedOnError: Color, expectedError: Color, density: Float) {
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText("Retry synthetic action", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertEquals(expectedOnError, layouts.single().layoutInput.style.color)

        val image = composeRule.onNodeWithText("Retry synthetic action")
            .captureToImage()
            .toPixelMap()
        val middleY = image.height / 2
        val surfaceSampleX = (8f * density).roundToInt().coerceAtMost(image.width - 1)
        val borderSearchWidth = ceil(2f * density).toInt().coerceAtMost(image.width)
        val hasOnErrorBorderPixel = (0 until borderSearchWidth).any { x ->
            image[x, middleY].toArgb() == expectedOnError.toArgb()
        }

        assertEquals("The outlined button must stay transparent", expectedError, image[surfaceSampleX, middleY])
        assertTrue("The outlined border must use onError", hasOnErrorBorderPixel)
    }

    private fun assertActionTextContrast(label: String, onError: Color, error: Color) {
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(label, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }

        assertTrue("Expected rendered text for $label", layouts.isNotEmpty())
        layouts.forEach { assertEquals(onError, it.layoutInput.style.color) }
        val lighter = maxOf(onError.luminance(), error.luminance())
        val darker = minOf(onError.luminance(), error.luminance())
        assertTrue("Error action text must retain AA contrast", (lighter + 0.05f) / (darker + 0.05f) >= 4.5f)
    }

    private fun setErrorContent(content: @Composable () -> Unit) {
        composeRule.setContent {
            SafeCubeTheme(appearance = fixedAppearance(AppearanceMode.Light)) {
                Surface(color = MaterialTheme.colorScheme.error) { content() }
            }
        }
    }

    private fun fixedAppearance(mode: AppearanceMode) = AppearanceSettings(
        mode = mode,
        dynamicColorEnabled = false,
    )

    private companion object {
        const val ERROR_BUTTON_TAG = "error_outlined_button"
        const val RETRYABLE_ERROR_TAG = "retryable_error"
        const val TERMINAL_ERROR_TAG = "terminal_error"
    }
}
