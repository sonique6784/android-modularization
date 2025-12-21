package fr.sonique.login.impl

import fr.sonique.core.KoinModuleProvider
import fr.sonique.login.api.LoginRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import org.koin.core.module.Module
import org.koin.dsl.module

val loginModule = module {
    single<LoginRepository> { LoginRepositoryImpl(get()) }
    single {
        HttpClient(CIO) {
            install(ContentNegotiation) {
                json()
            }
        }
    }
}

class LoginKoinModuleProvider : KoinModuleProvider {
    override val module: Module = loginModule
}
