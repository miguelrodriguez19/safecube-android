package com.miguelrodriguez19.safecube.core.ui.component.feedback

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeShape
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

/**
 * Compact feedback row. The caller owns its visibility and supplies already localized [message].
 * The message is exposed as one reading unit; the optional close action remains independently
 * accessible.
 */
@Composable
fun SafeCubeMiniBanner(
    message: String,
    modifier: Modifier = Modifier,
    variant: SafeCubeBannerVariant = SafeCubeBannerVariant.Error,
    onDismiss: (() -> Unit)? = null,
    icon: ImageVector? = null,
    announceState: Boolean = true,
) {
    require(message.isNotBlank()) { "message must not be blank" }

    val palette = variant.miniPalette()
    val defaultIcon = if (variant == SafeCubeBannerVariant.Error) {
        SafeCubeIcons.Warning
    } else {
        variant.icon()
    }
    val dismissLabel = if (onDismiss != null) {
        stringResource(R.string.design_system_dismiss_notice)
    } else {
        null
    }

    CompositionLocalProvider(LocalContentColor provides palette.content) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .background(color = palette.container, shape = SafeCubeShape.Medium)
                .semantics(mergeDescendants = true) {
                    if (announceState) liveRegion = LiveRegionMode.Polite
                }
                .padding(SafeCubeSpacing.Small),
            horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon ?: defaultIcon,
                contentDescription = null,
                tint = palette.content,
                modifier = Modifier.size(SafeCubeIconSize.Medium),
            )
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = palette.content,
            )
            if (onDismiss != null && dismissLabel != null) {
                SafeCubeIconButton(
                    imageVector = SafeCubeIcons.Close,
                    contentDescription = dismissLabel,
                    onClick = onDismiss,
                    modifier = Modifier.size(SafeCubeSpacing.TouchTarget),
                )
            }
        }
    }
}

@Composable
private fun SafeCubeBannerVariant.miniPalette(): SafeCubeFeedbackPalette =
    if (this == SafeCubeBannerVariant.Error) {
        val colors = MaterialTheme.colorScheme
        SafeCubeFeedbackPalette(
            container = colors.error,
            content = colors.onError,
        )
    } else {
        palette()
    }

@Preview(name = "Mini banner · Error · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Mini banner · Error · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeMiniBannerErrorPreview() {
    SafeCubeTheme {
        SafeCubeMiniBanner(
            message = stringResource(R.string.design_system_mini_banner_preview_error),
            onDismiss = {},
        )
    }
}

@Preview(name = "Mini banner · Warning · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Mini banner · Warning · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeMiniBannerVariantsPreview() {
    SafeCubeTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(SafeCubeSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
            ) {
                SafeCubeMiniBanner(
                    message = stringResource(R.string.design_system_mini_banner_preview_warning),
                    variant = SafeCubeBannerVariant.Warning,
                    onDismiss = {},
                )
                SafeCubeMiniBanner(
                    message = stringResource(R.string.design_system_mini_banner_preview_offline),
                    variant = SafeCubeBannerVariant.Offline,
                )
            }
        }
    }
}

@Preview(
    name = "Mini banner · Long · ES dark · 200%",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 320,
)
@Composable
private fun SafeCubeMiniBannerLongPreview() {
    SafeCubeTheme {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val longMessage = stringResource(R.string.design_system_mini_banner_preview_long)
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides
                androidx.compose.ui.unit.Density(density.density, 2f),
        ) {
            SafeCubeMiniBanner(
                message = longMessage,
                onDismiss = {},
            )
        }
    }
}
