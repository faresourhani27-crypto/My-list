package app.mylist.data

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

/**
 * Keeps the list in one JSON file on the phone. Saving writes a new file and then renames it over
 * the old one, so a crash mid-save never leaves half a list behind.
 */
class TodoStore(private val file: File) {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Reads the saved list. A file that can't be read is set aside as `<name>.unreadable` rather
     * than overwritten, so the to-dos in it aren't lost for good, and an empty list is returned.
     */
    fun load(): TodoList {
        if (!file.exists()) return TodoList()
        return try {
            json.decodeFromString(TodoList.serializer(), file.readText())
        } catch (e: SerializationException) {
            setAside()
            TodoList()
        } catch (e: IllegalArgumentException) {
            setAside()
            TodoList()
        }
    }

    @Throws(IOException::class)
    fun save(list: TodoList) {
        file.parentFile?.mkdirs()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(json.encodeToString(TodoList.serializer(), list))
        if (!tmp.renameTo(file)) {
            tmp.delete()
            throw IOException("Couldn't replace ${file.name}")
        }
    }

    private fun setAside() {
        file.renameTo(File(file.parentFile, file.name + ".unreadable"))
    }
}
