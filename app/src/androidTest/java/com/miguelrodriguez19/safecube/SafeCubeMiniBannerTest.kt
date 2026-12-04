package com.miguelrodriguez19.safecube

import android.content.res.Configuration
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.toPixelMap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.miguelrodriguez19.safecube.core.ui.R as CoreUiR
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeBannerVariant
import com.miguelrodriguez19.safecube.core.ui.component.feedback.banner.SafeCubeBanner
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeBannerType
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceMode
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceSettings
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class SafeCubeMiniBannerTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun miniTypeDispatchesToCompactRenderer() {
        val message = "Compact synthetic feedback"
        setMiniBannerContent(localeTag = "en") {
            SafeCubeBanner(
                message = message,
                variant = SafeCubeBannerVariant.Error,
                type = SafeCubeBannerType.Mini,
            )
        }

        composeRule.onNodeWithText(message).assertIsDisplayed()
        composeRule.onNodeWithText("Error").assertDoesNotExist()
    }

    @Test
    fun dismissActionIsLocalizedAccessibleAndInvokesCallbackOnce() {
        var dismissCount = 0
        val closeLabel = localizedContext("es").getString(CoreUiR.string.design_system_dismiss_notice)

        setMiniBannerContent(localeTag = "es") {
            SafeCubeBanner(
                message = "No se pudo completar un cambio local.",
                variant = SafeCubeBannerVariant.Error,
                type = SafeCubeBannerType.Mini,
                onDismiss = { dismissCount++ },
            )
        }

        composeRule.onNodeWithContentDescription(closeLabel)
            .assertIsDisplayed()
            .assertIsEnabled()
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .performClick()

        assertEquals(1, dismissCount)
    }

    @Test
    fun dismissActionIsOmittedWithoutCallback() {
        val closeLabel = localizedContext("en").getString(CoreUiR.string.design_system_dismiss_notice)
        setMiniBannerContent(localeTag = "en") {
            SafeCubeBanner(
                message = "A local change could not be completed.",
                variant = SafeCubeBannerVariant.Error,
                type = SafeCubeBannerType.Mini,
            )
        }

        composeRule.onNodeWithContentDescription(closeLabel).assertDoesNotExist()
    }

    @Test
    fun errorRolesInEnglishLight() = assertErrorRoles("en", AppearanceMode.Light)

    @Test
    fun errorRolesInEnglishDark() = assertErrorRoles("en", AppearanceMode.Dark)

    @Test
    fun errorRolesInSpanishLight() = assertErrorRoles("es", AppearanceMode.Light)

    @Test
    fun errorRolesInSpanishDark() = assertErrorRoles("es", AppearanceMode.Dark)

    private fun assertErrorRoles(localeTag: String, mode: AppearanceMode) {
            val message = if (localeTag == "es") "No se pudo completar un cambio local."
                else "A local change could not be completed."
            var expectedContent = Color.Unspecified
            var expectedContainer = Color.Unspecified
            setMiniBannerContent(
                localeTag = localeTag,
                appearance = AppearanceSettings(mode = mode, dynamicColorEnabled = true),
            ) {
                expectedContainer = MaterialTheme.colorScheme.error
                expectedContent = MaterialTheme.colorScheme.onError
                SafeCubeBanner(
                    message = message,
                    variant = SafeCubeBannerVariant.Error,
                    type = SafeCubeBannerType.Mini,
                    onDismiss = {},
                )
            }

            val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
            composeRule.onNodeWithText(message)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            assertTrue("Expected rendered message layout for $localeTag/$mode", layouts.isNotEmpty())
            assertEquals(expectedContent, layouts.single().layoutInput.style.color)
            assertTrue(
                "Error text must remain readable for $localeTag/$mode",
                contrastRatio(expectedContent, expectedContainer) >= 4.5f,
            )

            val closeLabel = localizedContext(localeTag)
                .getString(CoreUiR.string.design_system_dismiss_notice)
            val closeImage = composeRule.onNodeWithContentDescription(closeLabel)
                .captureToImage()
                .toPixelMap()
            val hasOnErrorPixels = (0 until closeImage.height).any { y ->
                (0 until closeImage.width).any { x ->
                    closeImage[x, y].toArgb() == expectedContent.toArgb()
                }
            }
            assertTrue("Dismiss icon should inherit onError at $localeTag/$mode", hasOnErrorPixels)
    }

    @Test
    fun longMessageWrapsAtTwoHundredPercentWithoutOverlappingCloseAction() {
        val message = "This local change could not be completed. Review the item and try again. "
            .repeat(3)
        val closeLabel = localizedContext("en").getString(CoreUiR.string.design_system_dismiss_notice)

        setMiniBannerContent(localeTag = "en", fontScale = 2f) {
            androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.width(240.dp)) {
                SafeCubeBanner(
                    message = message,
                    variant = SafeCubeBannerVariant.Error,
                    type = SafeCubeBannerType.Mini,
                    onDismiss = {},
                )
            }
        }

        val layouts = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        composeRule.onNodeWithText(message)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val textBounds = composeRule.onNodeWithText(message, useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val closeBounds = composeRule.onNodeWithContentDescription(closeLabel)
            .getUnclippedBoundsInRoot()

        assertTrue("Long message should wrap", layouts.single().lineCount > 1)
        assertTrue("Text and close action must not overlap", textBounds.right <= closeBounds.left)
        assertTrue("Long message should remain visible", textBounds.right > textBounds.left)
    }

    @Test
    fun messageIsOnePoliteReadingUnitAndAnnouncementCanBeDisabled() {
        val message = "A local change could not be completed."
        val announceState = mutableStateOf(true)
        setMiniBannerContent(localeTag = "en") {
                SafeCubeBanner(
                    message = message,
                    variant = SafeCubeBannerVariant.Error,
                    type = SafeCubeBannerType.Mini,
                    announceState = announceState.value,
                )
        }

        composeRule.onNodeWithText(message)
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.LiveRegion,
                    LiveRegionMode.Polite,
                ),
            )
        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion),
        ).assertCountEquals(1)

        composeRule.runOnIdle { announceState.value = false }
        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion),
        ).assertCountEquals(0)
    }

    private fun setMiniBannerContent(
        localeTag: String,
        appearance: AppearanceSettings = AppearanceSettings(
            mode = AppearanceMode.Light,
            dynamicColorEnabled = false,
        ),
        fontScale: Float = 1f,
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag(localeTag))
                this.fontScale = fontScale
            }
            val context = LocalContext.current.createConfigurationContext(configuration)
            val density = LocalDensity.current.density
            CompositionLocalProvider(
                LocalContext provides context,
                LocalConfiguration provides configuration,
                LocalDensity provides Density(density, fontScale),
            ) {
                SafeCubeTheme(appearance = appearance, content = content)
            }
        }
    }

    private fun localizedContext(localeTag: String) = InstrumentationRegistry
        .getInstrumentation()
        .targetContext
        .let { context ->
            val configuration = Configuration(context.resources.configuration).apply {
                setLocale(Locale.forLanguageTag(localeTag))
            }
            context.createConfigurationContext(configuration)
        }

    private fun contrastRatio(foreground: Color, background: Color): Float {
        val foregroundLuminance = foreground.luminance()
        val backgroundLuminance = background.luminance()
        return (maxOf(foregroundLuminance, backgroundLuminance) + 0.05f) /
            (minOf(foregroundLuminance, backgroundLuminance) + 0.05f)
    }
}
