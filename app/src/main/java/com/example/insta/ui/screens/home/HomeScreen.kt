package com.example.insta.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.insta.data.model.Post
import com.example.insta.data.model.PostType
import com.example.insta.data.model.Story
import com.example.insta.data.model.User
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.Avatar
import com.example.insta.ui.components.StoryRing
import com.example.insta.ui.components.TricolorLogo
import com.example.insta.ui.theme.TricolorRed
import com.example.insta.ui.theme.gradientFor
import com.example.insta.ui.util.formatCount
import com.example.insta.ui.util.timeAgo

@Composable
fun HomeScreen(
    onOpenStory: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenDirect: () -> Unit,
) {
    val container = LocalAppContainer.current
    val posts by container.repository.posts.collectAsStateWithLifecycle()
    val users by container.repository.users.collectAsStateWithLifecycle()
    val stories by container.repository.stories.collectAsStateWithLifecycle()
    val selfId by container.repository.currentUserId.collectAsStateWithLifecycle()

    val userById = remember(users) { users.associateBy { it.id } }
    val self = userById[selfId]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 84.dp),
    ) {
        item {
            HomeTopBar(onOpenNotifications = onOpenNotifications, onOpenDirect = onOpenDirect)
        }
        item {
            StoriesRow(
                stories = stories,
                userById = userById,
                self = self,
                onOpenStory = onOpenStory,
            )
        }
        item { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) }
        items(posts, key = { it.id }) { post ->
            val author = userById[post.userId] ?: return@items
            PostCard(
                post = post,
                author = author,
                onOpenPost = { onOpenPost(post.id) },
                onOpenProfile = { onOpenProfile(author.id) },
                onOpenComments = { onOpenPost(post.id) },
            )
        }
    }
}

@Composable
private fun HomeTopBar(onOpenNotifications: () -> Unit, onOpenDirect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TricolorLogo()
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onOpenNotifications) {
            Icon(
                Icons.Outlined.FavoriteBorder,
                contentDescription = "Уведомления",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        IconButton(onClick = onOpenDirect) {
            Icon(
                Icons.Filled.Send,
                contentDescription = "Сообщения",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun StoriesRow(
    stories: List<Story>,
    userById: Map<String, User>,
    self: User?,
    onOpenStory: (String) -> Unit,
) {
    val storyUsers = remember(stories, userById) {
        stories.mapNotNull { userById[it.userId] }.distinctBy { it.id }
    }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (self != null) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Avatar(user = self, size = 64.dp)
                        Box(
                            Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text("Вы", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        items(storyUsers, key = { it.id }) { user ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                StoryRing(user = user, size = 64.dp, onClick = { onOpenStory(user.id) })
                Text(
                    user.username,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(68.dp),
                )
            }
        }
    }
}

@Composable
private fun PostCard(
    post: Post,
    author: User,
    onOpenPost: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenComments: () -> Unit,
) {
    val container = LocalAppContainer.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(user = author, size = 32.dp, onClick = onOpenProfile)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).clickable(onClick = onOpenProfile)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        author.username,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (author.isVerified) {
                        Icon(
                            Icons.Filled.Verified,
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp).padding(start = 3.dp),
                        )
                    }
                }
                if (post.location != null) {
                    Text(
                        post.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = {}) {
                Icon(Icons.Filled.MoreVert, null, tint = MaterialTheme.colorScheme.onBackground)
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(if (post.type == PostType.REEL) 0.72f else 1f)
                .background(gradientFor(post.gradientIndex))
                .clickable(onClick = onOpenPost),
            contentAlignment = Alignment.Center,
        ) {
            if (post.type == PostType.REEL) {
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { container.repository.toggleLike(post.id) }) {
                Icon(
                    if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    null,
                    tint = if (post.isLiked) TricolorRed else MaterialTheme.colorScheme.onBackground,
                )
            }
            IconButton(onClick = onOpenComments) {
                Icon(Icons.Outlined.ChatBubbleOutline, null, tint = MaterialTheme.colorScheme.onBackground)
            }
            IconButton(onClick = {}) {
                Icon(Icons.Filled.Send, null, tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { container.repository.toggleSave(post.id) }) {
                Icon(
                    if (post.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    null,
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        Column(Modifier.padding(horizontal = 14.dp)) {
            Text(
                "Нравится: ${formatCount(post.likeCount)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            if (post.caption.isNotEmpty()) {
                Text(
                    "${author.username}  ${post.caption}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (post.commentCount > 0) {
                Text(
                    "Посмотреть все комментарии (${post.commentCount})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable(onClick = onOpenComments),
                )
            }
            Text(
                timeAgo(post.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
        }
    }
}
