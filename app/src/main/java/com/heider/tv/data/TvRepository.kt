package com.heider.tv.data

import com.heider.tv.data.local.ChannelDao
import com.heider.tv.data.local.ChannelEntity
import com.heider.tv.data.local.CustomVodRecord
import com.heider.tv.data.local.SessionPreferences
import com.heider.tv.data.network.M3uParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class PlaylistLoadResult(
    val loadedCount: Int,
    val totalCount: Int,
    val failedUrls: List<String> = emptyList()
)

data class BuiltinServerList(
    val slot: Int,
    val shortName: String,
    val title: String,
    val description: String,
    val urls: List<String>
)

object BuiltinServers {
    val LIST_1 = BuiltinServerList(
        slot = 1,
        shortName = "Lista 1",
        title = "Lista 1 • Colombia y Español",
        description = "Canales nacionales de Colombia y TV general en español",
        urls = listOf(
            "https://iptv-org.github.io/iptv/countries/co.m3u",
            "https://www.m3u.cl/lista/CO.m3u",
            "https://iptv-org.github.io/iptv/languages/spa.m3u"
        )
    )

    val LIST_2 = BuiltinServerList(
        slot = 2,
        shortName = "Lista 2",
        title = "Lista 2 • Cine, Novelas y TDT",
        description = "Pluto TV en español (cine, novelas, series, kids) y TV abierta",
        urls = listOf(
            "https://raw.githubusercontent.com/BuddyChewChew/pluto/refs/heads/main/pluto_mx.m3u",
            "https://www.tdtchannels.com/lists/tv.m3u8"
        )
    )

    val LIST_3 = BuiltinServerList(
        slot = 3,
        shortName = "Lista 3",
        title = "Lista 3 • Cristiano y Deportes",
        description = "Canales cristianos en español y deportes",
        urls = listOf(
            "https://www.m3u.cl/lista/religiosos.m3u",
            "https://iptv-org.github.io/iptv/categories/sports.m3u"
        )
    )

    val ALL_COMBINED = BuiltinServerList(
        slot = 0,
        shortName = "Todas (1-3)",
        title = "Todas las listas incorporadas",
        description = "Mezcla Lista 1 + Lista 2 + Lista 3 en español",
        urls = (LIST_1.urls + LIST_2.urls + LIST_3.urls).distinct()
    )

    val OPTIONS: List<BuiltinServerList> = listOf(LIST_1, LIST_2, LIST_3, ALL_COMBINED)

    val LOCKED_URLS: Set<String> = ALL_COMBINED.urls.map { it.lowercase() }.toSet()

    fun bySlot(slot: Int): BuiltinServerList {
        return OPTIONS.firstOrNull { it.slot == slot } ?: ALL_COMBINED
    }

    fun isLockedUrl(url: String): Boolean {
        return LOCKED_URLS.contains(url.trim().lowercase())
    }
}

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
    val activeServerSlot: Flow<Int> = sessionPreferences.activeServerSlot
    val lastWatchedKey: Flow<String> = sessionPreferences.lastWatchedKey
    val playbackPositions: Flow> = sessionPreferences.playbackPositions
    val customVodItems: Flow<List<CustomVodRecord>> = sessionPreferences.customVodItems

    private val codesIndexUrl =
        "https://raw.githubusercontent.com/mati1355/HEIDER-TV-V2/main/codigos.txt"

    private val localNumericCodes = mapOf(
        "101" to "https://iptv-org.github.io/iptv/countries/co.m3u",
        "102" to "https://www.m3u.cl/lista/CO.m3u",
        "103" to "https://iptv-org.github.io/iptv/languages/spa.m3u",
        "104" to "https://www.tdtchannels.com/lists/tv.m3u8",
        "105" to "https://iptv-org.github.io/iptv/categories/movies.m3u",
        "106" to "https://iptv-org.github.io/iptv/categories/series.m3u",
        "107" to "https://iptv-org.github.io/iptv/categories/religious.m3u",
        "108" to "https://iptv-org.github.io/iptv/categories/kids.m3u",
        "109" to "https://iptv-org.github.io/iptv/categories/sports.m3u"
    )

    fun channelsByCategory(category: String): Flow<List<ChannelEntity>> =
        channelDao.observeChannelsByCategory(category)

    suspend fun setFixedLoggedIn(username: String) {
        sessionPreferences.setFixedLoggedIn(loggedIn = true, username = username)
    }

    suspend fun logoutFixed() {
        sessionPreferences.setFixedLoggedIn(loggedIn = false)
    }

    suspend fun saveLastWatchedKey(key: String) {
        sessionPreferences.saveLastWatchedKey(key)
    }

    suspend fun savePlaybackPosition(mediaUrl: String, positionMs: Long) {
        sessionPreferences.savePlaybackPosition(mediaUrl, positionMs)
    }

    suspend fun addCustomVodItem(
        category: String,
        seriesName: String,
        title: String,
        streamUrl: String
    ) {
        val id = "vod_${System.currentTimeMillis()}"
        sessionPreferences.addCustomVodItem(
            CustomVodRecord(
                id = id,
                category = category.trim().uppercase(),
                seriesName = seriesName.trim(),
                title = title.trim(),
                streamUrl = streamUrl.trim()
            )
        )
    }

    suspend fun removeCustomVodItem(id: String) {
        sessionPreferences.removeCustomVodItem(id)
    }

    suspend fun ensureBuiltinLoaded(): Result<PlaylistLoadResult>? = withContext(Dispatchers.IO) {
        try {
            val existingChannels = channelDao.getAllChannels()
            if (existingChannels.isNotEmpty()) {
                return@withContext null
            }
            val currentSlot = sessionPreferences.activeServerSlot.first()
            switchToServerSlot(currentSlot)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun switchToServerSlot(slot: Int): Result<PlaylistLoadResult> = withContext(Dispatchers.IO) {
        try {
            val server = BuiltinServers.bySlot(slot)
            val customUrls = sessionPreferences.playlistUrls.first()
                .filterNot { BuiltinServers.isLockedUrl(it) }
            val urlsToFetch = (server.urls + customUrls).distinct()

            val existing = channelDao.getAllChannels()
            val combined = LinkedHashMap<Pair<String, String>, ChannelEntity>()
            val failedUrls = mutableListOf<String>()

            for (url in urlsToFetch) {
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
                    IOException("No se pudo conectar con ${server.shortName}. Revisa tu señal.")
                )
            }

            val merged = mergePreservingState(existing, combined.values.toList())
            channelDao.deleteAll()
            channelDao.insertAll(merged)
            sessionPreferences.setActiveServerSlot(server.slot)
            sessionPreferences.savePlaylistUrls(urlsToFetch)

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

    suspend fun addCustomPlaylist(url: String): Result<PlaylistLoadResult> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = resolvePlaylistInput(url)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("Código no válido o URL incorrecta. Usa un número (ej: 101) o https://")
                )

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

    suspend fun refreshActiveList(): Result<PlaylistLoadResult> {
        val currentSlot = sessionPreferences.activeServerSlot.first()
        return switchToServerSlot(currentSlot)
    }

    suspend fun removeCustomPlaylistUrl(url: String): Boolean = withContext(Dispatchers.IO) {
        val clean = url.trim()
        if (BuiltinServers.isLockedUrl(clean)) {
            return@withContext false
        }
        val updated = sessionPreferences.playlistUrls.first()
            .filterNot { it.equals(clean, ignoreCase = true) }
        sessionPreferences.savePlaylistUrls(updated)
        true
    }

    suspend fun clearCustomPlaylistsOnly(): Result<PlaylistLoadResult> = withContext(Dispatchers.IO) {
        val currentSlot = sessionPreferences.activeServerSlot.first()
        val server = BuiltinServers.bySlot(currentSlot)
        sessionPreferences.savePlaylistUrls(server.urls)
        switchToServerSlot(currentSlot)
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

    private fun resolvePlaylistInput(rawInput: String): String? {
        val clean = rawInput.trim()
        if (clean.isBlank()) return null
        if (clean.startsWith("http://", ignoreCase = true) ||
            clean.startsWith("https://", ignoreCase = true)
        ) {
            return clean
        }
        if (clean.all { it.isDigit() }) {
            return fetchOnlineCodeUrl(clean) ?: localNumericCodes[clean]
        }
        return null
    }

    private fun fetchOnlineCodeUrl(code: String): String? {
        return try {
            val conn = (URL(codesIndexUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6_000
                readTimeout = 6_000
                requestMethod = "GET"
            }
            if (conn.responseCode != 200) {
                conn.disconnect()
                return null
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            for (line in text.lineSequence()) {
                val trimmed = line.trim()
                if (trimmed.isBlank() || trimmed.startsWith("#")) continue
                val idx = trimmed.indexOf('=')
                if (idx > 0) {
                    val key = trimmed.substring(0, idx).trim()
                    val value = trimmed.substring(idx + 1).trim()
                    if (key == code && value.startsWith("http", ignoreCase = true)) {
                        return value
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        }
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
