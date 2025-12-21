package fr.sonique.todo.impl

import android.app.Application
import androidx.room.Room
import fr.sonique.core.KoinModuleProvider
import fr.sonique.todo.api.TodoRepository
import fr.sonique.todo.impl.database.TodoDatabase
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.Module
import org.koin.dsl.module

val todoModule = module {
    single<TodoRepository> { TodoRepositoryImpl(get()) }
    single {
        fun provideTodoDatabase(application: Application): TodoDatabase {
            return Room.databaseBuilder(
                application,
                TodoDatabase::class.java,
                "todo-database"
            ).build()
        }
        provideTodoDatabase(androidApplication())
    }
    single { get<TodoDatabase>().todoDao() }
}

class TodoKoinModuleProvider : KoinModuleProvider {
    override val module: Module = todoModule
}