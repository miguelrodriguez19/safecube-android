package com.miguelrodriguez19.safecube.feature.vault.testsupport

import androidx.compose.runtime.Composable
import com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui.VaultCreateSheetContent

/** Direct bridge to the production body; modal window behavior is verified instrumentally. */
@Composable
fun ResilienceVaultCreateSheetContent() {
    VaultCreateSheetContent(onClose = {}, onCreatePassword = {}, onCreateNote = {})
}
