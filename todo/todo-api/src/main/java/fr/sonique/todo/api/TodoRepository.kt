package fr.sonique.todo.api

import kotlinx.coroutines.flow.Flow

interface TodoRepository {
    suspend fun addTodo(todo: Todo)
    suspend fun updateTodo(todo: Todo)
    suspend fun deleteTodo(todo: Todo)
    fun getTodos(): Flow<List<Todo>>
    fun getTodoById(id: Int): Flow<Todo?>
}
