package com.heider.tv.data

import com.heider.tv.data.local.ChannelDao
import com.heider.tv.data.local.ChannelEntity
import com.heider.tv.data.local.SessionPreferences
import com.heider.tv.data.network.M3uParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

class TvRepository(
    private val channelDao: ChannelDao,
    private val sessionPreferences: SessionPreferences
) {

    val allChannels: Flow<List<ChannelEntity>> = channelDao.observeAllChannels()
    val categories: Flow<List<String>> = channelDao.observeCategories()
    val favorites: Flow<List<ChannelEntity>> = channelDao.observeFavorites()
    val recents: Flow<List<ChannelEntity>> = channelDao.observeRecents(limit = 30)

    val username: Flow<String> = sessionPreferences.usernameFlow
    val hasUser: Flow<Boolean> = sessionPreferences.hasUserFlow
    val isLoggedIn: Flow<Boolean> = sessionPreferences.isLoggedInFlow
    val playlistUrl: Flow<String> = sessionPreferences.playlistUrlFlow

    suspend fun refreshPlaylist(url: String): Result<Int> {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) {
            return Result.failure(IllegalArgumentException("Ingresa una URL de lista M3U válida."))
        }

        return try {
            val parsed = M3uParser.downloadAndParse(cleanUrl)
            if (parsed.isEmpty()) {
                return Result.failure(
                    IllegalArgumentException("No se encontraron canales en esa lista.")
                )
            }

            val previousState = channelDao.getAllChannels().associateBy {
                it.streamUrl to it.category
            }

            val merged = parsed.map { channel ->
                val saved = previousState[channel.streamUrl to channel.category]
                if (saved != null) {
                    channel.copy(
                        isFavorite = saved.isFavorite,
                        lastWatched = saved.lastWatched
                    )
                } else {
                    channel
                }
            }

            channelDao.deleteAll()
            channelDao.insertAll(merged)
            sessionPreferences.savePlaylistUrl(cleanUrl)
            Result.success(merged.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(channel: ChannelEntity) {
        channelDao.updateFavorite(
            streamUrl = channel.streamUrl,
            category = channel.category,
            isFavorite = !channel.isFavorite
        )
    }

    suspend fun markWatched(channel: ChannelEntity) {
        channelDao.updateLastWatched(
            streamUrl = channel.streamUrl,
            category = channel.category,
            timestamp = System.currentTimeMillis()
        )
    }

    suspend fun clearChannels() {
        channelDao.deleteAll()
    }

    suspend fun register(username: String, password: String): Result<Unit> {
        val cleanUser = username.trim()
        if (cleanUser.length < 3) {
            return Result.failure(
                IllegalArgumentException("El usuario debe tener al menos 3 caracteres.")
            )
        }
        if (password.length < 4) {
            return Result.failure(
                IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.")
            )
        }
        sessionPreferences.register(cleanUser, password)
        return Result.success(Unit)
    }

    suspend fun login(username: String, password: String): Result<Unit> {
        if (username.isBlank() || password.isBlank()) {
            return Result.failure(
                IllegalArgumentException("Completa usuario y contraseña.")
            )
        }
        val ok = sessionPreferences.verifyAndLogin(username, password)
        return if (ok) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Usuario o contraseña incorrectos."))
        }
    }

    suspend fun logout() {
        sessionPreferences.logout()
    }
}
