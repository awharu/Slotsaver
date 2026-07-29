package nz.co.slotsaver.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val SlotSaverColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = OnPrimary,
    primaryContainer = GoldDeep,
    onPrimaryContainer = OnPrimary,

    secondary = RoseGold,
    onSecondary = OnPrimary,
    secondaryContainer = RoseGoldDeep,
    onSecondaryContainer = OnPrimary,

    tertiary = WinGreen,
    onTertiary = OnPrimary,
    tertiaryContainer = WinGreenGlow,
    onTertiaryContainer = OnSurface,

    background = BackgroundTop,
    onBackground = OnSurface,

    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceMuted,
    surfaceContainer = SurfaceVariant,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = SurfaceHigh,

    error = SpendRed,
    onError = OnSurface,
    errorContainer = SpendRedDeep,
    onErrorContainer = OnSurface,

    outline = OnSurfaceDim,
    outlineVariant = OnSurfaceDim
)

@Composable
fun SlotSaverTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SlotSaverColorScheme,
        typography = SlotSaverTypography,
        content = content
    )
}

/**
 * Vertical background gradient that gives the app its "casino felt" depth.
 * Applied via [Modifier.casinoBackground] in the root scaffold.
 */
fun Modifier.casinoBackground(): Modifier = this.background(
    Brush.verticalGradient(
        colorStops = arrayOf(
            0.0f to BackgroundTop,
            0.5f to BackgroundBottom,
            1.0f to Color(0xFF0D0805)
        )
    )
)
