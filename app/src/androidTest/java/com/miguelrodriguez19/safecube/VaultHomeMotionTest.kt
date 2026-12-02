package com.miguelrodriguez19.safecube

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.miguelrodriguez19.safecube.core.ui.component.navigation.SafeCubeBottomNavigation
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButtonLoadingIndicator
import com.miguelrodriguez19.safecube.core.ui.component.navigation.SafeCubeNavigationItem
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceSettings
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import kotlin.coroutines.CoroutineContext
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VaultHomeMotionTest {
    private val motionScale = MutableMotionScale()

    @get:Rule
    val composeRule = createComposeRule(effectContext = motionScale)

    @Test
    fun syncFinishesItsCurrentTurnWithoutBlockingInputOrRestarting() {
        val loading = mutableStateOf(false)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SafeCubeTheme(appearance = AppearanceSettings(dynamicColorEnabled = false)) {
                SafeCubeIconButton(
                    imageVector = SafeCubeIcons.Sync,
                    contentDescription = "Synthetic sync",
                    onClick = {},
                    loading = loading.value,
                    loadingIndicator = SafeCubeIconButtonLoadingIndicator.RotatingIcon,
                    modifier = Modifier.testTag(SYNC_ICON),
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        val resting = iconPixels()

        composeRule.runOnIdle { loading.value = true }
        composeRule.mainClock.advanceTimeBy(272)
        composeRule.onNodeWithTag(SYNC_ICON).assertIsNotEnabled()
        composeRule.runOnIdle { loading.value = false }
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithTag(SYNC_ICON).assertIsEnabled()
        assertFalse("The turn must not snap to rest at completion", resting.contentEquals(iconPixels()))
        composeRule.mainClock.advanceTimeBy(1_200)
        assertTrue("The finishing turn must reach its original orientation", resting.contentEquals(iconPixels()))
        composeRule.mainClock.advanceTimeBy(1_200)
        assertTrue("No additional turn may start after sync ends", resting.contentEquals(iconPixels()))
    }

    @Test
    fun zeroMotionSkipsRotationAndRespondsToScaleChangesDuringSync() {
        motionScale.scaleFactor = 0f
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            SafeCubeTheme(appearance = AppearanceSettings(dynamicColorEnabled = false)) {
                SafeCubeIconButton(
                    imageVector = SafeCubeIcons.Sync,
                    contentDescription = "Synthetic sync",
                    onClick = {},
                    loading = true,
                    loadingIndicator = SafeCubeIconButtonLoadingIndicator.RotatingIcon,
                    modifier = Modifier.testTag(SYNC_ICON),
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        val still = iconPixels()
        composeRule.mainClock.advanceTimeBy(2_000)
        assertTrue(still.contentEquals(iconPixels()))

        composeRule.runOnIdle { motionScale.scaleFactor = 1f }
        composeRule.mainClock.advanceTimeBy(272)
        assertFalse(still.contentEquals(iconPixels()))
        composeRule.runOnIdle { motionScale.scaleFactor = 0f }
        composeRule.mainClock.advanceTimeByFrame()
        assertTrue(still.contentEquals(iconPixels()))
    }

    @Test
    fun compactNavigationKeepsSixtyFourDpTabsAndSelectedSemantics() {
        composeRule.setContent {
            SafeCubeTheme(appearance = AppearanceSettings(dynamicColorEnabled = false)) {
                SafeCubeBottomNavigation(
                    items = navigationItems,
                    selectedItemId = "vault",
                    onItemClick = {},
                )
            }
        }
        composeRule.onNodeWithText("Vault").assertIsSelected().assertHeightIsEqualTo(64.dp)
        composeRule.onNodeWithText("Settings").assertHeightIsEqualTo(64.dp)
    }

    @Test
    fun compactNavigationGrowsForTwoHundredPercentLabels() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, 2f)) {
                SafeCubeTheme(appearance = AppearanceSettings(dynamicColorEnabled = false)) {
                    SafeCubeBottomNavigation(
                        items = navigationItems,
                        selectedItemId = "vault",
                        onItemClick = {},
                        modifier = Modifier.width(320.dp),
                    )
                }
            }
        }
        composeRule.onNodeWithText("Vault").assertIsDisplayed().assertHeightIsAtLeast(64.dp)
        composeRule.onNodeWithText("Settings").assertIsDisplayed().assertHeightIsAtLeast(64.dp)
    }

    private fun iconPixels(): IntArray {
        val image = composeRule.onNodeWithTag(SYNC_ICON).captureToImage()
        return IntArray(image.width * image.height).also { image.readPixels(it) }
    }

    private class MutableMotionScale : MotionDurationScale {
        override var scaleFactor by mutableFloatStateOf(1f)
        override val key: CoroutineContext.Key<*>
            get() = MotionDurationScale.Key
    }

    private val navigationItems = listOf(
        SafeCubeNavigationItem("vault", "Vault", SafeCubeIcons.Vault),
        SafeCubeNavigationItem("settings", "Settings", SafeCubeIcons.Settings),
    )

    private companion object {
        const val SYNC_ICON = "synthetic_sync_icon"
    }
}
