package com.miguelrodriguez19.safecube.core.ui.component.feedback

import android.content.res.Configuration
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButton
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeButtonVariant
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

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
    require(dismissLabel == null || dismissLabel.isNotBlank()) { "dismissLabel must not be blank" }
    val resolvedDismissLabel = dismissLabel ?: androidx.compose.ui.res.stringResource(
        com.miguelrodriguez19.safecube.core.ui.R.string.action_cancel,
    )
    require(resolvedDismissLabel.isNotBlank()) { "dismissLabel must not be blank" }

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
        title = { Text(text = title, modifier = Modifier.semantics { heading() }) },
        text = {
            Text(
                text = AnnotatedString.fromHtml(message),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        },
        confirmButton = {
            SafeCubeButton(
                text = confirmLabel,
                onClick = onConfirm,
                variant = if (destructive) SafeCubeButtonVariant.Destructive
                else SafeCubeButtonVariant.Primary,
                enabled = !loading,
                loading = loading,
                modifier = Modifier.heightIn(min = SafeCubeSpacing.TouchTarget),
            )
        },
        dismissButton = if (showDismissAction) dismissButton else null,
    )
}

@Preview(name = "Confirmation · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Confirmation · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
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

@Preview(name = "Confirmation destructive · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Confirmation destructive · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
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

@Preview(name = "Confirmation loading · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Confirmation loading · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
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
