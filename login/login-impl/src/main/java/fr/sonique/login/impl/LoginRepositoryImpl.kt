package fr.sonique.login.impl

import fr.sonique.login.api.LoginRepository
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode

class LoginRepositoryImpl(private val httpClient: HttpClient) : LoginRepository {
    override suspend fun login(username: String, password: String): Boolean {
        return try {
            val response: HttpResponse = httpClient.get("https://example.com/login")
            response.status == HttpStatusCode.OK
        } catch (e: Exception) {
            false
        }
    }
}
