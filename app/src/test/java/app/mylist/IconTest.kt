package app.mylist

import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.ColorDrawable
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class IconTest {
    @Test
    fun calmStonesAdaptiveIcon() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val icon = context.getDrawable(R.mipmap.ic_launcher)
        assertTrue("adaptive icon", icon is AdaptiveIconDrawable)
        icon as AdaptiveIconDrawable
        // The old icon had a plain green colour behind it; Calm Stones has a honey gradient.
        assertFalse("background is the gradient, not a flat colour", icon.background is ColorDrawable)
        assertNotNull("one-colour layer for themed icons", icon.monochrome)
    }
}
