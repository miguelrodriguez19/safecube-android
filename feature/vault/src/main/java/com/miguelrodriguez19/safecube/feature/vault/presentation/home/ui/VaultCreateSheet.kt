@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.launch

internal class VaultCreateSheetState(initiallyVisible: Boolean) {
    var visible by mutableStateOf(initiallyVisible)
        private set
    var restoreFocusAfterDismiss by mutableStateOf(false)
        private set
    val triggerFocusRequester = FocusRequester()

    fun open() {
        restoreFocusAfterDismiss = true
        visible = true
    }

    fun dismiss() {
        visible = false
    }

    fun finishSelection() {
        restoreFocusAfterDismiss = false
        visible = false
    }

    fun restoreTriggerFocus() {
        triggerFocusRequester.requestFocus()
        restoreFocusAfterDismiss = false
    }
}

@Composable
internal fun rememberVaultCreateSheetState(initiallyVisible: Boolean): VaultCreateSheetState =
    remember { VaultCreateSheetState(initiallyVisible) }

@Composable
internal fun VaultCreateSheet(
    state: VaultCreateSheetState,
    onCreatePassword: () -> Unit,
    onCreateNote: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    var pendingChoice by remember { mutableStateOf<CreateChoice?>(null) }

    LaunchedEffect(state.visible, sheetState.isVisible, windowFocused) {
        if (!state.visible && !sheetState.isVisible && state.restoreFocusAfterDismiss && windowFocused) {
            withFrameNanos { }
            state.restoreTriggerFocus()
        }
    }

    if (state.visible) {
        ModalBottomSheet(
            onDismissRequest = state::dismiss,
            sheetState = sheetState,
            modifier = Modifier.testTag(VaultHomeTestTags.CREATE_SHEET),
        ) {
            VaultCreateSheetContent(
                enabled = pendingChoice == null,
                onClose = {
                    coroutineScope.launch {
                        sheetState.hide()
                        state.dismiss()
                    }
                },
                onCreatePassword = {
                    if (pendingChoice == null) pendingChoice = CreateChoice.Password
                },
                onCreateNote = {
                    if (pendingChoice == null) pendingChoice = CreateChoice.Note
                },
            )
        }
    }

    LaunchedEffect(pendingChoice) {
        val choice = pendingChoice ?: return@LaunchedEffect
        sheetState.hide()
        state.finishSelection()
        when (choice) {
            CreateChoice.Password -> onCreatePassword()
            CreateChoice.Note -> onCreateNote()
        }
        pendingChoice = null
    }
}

private enum class CreateChoice {
    Password,
    Note,
}
