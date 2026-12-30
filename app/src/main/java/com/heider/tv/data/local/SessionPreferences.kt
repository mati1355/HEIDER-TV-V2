package com.heider.tv.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.heiderDataStore by preferencesDataStore(name = "heider_tv_session")

class SessionPreferences(private val context: Context) {

    private companion object {
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_FIXED_LOGGED_IN = booleanPreferencesKey("fixed_access_logged_in")
        val KEY_PLAYLIST_URLS = stringPreferencesKey("playlist_urls")
        val KEY_PLAYLIST_URL = stringPreferencesKey("playlist_url")
    }

    val username: Flow<String> = context.heiderDataStore.data.map { prefs ->
        prefs[KEY_USERNAME].orEmpty()
    }

    val isLoggedIn: Flow<Boolean> = context.heiderDataStore.data.map { prefs ->
        prefs[KEY_FIXED_LOGGED_IN] ?: false
    }

    val playlistUrls: Flow<List<String>> = context.heiderDataStore.data.map { prefs ->
        val rawMulti = prefs[KEY_PLAYLIST_URLS].orEmpty()
        val source = rawMulti.ifBlank { prefs[KEY_PLAYLIST_URL].orEmpty() }
        source.lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .toList()
    }

    val playlistUrl: Flow<String> = playlistUrls.map { list ->
        list.firstOrNull().orEmpty()
    }

    suspend fun setFixedLoggedIn(loggedIn: Boolean, username: String = "") {
        context.heiderDataStore.edit { prefs ->
            prefs[KEY_FIXED_LOGGED_IN] = loggedIn
            if (loggedIn && username.isNotBlank()) {
                prefs[KEY_USERNAME] = username.trim()
            } else if (!loggedIn) {
                prefs.remove(KEY_USERNAME)
            }
        }
    }

    suspend fun savePlaylistUrls(urls: List<String>) {
        val clean = urls
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        context.heiderDataStore.edit { prefs ->
            if (clean.isEmpty()) {
                prefs.remove(KEY_PLAYLIST_URLS)
                prefs.remove(KEY_PLAYLIST_URL)
            } else {
                prefs[KEY_PLAYLIST_URLS] = clean.joinToString("\n")
                prefs[KEY_PLAYLIST_URL] = clean.first()
            }
        }
    }

    suspend fun clearPlaylistUrls() {
        context.heiderDataStore.edit { prefs ->
            prefs.remove(KEY_PLAYLIST_URLS)
            prefs.remove(KEY_PLAYLIST_URL)
        }
    }
}
