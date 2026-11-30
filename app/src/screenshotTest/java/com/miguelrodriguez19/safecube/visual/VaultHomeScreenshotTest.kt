package com.miguelrodriguez19.safecube.visual

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.miguelrodriguez19.safecube.app.testsupport.visual.VaultHomeVisualScenario
import com.miguelrodriguez19.safecube.app.testsupport.visual.VaultHomeVisualSurface
import com.miguelrodriguez19.safecube.app.testsupport.visual.VaultHomeVisualTheme
import com.miguelrodriguez19.safecube.core.ui.theme.AppearanceMode

@PreviewTest
@Preview(
    name = "Vault home loading light English",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "en",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
fun vaultHomeLoadingLightEnglishPreview() {
    renderVaultHome(VaultHomeVisualScenario.Loading, AppearanceMode.Light, "en")
}

@PreviewTest
@Preview(
    name = "Vault home empty dark Spanish",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "es",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun vaultHomeEmptyDarkSpanishPreview() {
    renderVaultHome(VaultHomeVisualScenario.Empty, AppearanceMode.Dark, "es")
}

@PreviewTest
@Preview(
    name = "Vault home content light English",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "en",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
fun vaultHomeContentLightEnglishPreview() {
    renderVaultHome(VaultHomeVisualScenario.Content, AppearanceMode.Light, "en")
}

@PreviewTest
@Preview(
    name = "Vault home content dark Spanish",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "es",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun vaultHomeContentDarkSpanishPreview() {
    renderVaultHome(VaultHomeVisualScenario.Content, AppearanceMode.Dark, "es")
}

@PreviewTest
@Preview(
    name = "Vault home syncing light English",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "en",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
fun vaultHomeSyncingLightEnglishPreview() {
    renderVaultHome(VaultHomeVisualScenario.Syncing, AppearanceMode.Light, "en")
}

@PreviewTest
@Preview(
    name = "Vault home offline retryable dark Spanish",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "es",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun vaultHomeOfflineRetryableDarkSpanishPreview() {
    renderVaultHome(VaultHomeVisualScenario.OfflineRetryable, AppearanceMode.Dark, "es")
}

@PreviewTest
@Preview(
    name = "Vault home terminal light English",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "en",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
fun vaultHomeTerminalLightEnglishPreview() {
    renderVaultHome(VaultHomeVisualScenario.Terminal, AppearanceMode.Light, "en")
}

@PreviewTest
@Preview(
    name = "Vault home mixed draft create update delete light Spanish",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "es",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
fun vaultHomeMixedDraftTypesLightSpanishPreview() {
    renderVaultHome(VaultHomeVisualScenario.MixedDraftTypes, AppearanceMode.Light, "es")
}

@PreviewTest
@Preview(
    name = "Vault home local error empty dark English",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "en",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun vaultHomeLocalErrorEmptyDarkEnglishPreview() {
    renderVaultHome(VaultHomeVisualScenario.LocalErrorWithoutItems, AppearanceMode.Dark, "en")
}

@PreviewTest
@Preview(
    name = "Vault home local error retained items light Spanish",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 640,
    locale = "es",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
fun vaultHomeLocalErrorRetainedItemsLightSpanishPreview() {
    renderVaultHome(
        VaultHomeVisualScenario.LocalErrorWithRetainedItems,
        AppearanceMode.Light,
        "es",
    )
}

@PreviewTest
@Preview(
    name = "Vault home create sheet content light English",
    group = "SafeCube Vault home",
    widthDp = 360,
    heightDp = 280,
    locale = "en",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
fun vaultHomeCreateSheetContentLightEnglishPreview() {
    renderVaultHome(VaultHomeVisualScenario.CreateSheet, AppearanceMode.Light, "en")
}

@PreviewTest
@Preview(
    name = "Vault home compact 200 percent dark Spanish",
    group = "SafeCube Vault home adaptations",
    widthDp = 360,
    heightDp = 640,
    fontScale = 2f,
    locale = "es",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun vaultHomeCompact200DarkSpanishPreview() {
    renderVaultHome(
        VaultHomeVisualScenario.MixedDraftTypes,
        AppearanceMode.Dark,
        "es",
        fontScale = 2f,
    )
}

@PreviewTest
@Preview(
    name = "Vault home conflict compact 200 percent dark Spanish",
    group = "SafeCube Vault home adaptations",
    widthDp = 360,
    heightDp = 640,
    fontScale = 2f,
    locale = "es",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun vaultHomeConflictCompact200DarkSpanishPreview() {
    renderVaultHome(
        VaultHomeVisualScenario.ConflictFocus,
        AppearanceMode.Dark,
        "es",
        fontScale = 2f,
    )
}

@PreviewTest
@Preview(
    name = "Vault home medium landscape dark Spanish",
    group = "SafeCube Vault home adaptations",
    widthDp = 700,
    heightDp = 480,
    locale = "es",
    apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun vaultHomeMediumLandscapeDarkSpanishPreview() {
    renderVaultHome(VaultHomeVisualScenario.OfflineRetryable, AppearanceMode.Dark, "es")
}

@Composable
private fun renderVaultHome(
    scenario: VaultHomeVisualScenario,
    mode: AppearanceMode,
    localeTag: String,
    fontScale: Float = 1f,
) {
    VaultHomeVisualTheme(mode, localeTag, fontScale) {
        // Modal content is shared with production; real window behavior is tested on-device.
        VaultHomeVisualSurface(scenario)
    }
}

@PreviewTest
@Preview(name = "Vault home update draft dark English", widthDp = 360, heightDp = 640,
    locale = "en", apiLevel = 36, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun vaultHomeUpdateDraftPreview() {
    renderVaultHome(VaultHomeVisualScenario.UpdateFocus, AppearanceMode.Dark, "en")
}

@PreviewTest
@Preview(name = "Vault home delete draft light Spanish", widthDp = 360, heightDp = 640,
    locale = "es", apiLevel = 36, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun vaultHomeDeleteDraftPreview() {
    renderVaultHome(VaultHomeVisualScenario.DeleteFocus, AppearanceMode.Light, "es")
}
