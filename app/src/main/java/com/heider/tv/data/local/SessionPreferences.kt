package com.heider.tv.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "heider_tv_session"
)

class SessionPreferences(private val context: Context) {

    private object Keys {
        val USERNAME = stringPreferencesKey("username")
        val PASSWORD_HASH = stringPreferencesKey("password_hash")
        val PASSWORD_SALT = stringPreferencesKey("password_salt")
        val LOGGED_IN = booleanPreferencesKey("logged_in")
        val PLAYLIST_URL = stringPreferencesKey("playlist_url")
    }

    val usernameFlow: Flow<String> = context.sessionDataStore.data.map { prefs ->
        prefs[Keys.USERNAME].orEmpty()
    }

    val hasUserFlow: Flow<Boolean> = context.sessionDataStore.data.map { prefs ->
        !prefs[Keys.USERNAME].isNullOrBlank() &&
            !prefs[Keys.PASSWORD_HASH].isNullOrBlank() &&
            !prefs[Keys.PASSWORD_SALT].isNullOrBlank()
    }

    val isLoggedInFlow: Flow<Boolean> = context.sessionDataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN] ?: false
    }

    val playlistUrlFlow: Flow<String> = context.sessionDataStore.data.map { prefs ->
        prefs[Keys.PLAYLIST_URL].orEmpty()
    }

    suspend fun register(username: String, password: String) {
        val saltHex = generateSaltHex()
        val hashHex = sha256Hex(saltHex, password)
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.USERNAME] = username.trim()
            prefs[Keys.PASSWORD_SALT] = saltHex
            prefs[Keys.PASSWORD_HASH] = hashHex
            prefs[Keys.LOGGED_IN] = true
        }
    }

    suspend fun verifyAndLogin(username: String, password: String): Boolean {
        val prefs = context.sessionDataStore.data.first()
        val savedUser = prefs[Keys.USERNAME].orEmpty()
        val savedSalt = prefs[Keys.PASSWORD_SALT].orEmpty()
        val savedHash = prefs[Keys.PASSWORD_HASH].orEmpty()

        if (savedUser.isBlank() || savedSalt.isBlank() || savedHash.isBlank()) {
            return false
        }

        val computedHash = sha256Hex(savedSalt, password)
        val userMatches = savedUser.equals(username.trim(), ignoreCase = true)
        val hashMatches = MessageDigest.isEqual(
            savedHash.toByteArray(StandardCharsets.UTF_8),
            computedHash.toByteArray(StandardCharsets.UTF_8)
        )

        if (userMatches && hashMatches) {
            context.sessionDataStore.edit { it[Keys.LOGGED_IN] = true }
            return true
        }
        return false
    }

    suspend fun logout() {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.LOGGED_IN] = false
        }
    }

    suspend fun savePlaylistUrl(url: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.PLAYLIST_URL] = url.trim()
        }
    }

    private fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sha256Hex(saltHex: String, password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$saltHex:$password".toByteArray(StandardCharsets.UTF_8)
        val hash = digest.digest(input)
        return hash.joinToString("") { "%02x".format(it) }
    }
}
