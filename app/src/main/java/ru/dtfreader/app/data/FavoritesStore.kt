package ru.dtfreader.app.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

class FavoritesStore(context: Context) {
    private val context = context.applicationContext
    private val file = File(context.filesDir, "favorites.json")

    val items = mutableStateListOf<FavoriteArticle>()

    init {
        load()
    }

    fun contains(link: String): Boolean = items.any { it.link == link }

    fun add(article: Article) {
        if (contains(article.link)) return
        items += FavoriteArticle(
            title = article.title,
            link = article.link,
            pubDate = article.pubDate,
            hasOfflineCopy = offlineFile(article.link).exists()
        )
        save()
    }

    fun remove(link: String) {
        items.removeAll { it.link == link }
        save()
    }

    fun markOffline(link: String) {
        val index = items.indexOfFirst { it.link == link }
        if (index >= 0) {
            items[index] = items[index].copy(hasOfflineCopy = true)
            save()
        }
    }

    fun offlineFile(link: String): File {
        val digest = MessageDigest.getInstance("SHA-1")
            .digest(link.toByteArray(Charsets.UTF_8))
        val name = digest.joinToString("") { "%02x".format(it) }
        return File(File(context.filesDir, "pages"), "$name.html")
    }

    private fun load() {
        if (!file.exists()) return
        runCatching {
            val array = JSONArray(file.readText())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                items += FavoriteArticle(
                    title = obj.getString("title"),
                    link = obj.getString("link"),
                    pubDate = obj.optString("pubDate"),
                    hasOfflineCopy = obj.optBoolean("hasOfflineCopy")
                )
            }
        }
    }

    private fun save() {
        val array = JSONArray()
        for (item in items) {
            array.put(JSONObject().apply {
                put("title", item.title)
                put("link", item.link)
                put("pubDate", item.pubDate)
                put("hasOfflineCopy", item.hasOfflineCopy)
            })
        }
        runCatching { file.writeText(array.toString(2)) }
    }
}
