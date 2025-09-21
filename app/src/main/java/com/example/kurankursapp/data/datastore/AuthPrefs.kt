package com.example.kurankursapp.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val DS_NAME = "auth_prefs"

val Context.dataStore by preferencesDataStore(name = DS_NAME)

class AuthPrefs(private val context: Context) {
    private object Keys {
        val email: Preferences.Key<String> = stringPreferencesKey("email")
        val password: Preferences.Key<String> = stringPreferencesKey("password")
        val loggedIn: Preferences.Key<Boolean> = booleanPreferencesKey("logged_in")
    }

    val emailFlow: Flow<String?> = context.dataStore.data.map { it[Keys.email] }
    val loggedInFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.loggedIn] ?: false }

    suspend fun login(email: String, password: String): Boolean {
        // Lokal doğrulama: basit doğrulama mantığı (örnek)
        // İsterseniz burada email/password'i belirli bir değerle karşılaştırabilirsiniz.
        val isValid = email.isNotBlank() && password.length >= 4
        context.dataStore.edit { prefs ->
            if (isValid) {
                prefs[Keys.email] = email
                prefs[Keys.password] = password
                prefs[Keys.loggedIn] = true
            } else {
                prefs[Keys.loggedIn] = false
            }
        }
        return isValid
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs[Keys.loggedIn] = false
        }
    }
}
