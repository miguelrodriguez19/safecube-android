package com.miguelrodriguez19.safecube.core.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.miguelrodriguez19.safecube.core.ui.component.feedback.snackbarErrorContentColor
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeDarkColorScheme
import com.miguelrodriguez19.safecube.core.ui.theme.SafeCubeLightColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeCubeSnackbarColorTest {
    @Test
    fun `error emphasis has AA contrast on both inverse brand surfaces`() {
        listOf(SafeCubeLightColorScheme, SafeCubeDarkColorScheme).forEach { scheme ->
            val color = snackbarErrorContentColor(scheme)
            val luminances = listOf(color.luminance(), scheme.inverseSurface.luminance())
            val contrast = (luminances.max() + 0.05f) / (luminances.min() + 0.05f)

            assertTrue("Error emphasis must have AA contrast", contrast >= 4.5f)
        }
        assertEquals(SafeCubeLightColorScheme.error, snackbarErrorContentColor(SafeCubeDarkColorScheme))
        assertEquals(SafeCubeDarkColorScheme.error, snackbarErrorContentColor(SafeCubeLightColorScheme))
    }

    @Test
    fun `readable themed error color is retained for dynamic palettes`() {
        val error = Color(0xFFFFDAD6)
        val scheme = SafeCubeLightColorScheme.copy(error = error)

        assertEquals(error, snackbarErrorContentColor(scheme))
    }
}
