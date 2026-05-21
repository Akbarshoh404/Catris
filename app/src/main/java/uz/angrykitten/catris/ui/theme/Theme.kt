package uz.angrykitten.catris.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary          = NeonCyan,
    onPrimary        = DarkBackground,
    primaryContainer = DarkCardBg,
    onPrimaryContainer = NeonCyan,
    secondary        = NeonPurple,
    onSecondary      = DarkBackground,
    secondaryContainer = DarkCardBg,
    onSecondaryContainer = NeonPurple,
    tertiary         = NeonGreen,
    background       = DarkBackground,
    onBackground     = TextPrimary,
    surface          = DarkSurface,
    onSurface        = TextPrimary,
    surfaceVariant   = DarkCardBg,
    onSurfaceVariant = TextSecondary,
    outline          = DarkBorder,
    error            = ColorZ
)

private val LightColors = lightColorScheme(
    primary          = ColorJ,
    onPrimary        = LightBackground,
    primaryContainer = LightCardBg,
    onPrimaryContainer = ColorJ,
    secondary        = ColorT,
    onSecondary      = LightBackground,
    secondaryContainer = LightCardBg,
    onSecondaryContainer = ColorT,
    background       = LightBackground,
    onBackground     = TextPrimaryDark,
    surface          = LightSurface,
    onSurface        = TextPrimaryDark,
    surfaceVariant   = LightCardBg,
    onSurfaceVariant = TextSecondaryDark,
    outline          = LightBorder,
    error            = ColorZ
)

@Composable
fun TetrisTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography  = CatrisTypography,
        content     = content
    )
}
