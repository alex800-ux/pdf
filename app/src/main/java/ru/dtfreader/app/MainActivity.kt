package ru.dtfreader.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ru.dtfreader.app.data.AppSettings
import ru.dtfreader.app.data.ArticleRepository
import ru.dtfreader.app.data.FavoritesStore
import ru.dtfreader.app.ui.DtfReaderApp
import ru.dtfreader.app.ui.theme.DtfTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = AppSettings(this)
        val favorites = FavoritesStore(this)
        val repository = ArticleRepository(favorites)
        setContent {
            DtfTheme(settings = settings) {
                DtfReaderApp(
                    settings = settings,
                    favorites = favorites,
                    repository = repository
                )
            }
        }
    }
}
