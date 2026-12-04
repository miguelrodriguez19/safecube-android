package com.miguelrodriguez19.safecube.core.ui.component.feedback

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButton
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButtonVariant
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

@Composable
fun SafeCubeEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    requireOptionalAction(actionLabel, onAction)
    Column(
        modifier = modifier.fillMaxWidth().padding(SafeCubeSpacing.Large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(text = message, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
        if (actionLabel != null && onAction != null) {
            SafeCubeButton(
                text = actionLabel,
                onClick = onAction,
                variant = SafeCubeButtonVariant.Primary,
                modifier = Modifier.heightIn(min = SafeCubeSpacing.TouchTarget),
            )
        }
    }
}

@Preview(name = "Empty state · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Empty state · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeEmptyStatePreview() {
    SafeCubeTheme {
        Column(
            modifier = Modifier.padding(SafeCubeSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Large),
        ) {
            SafeCubeEmptyState(
                title = "No saved items",
                message = "Create an item to keep it available in your vault.",
            )
            SafeCubeEmptyState(
                title = "No saved items",
                message = "Create an item to keep it available in your vault.",
                actionLabel = "Create item",
                onAction = {},
            )
        }
    }
}
