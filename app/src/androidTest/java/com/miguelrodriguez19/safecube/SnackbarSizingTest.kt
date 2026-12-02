package com.miguelrodriguez19.safecube

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbar
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbarHost
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbarWidth
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val WINDOW_TAG = "snackbar_sizing_window"
private const val SNACKBAR_TAG = "snackbar_sizing_surface"
private const val MESSAGE_TAG = "snackbar_sizing_message"
private const val SHORT_MESSAGE = "Saved"
private const val LONG_MESSAGE =
    "Synthetic feedback remains readable while this longer message wraps as needed."
private const val LARGE_TEXT_MESSAGE =
    "Synthetic confirmation remains readable while this long message wraps at large text size."
private const val MEDIUM_WINDOW_MESSAGE =
    "Synthetic medium window feedback remains readable inside the capped snackbar surface. " +
        "The complete message wraps cleanly and stays available without clipping or overflow. " +
        "Its content is fixture text for deterministic responsive layout coverage."
private const val ALIGNMENT_MESSAGE = "Synthetic alignment fixture"

@RunWith(AndroidJUnit4::class)
class SnackbarSizingTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun snackbarShrinksForShortMessageAndStaysCenteredAsMessageChanges() {
        val hostState = SnackbarHostState()
        val message = mutableStateOf(SHORT_MESSAGE)
        composeRule.setContent {
            SnackbarSizingContent(
                hostState = hostState,
                message = message,
                windowModifier = Modifier.width(360.dp).height(220.dp),
            )
        }

        composeRule.onNodeWithText(SHORT_MESSAGE).assertIsDisplayed()
        val windowBounds = bounds(WINDOW_TAG)
        val shortBounds = bounds(SNACKBAR_TAG)
        assertTrue("A short message should not stretch across the window", shortBounds.width < windowBounds.width)
        assertCenteredHorizontally(windowBounds, shortBounds)

        composeRule.runOnIdle { message.value = LONG_MESSAGE }
        composeRule.onNodeWithText(LONG_MESSAGE).assertIsDisplayed()
        val longBounds = bounds(SNACKBAR_TAG)
        assertTrue("The longer message should use more width", longBounds.width > shortBounds.width)
        assertCenteredHorizontally(windowBounds, longBounds)
    }

    @Test
    fun longMessageWrapsWithoutOverflowAtTwoHundredPercentFontInCompactWindow() {
        val hostState = SnackbarHostState()
        val message = mutableStateOf(LARGE_TEXT_MESSAGE)
        composeRule.setContent {
            SnackbarSizingContent(
                hostState = hostState,
                message = message,
                windowModifier = Modifier.width(240.dp).height(340.dp),
                fontScale = 2f,
            )
        }

        composeRule.onNodeWithText(LARGE_TEXT_MESSAGE).assertIsDisplayed()
        val windowBounds = bounds(WINDOW_TAG)
        val snackbarBounds = bounds(SNACKBAR_TAG)
        val messageBounds = bounds(MESSAGE_TAG)
        val layout = textLayout(MESSAGE_TAG)
        val gutterPx = with(composeRule.density) { 12.dp.toPx() }

        assertTrue("The large message should wrap onto multiple lines", layout.lineCount > 1)
        assertFalse("The large message should not overflow its layout", layout.hasVisualOverflow)
        assertEquals(LARGE_TEXT_MESSAGE.length, layout.getLineEnd(layout.lineCount - 1))
        assertEquals(TextAlign.Center, layout.layoutInput.style.textAlign)
        assertWithinWindow(windowBounds, snackbarBounds)
        assertWithinHorizontalGutter(windowBounds, messageBounds, gutterPx)
        assertCenteredHorizontally(windowBounds, snackbarBounds)
        assertCenteredHorizontally(snackbarBounds, messageBounds)
    }

    @Test
    fun mediumWindowSnackbarFitsContentWithinSixHundredDpSurfaceAndOuterGutters() {
        val hostState = SnackbarHostState()
        val message = mutableStateOf(MEDIUM_WINDOW_MESSAGE)
        composeRule.setContent {
            SnackbarSizingContent(
                hostState = hostState,
                message = message,
                windowModifier = Modifier.width(800.dp).height(320.dp),
                densityOverride = 0.5f,
            )
        }

        composeRule.onNodeWithText(MEDIUM_WINDOW_MESSAGE).assertIsDisplayed()
        val windowBounds = bounds(WINDOW_TAG)
        val snackbarBounds = bounds(SNACKBAR_TAG)
        val messageBounds = bounds(MESSAGE_TAG)
        val layout = textLayout(MESSAGE_TAG)
        val gutterPx = 12.dp.value * 0.5f
        val maximumSnackbarWidthPx = (600.dp.value + 24.dp.value) * 0.5f

        assertTrue(
            "The snackbar surface and its two outer gutters should fit the 600dp cap",
            snackbarBounds.width <= maximumSnackbarWidthPx + 1f,
        )
        assertTrue("The complete medium-window message should wrap", layout.lineCount > 1)
        assertFalse("The medium-window message should not overflow", layout.hasVisualOverflow)
        assertEquals(MEDIUM_WINDOW_MESSAGE.length, layout.getLineEnd(layout.lineCount - 1))
        assertWithinWindow(windowBounds, snackbarBounds)
        assertWithinHorizontalGutter(windowBounds, messageBounds, gutterPx)
        assertCenteredHorizontally(windowBounds, snackbarBounds)
    }

    @Test
    fun screenWidthModeHonorsTextAlignmentAndExceedsContentWidth() {
        val hostState = SnackbarHostState()
        val message = mutableStateOf(ALIGNMENT_MESSAGE)
        val textAlign = mutableStateOf(TextAlign.Left)
        val widthMode = mutableStateOf(SafeCubeSnackbarWidth.Screen)
        composeRule.setContent {
            SnackbarSizingContent(
                hostState = hostState,
                message = message,
                windowModifier = Modifier.width(800.dp).height(320.dp),
                densityOverride = 0.5f,
                textAlignState = textAlign,
                widthModeState = widthMode,
            )
        }

        composeRule.onNodeWithText(ALIGNMENT_MESSAGE).assertIsDisplayed()
        val windowBounds = bounds(WINDOW_TAG)
        val screenBounds = bounds(SNACKBAR_TAG)
        assertWithinWindow(windowBounds, screenBounds)
        assertEquals("Screen mode should use the available width including its outer gutters", windowBounds.width, screenBounds.width, 1f)
        assertWithinHorizontalGutter(windowBounds, bounds(MESSAGE_TAG), 12.dp.value * 0.5f)
        assertEquals(TextAlign.Left, textLayout(MESSAGE_TAG).layoutInput.style.textAlign)
        val leftLine = renderedLineBounds(MESSAGE_TAG)

        composeRule.runOnIdle { textAlign.value = TextAlign.Center }
        assertEquals(TextAlign.Center, textLayout(MESSAGE_TAG).layoutInput.style.textAlign)
        val centerLine = renderedLineBounds(MESSAGE_TAG)
        assertEquals(screenBounds.center.x, (centerLine.first + centerLine.second) / 2f, 1f)

        composeRule.runOnIdle { textAlign.value = TextAlign.Right }
        assertEquals(TextAlign.Right, textLayout(MESSAGE_TAG).layoutInput.style.textAlign)
        val rightLine = renderedLineBounds(MESSAGE_TAG)
        assertTrue("Left aligned text should start before the centered text", leftLine.first < centerLine.first)
        assertTrue("Right aligned text should end after the centered text", rightLine.second > centerLine.second)
        assertTrue(leftLine.first >= screenBounds.left - 1f)
        assertTrue(rightLine.second <= screenBounds.right + 1f)

        composeRule.runOnIdle { widthMode.value = SafeCubeSnackbarWidth.Content }
        val contentBounds = bounds(SNACKBAR_TAG)
        assertTrue("Screen mode should be wider than content mode", screenBounds.width > contentBounds.width)
    }

    private fun bounds(tag: String): Rect = composeRule.onNodeWithTag(tag)
        .fetchSemanticsNode()
        .boundsInRoot

    private fun textLayout(tag: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithTag(tag).performSemanticsAction(
            SemanticsActions.GetTextLayoutResult,
        ) { action -> action(layouts) }
        assertTrue("The message should expose its text layout", layouts.isNotEmpty())
        return layouts.last()
    }

    private fun assertCenteredHorizontally(parent: Rect, child: Rect) {
        assertEquals(parent.center.x, child.center.x, 1f)
    }

    private fun assertWithinWindow(parent: Rect, child: Rect) {
        assertTrue("The child should remain within the window on the left", child.left >= parent.left - 1f)
        assertTrue("The child should remain within the window on the right", child.right <= parent.right + 1f)
    }

    private fun assertWithinHorizontalGutter(parent: Rect, child: Rect, gutterPx: Float) {
        assertTrue("The child should leave a left outer gutter", child.left >= parent.left + gutterPx - 1f)
        assertTrue("The child should leave a right outer gutter", child.right <= parent.right - gutterPx + 1f)
    }

    private fun renderedLineBounds(tag: String): Pair<Float, Float> {
        val textBounds = bounds(tag)
        val layout = textLayout(tag)
        return (textBounds.left + layout.getLineLeft(0)) to
            (textBounds.left + layout.getLineRight(0))
    }
}

@Composable
private fun SnackbarSizingContent(
    hostState: SnackbarHostState,
    message: State<String>,
    windowModifier: Modifier,
    fontScale: Float = 1f,
    densityOverride: Float? = null,
    textAlignState: State<TextAlign>? = null,
    widthModeState: State<SafeCubeSnackbarWidth>? = null,
) {
    val currentDensity = LocalDensity.current
    val density = Density(densityOverride ?: currentDensity.density, fontScale)
    CompositionLocalProvider(LocalDensity provides density) {
        SafeCubeTheme {
            Box(
                modifier = windowModifier.testTag(WINDOW_TAG),
                contentAlignment = Alignment.Center,
            ) {
                SafeCubeSnackbarHost(
                    hostState = hostState,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SafeCubeSnackbar(
                        modifier = Modifier.testTag(SNACKBAR_TAG),
                        textAlign = textAlignState?.value ?: TextAlign.Center,
                        widthMode = widthModeState?.value ?: SafeCubeSnackbarWidth.Content,
                    ) {
                        Text(
                            text = message.value,
                            modifier = Modifier.fillMaxWidth().testTag(MESSAGE_TAG),
                        )
                    }
                }
            }
            LaunchedEffect(hostState) {
                hostState.showSnackbar(
                    message = "Synthetic snackbar sizing fixture",
                    duration = SnackbarDuration.Indefinite,
                )
            }
        }
    }
}
