package fr.sonique.export.api

import fr.sonique.todo.api.Todo

interface ExportRepository {
    suspend fun export(todo: Todo)
}
