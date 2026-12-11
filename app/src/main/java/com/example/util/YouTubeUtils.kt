package com.example.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder

data class YouTubeMetadata(
    val title: String,
    val author: String
)

object YouTubeUtils {
    private val videoIdRegex = Regex("^[A-Za-z0-9_-]{11}$")

    fun extractVideoId(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null

        if (videoIdRegex.matches(trimmed)) {
            return trimmed
        }

        val normalized = if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            "https://$trimmed"
        } else {
            trimmed
        }

        return try {
            val uri = URI(normalized)
            val host = uri.host?.lowercase()?.removePrefix("www.")?.removePrefix("m.") ?: return null
            val isYouTubeHost = host == "youtu.be" ||
                host == "youtube.com" ||
                host == "music.youtube.com" ||
                host == "youtube-nocookie.com"
            if (!isYouTubeHost) return null

            val pathSegments = uri.path?.split("/")?.filter { it.isNotBlank() }.orEmpty()
            val queryParams = parseQueryParams(uri.rawQuery)

            val candidate = when {
                host == "youtu.be" -> pathSegments.firstOrNull()
                queryParams["v"] != null -> queryParams["v"]
                pathSegments.size >= 2 && pathSegments[0] in listOf("embed", "shorts", "live", "v") ->
                    pathSegments[1]
                else -> null
            }

            candidate?.takeIf { videoIdRegex.matches(it) }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseQueryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        return rawQuery.split("&").mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) return@mapNotNull null
            val key = URLDecoder.decode(pair.substring(0, idx), "UTF-8")
            val value = URLDecoder.decode(pair.substring(idx + 1), "UTF-8")
            key to value
        }.toMap()
    }

    fun normalizeWatchUrl(videoId: String): String =
        "https://www.youtube.com/watch?v=$videoId"

    fun isValidYouTubeUrl(url: String): Boolean = extractVideoId(url) != null

    fun normalizeThumbnailUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        return when {
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("http://") -> "https://${trimmed.removePrefix("http://")}"
            trimmed.startsWith("https://") -> trimmed
            else -> null
        }
    }

    fun thumbnailCandidateUrls(videoId: String?, preferredUrl: String? = null): List<String> {
        val cleanId = videoId?.trim()?.takeIf { videoIdRegex.matches(it) }
            ?: preferredUrl?.let { extractVideoId(it) }
        val normalizedPreferred = normalizeThumbnailUrl(preferredUrl)
            ?.takeIf { url ->
                !url.contains("youtube.com/watch") &&
                    !url.contains("youtu.be/")
            }

        return buildList {
            if (normalizedPreferred != null) {
                add(normalizedPreferred)
            }
            if (cleanId != null) {
                add("https://i.ytimg.com/vi/$cleanId/mqdefault.jpg")
                add("https://i.ytimg.com/vi/$cleanId/hqdefault.jpg")
                add("https://i.ytimg.com/vi/$cleanId/0.jpg")
                add("https://img.youtube.com/vi/$cleanId/hqdefault.jpg")
            }
        }.distinct()
    }

    fun primaryThumbnailUrl(
        videoId: String?,
        youtubeUrl: String? = null,
        preferredUrl: String? = null
    ): String? {
        val resolvedId = videoId?.trim()?.takeIf { videoIdRegex.matches(it) }
            ?: youtubeUrl?.let(::extractVideoId)
        return thumbnailCandidateUrls(resolvedId, preferredUrl).firstOrNull()
    }

    suspend fun fetchOEmbedMetadata(youtubeUrl: String): Result<YouTubeMetadata> = withContext(Dispatchers.IO) {
        runCatching {
            val videoId = extractVideoId(youtubeUrl)
                ?: throw IllegalArgumentException("Invalid YouTube link.")
            val canonical = normalizeWatchUrl(videoId)
            val encoded = URLEncoder.encode(canonical, "UTF-8")
            val endpoint = URL("https://www.youtube.com/oembed?url=$encoded&format=json")
            val connection = (endpoint.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
            }
            try {
                if (connection.responseCode !in 200..299) {
                    throw IllegalStateException("YouTube metadata lookup failed (${connection.responseCode}).")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                YouTubeMetadata(
                    title = json.optString("title", "").ifBlank { "YouTube Track ($videoId)" },
                    author = json.optString("author_name", "YouTube")
                )
            } finally {
                connection.disconnect()
            }
        }
    }
}
