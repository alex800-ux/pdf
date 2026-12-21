package ru.dtfreader.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.dtfreader.app.data.Accent
import ru.dtfreader.app.data.AppSettings
import ru.dtfreader.app.data.ThemeMode
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onOpenLogin: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Настройки") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("Тема оформления", style = MaterialTheme.typography.titleMedium)
            ThemeMode.entries.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { settings.themeMode = mode },
                            label = { Text(mode.label) }
                        )
                    }
                }
            }

            Text(
                text = "Акцент-цвет",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 24.dp)
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Accent.entries.forEach { accent ->
                    val selected = settings.accent == accent
                    Box(
                        modifier = Modifier.size(40.dp).clickable { settings.accent = accent }
                            .background(Color(accent.value), CircleShape)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    Color.Gray
                                },
                                shape = CircleShape
                            )
                    )
                }
            }

            Text(
                text = "Размер шрифта: ${(settings.fontScale * 100).roundToInt()}%",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 24.dp)
            )
            Slider(
                value = settings.fontScale,
                onValueChange = { settings.fontScale = it },
                valueRange = 0.85f..1.3f,
                steps = 8,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp))

            Text("Аккаунт", style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (settings.isLoggedIn) {
                    "Вы вошли в ДTF"
                } else {
                    "Вы не вошли в аккаунт"
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Button(onClick = onOpenLogin, modifier = Modifier.padding(top = 8.dp)) {
                Text(if (settings.isLoggedIn) "Открыть экран аккаунта" else "Войти в ДTF")
            }

            Text(
                text = "DTF Читалка, версия 1.0",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 24.dp)
            )
        }
    }
}
