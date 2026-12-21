package ru.dtfreader.app.data

data class Article(
    val title: String,
    val link: String,
    val descriptionHtml: String,
    val pubDate: String
)

data class FavoriteArticle(
    val title: String,
    val link: String,
    val pubDate: String,
    val hasOfflineCopy: Boolean
) {
    fun toArticle() = Article(
        title = title,
        link = link,
        descriptionHtml = "",
        pubDate = pubDate
    )
}
