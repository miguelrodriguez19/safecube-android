package com.miguelrodriguez19.safecube.core.ui.component.action

import androidx.compose.ui.graphics.Color

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIconSize
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeMotion
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.roundToInt

enum class SafeCubeButtonVariant {
    Primary,
    Secondary,
    Text,
    Destructive,
    ErrorOutlined,
}

enum class SafeCubeIconButtonLoadingIndicator {
    Spinner,
    RotatingIcon,
}

@Composable
fun SafeCubeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: SafeCubeButtonVariant = SafeCubeButtonVariant.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    interactionSource: MutableInteractionSource? = null,
) {
    require(text.isNotBlank()) { "Button text must not be blank" }
    val loadingLabel = stringResource(R.string.design_system_loading)
    val effectiveEnabled = enabled && !loading
    val buttonModifier = modifier
        .defaultMinSize(minHeight = SafeCubeSpacing.TouchTarget)
        .semantics {
            if (loading) {
                stateDescription = loadingLabel
            }
        }
    val content: @Composable RowScope.() -> Unit = {
        SafeCubeButtonContent(
            text = text,
            loading = loading,
            progressColor = if (variant == SafeCubeButtonVariant.ErrorOutlined) {
                MaterialTheme.colorScheme.onError
            } else {
                MaterialTheme.colorScheme.primary
            },
        )
    }

    when (variant) {
        SafeCubeButtonVariant.Primary -> Button(
            onClick = { if (effectiveEnabled) onClick() },
            modifier = buttonModifier,
            enabled = effectiveEnabled,
            interactionSource = interactionSource,
            content = content,
        )

        SafeCubeButtonVariant.Secondary -> OutlinedButton(
            onClick = { if (effectiveEnabled) onClick() },
            modifier = buttonModifier,
            enabled = effectiveEnabled,
            interactionSource = interactionSource,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.secondary,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            content = content,
        )

        SafeCubeButtonVariant.Text -> TextButton(
            onClick = { if (effectiveEnabled) onClick() },
            modifier = buttonModifier,
            enabled = effectiveEnabled,
            interactionSource = interactionSource,
            colors = ButtonDefaults.textButtonColors(
                contentColor = LocalContentColor.current,
            ),
            content = content,
        )

        SafeCubeButtonVariant.ErrorOutlined -> {
            val foreground = MaterialTheme.colorScheme.onError
            val displayedForeground = if (enabled || loading) foreground else foreground.copy(alpha = 0.38f)
            OutlinedButton(
                onClick = { if (effectiveEnabled) onClick() },
                modifier = buttonModifier,
                enabled = effectiveEnabled,
                interactionSource = interactionSource,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = foreground,
                    disabledContainerColor = Color.Transparent,
                    disabledContentColor = displayedForeground,
                ),
                border = BorderStroke(1.dp, displayedForeground),
                content = content,
            )
        }

        SafeCubeButtonVariant.Destructive -> Button(
            onClick = { if (effectiveEnabled) onClick() },
            modifier = buttonModifier,
            enabled = effectiveEnabled,
            interactionSource = interactionSource,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
            ),
            content = content,
        )
    }
}

@Composable
fun SafeCubeIconButton(
    imageVector: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    interactionSource: MutableInteractionSource? = null,
    loadingIndicator: SafeCubeIconButtonLoadingIndicator =
        SafeCubeIconButtonLoadingIndicator.Spinner,
) {
    require(contentDescription.isNotBlank()) { "Icon button description must not be blank" }
    val loadingLabel = stringResource(R.string.design_system_loading)
    val effectiveEnabled = enabled && !loading
    IconButton(
        onClick = { if (effectiveEnabled) onClick() },
        modifier = modifier
            .defaultMinSize(
                minWidth = SafeCubeSpacing.TouchTarget,
                minHeight = SafeCubeSpacing.TouchTarget,
            )
            .semantics {
                if (loading) {
                    stateDescription = loadingLabel
                }
            },
        enabled = effectiveEnabled,
        interactionSource = interactionSource,
    ) {
        val rotation = if (loadingIndicator == SafeCubeIconButtonLoadingIndicator.RotatingIcon) {
            rememberLoadingIconRotation(loading)
        } else {
            null
        }
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                modifier = Modifier
                    .graphicsLayer { rotationZ = rotation?.value ?: 0f }
                    .alpha(if (loading) 0.6f else 1f),
            )
            if (loading && loadingIndicator == SafeCubeIconButtonLoadingIndicator.Spinner) {
                CircularProgressIndicator(
                    modifier = Modifier.size(SafeCubeIconSize.Medium),
                    strokeWidth = 2.dp,
                )
            }
        }
    }
}

@Preview(name = "SafeCubeButtons · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "SafeCubeButtons · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeButtonsPreview() {
    SafeCubeTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(SafeCubeSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
            ) {
                SafeCubeButtonVariant.entries.filter { it != SafeCubeButtonVariant.ErrorOutlined }.forEach { variant ->
                    SafeCubeButton(text = stringResource(R.string.vault_create_action), onClick = {}, variant = variant)
                }
                SafeCubeButton(text = stringResource(R.string.vault_create_action), onClick = {}, loading = true)
                SafeCubeButton(text = stringResource(R.string.vault_create_action), onClick = {}, enabled = false)
                SafeCubeIconButton(
                    imageVector = com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons.Close,
                    contentDescription = stringResource(R.string.design_system_dismiss_notice),
                    onClick = {},
                )
            }
        }
    }
}

@Composable
private fun rememberLoadingIconRotation(loading: Boolean): Animatable<Float, androidx.compose.animation.core.AnimationVector1D> {
    val angle = remember { Animatable(0f) }
    val latestLoading = rememberUpdatedState(loading)
    LaunchedEffect(Unit) {
        val motionScale = currentCoroutineContext()[MotionDurationScale]
        snapshotFlow { latestLoading.value to (motionScale?.scaleFactor ?: 1f) }
            .collectLatest { (active, scale) ->
                if (scale <= 0f) {
                    angle.snapTo(0f)
                } else if (active) {
                    var previousFrame: Long? = null
                    while (true) {
                        // Infinite-animation policy keeps normal Compose test clocks idle.
                        val frame = withInfiniteAnimationFrameNanos { it }
                        previousFrame?.let { previous ->
                            val turnNanos = SafeCubeMotion.SyncRotation.inWholeNanoseconds.toDouble() * scale
                            val degrees = (frame - previous) / turnNanos * 360.0
                            angle.snapTo(((angle.value + degrees) % 360.0).toFloat())
                        }
                        previousFrame = frame
                    }
                } else if (angle.value > 0f) {
                    val remainingMillis = (SafeCubeMotion.SyncRotation.inWholeMilliseconds *
                        (360f - angle.value) / 360f).roundToInt().coerceAtLeast(1)
                    angle.animateTo(360f, tween(remainingMillis, easing = LinearEasing))
                    angle.snapTo(0f)
                }
            }
    }
    return angle
}

@Composable
private fun SafeCubeButtonContent(
    text: String,
    loading: Boolean,
    progressColor: Color,
) {
    Box(
        modifier = Modifier.defaultMinSize(minHeight = SafeCubeSpacing.TouchTarget),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
        ) {
            Text(text = text)
            if (loading) {
                CircularProgressIndicator(
                    color = progressColor,
                    modifier = Modifier.size(SafeCubeIconSize.Medium),
                    strokeWidth = 2.dp,
                )
            }
        }
    }
}

@Preview(name = "Error outlined · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Error outlined · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeErrorOutlinedButtonPreview() {
    SafeCubeTheme {
        Surface(color = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError) {
            Column(
                modifier = Modifier.padding(SafeCubeSpacing.Large),
                verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Small),
            ) {
                listOf(true to false, true to true, false to false).forEach { (enabled, loading) ->
                    SafeCubeButton(
                        text = stringResource(R.string.design_system_feedback_retry),
                        onClick = {},
                        variant = SafeCubeButtonVariant.ErrorOutlined,
                        enabled = enabled,
                        loading = loading,
                    )
                }
            }
        }
    }
}
