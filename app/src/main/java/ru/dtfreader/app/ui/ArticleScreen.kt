@file:Suppress("DEPRECATION")

package ru.dtfreader.app.ui

import android.content.Intent
import android.os.Build
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch
import ru.dtfreader.app.data.Article
import ru.dtfreader.app.data.ArticleRepository
import ru.dtfreader.app.data.FavoritesStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleScreen(
    article: Article,
    repository: ArticleRepository,
    favorites: FavoritesStore,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isFavorite by remember { mutableStateOf(favorites.contains(article.link)) }
    var preferOffline by remember { mutableStateOf(false) }

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val url = request.url
                    if (url.host == "dtf.ru" || url.host == "www.dtf.ru") return false
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, url))
                    }
                    return true
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                settings.setForceDark(WebSettings.FORCE_DARK_AUTO)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { webView.destroy() }
    }

    LaunchedEffect(article.link, preferOffline) {
        if (preferOffline) {
            val cached = repository.readCachedPage(article.link)
            if (cached != null) {
                webView.loadDataWithBaseURL(
                    "https://dtf.ru", cached, "text/html", "UTF-8", null
                )
                return@LaunchedEffect
            }
            Toast.makeText(
                context,
                "Офлайн-копии нет, загружаем онлайн",
                Toast.LENGTH_SHORT
            ).show()
        }
        webView.loadUrl(article.link)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                title = { Text("Статья", maxLines = 1) },
                actions = {
                    IconButton(onClick = {
                        isFavorite = !isFavorite
                        if (isFavorite) {
                            favorites.add(article)
                        } else {
                            favorites.remove(article.link)
                        }
                    }) {
                        Icon(
                            imageVector = if (isFavorite) {
                                Icons.Default.Favorite
                            } else {
                                Icons.Default.FavoriteBorder
                            },
                            contentDescription = "В избранное",
                            tint = if (isFavorite) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                LocalContentColor.current
                            }
                        )
                    }
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${article.title}\n${article.link}")
                        }
                        context.startActivity(Intent.createChooser(intent, "Поделиться"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Поделиться")
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = {
                    scope.launch {
                        val ok = repository.cacheArticlePage(article)
                        Toast.makeText(
                            context,
                            if (ok) "Статья сохранена офлайн" else "Не удалось сохранить",
                            Toast.LENGTH_SHORT
                        ).show()
                        if (ok) favorites.markOffline(article.link)
                    }
                }) {
                    Text("Сохранить офлайн")
                }
                Spacer(Modifier.weight(1f))
                Text("Офлайн", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = preferOffline, onCheckedChange = { preferOffline = it })
            }
        }
    ) { innerPadding ->
        AndroidView(
            factory = { webView },
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        )
    }
}
