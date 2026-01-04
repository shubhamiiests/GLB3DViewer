package com.example.glb3dviewer.data.auth

import com.example.glb3dviewer.domain.AuthRole

class AuthRepository(
    private val store: AuthDataStore
) {
    suspend fun ensureInitialized() = store.ensureInitialized()

    suspend fun login(username: String, password: String): AuthRole? {
        ensureInitialized()

        val passHash = PasswordHasher.sha256(password)
        return when (username.lowercase().trim()) {
            "admin" -> {
                val adminHash = store.getAdminHash()
                if (adminHash == passHash) AuthRole.ADMIN else null
            }

            "user" -> {
                val userHash = store.getUserHash()
                if (userHash == passHash) AuthRole.USER else null
            }

            else -> null
        }
    }
}