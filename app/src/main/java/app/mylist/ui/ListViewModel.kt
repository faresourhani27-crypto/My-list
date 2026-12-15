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
import kotlinx.coroutines.flow.conflate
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

    init {
        // Save every change. While a drag fires many moves in a row, only the latest is written.
        viewModelScope.launch(Dispatchers.IO) {
            _list.drop(1).conflate().collect { list ->
                _saveFailed.value = try {
                    store.save(list)
                    false
                } catch (e: IOException) {
                    true
                }
            }
        }
    }

    fun add(text: String) = _list.update { it.add(text) }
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
