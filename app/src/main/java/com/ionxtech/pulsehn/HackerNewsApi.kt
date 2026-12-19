package com.ionxtech.pulsehn

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

// Uses Android's built-in HttpURLConnection and org.json so we don't need
// Retrofit/OkHttp/Gson for a single GET request.
object HackerNewsApi {

    private const val FRONT_PAGE_URL =
        "https://hn.algolia.com/api/v1/search?tags=front_page&hitsPerPage=25"
    private const val TIMEOUT_MS = 10_000

    suspend fun fetchFrontPage(): Result<List<Story>> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(FRONT_PAGE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
            }

            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                return@withContext Result.failure(
                    IOException("Server returned status $statusCode. Please try again.")
                )
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            Result.success(parseStories(body))
        } catch (e: UnknownHostException) {
            Result.failure(IOException("No internet connection. Check your network and try again."))
        } catch (e: SocketTimeoutException) {
            Result.failure(IOException("Request timed out. Please try again."))
        } catch (e: Exception) {
            Result.failure(IOException("Couldn't load stories right now. Please try again."))
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseStories(json: String): List<Story> {
        val hits = JSONObject(json).optJSONArray("hits") ?: return emptyList()
        val stories = ArrayList<Story>(hits.length())

        for (index in 0 until hits.length()) {
            val item = hits.optJSONObject(index) ?: continue
            val id = item.optString("objectID").trim()
            val title = item.optString("title").trim()
            if (id.isEmpty() || title.isEmpty()) continue

            // Text posts like Ask HN don't have an external url, so link to the HN thread instead.
            val rawUrl = item.optString("url").takeUnless { it.isBlank() || it == "null" }
            val storyUrl = rawUrl ?: "https://news.ycombinator.com/item?id=$id"

            stories.add(
                Story(
                    id = id,
                    rank = stories.size + 1,
                    title = title,
                    url = storyUrl,
                    domain = extractDisplayDomain(rawUrl, title),
                    author = item.optString("author").ifBlank { "unknown" },
                    points = item.optInt("points", 0).coerceAtLeast(0),
                    commentCount = item.optInt("num_comments", 0).coerceAtLeast(0),
                    createdAtSeconds = item.optLong("created_at_i", 0L)
                )
            )
        }

        return stories
    }

    private fun extractDisplayDomain(rawUrl: String?, title: String): String {
        if (rawUrl == null) {
            return when {
                title.startsWith("Ask HN:", ignoreCase = true) -> "Ask HN"
                title.startsWith("Show HN:", ignoreCase = true) -> "Show HN"
                else -> "Hacker News"
            }
        }
        val host = Uri.parse(rawUrl).host ?: return "Hacker News"
        return host.removePrefix("www.")
    }
}
