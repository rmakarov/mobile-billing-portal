package com.rm.mybillingportal.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Расширение для Context — создаёт DataStore с именем "auth"
// Только один DataStore на приложение с таким именем
val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "auth")

class AuthRepository(private val context: Context) {

    // Ключи для хранения (типобезопасные)
    private val USER_ID_KEY = stringPreferencesKey("user_id")
    private val USER_LOGIN_KEY = stringPreferencesKey("user_login")

    /**
     * Flow<String?> — поток данных, который эмитит userId или null
     * map — трансформирует Preferences в String?
     */
    val isLoggedIn: Flow<String?> = context.authDataStore.data.map { preferences ->
        preferences[USER_ID_KEY]
    }

    /**
     * Сохранить сессию после успешного логина
     */
    suspend fun saveSession(userId: String, login: String) {
        context.authDataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
            preferences[USER_LOGIN_KEY] = login
        }
    }

    /**
     * Очистить сессию при логауте
     */
    suspend fun clearSession() {
        context.authDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}