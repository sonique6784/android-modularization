package fr.sonique.export.impl

import android.content.Context
import android.widget.Toast
import fr.sonique.export.api.ExportRepository
import fr.sonique.todo.api.Todo
import java.io.File

class ExportRepositoryImpl(private val context: Context) : ExportRepository {
    override suspend fun export(todo: Todo) {
        val filename = "todo_${todo.id}.txt"
        val file = File(context.getExternalFilesDir(null), filename)
        file.writeText("Title: ${todo.title}\nDescription: ${todo.description}\nCompleted: ${todo.completed}")
        Toast.makeText(context, "Todo exported to ${filename}", Toast.LENGTH_LONG).show()
    }
}
