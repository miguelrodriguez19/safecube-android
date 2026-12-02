package com.miguelrodriguez19.safecube.core.ui.component.navigation

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.R
import com.miguelrodriguez19.safecube.core.ui.component.action.SafeCubeIconButton
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeElevation
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun SafeCubeTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
    navigationContentDescription: String? = null,
    onNavigationClick: () -> Unit = {},
    titleTextStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    actions: @Composable RowScope.() -> Unit = {},
) {
    require(navigationIcon == null || !navigationContentDescription.isNullOrBlank()) {
        "navigationContentDescription is required when navigationIcon is provided"
    }
    val resolvedNavigationContentDescription = navigationContentDescription.orEmpty()

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = SafeCubeElevation.Level0,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = SafeCubeSpacing.TouchTarget)
                .padding(
                    horizontal = SafeCubeSpacing.Small,
                    vertical = SafeCubeSpacing.Small,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navigationIcon?.let { icon ->
                SafeCubeIconButton(
                    imageVector = icon,
                    contentDescription = resolvedNavigationContentDescription,
                    onClick = onNavigationClick,
                    modifier = Modifier,
                )
                Spacer(modifier = Modifier.width(SafeCubeSpacing.Small))
            }
            Text(
                text = title,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
                style = titleTextStyle,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}

@Preview(name = "Top app bar · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Top app bar · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeTopAppBarPreview() {
    SafeCubeTheme {
        SafeCubeTopAppBar(title = stringResource(R.string.vault_label))
    }
}
