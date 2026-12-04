package com.miguelrodriguez19.safecube.core.ui.component.feedback.banner

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeBannerType
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeBannerVariant
import com.miguelrodriguez19.safecube.core.ui.component.feedback.requireBannerTypeAction

/** Banner API for both full and compact feedback. Mini rejects contextual actions explicitly. */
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
    type: SafeCubeBannerType = SafeCubeBannerType.Standard,
    icon: ImageVector? = null,
) {
    requireBannerTypeAction(type, actionLabel, onAction)
    val dismissLabel = dismissContentDescription
        ?: stringResource(R.string.design_system_dismiss_notice)
    require(onDismiss == null || dismissLabel.isNotBlank()) {
        "Banner close description must not be blank"
    }

    when (type) {
        SafeCubeBannerType.Standard -> SafeCubeStandardBanner(
            message = message,
            variant = variant,
            modifier = modifier,
            actionLabel = actionLabel,
            onAction = onAction,
            actionEnabled = actionEnabled,
            actionLoading = actionLoading,
            liveRegionMode = liveRegionMode,
            announceState = announceState,
            onDismiss = onDismiss,
            dismissLabel = dismissLabel,
            icon = icon,
        )
        SafeCubeBannerType.Mini -> SafeCubeMiniBanner(
            message = message,
            modifier = modifier,
            variant = variant,
            onDismiss = onDismiss,
            dismissLabel = dismissLabel,
            icon = icon,
            announceState = announceState,
            liveRegionMode = liveRegionMode,
        )
    }
}

