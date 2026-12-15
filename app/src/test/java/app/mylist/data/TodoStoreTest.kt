package app.mylist.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class TodoStoreTest {
    @get:Rule
    val dir = TemporaryFolder()

    @Test
    fun aSavedListComesBackTheSame() {
        val file = File(dir.root, "todos.json")
        val list = TodoList().add("a").add("b").let { it.setFinished(it.open[1].id, true, 5) }
        TodoStore(file).save(list)
        assertEquals(list, TodoStore(file).load())
        assertTrue("no temporary file left behind", dir.root.list()!!.toList() == kotlin.collections.listOf("todos.json"))
    }

    @Test
    fun anUnreadableFileIsKeptAsideNotOverwritten() {
        val file = File(dir.root, "todos.json")
        file.writeText("{ not json")
        val store = TodoStore(file)
        assertEquals(TodoList(), store.load())
        store.save(TodoList().add("new"))
        assertEquals("{ not json", File(dir.root, "todos.json.unreadable").readText())
    }
}
