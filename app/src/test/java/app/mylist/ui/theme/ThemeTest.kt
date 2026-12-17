package app.mylist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class ThemeTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun lightIsCreamAndAmber() {
        val c = myListColors(dark = false)
        assertEquals(Color(0xFFFFFBEB), c.background)
        assertEquals(Color(0xFFFFFBEB), c.surface)
        assertEquals(Color(0xFFD97706), c.primary)
        assertEquals(Color(0xFFFFD873), c.primaryContainer)
        assertEquals(Color(0xFF1C1917), c.onSurface)
    }

    @Test
    fun darkIsWarm() {
        val c = myListColors(dark = true)
        assertEquals(Color(0xFF1A1714), c.background)
        assertEquals(Color(0xFFF2B84B), c.primary)
        assertEquals(Color(0xFFF4EEE3), c.onSurface)
    }

    /** Android 13 used to take the wallpaper's colours; now it gets the cream scheme too. */
    @Test
    fun noWallpaperColoursOnAndroid13() {
        var background = Color.Unspecified
        rule.setContent { MyListTheme { background = MaterialTheme.colorScheme.background } }
        rule.waitForIdle()
        assertEquals(Color(0xFFFFFBEB), background)
    }

    @Test
    fun textUsesNunito() {
        assertEquals(Nunito, MyListTypography.bodyLarge.fontFamily)
        assertEquals(Nunito, MyListTypography.headlineLarge.fontFamily)
    }
}
