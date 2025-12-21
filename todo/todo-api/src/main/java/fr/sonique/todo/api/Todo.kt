package fr.sonique.todo.api

data class Todo(
    val id: Int = 0,
    val title: String,
    val description: String,
    val completed: Boolean
)
