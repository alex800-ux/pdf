package ru.dtfreader.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ArticleRepository(private val favorites: FavoritesStore) {

    suspend fun fetchFeed(): List<Article> = withContext(Dispatchers.IO) {
        val connection = URL(FEED_URL).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 15_000
        connection.setRequestProperty("User-Agent", "DTFReader/1.0")
        val json = connection.getInputStream().bufferedReader().use { it.readText() }
        parseFeed(json)
    }

    private fun parseFeed(json: String): List<Article> {
        val items = JSONObject(json).getJSONObject("result").getJSONArray("items")
        val articles = mutableListOf<Article>()
        for (i in 0 until items.length()) {
            val data = items.getJSONObject(i).optJSONObject("data") ?: continue
            val news = data.optJSONArray("news") ?: continue
            for (j in 0 until news.length()) {
                val item = news.getJSONObject(j)
                articles += Article(
                    title = item.optString("title"),
                    link = "https://dtf.ru/${item.getLong("subsiteId")}/${item.getLong("id")}",
                    descriptionHtml = firstTextBlock(item.optJSONArray("blocks")),
                    pubDate = formatDate(item.optLong("date"))
                )
            }
        }
        return articles
    }

    private fun firstTextBlock(blocks: JSONArray?): String {
        if (blocks == null) return ""
        for (i in 0 until blocks.length()) {
            val block = blocks.optJSONObject(i) ?: continue
            if (block.optString("type") == "text") {
                return block.optJSONObject("data")?.optString("text") ?: ""
            }
        }
        return ""
    }

    private fun formatDate(epochSeconds: Long): String {
        if (epochSeconds <= 0) return ""
        return SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date(epochSeconds * 1000))
    }

    suspend fun cacheArticlePage(article: Article): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val connection = URL(article.link).openConnection() as HttpURLConnection
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("User-Agent", "DTFReader/1.0")
            val html = connection.getInputStream().bufferedReader().use { it.readText() }
            val file = favorites.offlineFile(article.link)
            file.parentFile?.mkdirs()
            file.writeText(html)
            true
        }.getOrDefault(false)
    }

    fun readCachedPage(link: String): String? {
        val file = favorites.offlineFile(link)
        return if (file.exists()) file.readText() else null
    }

    private companion object {
        const val FEED_URL = "https://api.dtf.ru/v2.9/feed?type=new&per-page=30"
    }
}
