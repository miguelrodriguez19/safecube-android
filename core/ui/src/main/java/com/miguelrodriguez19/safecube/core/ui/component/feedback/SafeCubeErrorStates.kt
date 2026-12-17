package com.miguelrodriguez19.safecube.core.ui.component.feedback

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButton
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButtonVariant
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeElevation
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeShape
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

@Composable
fun SafeCubeRetryableError(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retrying: Boolean = false,
) {
    val retryLabel = stringResource(R.string.design_system_feedback_retry)
    SafeCubeStateSurface(title, message, modifier) {
        SafeCubeButton(
            text = retryLabel,
            onClick = onRetry,
            variant = SafeCubeButtonVariant.ErrorOutlined,
            enabled = !retrying,
            loading = retrying,
            modifier = Modifier
                .align(Alignment.End)
                .heightIn(min = SafeCubeSpacing.TouchTarget),
        )
    }
}

@Composable
fun SafeCubeTerminalError(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    requireOptionalAction(actionLabel, onAction)
    SafeCubeStateSurface(title, message, modifier) {
        if (actionLabel != null && onAction != null) {
            SafeCubeButton(
                text = actionLabel,
                onClick = onAction,
                variant = SafeCubeButtonVariant.ErrorOutlined,
                modifier = Modifier
                    .align(Alignment.End)
                    .heightIn(min = SafeCubeSpacing.TouchTarget),
            )
        }
    }
}

@Composable
private fun SafeCubeStateSurface(
    title: String,
    message: String,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val stateLabel = stringResource(SafeCubeBannerVariant.Error.labelRes())
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
            },
        color = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError,
        shape = SafeCubeShape.Medium,
        tonalElevation = SafeCubeElevation.Level1,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SafeCubeSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Medium),
            ) {
                Icon(
                    imageVector = SafeCubeBannerVariant.Error.icon(),
                    contentDescription = null,
                    modifier = Modifier.size(SafeCubeIconSize.Default),
                )
                Text(text = stateLabel, style = MaterialTheme.typography.labelLarge)
            }
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                modifier = Modifier.padding(bottom = SafeCubeSpacing.Small),
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
            content()
        }
    }
}

@Preview(name = "Error states · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Error states · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeErrorStatesPreview() {
    SafeCubeTheme {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Medium),
        ) {
            SafeCubeRetryableError(
                title = "Sync interrupted",
                message = "Check your connection and try again.",
                onRetry = {},
            )
            SafeCubeRetryableError(
                title = "Sync interrupted",
                message = "Check your connection and try again.",
                onRetry = {},
                retrying = true,
            )
            SafeCubeTerminalError(
                title = "Vault unavailable",
                message = "This issue cannot be retried right now.",
            )
            SafeCubeTerminalError(
                title = "Vault unavailable",
                message = "Review your account settings to continue.",
                actionLabel = "Open settings",
                onAction = {},
            )
        }
    }
}
