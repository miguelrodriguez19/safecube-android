package com.miguelrodriguez19.safecube.feature.vault.presentation.home.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.component.layout.SafeCubeItemRow
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import com.miguelrodriguez19.safecube.core.ui.R as UiR
import com.miguelrodriguez19.safecube.feature.vault.R

/** The actual modal body, also rendered directly when a preview engine cannot capture windows. */
@Composable
internal fun VaultCreateSheetContent(
    onClose: () -> Unit,
    onCreatePassword: () -> Unit,
    onCreateNote: () -> Unit,
    enabled: Boolean = true,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = SafeCubeSpacing.Large)
            .padding(bottom = SafeCubeSpacing.ExtraLarge),
        verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.vault_home_create_sheet_title),
                modifier = Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            SafeCubeIconButton(
                imageVector = SafeCubeIcons.Close,
                contentDescription = stringResource(R.string.vault_home_close_create_sheet),
                onClick = onClose,
                enabled = enabled,
                modifier = Modifier.testTag(VaultHomeTestTags.CLOSE_CREATE_SHEET),
            )
        }
        SafeCubeItemRow(
            title = stringResource(UiR.string.vault_item_type_password), icon = SafeCubeIcons.Password,
            onClick = onCreatePassword, enabled = enabled,
            modifier = Modifier.testTag(VaultHomeTestTags.CREATE_PASSWORD),
        )
        SafeCubeItemRow(
            title = stringResource(UiR.string.vault_item_type_note), icon = SafeCubeIcons.Note,
            onClick = onCreateNote, enabled = enabled,
            modifier = Modifier.testTag(VaultHomeTestTags.CREATE_NOTE),
        )
    }
}

@Preview(
    name = "Create item · EN light", locale = "en", widthDp = 360, heightDp = 240, apiLevel = 36,
)
@Preview(
    name = "Create item · ES dark", locale = "es", widthDp = 360, heightDp = 240, apiLevel = 36,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Create item · ES 200%", locale = "es", widthDp = 360, heightDp = 400,
    fontScale = 2f, apiLevel = 36,
)
@Composable
private fun VaultCreateSheetContentPreview() {
    SafeCubeTheme {
        Surface {
            VaultCreateSheetContent(onClose = {}, onCreatePassword = {}, onCreateNote = {})
        }
    }
}
