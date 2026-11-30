package com.miguelrodriguez19.safecube.core.ui.component

import android.content.res.Configuration
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeDarkColorScheme
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeLightColorScheme
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

/** Retains Material's queue, announcements, animations and accessible timeout. */
@Composable
fun SafeCubeSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    snackbar: @Composable (SnackbarData) -> Unit = { SafeCubeSnackbar(snackbarData = it) },
) {
    SnackbarHost(hostState = hostState, modifier = modifier, snackbar = snackbar)
}

/** Standard message, action and dismiss behavior, paired with the inverse surface. */
@Composable
fun SafeCubeSnackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier,
    actionOnNewLine: Boolean = false,
) {
    Snackbar(
        snackbarData = snackbarData,
        modifier = modifier,
        actionOnNewLine = actionOnNewLine,
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        actionColor = MaterialTheme.colorScheme.inversePrimary,
        actionContentColor = MaterialTheme.colorScheme.inversePrimary,
        dismissActionContentColor = MaterialTheme.colorScheme.inverseOnSurface,
    )
}

/** Custom presentation only; callers retain ownership of results and localized content. */
@Composable
fun SafeCubeSnackbar(
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    dismissAction: (@Composable () -> Unit)? = null,
    actionOnNewLine: Boolean = false,
    content: @Composable () -> Unit,
) {
    Snackbar(
        modifier = modifier,
        action = action,
        dismissAction = dismissAction,
        actionOnNewLine = actionOnNewLine,
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        actionContentColor = MaterialTheme.colorScheme.inversePrimary,
        dismissActionContentColor = MaterialTheme.colorScheme.inverseOnSurface,
        content = content,
    )
}

object SafeCubeSnackbarDefaults {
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
        SafeCubeSnackbar { Text("Synthetic feedback / Aviso de ejemplo") }
    }
}
