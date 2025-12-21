package fr.sonique.todo.impl

import fr.sonique.todo.api.Todo
import fr.sonique.todo.api.TodoRepository
import fr.sonique.todo.impl.database.TodoDao
import fr.sonique.todo.impl.database.TodoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TodoRepositoryImpl(private val todoDao: TodoDao) : TodoRepository {
    override suspend fun addTodo(todo: Todo) {
        todoDao.insert(todo.toEntity())
    }

    override suspend fun updateTodo(todo: Todo) {
        todoDao.update(todo.toEntity())
    }

    override suspend fun deleteTodo(todo: Todo) {
        todoDao.delete(todo.toEntity())
    }

    override fun getTodos(): Flow<List<Todo>> {
        return todoDao.getAll().map { entities ->
            entities.map { it.toApi() }
        }
    }

    override fun getTodoById(id: Int): Flow<Todo?> {
        return todoDao.getById(id).map { it?.toApi() }
    }

    private fun Todo.toEntity() = TodoEntity(
        id = id,
        title = title,
        description = description,
        completed = completed
    )

    private fun TodoEntity.toApi() = Todo(
        id = id,
        title = title,
        description = description,
        completed = completed
    )
}
