package com.example.util

import com.example.model.YouTubeSearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object YouTubeSearchClient {

    suspend fun search(query: String, maxResults: Int = 15): Result<List<YouTubeSearchResult>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val trimmed = query.trim()
                if (trimmed.isEmpty()) {
                    throw IllegalArgumentException("Enter a song or artist name to search.")
                }

                val encoded = URLEncoder.encode(trimmed, "UTF-8")
                val url = URL("https://www.youtube.com/results?search_query=$encoded&hl=en&gl=US")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                    )
                    setRequestProperty("Accept-Language", "en-US,en;q=0.9")
                    setRequestProperty("Cookie", "CONSENT=YES+cb.20210328-17-p0.en+FX+299; SOCS=CAI")
                }

                val html = try {
                    if (conn.responseCode !in 200..299) {
                        throw IllegalStateException("YouTube search returned HTTP ${conn.responseCode}.")
                    }
                    conn.inputStream.bufferedReader().use { it.readText() }
                } finally {
                    conn.disconnect()
                }

                val jsonStr = extractYtInitialDataJson(html)
                    ?: throw IllegalStateException("Unable to read YouTube search results.")

                val results = parseSearchResults(JSONObject(jsonStr), maxResults)
                if (results.isEmpty()) {
                    throw IllegalStateException("No playable YouTube videos found for \"$trimmed\".")
                }
                results
            }
        }

    internal fun extractYtInitialDataJson(html: String): String? {
        val markers = listOf("var ytInitialData = ", "window[\"ytInitialData\"] = ", "ytInitialData = ")
        for (marker in markers) {
            val startMarkerIdx = html.indexOf(marker)
            if (startMarkerIdx == -1) continue
            val jsonStart = html.indexOf('{', startMarkerIdx + marker.length)
            if (jsonStart == -1) continue

            var depth = 0
            var inString = false
            var escaped = false
            for (i in jsonStart until html.length) {
                val ch = html[i]
                if (escaped) {
                    escaped = false
                    continue
                }
                if (ch == '\\' && inString) {
                    escaped = true
                    continue
                }
                if (ch == '"') {
                    inString = !inString
                    continue
                }
                if (!inString) {
                    if (ch == '{') depth++
                    else if (ch == '}') {
                        depth--
                        if (depth == 0) {
                            return html.substring(jsonStart, i + 1)
                        }
                    }
                }
            }
        }
        return null
    }

    internal fun parseSearchResults(root: JSONObject, maxResults: Int): List<YouTubeSearchResult> {
        val results = mutableListOf<YouTubeSearchResult>()
        val seenIds = mutableSetOf<String>()
        collectVideoRenderers(root, results, seenIds, maxResults)
        return results
    }

    private fun collectVideoRenderers(
        node: Any?,
        out: MutableList<YouTubeSearchResult>,
        seenIds: MutableSet<String>,
        maxResults: Int
    ) {
        if (out.size >= maxResults || node == null) return
        when (node) {
            is JSONObject -> {
                val renderer = node.optJSONObject("videoRenderer")
                    ?: node.optJSONObject("compactVideoRenderer")
                if (renderer != null) {
                    val videoId = renderer.optString("videoId", "").trim()
                    if (videoId.length == 11 && seenIds.add(videoId)) {
                        val title = readTextField(renderer.optJSONObject("title"))
                        val channel = readTextField(
                            renderer.optJSONObject("ownerText")
                                ?: renderer.optJSONObject("shortBylineText")
                                ?: renderer.optJSONObject("longBylineText")
                        ).ifBlank { "YouTube" }
                        val durationText = readTextField(renderer.optJSONObject("lengthText"))
                            .ifBlank { "Live / Stream" }
                        val durationSec = parseDurationToSeconds(durationText)
                        val extractedThumbnail = extractBestThumbnailUrl(renderer, videoId)
                        if (title.isNotBlank()) {
                            out.add(
                                YouTubeSearchResult(
                                    videoId = videoId,
                                    title = title,
                                    channelTitle = channel,
                                    durationText = durationText,
                                    durationSeconds = durationSec,
                                    thumbnailUrl = extractedThumbnail
                                )
                            )
                        }
                    }
                }

                val keys = node.keys()
                while (keys.hasNext() && out.size < maxResults) {
                    val key = keys.next()
                    if (key == "videoRenderer" || key == "compactVideoRenderer") continue
                    collectVideoRenderers(node.opt(key), out, seenIds, maxResults)
                }
            }
            is JSONArray -> {
                for (i in 0 until node.length()) {
                    if (out.size >= maxResults) break
                    collectVideoRenderers(node.opt(i), out, seenIds, maxResults)
                }
            }
        }
    }

    internal fun extractBestThumbnailUrl(renderer: JSONObject, videoId: String): String {
        val thumbArray = renderer.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
        var bestUrl: String? = null
        var bestWidth = -1
        if (thumbArray != null) {
            for (i in 0 until thumbArray.length()) {
                val obj = thumbArray.optJSONObject(i) ?: continue
                val rawUrl = YouTubeUtils.normalizeThumbnailUrl(obj.optString("url", ""))
                    ?: continue
                val width = obj.optInt("width", 0)
                if (width >= bestWidth) {
                    bestWidth = width
                    bestUrl = rawUrl
                }
            }
        }
        return bestUrl ?: "https://i.ytimg.com/vi/$videoId/mqdefault.jpg"
    }

    private fun readTextField(obj: JSONObject?): String {
        if (obj == null) return ""
        val simple = obj.optString("simpleText", "").trim()
        if (simple.isNotEmpty()) return simple
        val runs = obj.optJSONArray("runs") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until runs.length()) {
            sb.append(runs.optJSONObject(i)?.optString("text", "").orEmpty())
        }
        return sb.toString().trim()
    }

    fun parseDurationToSeconds(durationText: String): Int {
        val parts = durationText.trim().split(":").mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            2 -> (parts[0] * 60 + parts[1]).coerceAtLeast(30)
            3 -> (parts[0] * 3600 + parts[1] * 60 + parts[2]).coerceAtLeast(30)
            else -> 240
        }
    }
}
