package com.example.insta.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.insta.ui.theme.TricolorBlue
import com.example.insta.ui.theme.TricolorRed
import com.example.insta.ui.theme.TricolorWhite

private data class BottomItem(
    val route: String,
    val label: String,
    val outlined: ImageVector,
    val filled: ImageVector,
    val accent: Boolean = false,
)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Главная", Icons.Outlined.Home, Icons.Filled.Home),
    BottomItem(Routes.EXPLORE, "Поиск", Icons.Outlined.Search, Icons.Filled.Search),
    BottomItem(Routes.CREATE, "Создать", Icons.Outlined.AddBox, Icons.Filled.AddBox, accent = true),
    BottomItem(Routes.REELS, "Reels", Icons.Outlined.SmartDisplay, Icons.Filled.SmartDisplay),
    BottomItem(Routes.PROFILE, "Профиль", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle),
)

/** Нижний бар «жидкое стекло» с акцентом триколора. */
@Composable
fun GlassBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val fill = if (dark) Color(0xE614141A) else Color(0xE6FFFFFF)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(fill)
            .navigationBarsPadding(),
    ) {
        // волосок-градиент триколора по верхней кромке
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(TricolorBlue, TricolorWhite, TricolorRed))),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .height(58.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            bottomItems.forEach { item ->
                val selected = currentRoute == item.route
                val tint = when {
                    item.accent -> TricolorBlue
                    selected -> MaterialTheme.colorScheme.onBackground
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onNavigate(item.route) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (selected) item.filled else item.outlined,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(if (item.accent) 30.dp else 27.dp),
                    )
                    if (selected) {
                        Box(
                            Modifier
                                .padding(top = 3.dp)
                                .width(18.dp)
                                .height(3.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(TricolorBlue, TricolorRed)),
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
                                ),
                        )
                    }
                }
            }
        }
    }
}
