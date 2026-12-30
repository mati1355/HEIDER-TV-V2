package com.heider.tv.data

import com.heider.tv.data.local.ChannelDao
import com.heider.tv.data.local.ChannelEntity
import com.heider.tv.data.local.SessionPreferences
import com.heider.tv.data.network.M3uParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException

data class PlaylistLoadResult(
    val loadedCount: Int,
    val totalCount: Int,
    val failedUrls: List<String> = emptyList()
)

class TvRepository(
    private val channelDao: ChannelDao,
    private val sessionPreferences: SessionPreferences
) {

    val allChannels: Flow<List<ChannelEntity>> = channelDao.observeAllChannels()
    val categories: Flow<List<String>> = channelDao.observeCategories()
    val favorites: Flow<List<ChannelEntity>> = channelDao.observeFavorites()
    val recents: Flow<List<ChannelEntity>> = channelDao.observeRecents()

    val isLoggedIn: Flow<Boolean> = sessionPreferences.isLoggedIn
    val username: Flow<String> = sessionPreferences.username
    val playlistUrl: Flow<String> = sessionPreferences.playlistUrl
    val playlistUrls: Flow<List<String>> = sessionPreferences.playlistUrls

    fun channelsByCategory(category: String): Flow<List<ChannelEntity>> =
        channelDao.observeChannelsByCategory(category)

    suspend fun setFixedLoggedIn(username: String) {
        sessionPreferences.setFixedLoggedIn(loggedIn = true, username = username)
    }

    suspend fun logoutFixed() {
        sessionPreferences.setFixedLoggedIn(loggedIn = false)
    }

    suspend fun ensureDefaultPlaylistsLoaded(defaultUrls: List<String>): Result<PlaylistLoadResult>? =
        withContext(Dispatchers.IO) {
            try {
                val existingUrls = sessionPreferences.playlistUrls.first()
                val existingChannels = channelDao.getAllChannels()
                if (existingUrls.isNotEmpty() || existingChannels.isNotEmpty()) {
                    return@withContext null
                }

                val cleanDefaults = defaultUrls
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                if (cleanDefaults.isEmpty()) return@withContext null

                val combined = LinkedHashMap<Pair<String, String>, ChannelEntity>()
                val loadedUrls = mutableListOf<String>()
                val failedUrls = mutableListOf<String>()

                for (url in cleanDefaults) {
                    try {
                        val parsed = M3uParser.downloadAndParse(url)
                        if (parsed.isEmpty()) {
                            failedUrls.add(url)
                        } else {
                            loadedUrls.add(url)
                            for (channel in parsed) {
                                val key = channel.streamUrl to channel.category
                                if (!combined.containsKey(key)) {
                                    combined[key] = channel
                                }
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        failedUrls.add(url)
                    }
                }

                if (combined.isEmpty()) {
                    return@withContext Result.failure(
                        IOException("No se pudieron cargar las listas gratis. Revisa tu conexión.")
                    )
                }

                channelDao.insertAll(combined.values.toList())
                sessionPreferences.savePlaylistUrls(loadedUrls)

                val total = channelDao.getAllChannels().size
                Result.success(
                    PlaylistLoadResult(
                        loadedCount = combined.size,
                        totalCount = total,
                        failedUrls = failedUrls
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun addPlaylist(url: String): Result<PlaylistLoadResult> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = url.trim()
            if (cleanUrl.isBlank()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Pega una URL http:// o https:// válida.")
                )
            }

            val incoming = M3uParser.downloadAndParse(cleanUrl)
            if (incoming.isEmpty()) {
                return@withContext Result.failure(
                    IOException("La lista no contiene canales reproducibles.")
                )
            }

            val existing = channelDao.getAllChannels()
            val mergedIncoming = mergePreservingState(existing, incoming)
            channelDao.insertAll(mergedIncoming)

            val saved = sessionPreferences.playlistUrls.first()
            val updatedUrls = (saved + cleanUrl).distinct()
            sessionPreferences.savePlaylistUrls(updatedUrls)

            val total = channelDao.getAllChannels().size
            Result.success(
                PlaylistLoadResult(
                    loadedCount = mergedIncoming.size,
                    totalCount = total
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshAllPlaylists(): Result<PlaylistLoadResult> = withContext(Dispatchers.IO) {
        try {
            val savedUrls = sessionPreferences.playlistUrls.first()
            if (savedUrls.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Primero agrega al menos una lista M3U.")
                )
            }

            val existing = channelDao.getAllChannels()
            val combined = LinkedHashMap<Pair<String, String>, ChannelEntity>()
            val failedUrls = mutableListOf<String>()

            for (url in savedUrls) {
                try {
                    val parsed = M3uParser.downloadAndParse(url)
                    if (parsed.isEmpty()) {
                        failedUrls.add(url)
                    } else {
                        for (channel in parsed) {
                            val key = channel.streamUrl to channel.category
                            if (!combined.containsKey(key)) {
                                combined[key] = channel
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    failedUrls.add(url)
                }
            }

            if (combined.isEmpty()) {
                return@withContext Result.failure(
                    IOException("No se pudo descargar ninguna de las listas guardadas.")
                )
            }

            val merged = mergePreservingState(existing, combined.values.toList())
            if (failedUrls.isEmpty()) {
                channelDao.deleteAll()
            }
            channelDao.insertAll(merged)

            val total = channelDao.getAllChannels().size
            Result.success(
                PlaylistLoadResult(
                    loadedCount = merged.size,
                    totalCount = total,
                    failedUrls = failedUrls
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removePlaylistUrl(url: String) = withContext(Dispatchers.IO) {
        val clean = url.trim()
        val updated = sessionPreferences.playlistUrls.first()
            .filterNot { it.equals(clean, ignoreCase = true) }
        if (updated.isEmpty()) {
            clearChannels()
        } else {
            sessionPreferences.savePlaylistUrls(updated)
        }
    }

    suspend fun clearChannels() = withContext(Dispatchers.IO) {
        channelDao.deleteAll()
        sessionPreferences.clearPlaylistUrls()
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

    private fun mergePreservingState(
        existing: List<ChannelEntity>,
        incoming: List<ChannelEntity>
    ): List<ChannelEntity> {
        val existingByKey = existing.associateBy { it.streamUrl to it.category }
        return incoming.map { ch ->
            val prev = existingByKey[ch.streamUrl to ch.category]
            if (prev != null) {
                ch.copy(
                    isFavorite = prev.isFavorite,
                    lastWatched = prev.lastWatched
                )
            } else {
                ch
            }
        }
    }
}
