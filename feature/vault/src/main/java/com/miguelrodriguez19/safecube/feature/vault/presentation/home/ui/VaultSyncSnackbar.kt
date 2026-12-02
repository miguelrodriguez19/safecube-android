package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbar
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbarDefaults
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbarHost
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeSnackbarWidth
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import com.miguelrodriguez19.safecube.feature.vault.R as VaultR

@Composable
internal fun VaultSyncSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
    widthMode: SafeCubeSnackbarWidth = SafeCubeSnackbarWidth.Content,
) {
    SafeCubeSnackbarHost(hostState = hostState) { data ->
        val visuals = data.visuals as? VaultHomeSyncSnackbarVisuals
        if (visuals == null) {
            SafeCubeSnackbar(
                snackbarData = data,
                modifier = modifier,
                textAlign = textAlign,
                widthMode = widthMode,
            )
        } else {
            VaultSyncSnackbar(
                visuals = visuals,
                modifier = modifier,
                textAlign = textAlign,
                widthMode = widthMode,
            )
        }
    }
}

@Composable
internal fun VaultSyncSnackbar(
    visuals: VaultHomeSyncSnackbarVisuals,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
    widthMode: SafeCubeSnackbarWidth = SafeCubeSnackbarWidth.Content,
) {
    SafeCubeSnackbar(modifier = modifier, textAlign = textAlign, widthMode = widthMode) {
        if (visuals.hasConflicts) {
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = SafeCubeIcons.SyncProblem,
                    contentDescription = null,
                    tint = SafeCubeSnackbarDefaults.errorContentColor,
                )
                Text(text = visuals.message, color = SafeCubeSnackbarDefaults.errorContentColor)
            }
        } else {
            Text(text = visuals.message)
        }
    }
}

@Preview(
    name = "Sync snackbar · EN light · Success",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    apiLevel = 36,
)
@Composable
private fun VaultSyncSnackbarSuccessEnglishPreview() {
    VaultSyncSnackbarPreview(hasConflicts = false)
}

@Preview(
    name = "Snackbar de sync · ES oscuro · Éxito",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    apiLevel = 36,
)
@Composable
private fun VaultSyncSnackbarSuccessSpanishPreview() {
    VaultSyncSnackbarPreview(hasConflicts = false)
}

@Preview(
    name = "Sync snackbar · EN light · Conflict",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    apiLevel = 36,
)
@Composable
private fun VaultSyncSnackbarConflictEnglishPreview() {
    VaultSyncSnackbarPreview(hasConflicts = true)
}

@Preview(
    name = "Snackbar de sync · ES oscuro · Conflicto",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    apiLevel = 36,
)
@Composable
private fun VaultSyncSnackbarConflictSpanishPreview() {
    VaultSyncSnackbarPreview(hasConflicts = true)
}

@Composable
private fun VaultSyncSnackbarPreview(hasConflicts: Boolean) {
    SafeCubeTheme {
        VaultSyncSnackbar(
            visuals = VaultHomeSyncSnackbarVisuals(
                message = stringResource(
                    if (hasConflicts) VaultR.string.vault_home_sync_review_conflicts
                    else VaultR.string.vault_home_sync_completed,
                ),
                hasConflicts = hasConflicts,
            ),
        )
    }
}
