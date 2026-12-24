package com.example.insta.ui.screens.story

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.Avatar
import com.example.insta.ui.theme.TricolorBlue
import com.example.insta.ui.theme.gradientFor
import com.example.insta.ui.util.timeAgo
import kotlinx.coroutines.delay

@Composable
fun StoryViewerScreen(userId: String, onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val stories by container.repository.stories.collectAsState(initial = emptyList())
    val users by container.repository.users.collectAsState(initial = emptyList())
    val user = remember(users, userId) { users.firstOrNull { it.id == userId } }
    val userStories = remember(stories, userId) { stories.filter { it.userId == userId } }

    if (userStories.isEmpty()) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    var index by remember { mutableIntStateOf(0) }
    val story = userStories[index]
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(index) {
        progress = 0f
        while (progress < 1f) {
            delay(40)
            progress += 0.01f
        }
        if (index < userStories.size - 1) index++ else onBack()
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Box(
            Modifier
                .fillMaxSize()
                .background(gradientFor(story.gradientIndex)),
        )

        // верхняя панель
        Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // сегменты прогресса
                Row(
                    Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    userStories.forEachIndexed { i, _ ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.35f)),
                        ) {
                            if (i < index) {
                                Box(Modifier.fillMaxSize().background(Color.White))
                            } else if (i == index) {
                                Box(
                                    Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(progress)
                                        .background(Color.White),
                                )
                            }
                        }
                    }
                }
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.Close, null, tint = Color.White)
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                user?.let { Avatar(user = it, size = 36.dp) }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(user?.username ?: "", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(timeAgo(story.createdAt), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // подпись
        story.caption?.let {
            Text(
                it,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp),
            )
        }

        // зоны навигации
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight(0.7f)
                .fillMaxWidth(0.3f)
                .clickable { if (index > 0) index-- else onBack() },
        )
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(0.7f)
                .fillMaxWidth(0.3f)
                .clickable {
                    if (index < userStories.size - 1) index++ else onBack()
                },
        )
    }
}
