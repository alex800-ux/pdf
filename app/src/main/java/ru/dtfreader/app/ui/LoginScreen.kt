package ru.dtfreader.app.ui

import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import ru.dtfreader.app.data.AppSettings

private fun hasSessionCookies(): Boolean {
    val cookies = CookieManager.getInstance().getCookie("https://dtf.ru") ?: return false
    return cookies.split(";").any { part ->
        val name = part.substringBefore('=').trim().lowercase()
        name.contains("sess") || name.contains("token") || name.contains("auth") ||
            name.contains("jwt") || name.contains("uid")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(settings: AppSettings, onBack: () -> Unit) {
    val context = LocalContext.current

    val webView = remember {
        WebView(context).apply {
            this.settings.javaScriptEnabled = true
            this.settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    if (hasSessionCookies()) {
                        settings.isLoggedIn = true
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { webView.destroy() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (settings.isLoggedIn) "Аккаунт ДTF" else "Вход в ДTF")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        bottomBar = {
            if (!settings.isLoggedIn) {
                Button(onClick = {
                    if (hasSessionCookies()) {
                        settings.isLoggedIn = true
                    } else {
                        Toast.makeText(
                            context,
                            "Данные сессии не найдены. Войдите в форму и нажмите ещё раз.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Text("Проверить вход")
                }
            }
        }
    ) { innerPadding ->
        if (settings.isLoggedIn) {
            Column(
                modifier = Modifier.padding(innerPadding).fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Вы вошли в аккаунт ДTF",
                    style = MaterialTheme.typography.bodyLarge
                )
                Button(onClick = {
                    CookieManager.getInstance().removeAllCookies { }
                    CookieManager.getInstance().flush()
                    settings.isLoggedIn = false
                }, modifier = Modifier.padding(top = 16.dp)) {
                    Text("Выйти из аккаунта")
                }
            }
        } else {
            AndroidView(
                factory = { webView },
                modifier = Modifier.padding(innerPadding).fillMaxSize()
            )
            LaunchedEffect(Unit) {
                webView.loadUrl("https://dtf.ru/auth")
            }
        }
    }
}
