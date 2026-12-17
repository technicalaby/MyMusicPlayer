package com.mymusicplayer.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.mymusicplayer.app.model.AccentTheme

@Composable
fun MyMusicPlayerTheme(
    accentTheme: AccentTheme = AccentTheme.PURPLE,
    content: @Composable () -> Unit
) {
    val primary = Color(accentTheme.primaryHex)
    val secondary = Color(accentTheme.secondaryHex)

    val colorScheme = darkColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = primary.copy(alpha = 0.22f),
        onPrimaryContainer = TextPrimary,
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = secondary.copy(alpha = 0.20f),
        onSecondaryContainer = TextPrimary,
        background = DarkBackground,
        onBackground = TextPrimary,
        surface = DarkSurface,
        onSurface = TextPrimary,
        surfaceVariant = DarkSurfaceElevated,
        onSurfaceVariant = TextSecondary,
        outline = DarkBorder,
        error = AccentHeart,
        onError = Color.White
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
