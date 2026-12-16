package app.mylist.ui

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ListViewModelTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val file = File(app.filesDir, "todos.json")

    @Before
    fun noSavedList() {
        file.delete()
    }

    @Test
    fun aDragIsSavedOnceItStopsAndLeavingSavesAtOnce() {
        val vm = ListViewModel(app)
        vm.add("Water the plants")
        vm.add("Buy milk")
        val ids = vm.list.value.open.map { it.id }
        // A drag: many moves in a row. None of them is written while it goes on.
        repeat(10) { vm.move(ids[it % 2], ids[(it + 1) % 2]) }
        assertFalse("nothing written mid-drag", file.exists())

        // Going to the background writes the list straight away.
        vm.saveNow()
        assertTrue(file.readText().contains("Buy milk"))

        // And the saved list comes back in the same order.
        assertTrue(ListViewModel(app).list.value == vm.list.value)
    }
}
