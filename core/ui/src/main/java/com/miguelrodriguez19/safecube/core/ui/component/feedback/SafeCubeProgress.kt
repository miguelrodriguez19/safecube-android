package com.miguelrodriguez19.safecube.core.ui.component.feedback

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeSpacing
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeTheme

@Composable
fun SafeCubeProgress(message: String, modifier: Modifier = Modifier, progress: Float? = null) {
    require(progress == null || progress in 0f..1f) { "progress must be between 0 and 1" }
    Column(
        modifier = modifier.fillMaxWidth().semantics {
            liveRegion = LiveRegionMode.Polite
            stateDescription = message
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Medium),
    ) {
        if (progress == null) CircularProgressIndicator()
        else CircularProgressIndicator(progress = { progress })
        Text(text = message, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(name = "Progress · EN light", locale = "en", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Progress · ES dark", locale = "es", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SafeCubeProgressPreview() {
    SafeCubeTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(SafeCubeSpacing.Large),
        ) {
            SafeCubeProgress(message = "Syncing your vault")
            SafeCubeProgress(message = "Sync progress", progress = 0.65f)
        }
    }
}
