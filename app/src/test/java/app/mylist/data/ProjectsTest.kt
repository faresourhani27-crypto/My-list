package app.mylist.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ProjectsTest {
    @get:Rule
    val dir = TemporaryFolder()

    private val TodoList.personal get() = projects.first().id

    @Test
    fun aNewListHasOneProject() {
        val list = TodoList()
        assertEquals(listOf("Personal"), list.projects.map { it.name })
    }

    @Test
    fun eachProjectKeepsItsOwnToDos() {
        val start = TodoList().addProject("Study")
        val study = start.projects.last().id
        val list = start.add("Buy bread", start.personal).add("Read 20 pages", study).add("Call the garage", start.personal)
        assertEquals(listOf("Call the garage", "Buy bread"), list.openIn(list.personal).map { it.text })
        assertEquals(listOf("Read 20 pages"), list.openIn(study).map { it.text })

        val ticked = list.setFinished(list.openIn(study).single().id, true, now = 5)
        assertTrue(ticked.openIn(study).isEmpty())
        assertEquals(listOf("Read 20 pages"), ticked.finishedIn(study).map { it.text })
        assertTrue(ticked.finishedIn(ticked.personal).isEmpty())
    }

    @Test
    fun movingAndNudgingStayInsideTheProject() {
        val start = TodoList().addProject("Study")
        val study = start.projects.last().id
        // Saved order mixes the projects: p2, s1, p1 (newest first).
        val list = start.add("p1", start.personal).add("s1", study).add("p2", start.personal)
        val p2 = list.openIn(list.personal)[0].id
        val nudged = list.nudge(p2, 1)
        assertEquals(listOf("p1", "p2"), nudged.openIn(list.personal).map { it.text })
        assertSame("can't go past the project's last to-do", nudged, nudged.nudge(p2, 1))
        assertEquals(listOf("s1"), nudged.openIn(study).map { it.text })
    }

    @Test
    fun renameAndDeleteProjects() {
        val start = TodoList().addProject("Study")
        val study = start.projects.last().id
        val list = start.add("Read 20 pages", study).renameProject(study, "  School ")
        assertEquals("School", list.projects.last().name)
        assertSame("blank names are ignored", list, list.renameProject(study, " "))

        val deleted = list.deleteProject(study)
        assertEquals(listOf("Personal"), deleted.projects.map { it.name })
        assertTrue("its to-dos go with it", deleted.open.isEmpty())
        assertSame("the last project stays", deleted, deleted.deleteProject(deleted.personal))
    }

    @Test
    fun newProjectsGetIdsNoOtherProjectHas() {
        val list = TodoList().addProject("A").addProject("B").addProject("  ")
        assertEquals(listOf("Personal", "A", "B"), list.projects.map { it.name })
        assertEquals(3, list.projects.map { it.id }.toSet().size)
        val again = list.deleteProject(list.projects.last().id).addProject("C")
        assertTrue(again.projects.last().id !in list.projects.dropLast(1).map { it.id })
    }

    @Test
    fun aListSavedBeforeProjectsGoesIntoPersonal() {
        // How 1.0 to 1.3 saved the list: no projects, no project on each to-do.
        val file = File(dir.root, "todos.json")
        file.writeText("""{"open":[{"id":2,"text":"Buy milk"}],"finished":[{"id":1,"text":"Old","finishedAt":5}],"nextId":3}""")
        val list = TodoStore(file).load()
        assertEquals(listOf("Personal"), list.projects.map { it.name })
        assertEquals(listOf("Buy milk"), list.openIn(list.personal).map { it.text })
        assertEquals(listOf("Old"), list.finishedIn(list.personal).map { it.text })
    }

    @Test
    fun projectsAreSavedAndComeBack() {
        val file = File(dir.root, "todos.json")
        val start = TodoList().addProject("Study")
        val list = start.add("Read", start.projects.last().id)
        TodoStore(file).save(list)
        assertEquals(list, TodoStore(file).load())
    }
}
