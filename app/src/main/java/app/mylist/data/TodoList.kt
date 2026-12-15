package app.mylist.data

import kotlinx.serialization.Serializable

/** One to-do. [finishedAt] is set while it is ticked off, so the finished ones can be shown newest first. */
@Serializable
data class Todo(
    val id: Long,
    val text: String,
    val finishedAt: Long? = null,
) {
    val isFinished: Boolean get() = finishedAt != null
}

/** Where a deleted to-do was, so "Undo" can put it back in the same place. */
data class Removed(val todo: Todo, val index: Int)

/**
 * The whole list as it is saved. [open] is in the order the person arranged it; [finished] is
 * newest first. Every change returns a new list and leaves this one as it was.
 */
@Serializable
data class TodoList(
    val open: List<Todo> = emptyList(),
    val finished: List<Todo> = emptyList(),
    val nextId: Long = 1,
) {
    /** Adds [text] at the top of the open to-dos. Blank text adds nothing. */
    fun add(text: String): TodoList {
        val clean = text.trim()
        if (clean.isEmpty()) return this
        return copy(open = listOf(Todo(nextId, clean)) + open, nextId = nextId + 1)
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

    /** Moves an open to-do one place up (-1) or down (+1), for screen readers and keyboards. */
    fun nudge(id: Long, by: Int): TodoList {
        val from = open.indexOfFirst { it.id == id }
        val target = open.getOrNull(from + by) ?: return this
        return move(id, target.id)
    }
}
