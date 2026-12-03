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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SyncProblem
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButton
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButtonVariant
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeElevation
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeShape
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTypography

enum class SafeCubeBannerVariant {
    Info,
    Warning,
    Error,
    Offline,
    Draft,
    Conflict,
    Success,
}

/**
 * Set [announceState] to false for static explanatory content: label and message are read
 * together without status-change or live-region announcements.
 */
@Composable
fun SafeCubeBanner(
    message: String,
    variant: SafeCubeBannerVariant,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionEnabled: Boolean = true,
    actionLoading: Boolean = false,
    liveRegionMode: LiveRegionMode? = LiveRegionMode.Polite,
    announceState: Boolean = true,
    onDismiss: (() -> Unit)? = null,
    dismissContentDescription: String? = null,
) {
    requireOptionalAction(actionLabel, onAction)
    val dismissLabel = dismissContentDescription ?: stringResource(R.string.design_system_dismiss_notice)
    require(onDismiss == null || dismissLabel.isNotBlank()) { "Banner close description must not be blank" }

    val stateLabel = stringResource(variant.labelRes())
    val palette = variant.palette()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                if (announceState && liveRegionMode != null) {
                    liveRegion = liveRegionMode
                }
            },
        color = palette.container,
        contentColor = palette.content,
        shape = SafeCubeShape.Medium,
        tonalElevation = SafeCubeElevation.Level1,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SafeCubeSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
        ) {
            ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
                val (iconRef, titleRef, descriptionRef) = createRefs()
                val dismissRef = if (onDismiss != null) createRef() else null
                Icon(
                    imageVector = variant.icon(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(SafeCubeIconSize.Default)
                        .constrainAs(iconRef) {
                            start.linkTo(parent.start)
                            top.linkTo(parent.top)
                        },
                )
                Text(
                    text = stateLabel,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.constrainAs(titleRef) {
                        start.linkTo(iconRef.end, margin = SafeCubeSpacing.Medium)
                        if (dismissRef != null) {
                            end.linkTo(dismissRef.start, margin = SafeCubeSpacing.Small)
                        } else {
                            end.linkTo(parent.end)
                        }
                        top.linkTo(iconRef.top)
                        bottom.linkTo(iconRef.bottom)
                        width = Dimension.fillToConstraints
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = message,
                    modifier = Modifier.constrainAs(descriptionRef) {
                        start.linkTo(titleRef.start)
                        if (dismissRef != null) {
                            end.linkTo(dismissRef.start, margin = SafeCubeSpacing.Small)
                        } else {
                            end.linkTo(parent.end)
                        }
                        top.linkTo(titleRef.bottom, margin = SafeCubeSpacing.ExtraSmall)
                        bottom.linkTo(parent.bottom)
                        width = Dimension.fillToConstraints
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (onDismiss != null && dismissRef != null) {
                    SafeCubeIconButton(
                        imageVector = SafeCubeIcons.Close,
                        contentDescription = dismissLabel,
                        onClick = onDismiss,
                        modifier = Modifier.constrainAs(dismissRef) {
                            end.linkTo(parent.end)
                            top.linkTo(parent.top)
                        },
                    )
                }
            }
            if (actionLabel != null && onAction != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    SafeCubeButton(
                        text = actionLabel,
                        onClick = onAction,
                        variant = SafeCubeButtonVariant.Text,
                        enabled = actionEnabled,
                        loading = actionLoading,
                        modifier = Modifier.heightIn(min = SafeCubeSpacing.Huge),
                    )
                }
            }
        }
    }
}

@Composable
fun SafeCubeConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
    loading: Boolean = false,
    dismissLabel: String? = null,
    showDismissAction: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
) {
    require(confirmLabel.isNotBlank()) { "confirmLabel must not be blank" }
    require(dismissLabel == null || dismissLabel.isNotBlank()) {
        "dismissLabel must not be blank"
    }

    val resolvedDismissLabel = dismissLabel ?: stringResource(R.string.action_cancel)
    require(resolvedDismissLabel.isNotBlank()) {
        "dismissLabel must not be blank"
    }

    val dismissButton: @Composable () -> Unit = {
        SafeCubeButton(
            text = resolvedDismissLabel,
            onClick = onDismiss,
            variant = SafeCubeButtonVariant.Text,
            enabled = !loading,
            modifier = Modifier.heightIn(min = SafeCubeSpacing.TouchTarget),
        )
    }

    AlertDialog(
        onDismissRequest = { if (!loading) (onDismissRequest ?: onDismiss)() },
        modifier = modifier,
        title = {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
            )
        },
        text = {
            Text(
                text = AnnotatedString.fromHtml(message),
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            SafeCubeButton(
                text = confirmLabel,
                onClick = onConfirm,
                variant = if (destructive) {
                    SafeCubeButtonVariant.Destructive
                } else {
                    SafeCubeButtonVariant.Primary
                },
                enabled = !loading,
                loading = loading,
                modifier = Modifier
                    .heightIn(min = SafeCubeSpacing.TouchTarget)
            )
        },
        dismissButton = if (showDismissAction) dismissButton else null,
    )
}

@Composable
fun SafeCubeProgress(
    message: String,
    modifier: Modifier = Modifier,
    progress: Float? = null,
) {
    require(progress == null || progress in 0f..1f) {
        "progress must be between 0 and 1"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                liveRegion = LiveRegionMode.Polite
                stateDescription = message
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Medium),
    ) {
        if (progress == null) {
            CircularProgressIndicator()
        } else {
            CircularProgressIndicator(progress = { progress })
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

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
        modifier = modifier
            .fillMaxWidth()
            .padding(SafeCubeSpacing.Large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = message,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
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

@Composable
fun SafeCubeRetryableError(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retrying: Boolean = false,
) {
    val retryLabel = stringResource(R.string.design_system_feedback_retry)

    SafeCubeStateSurface(
        title = title,
        message = message,
        variant = SafeCubeBannerVariant.Error,
        modifier = modifier,
    ) {
        SafeCubeButton(
            text = retryLabel,
            onClick = onRetry,
            variant = SafeCubeButtonVariant.Primary,
            enabled = !retrying,
            loading = retrying,
            modifier = Modifier
                .align(Alignment.End)
                .heightIn(min = SafeCubeSpacing.TouchTarget)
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

    SafeCubeStateSurface(
        title = title,
        message = message,
        variant = SafeCubeBannerVariant.Error,
        modifier = modifier,
    ) {
        if (actionLabel != null && onAction != null) {
            SafeCubeButton(
                text = actionLabel,
                onClick = onAction,
                variant = SafeCubeButtonVariant.Primary,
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
    variant: SafeCubeBannerVariant,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val stateLabel = stringResource(variant.labelRes())
    val palette = variant.palette()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
            },
        color = palette.container,
        contentColor = palette.content,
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
                    imageVector = variant.icon(),
                    contentDescription = null,
                    modifier = Modifier.size(SafeCubeIconSize.Default),
                )
                Text(
                    text = stateLabel,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
            )
            content()
        }
    }
}

private fun requireOptionalAction(
    actionLabel: String?,
    onAction: (() -> Unit)?,
) {
    require((actionLabel == null) == (onAction == null)) {
        "actionLabel and onAction must be provided together"
    }
    require(actionLabel == null || actionLabel.isNotBlank()) {
        "actionLabel must not be blank"
    }
}

internal data class SafeCubeFeedbackPalette(
    val container: Color,
    val content: Color,
)

private fun SafeCubeBannerVariant.labelRes(): Int = when (this) {
    SafeCubeBannerVariant.Info -> R.string.design_system_feedback_variant_info
    SafeCubeBannerVariant.Warning -> R.string.design_system_feedback_variant_warning
    SafeCubeBannerVariant.Error -> R.string.design_system_feedback_variant_error
    SafeCubeBannerVariant.Offline -> R.string.design_system_feedback_variant_offline
    SafeCubeBannerVariant.Draft -> R.string.design_system_feedback_variant_draft
    SafeCubeBannerVariant.Conflict -> R.string.design_system_feedback_variant_conflict
    SafeCubeBannerVariant.Success -> R.string.design_system_feedback_variant_success
}

internal fun SafeCubeBannerVariant.icon(): ImageVector = when (this) {
    SafeCubeBannerVariant.Info -> Icons.Rounded.Info
    SafeCubeBannerVariant.Warning -> Icons.Rounded.Warning
    SafeCubeBannerVariant.Error -> Icons.Rounded.Error
    SafeCubeBannerVariant.Offline -> Icons.Rounded.CloudOff
    SafeCubeBannerVariant.Draft -> Icons.Rounded.Edit
    SafeCubeBannerVariant.Conflict -> Icons.Rounded.SyncProblem
    SafeCubeBannerVariant.Success -> Icons.Rounded.CheckCircle
}

@Composable
internal fun SafeCubeBannerVariant.palette(): SafeCubeFeedbackPalette {
    val colors = MaterialTheme.colorScheme
    return when (this) {
        SafeCubeBannerVariant.Info -> SafeCubeFeedbackPalette(
            container = colors.primaryContainer,
            content = colors.onPrimaryContainer,
        )
        SafeCubeBannerVariant.Warning,
        SafeCubeBannerVariant.Draft,
        SafeCubeBannerVariant.Conflict -> SafeCubeFeedbackPalette(
            container = colors.tertiaryContainer,
            content = colors.onTertiaryContainer,
        )
        SafeCubeBannerVariant.Error -> SafeCubeFeedbackPalette(
            container = colors.errorContainer,
            content = colors.onErrorContainer,
        )
        SafeCubeBannerVariant.Offline -> SafeCubeFeedbackPalette(
            container = colors.surfaceVariant,
            content = colors.onSurfaceVariant,
        )
        SafeCubeBannerVariant.Success -> SafeCubeFeedbackPalette(
            container = colors.secondaryContainer,
            content = colors.onSecondaryContainer,
        )
    }
}

@Preview(
    name = "Banner · Info · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Banner · Info · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SafeCubeBannerInfoPreview() = SafeCubeBannerCasePreview(SafeCubeBannerVariant.Info)

@Preview(name = "Banner · Warning · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Banner · Warning · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeBannerWarningPreview() = SafeCubeBannerCasePreview(SafeCubeBannerVariant.Warning)

@Preview(name = "Banner · Error · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Banner · Error · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeBannerErrorPreview() = SafeCubeBannerCasePreview(SafeCubeBannerVariant.Error)

@Preview(name = "Banner · Offline · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Banner · Offline · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeBannerOfflinePreview() = SafeCubeBannerCasePreview(SafeCubeBannerVariant.Offline)

@Preview(name = "Banner · Draft · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Banner · Draft · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeBannerDraftPreview() = SafeCubeBannerCasePreview(SafeCubeBannerVariant.Draft)

@Preview(name = "Banner · Conflict · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Banner · Conflict · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeBannerConflictPreview() = SafeCubeBannerCasePreview(SafeCubeBannerVariant.Conflict)

@Preview(name = "Banner · Success · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Banner · Success · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeBannerSuccessPreview() = SafeCubeBannerCasePreview(SafeCubeBannerVariant.Success)

@Composable
private fun SafeCubeBannerCasePreview(variant: SafeCubeBannerVariant) {
    SafeCubeTheme {
        SafeCubeBanner(
            message = "Local changes need your attention. Review the latest status.",
            variant = variant,
            actionLabel = "Review",
            onAction = {},
            onDismiss = {},
        )
    }
}

@Preview(name = "Progress · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Progress · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeProgressCasesPreview() {
    SafeCubeTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Large),
        ) {
            SafeCubeProgress(message = "Syncing your vault")
            SafeCubeProgress(message = "Sync progress", progress = 0.65f)
        }
    }
}

@Preview(name = "Empty states · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Empty states · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeEmptyStateCasesPreview() {
    SafeCubeTheme {
        Column(
            modifier = Modifier.padding(16.dp),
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

@Preview(
    name = "Error recovery · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Error recovery · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SafeCubeErrorRecoveryCasesPreview() {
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

@Preview(
    name = "Confirmation · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Confirmation · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SafeCubeConfirmationNormalPreview() {
    SafeCubeTheme {
        SafeCubeConfirmationDialog(
            title = "Delete item?",
            message = "This action cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@Preview(
    name = "Confirmation destructive · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Confirmation destructive · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SafeCubeConfirmationDestructivePreview() {
    SafeCubeTheme {
        SafeCubeConfirmationDialog(
            title = "Delete item?",
            message = "This action cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = {},
            onDismiss = {},
            destructive = true,
        )
    }
}

@Preview(
    name = "Confirmation loading · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Confirmation loading · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SafeCubeConfirmationLoadingPreview() {
    SafeCubeTheme {
        SafeCubeConfirmationDialog(
            title = "Deleting item",
            message = "Please wait.",
            confirmLabel = "Delete",
            onConfirm = {},
            onDismiss = {},
            destructive = true,
            loading = true,
        )
    }
}

@Preview(
    name = "Banner without actions · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Banner without actions · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SafeCubeBannerWithoutActionsPreview() {
    SafeCubeTheme {
        SafeCubeBanner(
            message = "Your vault is available on this device.",
            variant = SafeCubeBannerVariant.Info,
        )
    }
}
