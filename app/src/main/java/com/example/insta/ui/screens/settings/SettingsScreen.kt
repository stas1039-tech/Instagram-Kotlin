package com.example.insta.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.insta.data.ThemeMode
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.Avatar
import com.example.insta.ui.components.GlassSurface
import com.example.insta.ui.theme.TricolorBlue
import com.example.insta.ui.theme.TricolorRed

@Composable
fun SettingsScreen(onBack: () -> Unit, onLogout: () -> Unit) {
    val container = LocalAppContainer.current
    val themeMode by container.themeMode.collectAsStateWithLifecycle()
    val currentId by container.repository.currentUserId.collectAsStateWithLifecycle()
    val users by container.repository.users.collectAsStateWithLifecycle(emptyList())
    val user = users.firstOrNull { it.id == currentId }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .navigationBarsPadding(),
    ) {
        // Верхняя панель
        Row(
            Modifier.fillMaxWidth().height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
            }
            Spacer(Modifier.width(4.dp))
            Text("Настройки", style = MaterialTheme.typography.titleLarge)
        }

        Spacer(Modifier.height(8.dp))

        // Оформление
        SectionLabel("Оформление")
        GlassSurface(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(6.dp)) {
                ThemeOption(
                    title = "Светлая",
                    subtitle = "Всегда светлая тема",
                    icon = Icons.Filled.LightMode,
                    selected = themeMode == ThemeMode.LIGHT,
                    onClick = { container.setThemeMode(ThemeMode.LIGHT) },
                )
                ThemeOption(
                    title = "Тёмная",
                    subtitle = "Всегда тёмная тема",
                    icon = Icons.Filled.DarkMode,
                    selected = themeMode == ThemeMode.DARK,
                    onClick = { container.setThemeMode(ThemeMode.DARK) },
                )
                ThemeOption(
                    title = "Системная",
                    subtitle = "Как в настройках устройства",
                    icon = Icons.Filled.BrightnessAuto,
                    selected = themeMode == ThemeMode.SYSTEM,
                    onClick = { container.setThemeMode(ThemeMode.SYSTEM) },
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Аккаунт
        SectionLabel("Аккаунт")
        GlassSurface(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(6.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (user != null) {
                        Avatar(user, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(user.displayName, fontWeight = FontWeight.SemiBold)
                            Text(
                                "@" + user.username,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(12.dp))
                        Text("Не авторизован")
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onLogout)
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = TricolorRed)
                    Spacer(Modifier.width(12.dp))
                    Text("Выйти", color = TricolorRed, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // О приложении
        SectionLabel("О приложении")
        GlassSurface(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Info, null, tint = TricolorBlue)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Instagram Клон", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Версия 1.0 · Kotlin + Jetpack Compose",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

@Composable
private fun ThemeOption(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (selected) TricolorBlue else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (selected) {
            Icon(Icons.Filled.Check, "Выбрано", tint = TricolorBlue, modifier = Modifier.size(20.dp))
        }
    }
}
