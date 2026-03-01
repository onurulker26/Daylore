package com.onurulker.daylore.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary            = NeonCyan,
    onPrimary          = NavyDark,
    primaryContainer   = NavyMedium,
    onPrimaryContainer = NeonCyan,
    secondary          = NeonYellow,
    onSecondary        = NavyDark,
    background         = NavyDark,
    onBackground       = TextPrimary,
    surface            = NavyDark,
    onSurface          = TextPrimary,
    surfaceVariant     = GlassBackground,
    onSurfaceVariant   = TextSecondary,
    outline            = GlassBorder,
    error              = CategoryWar
)

@Composable
fun DayloreTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = DayloreTypography,
        content     = content
    )
}
