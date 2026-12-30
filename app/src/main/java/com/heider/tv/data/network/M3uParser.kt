package com.heider.tv.data.network

import com.heider.tv.data.local.ChannelEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

object M3uParser {

    private val logoRegex = Regex("""tvg-logo="([^"]*)"""", RegexOption.IGNORE_CASE)
    private val groupRegex = Regex("""group-title="([^"]*)"""", RegexOption.IGNORE_CASE)

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun downloadAndParse(url: String): List<ChannelEntity> = withContext(Dispatchers.IO) {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("http://", ignoreCase = true) &&
            !cleanUrl.startsWith("https://", ignoreCase = true)
        ) {
            throw IllegalArgumentException("La URL debe iniciar con http:// o https://")
        }

        val request = Request.Builder()
            .url(cleanUrl)
            .header("User-Agent", "HEIDER-TV/1.0")
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Error al descargar la lista (código ${response.code}).")
            }
            val bodyText = response.body?.string().orEmpty()
            parse(bodyText)
        }
    }

    fun parse(content: String): List<ChannelEntity> {
        val channelsMap = LinkedHashMap<Pair<String, String>, ChannelEntity>()
        val sanitized = content.removePrefix("\uFEFF")

        var pendingName = ""
        var pendingLogo = ""
        var pendingGroup = "General"

        sanitized.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            when {
                line.startsWith("#EXTINF:", ignoreCase = true) -> {
                    pendingLogo = logoRegex.find(line)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                    val groupMatch = groupRegex.find(line)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                    pendingGroup = groupMatch.ifBlank { "General" }

                    val commaIndex = line.lastIndexOf(',')
                    pendingName = if (commaIndex >= 0 && commaIndex < line.lastIndex) {
                        line.substring(commaIndex + 1).trim()
                    } else {
                        "Canal sin nombre"
                    }
                }

                line.startsWith("#") -> {
                    // Ignora otros comentarios o directivas HLS/M3U
                }

                line.contains("://") -> {
                    val resolvedName = pendingName.ifBlank { "Canal ${channelsMap.size + 1}" }
                    val isGeoBlocked = resolvedName.contains("geo-blocked", ignoreCase = true)
                    val key = line to pendingGroup
                    if (!isGeoBlocked && !channelsMap.containsKey(key)) {
                        channelsMap[key] = ChannelEntity(
                            streamUrl = line,
                            category = pendingGroup,
                            name = resolvedName,
                            logoUrl = pendingLogo
                        )
                    }
                    pendingName = ""
                    pendingLogo = ""
                    pendingGroup = "General"
                }
            }
        }

        return channelsMap.values.toList()
    }
}
