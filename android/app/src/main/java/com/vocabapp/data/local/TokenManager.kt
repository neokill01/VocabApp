package com.vocabapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

@Singleton
class TokenManager
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        companion object {
            private val TOKEN_KEY = stringPreferencesKey("auth_token")
            private val USERNAME_KEY = stringPreferencesKey("username")
            private val EMAIL_KEY = stringPreferencesKey("email")
        }

        val token: Flow<String?> =
            context.dataStore.data.map { prefs ->
                prefs[TOKEN_KEY]
            }

        val username: Flow<String?> =
            context.dataStore.data.map { prefs ->
                prefs[USERNAME_KEY]
            }

        val isLoggedIn: Flow<Boolean> = token.map { it != null }

        suspend fun saveToken(token: String) {
            context.dataStore.edit { prefs ->
                prefs[TOKEN_KEY] = token
            }
        }

        suspend fun saveUserInfo(
            username: String,
            email: String?,
        ) {
            context.dataStore.edit { prefs ->
                prefs[USERNAME_KEY] = username
                email?.let { prefs[EMAIL_KEY] = it }
            }
        }

        suspend fun clearAll() {
            context.dataStore.edit { it.clear() }
        }
    }
