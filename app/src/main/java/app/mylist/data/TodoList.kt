package app.mylist.data

import kotlinx.serialization.Serializable

/** The project every to-do saved before projects existed (1.0 to 1.3) belongs to. */
const val FIRST_PROJECT = 1L

/** A named group of to-dos, like "Personal" or "Study". */
@Serializable
data class Project(val id: Long, val name: String)

/**
 * One to-do. [finishedAt] is set while it is ticked off, so the finished ones can be shown newest
 * first. [projectId] says which project it is in; older files have none, so it defaults to the first.
 */
@Serializable
data class Todo(
    val id: Long,
    val text: String,
    val finishedAt: Long? = null,
    val projectId: Long = FIRST_PROJECT,
) {
    val isFinished: Boolean get() = finishedAt != null
}

/** Where a deleted to-do was, so "Undo" can put it back in the same place. */
data class Removed(val todo: Todo, val index: Int)

/**
 * The whole list as it is saved. [open] is in the order the person arranged it; [finished] is
 * newest first. Both hold every project's to-dos; [openIn] and [finishedIn] pick one project's.
 * There is always at least one project. Every change returns a new list and leaves this one as it was.
 */
@Serializable
data class TodoList(
    val open: List<Todo> = emptyList(),
    val finished: List<Todo> = emptyList(),
    val nextId: Long = 1,
    val projects: List<Project> = listOf(Project(FIRST_PROJECT, "Personal")),
    val nextProjectId: Long = FIRST_PROJECT + 1,
) {
    fun openIn(projectId: Long): List<Todo> = open.filter { it.projectId == projectId }
    fun finishedIn(projectId: Long): List<Todo> = finished.filter { it.projectId == projectId }

    /** Adds [text] at the top of a project's open to-dos. Blank text adds nothing. */
    fun add(text: String, projectId: Long = projects.first().id): TodoList {
        val clean = text.trim()
        if (clean.isEmpty()) return this
        return copy(open = listOf(Todo(nextId, clean, projectId = projectId)) + open, nextId = nextId + 1)
    }

    /** Adds a project at the end. Blank names add nothing. */
    fun addProject(name: String): TodoList {
        val clean = name.trim()
        if (clean.isEmpty()) return this
        return copy(projects = projects + Project(nextProjectId, clean), nextProjectId = nextProjectId + 1)
    }

    /** Renames a project. A blank name leaves it as it was. */
    fun renameProject(id: Long, name: String): TodoList {
        val clean = name.trim()
        if (clean.isEmpty() || projects.none { it.id == id }) return this
        return copy(projects = projects.map { if (it.id == id) it.copy(name = clean) else it })
    }

    /** Deletes a project and its to-dos. The last project can't be deleted. */
    fun deleteProject(id: Long): TodoList {
        if (projects.size < 2 || projects.none { it.id == id }) return this
        return copy(
            projects = projects.filter { it.id != id },
            open = open.filter { it.projectId != id },
            finished = finished.filter { it.projectId != id },
        )
    }

    /** Changes a to-do's text. Blank text leaves it as it was. */
    fun edit(id: Long, text: String): TodoList {
        val clean = text.trim()
        if (clean.isEmpty()) return this
        fun List<Todo>.renamed() = map { if (it.id == id) it.copy(text = clean) else it }
        return copy(open = open.renamed(), finished = finished.renamed())
    }

    /**
     * Ticks a to-do off (it moves to the top of the finished ones) or back on (it goes back to
     * the top of the open ones).
     */
    fun setFinished(id: Long, finished: Boolean, now: Long): TodoList {
        return if (finished) {
            val todo = open.find { it.id == id } ?: return this
            copy(
                open = open - todo,
                finished = listOf(todo.copy(finishedAt = now)) + this.finished,
            )
        } else {
            val todo = this.finished.find { it.id == id } ?: return this
            copy(
                open = listOf(todo.copy(finishedAt = null)) + open,
                finished = this.finished - todo,
            )
        }
    }

    /** Deletes a to-do and says where it was, or returns null when there is no such to-do. */
    fun delete(id: Long): Pair<TodoList, Removed>? {
        open.indexOfFirst { it.id == id }.takeIf { it >= 0 }?.let { i ->
            return copy(open = open.filterIndexed { j, _ -> j != i }) to Removed(open[i], i)
        }
        finished.indexOfFirst { it.id == id }.takeIf { it >= 0 }?.let { i ->
            return copy(finished = finished.filterIndexed { j, _ -> j != i }) to Removed(finished[i], i)
        }
        return null
    }

    /**
     * Puts a deleted to-do back where it was. It comes back with a new id, so the screen draws it
     * as a new row: the old row still remembers being swiped away and would delete it again.
     */
    fun restore(removed: Removed): TodoList {
        val todo = removed.todo.copy(id = nextId)
        fun List<Todo>.with() = toMutableList().apply { add(removed.index.coerceIn(0, size), todo) }
        val restored = if (todo.isFinished) copy(finished = finished.with()) else copy(open = open.with())
        return restored.copy(nextId = nextId + 1)
    }

    /** Moves the open to-do [id] to where [toId] is now. */
    fun move(id: Long, toId: Long): TodoList {
        val from = open.indexOfFirst { it.id == id }
        val to = open.indexOfFirst { it.id == toId }
        if (from < 0 || to < 0 || from == to) return this
        return copy(open = open.toMutableList().apply { add(to, removeAt(from)) })
    }

    /**
     * Moves an open to-do one place up (-1) or down (+1) among its project's to-dos, for screen
     * readers and keyboards.
     */
    fun nudge(id: Long, by: Int): TodoList {
        val todo = open.find { it.id == id } ?: return this
        val inProject = openIn(todo.projectId)
        val target = inProject.getOrNull(inProject.indexOf(todo) + by) ?: return this
        return move(id, target.id)
    }
}
