package fr.sonique.modularization

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import fr.sonique.export.api.ExportRepository
import fr.sonique.login.api.LoginRepository
import fr.sonique.todo.api.Todo
import fr.sonique.todo.api.TodoRepository
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import java.nio.file.WatchEvent

class MainActivity : ComponentActivity() {

    private val loginRepository: LoginRepository = get()
    private val todoRepository: TodoRepository = get()
    private val exportRepository: ExportRepository = get()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TodoScreen(loginRepository, todoRepository, exportRepository)
        }
    }
}

@Composable
fun TodoScreen(
    loginRepository: LoginRepository,
    todoRepository: TodoRepository,
    exportRepository: ExportRepository
) {
    val todos by todoRepository.getTodos().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    var toast by remember { mutableStateOf("") }

    if (toast.isNotEmpty()) {
        Toast.makeText(LocalContext.current, toast, Toast.LENGTH_SHORT).show()
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        Button(onClick = {
            coroutineScope.launch {
                val result = loginRepository.login("user", "pass")
                toast = if (result) {
                    "Login successful"
                } else {
                    "Login failed"
                }
            }
        }) {
            Text("Login")
        }
        Button(onClick = {
            coroutineScope.launch {
                todoRepository.addTodo(
                    Todo(
                        title = "New Todo",
                        description = "A new todo",
                        completed = false
                    )
                )
            }
        }) {
            Text("Add Todo")
        }
        TodoList(todos = todos, onExport = { todo ->
            coroutineScope.launch { exportRepository.export(todo) }
        })
    }
}

@Composable
fun TodoList(todos: List<Todo>, onExport: (Todo) -> Unit) {
    Column {
        todos.forEach { todo ->
            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    Text(text = todo.title)
                    Text(text = todo.description)
                }
                Button(onClick = { onExport(todo) }) {
                    Text("Export")
                }
            }
        }
    }
}
