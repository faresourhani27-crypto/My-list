package app.mylist.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Our own colours, used on phones older than Android 12. Newer phones take their colours
// from the wallpaper instead.
private val Light = lightColorScheme(
    primary = Color(0xFF2F6A4E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2F1CD),
    onPrimaryContainer = Color(0xFF002113),
    secondary = Color(0xFF4D6356),
    tertiary = Color(0xFF3C6472),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF96D5B2),
    onPrimary = Color(0xFF003823),
    primaryContainer = Color(0xFF145138),
    onPrimaryContainer = Color(0xFFB2F1CD),
    secondary = Color(0xFFB4CCBC),
    tertiary = Color(0xFFA4CDDD),
)

@Composable
fun MyListTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        dark -> Dark
        else -> Light
    }
    MaterialTheme(colorScheme = colors, content = content)
}
