package app.mylist.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Fixed colours on every Android version. The owner chose cream and amber for light mode and a
// warm dark: never take colours from the wallpaper (no dynamic colour), and no green.

internal val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFFD97706),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD873),
    onPrimaryContainer = Color(0xFF1C1917),
    secondary = Color(0xFFD97706),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFF1C7),
    onSecondaryContainer = Color(0xFF1C1917),
    tertiary = Color(0xFFD97706),
    background = Color(0xFFFFFBEB),
    onBackground = Color(0xFF1C1917),
    surface = Color(0xFFFFFBEB),
    onSurface = Color(0xFF1C1917),
    surfaceVariant = Color(0xFFF6EEDB),
    onSurfaceVariant = Color(0xFF6B635C),
    surfaceTint = Color(0xFFD97706),
    surfaceBright = Color(0xFFFFFBEB),
    surfaceDim = Color(0xFFF2EAD6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFDF5),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFF6DE),
    surfaceContainerHighest = Color(0xFFFAF0D7),
    outline = Color(0xFF8C8279),
    outlineVariant = Color(0xFFEDE4D0),
    error = Color(0xFFB91C1C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDE2DD),
    onErrorContainer = Color(0xFF7F1D1D),
    inverseSurface = Color(0xFF2E2923),
    inverseOnSurface = Color(0xFFF4EEE3),
    inversePrimary = Color(0xFFF2B84B),
    scrim = Color(0xFF1C1917),
)

internal val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFF2B84B),
    onPrimary = Color(0xFF2A1C00),
    primaryContainer = Color(0xFFF2B84B),
    onPrimaryContainer = Color(0xFF2A1C00),
    secondary = Color(0xFFF2B84B),
    onSecondary = Color(0xFF2A1C00),
    secondaryContainer = Color(0xFF3A3024),
    onSecondaryContainer = Color(0xFFF4EEE3),
    tertiary = Color(0xFFF2B84B),
    background = Color(0xFF1A1714),
    onBackground = Color(0xFFF4EEE3),
    surface = Color(0xFF1A1714),
    onSurface = Color(0xFFF4EEE3),
    surfaceVariant = Color(0xFF2E2822),
    onSurfaceVariant = Color(0xFFB3A899),
    surfaceTint = Color(0xFFF2B84B),
    surfaceBright = Color(0xFF332D26),
    surfaceDim = Color(0xFF1A1714),
    surfaceContainerLowest = Color(0xFF26211B),
    surfaceContainerLow = Color(0xFF211D18),
    surfaceContainer = Color(0xFF26211B),
    surfaceContainerHigh = Color(0xFF2E2822),
    surfaceContainerHighest = Color(0xFF37312A),
    outline = Color(0xFF8E8475),
    outlineVariant = Color(0xFF37312A),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1D16),
    onErrorContainer = Color(0xFFFDE2DD),
    inverseSurface = Color(0xFF3A342C),
    inverseOnSurface = Color(0xFFF4EEE3),
    inversePrimary = Color(0xFFF2B84B),
    scrim = Color(0xFF000000),
)

internal fun myListColors(dark: Boolean): ColorScheme = if (dark) DarkColors else LightColors

/** Colours the Material scheme has no slot for. */
object MyListExtraColors {
    fun swipeDelete(dark: Boolean): Color = if (dark) Color(0xFF9A3412) else Color(0xFFC2410C)
}

@Composable
fun MyListTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = myListColors(isSystemInDarkTheme()),
        typography = MyListTypography,
        content = content,
    )
}
