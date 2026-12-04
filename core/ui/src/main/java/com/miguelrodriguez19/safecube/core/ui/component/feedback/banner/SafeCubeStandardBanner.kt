package com.miguelrodriguez19.safecube.core.ui.component.feedback.banner

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButton
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButtonVariant
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.component.feedback.SafeCubeBannerVariant
import com.miguelrodriguez19.safecube.core.ui.component.feedback.icon
import com.miguelrodriguez19.safecube.core.ui.component.feedback.labelRes
import com.miguelrodriguez19.safecube.core.ui.component.feedback.palette
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeElevation
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeShape
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

@Composable
internal fun SafeCubeStandardBanner(
    message: String,
    variant: SafeCubeBannerVariant,
    modifier: Modifier,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    actionEnabled: Boolean,
    actionLoading: Boolean,
    liveRegionMode: LiveRegionMode?,
    announceState: Boolean,
    onDismiss: (() -> Unit)?,
    dismissLabel: String,
    icon: ImageVector?,
) {
    val stateLabel = stringResource(variant.labelRes())
    val palette = variant.palette()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                if (announceState && liveRegionMode != null) liveRegion = liveRegionMode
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
                    imageVector = icon ?: variant.icon(),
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
                        if (dismissRef != null) end.linkTo(
                            dismissRef.start,
                            margin = SafeCubeSpacing.Small
                        )
                        else end.linkTo(parent.end)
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
                        if (dismissRef != null) end.linkTo(
                            dismissRef.start,
                            margin = SafeCubeSpacing.Small
                        )
                        else end.linkTo(parent.end)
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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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

@Preview(name = "Banner · Info · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Banner · Info · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeBannerPreview() = BannerPreviewCase(SafeCubeBannerVariant.Info)

@Preview(
    name = "Banner · Warning · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Banner · Warning · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SafeCubeBannerWarningPreview() = BannerPreviewCase(SafeCubeBannerVariant.Warning)

@Preview(name = "Banner · Error · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Banner · Error · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeBannerErrorPreview() = BannerPreviewCase(SafeCubeBannerVariant.Error)

@Preview(
    name = "Banner · Offline · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Banner · Offline · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SafeCubeBannerOfflinePreview() = BannerPreviewCase(SafeCubeBannerVariant.Offline)

@Preview(name = "Banner · Draft · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Banner · Draft · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeBannerDraftPreview() = BannerPreviewCase(SafeCubeBannerVariant.Draft)

@Preview(
    name = "Banner · Conflict · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Banner · Conflict · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SafeCubeBannerConflictPreview() = BannerPreviewCase(SafeCubeBannerVariant.Conflict)

@Preview(
    name = "Banner · Success · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Banner · Success · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SafeCubeBannerSuccessPreview() = BannerPreviewCase(SafeCubeBannerVariant.Success)

@Composable
private fun BannerPreviewCase(variant: SafeCubeBannerVariant) {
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

@Preview(
    name = "Banner without actions · EN light",
    locale = "en",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Banner without actions · ES dark",
    locale = "es",
    uiMode = Configuration.UI_MODE_NIGHT_YES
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
