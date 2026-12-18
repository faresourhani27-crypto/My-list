package app.mylist.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.mylist.data.Removed
import app.mylist.data.TodoList
import app.mylist.data.TodoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.File
import java.io.IOException

class ListViewModel(app: Application) : AndroidViewModel(app) {
    private val store = TodoStore(File(app.filesDir, "todos.json"))

    // The file is a few kilobytes at most, so reading it before the first frame is quick and
    // means the list never flashes empty.
    private val _list = MutableStateFlow(runBlocking(Dispatchers.IO) { store.load() })
    val list: StateFlow<TodoList> = _list.asStateFlow()

    /** Set when saving fails, so the screen can say so instead of pretending it worked. */
    private val _saveFailed = MutableStateFlow(false)
    val saveFailed: StateFlow<Boolean> = _saveFailed.asStateFlow()

    private var lastRemoved: Removed? = null

    /** The last list written to the file, so [saveNow] can skip a write that changes nothing. */
    private var saved: TodoList = _list.value
    private val saveLock = Any()

    init {
        // Save every change once the list has been still for a moment. A drag fires a move for
        // every to-do it passes; writing the file for each one competed with the drag for the
        // phone's time. The screen calls saveNow() when the app goes to the background.
        viewModelScope.launch(Dispatchers.IO) {
            _list.drop(1).collectLatest {
                delay(SAVE_DELAY_MS)
                saveNow()
            }
        }
    }

    /** Writes the list now if it changed since the last write. Safe to call from any thread. */
    fun saveNow() = synchronized(saveLock) {
        val list = _list.value
        if (list == saved) return@synchronized
        _saveFailed.value = try {
            store.save(list)
            saved = list
            false
        } catch (e: IOException) {
            true
        }
    }

    override fun onCleared() = saveNow()

    /** Adds a to-do to a project and returns its id, so the screen can bring it into view. */
    fun add(text: String, projectId: Long = _list.value.projects.first().id): Long {
        val id = _list.value.nextId
        _list.update { it.add(text, projectId) }
        return id
    }

    /** Adds a project and returns its id, or null for a blank name. */
    fun addProject(name: String): Long? {
        val before = _list.value
        _list.update { it.addProject(name) }
        return if (_list.value.projects.size > before.projects.size) before.nextProjectId else null
    }

    fun renameProject(id: Long, name: String) = _list.update { it.renameProject(id, name) }
    fun deleteProject(id: Long) = _list.update { it.deleteProject(id) }
    fun edit(id: Long, text: String) = _list.update { it.edit(id, text) }
    fun setFinished(id: Long, finished: Boolean) =
        _list.update { it.setFinished(id, finished, System.currentTimeMillis()) }
    fun move(id: Long, toId: Long) = _list.update { it.move(id, toId) }
    fun nudge(id: Long, by: Int) = _list.update { it.nudge(id, by) }

    /** Deletes a to-do; returns true when there was one, so the screen can offer "Undo". */
    fun delete(id: Long): Boolean {
        val result = _list.value.delete(id) ?: return false
        _list.value = result.first
        lastRemoved = result.second
        return true
    }

    fun undoDelete() {
        val removed = lastRemoved ?: return
        lastRemoved = null
        _list.update { it.restore(removed) }
    }
}

private const val SAVE_DELAY_MS = 400L
