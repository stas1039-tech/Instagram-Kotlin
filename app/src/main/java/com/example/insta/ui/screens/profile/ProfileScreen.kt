package com.example.insta.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.example.insta.data.model.PostType
import com.example.insta.data.model.User
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.Avatar
import com.example.insta.ui.components.StoryRing
import com.example.insta.ui.theme.TricolorBlue
import com.example.insta.ui.theme.TricolorRed
import com.example.insta.ui.theme.gradientFor
import com.example.insta.ui.util.formatCount

@Composable
fun ProfileScreen(
    userId: String?,
    onOpenStory: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    onLogout: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val container = LocalAppContainer.current
    val users by container.repository.users.collectAsState(initial = emptyList())
    val posts by container.repository.posts.collectAsState(initial = emptyList())
    val currentId by container.repository.currentUserId.collectAsState()

    val user = remember(users, userId, currentId) {
        if (userId == null) users.firstOrNull { it.id == currentId }
        else users.firstOrNull { it.id == userId }
    }

    if (user == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Пользователь не найден")
        }
        return
    }

    val isSelf = user.id == currentId || user.isSelf
    val userPosts = remember(posts, user) { posts.filter { it.userId == user.id } }
    val reels = userPosts.filter { it.type == PostType.REEL }
    var showReels by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 84.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ProfileHeader(
                user = user,
                isSelf = isSelf,
                postsCount = userPosts.size,
                onOpenStory = { onOpenStory(user.id) },
                onToggleFollow = { container.repository.toggleFollow(user.id) },
                onOpenChat = { onOpenChat(user.id) },
                onLogout = onLogout,
                onOpenSettings = onOpenSettings,
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.fillMaxWidth()) {
                TabButton(selected = !showReels, icon = if (!showReels) Icons.Filled.GridView else Icons.Outlined.GridView) { showReels = false }
                TabButton(selected = showReels, icon = Icons.Filled.PlayArrow) { showReels = true }
            }
        }
        items(if (showReels) reels else userPosts, key = { it.id }) { post ->
            Box(
                Modifier
                    .aspectRatio(1f)
                    .background(gradientFor(post.gradientIndex))
                    .clickable { onOpenPost(post.id) },
                contentAlignment = Alignment.Center,
            ) {
                if (post.type == PostType.REEL) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }
        }
    }
}

@Composable
private fun RowScope.TabButton(selected: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        Modifier
            .weight(1f)
            .padding(top = 8.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ProfileHeader(
    user: User,
    isSelf: Boolean,
    postsCount: Int,
    onOpenStory: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenChat: () -> Unit,
    onLogout: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StoryRing(user = user, size = 80.dp, onClick = onOpenStory)
            Spacer(Modifier.width(20.dp))
            StatBlock(value = postsCount, label = "Публикации")
            StatBlock(value = user.followersCount, label = "Подписчики")
            StatBlock(value = user.followingCount, label = "Подписки")
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(user.displayName, fontWeight = FontWeight.SemiBold)
            if (user.isVerified) {
                Icon(
                    Icons.Filled.Verified, null,
                    tint = TricolorBlue,
                    modifier = Modifier.size(16.dp).padding(start = 4.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            if (isSelf) {
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Outlined.Settings, "Настройки",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        if (user.bio.isNotEmpty()) {
            Text(user.bio, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isSelf) {
                OutlinedButton(
                    onClick = {},
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier.weight(1f),
                ) { Text("Редактировать профиль") }
                TextButton(onClick = onLogout) {
                    Text("Выйти", color = TricolorRed)
                }
            } else {
                Button(
                    onClick = onToggleFollow,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (user.isFollowing) MaterialTheme.colorScheme.surfaceVariant else TricolorBlue,
                        contentColor = if (user.isFollowing) MaterialTheme.colorScheme.onSurface else Color.White,
                    ),
                    modifier = Modifier.weight(1f),
                ) { Text(if (user.isFollowing) "Подписки" else "Подписаться") }
                OutlinedButton(
                    onClick = onOpenChat,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) { Text("Сообщение") }
            }
        }
        HorizontalDivider(
            Modifier.padding(top = 16.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
private fun RowScope.StatBlock(value: Int, label: String) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(formatCount(value), fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
