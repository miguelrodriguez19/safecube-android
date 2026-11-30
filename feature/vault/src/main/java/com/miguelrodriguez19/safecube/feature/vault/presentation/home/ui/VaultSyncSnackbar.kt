package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeSnackbar
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeSnackbarDefaults
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeSnackbarHost
import com.miguelrodriguez19.safecube.core.ui.component.SafeCubeSnackbarWidth
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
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
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                SafeCubeSpacing.Medium,
                SafeCubeSnackbarDefaults.horizontalAlignment(textAlign),
            ),
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
        ) {
            visuals.uploadedLabel?.let { label ->
                VaultSyncSnackbarCount(
                    icon = SafeCubeIcons.Upload,
                    iconDescription = stringResource(
                        VaultR.string.vault_home_sync_uploaded_icon_description,
                    ),
                    label = label,
                )
            }
            visuals.downloadedLabel?.let { label ->
                VaultSyncSnackbarCount(
                    icon = SafeCubeIcons.Download,
                    iconDescription = stringResource(
                        VaultR.string.vault_home_sync_downloaded_icon_description,
                    ),
                    label = label,
                )
            }
            visuals.conflictLabel?.let { label ->
                VaultSyncSnackbarCount(
                    icon = SafeCubeIcons.SyncProblem,
                    iconDescription = stringResource(
                        VaultR.string.vault_home_sync_conflict_icon_description,
                    ),
                    label = label,
                    contentColor = SafeCubeSnackbarDefaults.errorContentColor,
                )
            }
            if (
                visuals.uploadedLabel == null &&
                visuals.downloadedLabel == null &&
                visuals.conflictLabel == null
            ) {
                Text(text = visuals.message)
            }
        }
    }
}

@Composable
private fun VaultSyncSnackbarCount(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconDescription: String,
    label: String,
    contentColor: Color = LocalContentColor.current,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = iconDescription,
            tint = contentColor,
            modifier = Modifier.size(SafeCubeIconSize.Small),
        )
        Text(
            text = label,
            color = contentColor,
        )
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
    VaultSyncSnackbarPreview(
        VaultHomeSyncSnackbarVisuals(
            message = "Sync complete",
            uploadedLabel = "2 uploaded",
            downloadedLabel = "1 downloaded",
            conflictLabel = null,
        ),
    )
}

@Preview(
    name = "Snackbar de sync · ES oscuro · Éxito",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    apiLevel = 36,
)
@Composable
private fun VaultSyncSnackbarSuccessSpanishPreview() {
    VaultSyncSnackbarPreview(
        VaultHomeSyncSnackbarVisuals(
            message = "Sincronización completada",
            uploadedLabel = "2 subidos",
            downloadedLabel = "1 descargado",
            conflictLabel = null,
        ),
    )
}

@Preview(
    name = "Sync snackbar · EN light · Conflict",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    apiLevel = 36,
)
@Composable
private fun VaultSyncSnackbarConflictEnglishPreview() {
    VaultSyncSnackbarPreview(
        VaultHomeSyncSnackbarVisuals(
            message = "Sync complete with conflicts",
            uploadedLabel = "2 uploaded",
            downloadedLabel = "1 downloaded",
            conflictLabel = "1 conflict",
        ),
    )
}

@Preview(
    name = "Snackbar de sync · ES oscuro · Conflicto",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    apiLevel = 36,
)
@Composable
private fun VaultSyncSnackbarConflictSpanishPreview() {
    VaultSyncSnackbarPreview(
        VaultHomeSyncSnackbarVisuals(
            message = "Sincronización completada con conflictos",
            uploadedLabel = "2 subidos",
            downloadedLabel = "1 descargado",
            conflictLabel = "1 conflicto",
        ),
    )
}

@Composable
private fun VaultSyncSnackbarPreview(visuals: VaultHomeSyncSnackbarVisuals) {
    SafeCubeTheme {
        VaultSyncSnackbar(visuals = visuals)
    }
}

@Preview(name = "Sync snackbar · EN light · No changes", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Snackbar de sync · ES oscuro · Sin cambios", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VaultSyncSnackbarNoChangesPreview() {
    SafeCubeTheme {
        VaultSyncSnackbar(
            visuals = VaultHomeSyncSnackbarVisuals(
                message = stringResource(VaultR.string.vault_home_sync_no_changes),
                uploadedLabel = null,
                downloadedLabel = null,
                conflictLabel = null,
            ),
        )
    }
}
