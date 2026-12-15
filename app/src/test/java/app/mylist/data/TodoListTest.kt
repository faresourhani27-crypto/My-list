package app.mylist.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class TodoListTest {
    private fun listOf(vararg texts: String): TodoList =
        texts.reversed().fold(TodoList()) { list, text -> list.add(text) }

    private val TodoList.openTexts get() = open.map { it.text }

    @Test
    fun newToDosGoOnTopAndBlankOnesAreIgnored() {
        val list = listOf("a", "b").add("c").add("   ")
        assertEquals(kotlin.collections.listOf("c", "a", "b"), list.openTexts)
        assertEquals("ids are unique", list.open.size, list.open.map { it.id }.toSet().size)
    }

    @Test
    fun tickingOffMovesBetweenSectionsAndBack() {
        val list = listOf("a", "b", "c")
        val b = list.open[1].id
        val ticked = list.setFinished(b, true, now = 10)
        assertEquals(kotlin.collections.listOf("a", "c"), ticked.openTexts)
        assertTrue(ticked.finished.single().isFinished)

        val unticked = ticked.setFinished(b, false, now = 20)
        assertEquals("unticked goes back to the top", "b", unticked.open.first().text)
        assertTrue(unticked.finished.isEmpty())
        assertTrue(unticked.open.none { it.isFinished })
    }

    @Test
    fun newestFinishedComesFirst() {
        val list = listOf("a", "b")
        val done = list.setFinished(list.open[0].id, true, 1).setFinished(list.open[1].id, true, 2)
        assertEquals(kotlin.collections.listOf("b", "a"), done.finished.map { it.text })
    }

    @Test
    fun undoPutsADeletedToDoBackInItsPlace() {
        val list = listOf("a", "b", "c")
        val (without, removed) = list.delete(list.open[1].id)!!
        assertEquals(kotlin.collections.listOf("a", "c"), without.openTexts)
        assertEquals(list.openTexts, without.restore(removed).openTexts)
        assertNull(list.delete(999))
    }

    @Test
    fun aRestoredToDoGetsAnIdNoOtherToDoHas() {
        // The screen keys rows by id; reusing the deleted row would swipe the to-do away again.
        val list = listOf("a", "b")
        val (without, removed) = list.delete(list.open[0].id)!!
        val back = without.restore(removed).add("c")
        val ids = (back.open + back.finished).map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(removed.todo.id !in ids)
    }

    @Test
    fun undoPutsAFinishedToDoBackAmongTheFinished() {
        val list = listOf("a", "b").let { it.setFinished(it.open[0].id, true, 1) }
        val (without, removed) = list.delete(list.finished[0].id)!!
        val back = without.restore(removed)
        assertEquals(list.finished.map { it.text to it.finishedAt }, back.finished.map { it.text to it.finishedAt })
        assertEquals(list.open, back.open)
    }

    @Test
    fun movingDownAndUpTakesTheTargetsPlace() {
        val list = listOf("a", "b", "c", "d")
        val ids = list.open.map { it.id }
        assertEquals(kotlin.collections.listOf("b", "c", "a", "d"), list.move(ids[0], ids[2]).openTexts)
        assertEquals(kotlin.collections.listOf("d", "a", "b", "c"), list.move(ids[3], ids[0]).openTexts)
    }

    @Test
    fun nudgingStopsAtTheEnds() {
        val list = listOf("a", "b")
        val ids = list.open.map { it.id }
        assertSame(list, list.nudge(ids[0], -1))
        assertSame(list, list.nudge(ids[1], 1))
        assertEquals(kotlin.collections.listOf("b", "a"), list.nudge(ids[0], 1).openTexts)
    }

    @Test
    fun editingChangesTextButKeepsPlaceAndIgnoresBlank() {
        val list = listOf("a", "b")
        val id = list.open[1].id
        val edited = list.edit(id, "  bee ")
        assertEquals(kotlin.collections.listOf("a", "bee"), edited.openTexts)
        assertSame(edited, edited.edit(id, " "))
    }
}
