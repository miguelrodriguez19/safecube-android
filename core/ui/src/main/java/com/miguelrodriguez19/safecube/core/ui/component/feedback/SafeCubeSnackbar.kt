package com.miguelrodriguez19.safecube.core.ui.component.feedback

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButton
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButtonVariant
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeDarkColorScheme
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeElevation
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeIcons
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeLightColorScheme
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

enum class SafeCubeSnackbarWidth {
    Content,
    Screen,
}

/** Retains Material's queue, announcements, animations and accessible timeout. */
@Composable
fun SafeCubeSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    snackbar: @Composable (SnackbarData) -> Unit = { SafeCubeSnackbar(snackbarData = it) },
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        SnackbarHost(hostState = hostState, snackbar = snackbar)
    }
}

/** Standard message, action and dismiss behavior, paired with the inverse surface. */
@Composable
fun SafeCubeSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier,
    actionOnNewLine: Boolean = false,
    textAlign: TextAlign = TextAlign.Center,
    widthMode: SafeCubeSnackbarWidth = SafeCubeSnackbarWidth.Content,
) {
    val actionLabel = snackbarData.visuals.actionLabel
    val action: (@Composable () -> Unit)? = if (actionLabel == null) null else {
        {
            SafeCubeButton(
                text = actionLabel,
                onClick = snackbarData::performAction,
                variant = SafeCubeButtonVariant.Text,
            )
        }
    }
    val dismissAction: (@Composable () -> Unit)? = if (!snackbarData.visuals.withDismissAction) null else {
        {
            SafeCubeIconButton(
                imageVector = SafeCubeIcons.Close,
                contentDescription = stringResource(R.string.design_system_dismiss_notice),
                onClick = snackbarData::dismiss,
            )
        }
    }
    SafeCubeSnackbar(
        modifier = modifier,
        action = action,
        dismissAction = dismissAction,
        actionOnNewLine = actionOnNewLine,
        textAlign = textAlign,
        widthMode = widthMode,
    ) {
        Text(text = snackbarData.visuals.message)
    }
}

/**
 * Custom presentation only; callers retain ownership of results and localized content.
 * [textAlign] applies to text and wrapped groups. [widthMode] fits content by default;
 * [SafeCubeSnackbarWidth.Screen] fills the available parent width while retaining outer gutters.
 */
@Composable
fun SafeCubeSnackbar(
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    dismissAction: (@Composable () -> Unit)? = null,
    actionOnNewLine: Boolean = false,
    textAlign: TextAlign = TextAlign.Center,
    widthMode: SafeCubeSnackbarWidth = SafeCubeSnackbarWidth.Content,
    content: @Composable () -> Unit,
) {
    val widthModifier = when (widthMode) {
        SafeCubeSnackbarWidth.Content -> Modifier
            .widthIn(max = SafeCubeSnackbarDefaults.MaxWidth)
            .width(IntrinsicSize.Max)
        SafeCubeSnackbarWidth.Screen -> Modifier.fillMaxWidth()
    }
    val horizontalAlignment = SafeCubeSnackbarDefaults.horizontalAlignment(textAlign)
    Surface(
        modifier = modifier
            .padding(SafeCubeSpacing.Medium)
            .then(widthModifier)
            .heightIn(min = SafeCubeSpacing.TouchTarget),
        shape = SnackbarDefaults.shape,
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        shadowElevation = SafeCubeElevation.Level3,
    ) {
        ProvideTextStyle(MaterialTheme.typography.bodyMedium.copy(textAlign = textAlign)) {
            if (actionOnNewLine && action != null) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = SafeCubeSpacing.Large,
                        vertical = SafeCubeSpacing.Small,
                    ),
                    horizontalAlignment = horizontalAlignment,
                    verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.ExtraSmall),
                ) {
                    Box(
                        Modifier.fillMaxWidth().wrapContentWidth(horizontalAlignment),
                        contentAlignment = Alignment.Center,
                    ) { content() }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(
                            SafeCubeSpacing.Small,
                            horizontalAlignment,
                        ),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        SnackbarActions(action, dismissAction)
                    }
                }
            } else {
                FlowRow(
                    modifier = Modifier.padding(
                        horizontal = SafeCubeSpacing.Large,
                        vertical = SafeCubeSpacing.Small,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(
                        SafeCubeSpacing.Small,
                        horizontalAlignment,
                    ),
                    verticalArrangement = Arrangement.spacedBy(
                        SafeCubeSpacing.ExtraSmall,
                        Alignment.CenterVertically,
                    ),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(contentAlignment = Alignment.Center) { content() }
                    SnackbarActions(action, dismissAction)
                }
            }
        }
    }
}

@Composable
private fun SnackbarActions(
    action: (@Composable () -> Unit)?,
    dismissAction: (@Composable () -> Unit)?,
) {
    if (action != null) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.inversePrimary) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge, content = action)
        }
    }
    if (dismissAction != null) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.inverseOnSurface) {
            dismissAction()
        }
    }
}

object SafeCubeSnackbarDefaults {
    /** Retains Material's maximum container width while allowing shorter content to shrink. */
    val MaxWidth = 600.dp

    /** Lets custom content arrange icon/text groups consistently with the requested text alignment. */
    fun horizontalAlignment(textAlign: TextAlign): Alignment.Horizontal = when (textAlign) {
        TextAlign.Left -> AbsoluteAlignment.Left
        TextAlign.Right -> AbsoluteAlignment.Right
        TextAlign.Start -> Alignment.Start
        TextAlign.End -> Alignment.End
        else -> Alignment.CenterHorizontally
    }

    /** Error emphasis must contrast with the snackbar's inverse, rather than page, surface. */
    val errorContentColor: Color
        @Composable get() = snackbarErrorContentColor(MaterialTheme.colorScheme)
}

internal fun snackbarErrorContentColor(colorScheme: ColorScheme): Color {
    val background = colorScheme.inverseSurface
    if (snackbarContrast(colorScheme.error, background) >= 4.5f) return colorScheme.error

    // An inverse surface needs the opposite palette's error tone when the current one is faint.
    return listOf(SafeCubeLightColorScheme.error, SafeCubeDarkColorScheme.error)
        .maxBy { snackbarContrast(it, background) }
}

private fun snackbarContrast(foreground: Color, background: Color): Float {
    val foregroundLuminance = foreground.luminance()
    val backgroundLuminance = background.luminance()
    return (maxOf(foregroundLuminance, backgroundLuminance) + 0.05f) /
        (minOf(foregroundLuminance, backgroundLuminance) + 0.05f)
}

@Preview(name = "Snackbar · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Snackbar · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeSnackbarPreview() {
    SafeCubeTheme {
        SafeCubeSnackbar { Text(stringResource(R.string.sync_status_synced)) }
    }
}

@Preview(
    name = "Snackbar · Alignment and width · EN light", locale = "en", widthDp = 360, heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Snackbar · Alignment and width · ES dark", locale = "es", widthDp = 360, heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun SafeCubeSnackbarOptionsPreview() {
    SafeCubeTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(SafeCubeSpacing.Large),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SafeCubeSnackbarWidth.entries.forEach { widthMode ->
                    listOf(TextAlign.Left, TextAlign.Center, TextAlign.Right).forEach { textAlign ->
                        Text(
                            text = "$widthMode · $textAlign",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SafeCubeSnackbar(textAlign = textAlign, widthMode = widthMode) {
                            Text(stringResource(R.string.sync_status_synced))
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Snackbar · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Snackbar · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeSnackbarLargerPreview() {
    SafeCubeTheme {
        SafeCubeSnackbar { Text("Larger Synthetic feedback / Aviso de ejemplo mas largo") }
    }
}
