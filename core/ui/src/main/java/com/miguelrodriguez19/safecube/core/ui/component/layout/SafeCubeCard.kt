package com.miguelrodriguez19.safecube.core.ui.component.layout

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeElevation
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

@Composable
fun SafeCubeCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardModifier = if (onClick == null) {
        modifier
    } else {
        modifier.defaultMinSize(
            minWidth = SafeCubeSpacing.TouchTarget,
            minHeight = SafeCubeSpacing.TouchTarget,
        )
    }
    val elevation = CardDefaults.cardElevation(defaultElevation = SafeCubeElevation.Level1)
    val paddedContent: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier.padding(SafeCubeSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
            content = content,
        )
    }

    if (onClick == null) {
        Card(
            modifier = cardModifier,
            shape = MaterialTheme.shapes.medium,
            elevation = elevation,
            content = paddedContent,
        )
    } else {
        Card(
            onClick = { if (enabled) onClick() },
            modifier = cardModifier.semantics { role = Role.Button },
            enabled = enabled,
            shape = MaterialTheme.shapes.medium,
            elevation = elevation,
            content = paddedContent,
        )
    }
}

@Preview(name = "Card · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Card · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeCardPreview() {
    SafeCubeTheme {
        SafeCubeCard {
            Text(text = stringResource(R.string.vault_label), style = MaterialTheme.typography.titleMedium)
            Text(text = stringResource(R.string.settings_label), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
