package com.example.glb3dviewer.data.auth

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore("auth_prefs")

class AuthDataStore(private val context: Context) {

    private val KEY_INITIALIZED = booleanPreferencesKey("initialized")
    private val KEY_ADMIN_HASH = stringPreferencesKey("admin_hash")
    private val KEY_USER_HASH = stringPreferencesKey("user_hash")
    private val KEY_LAST_ROLE = stringPreferencesKey("last_role")

    /**
     * Creates default credentials on first run:
     *  Admin: admin / admin123
     *  User : user  / user123
     */
    suspend fun ensureInitialized() {
        val prefs = context.dataStore.data.first()
        val initialized = prefs[KEY_INITIALIZED] ?: false
        if (initialized) return

        val adminHash = PasswordHasher.sha256("admin123")
        val userHash = PasswordHasher.sha256("user123")
        context.dataStore.edit { e ->
            e[KEY_ADMIN_HASH] = adminHash
            e[KEY_USER_HASH] = userHash
            e[KEY_INITIALIZED] = true
            e[KEY_LAST_ROLE] = ""
        }
    }

    suspend fun getAdminHash(): String? = context.dataStore.data.first()[KEY_ADMIN_HASH]
    suspend fun getUserHash(): String? = context.dataStore.data.first()[KEY_USER_HASH]

    suspend fun setLastRole(role: String) {
        context.dataStore.edit { it[KEY_LAST_ROLE] = role }
    }

    suspend fun getLastRole(): String = context.dataStore.data.first()[KEY_LAST_ROLE] ?: ""
}