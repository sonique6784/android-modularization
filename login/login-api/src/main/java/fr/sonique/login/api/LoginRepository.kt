package fr.sonique.login.api

interface LoginRepository {
    suspend fun login(username: String, password: String): Boolean
}
