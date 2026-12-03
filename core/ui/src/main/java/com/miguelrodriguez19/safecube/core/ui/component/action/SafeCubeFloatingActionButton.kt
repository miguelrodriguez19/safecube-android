package com.miguelrodriguez19.safecube.core.ui.component.action

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.Role
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeElevation
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeShape
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing

@Composable
fun SafeCubeFloatingActionButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    require(contentDescription.isNotBlank()) {
        "Floating action button description must not be blank"
    }

    Surface(
        modifier = modifier
            .defaultMinSize(
                minWidth = SafeCubeSpacing.TouchTargetHuge + SafeCubeSpacing.Small,
                minHeight = SafeCubeSpacing.TouchTargetHuge + SafeCubeSpacing.Small,
            )
            .shadow(
                elevation = SafeCubeElevation.Level2,
                shape = SafeCubeShape.Large,
                clip = true,
            )
            .focusProperties { canFocus = enabled }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = { if (enabled) onClick() },
            ),
        shape = SafeCubeShape.Large,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Box(
            modifier = Modifier.defaultMinSize(
                minWidth = SafeCubeSpacing.TouchTarget + SafeCubeSpacing.Small,
                minHeight = SafeCubeSpacing.TouchTarget + SafeCubeSpacing.Small,
            ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = contentDescription,
                modifier = Modifier.defaultMinSize(
                    minWidth = SafeCubeIconSize.Default,
                    minHeight = SafeCubeIconSize.Default,
                ),
            )
        }
    }
}

@Preview(name = "SafeCubeFloatingActionButton · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "SafeCubeFloatingActionButton · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeFloatingActionButtonPreview() {
    SafeCubeTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(SafeCubeSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
            ) {
                SafeCubeFloatingActionButton(
                    contentDescription = stringResource(R.string.vault_create_action), onClick = {},
                )
                SafeCubeFloatingActionButton(
                    contentDescription = stringResource(R.string.vault_create_action), onClick = {}, enabled = false,
                )
            }
        }
    }
}
