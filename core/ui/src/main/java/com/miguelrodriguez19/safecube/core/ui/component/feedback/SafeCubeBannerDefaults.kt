package com.miguelrodriguez19.safecube.core.ui.component.feedback

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SyncProblem
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.miguelrodriguez19.safecube.core.ui.R

enum class SafeCubeBannerVariant {
    Info,
    Warning,
    Error,
    Offline,
    Draft,
    Conflict,
    Success,
}

enum class SafeCubeBannerType {
    Standard,
    Mini,
}

internal data class SafeCubeFeedbackPalette(
    val container: Color,
    val content: Color,
)

internal fun requireOptionalAction(actionLabel: String?, onAction: (() -> Unit)?) {
    require((actionLabel == null) == (onAction == null)) {
        "actionLabel and onAction must be provided together"
    }
    require(actionLabel == null || actionLabel.isNotBlank()) {
        "actionLabel must not be blank"
    }
}

internal fun requireBannerTypeAction(
    type: SafeCubeBannerType,
    actionLabel: String?,
    onAction: (() -> Unit)?,
) {
    if (type == SafeCubeBannerType.Mini) {
        require(actionLabel == null && onAction == null) {
            "Mini banners do not support contextual actions; actionLabel and onAction must be null"
        }
    } else {
        requireOptionalAction(actionLabel, onAction)
    }
}

internal fun SafeCubeBannerVariant.labelRes(): Int = when (this) {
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

@Composable
internal fun SafeCubeBannerVariant.miniPalette(): SafeCubeFeedbackPalette {
    if (this != SafeCubeBannerVariant.Error) return palette()
    val colors = MaterialTheme.colorScheme
    return SafeCubeFeedbackPalette(container = colors.error, content = colors.onError)
}
