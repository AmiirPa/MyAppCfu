package ir.konkur.planner.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Pixel / M3 «SearchBar»: قرص کامل (۲۸)، ظرف surfaceContainerHigh، بدون خط زیر. */
val PixelSearchShape = RoundedCornerShape(28.dp)

@Composable
fun pixelSearchColors(): TextFieldColors {
    val c = MaterialTheme.colorScheme
    return TextFieldDefaults.colors(
        focusedContainerColor = c.surfaceContainerHigh,
        unfocusedContainerColor = c.surfaceContainerHigh,
        disabledContainerColor = c.surfaceContainerHigh,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        cursorColor = c.primary,
        focusedLeadingIconColor = c.onSurface,
        unfocusedLeadingIconColor = c.onSurface,
        focusedPlaceholderColor = c.onSurfaceVariant,
        unfocusedPlaceholderColor = c.onSurfaceVariant
    )
}
