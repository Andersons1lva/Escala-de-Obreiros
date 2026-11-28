package com.example.escaladeobreiros.login.data

import com.russhwolf.settings.Settings
import kotlinx.serialization.json.Json

class SessionManager(
    private val settings: Settings = Settings()
) {
    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        private const val KEY_USER = "key_logged_user"
    }

    // 1. Salva o usuário logado
    fun saveUserSession(user: User) {
        val userJson = json.encodeToString(user)
        settings.putString(KEY_USER, userJson)
    }

    // 2. Obtém o usuário salvo (retorna null se não houver ninguém logado)
    fun getSavedUser(): User? {
        val userJson = settings.getStringOrNull(KEY_USER) ?: return null
        return try {
            json.decodeFromString<User>(userJson)
        } catch (e: Exception) {
            null
        }
    }

    // 3. Encerra a sessão (Logout)
    fun clearSession() {
        settings.remove(KEY_USER)
    }

    // 4. Verifica se o usuário já está logado
    fun isLoggedIn(): Boolean {
        return getSavedUser() != null
    }
}