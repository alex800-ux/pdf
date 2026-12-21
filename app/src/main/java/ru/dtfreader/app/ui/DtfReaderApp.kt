package ru.dtfreader.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.dtfreader.app.data.AppSettings
import ru.dtfreader.app.data.Article
import ru.dtfreader.app.data.ArticleRepository
import ru.dtfreader.app.data.FavoritesStore

private sealed interface Screen {
    data object Feed : Screen
    data class Reading(val article: Article) : Screen
    data object Favorites : Screen
    data object Login : Screen
    data object Settings : Screen
}

@Composable
fun DtfReaderApp(
    settings: AppSettings,
    favorites: FavoritesStore,
    repository: ArticleRepository
) {
    var screen by remember { mutableStateOf<Screen>(Screen.Feed) }

    when (val current = screen) {
        Screen.Feed -> FeedScreen(
            repository = repository,
            favorites = favorites,
            loggedIn = settings.isLoggedIn,
            onOpenArticle = { screen = Screen.Reading(it) },
            onOpenFavorites = { screen = Screen.Favorites },
            onOpenLogin = { screen = Screen.Login },
            onOpenSettings = { screen = Screen.Settings }
        )
        is Screen.Reading -> ArticleScreen(
            article = current.article,
            repository = repository,
            favorites = favorites,
            onBack = { screen = Screen.Feed }
        )
        Screen.Favorites -> FavoritesScreen(
            favorites = favorites,
            onOpenArticle = { screen = Screen.Reading(it) },
            onBack = { screen = Screen.Feed }
        )
        Screen.Login -> LoginScreen(
            settings = settings,
            onBack = { screen = Screen.Feed }
        )
        Screen.Settings -> SettingsScreen(
            settings = settings,
            onOpenLogin = { screen = Screen.Login },
            onBack = { screen = Screen.Feed }
        )
    }
}
