package com.example.insta.ui.screens.post

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.insta.data.model.Post
import com.example.insta.data.model.User
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.Avatar
import com.example.insta.ui.theme.TricolorBlue
import com.example.insta.ui.theme.TricolorRed
import com.example.insta.ui.theme.gradientFor
import com.example.insta.ui.util.formatCount
import com.example.insta.ui.util.timeAgo

@Composable
fun PostDetailScreen(
    postId: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    val container = LocalAppContainer.current
    val posts by container.repository.posts.collectAsStateWithLifecycle()
    val users by container.repository.users.collectAsStateWithLifecycle()
    val allComments by container.repository.comments.collectAsStateWithLifecycle()
    val currentId by container.repository.currentUserId.collectAsStateWithLifecycle()

    val post = remember(posts, postId) { posts.firstOrNull { it.id == postId } }
    if (post == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    val author = remember(users, post) { users.firstOrNull { it.id == post.userId } }
    val userById = remember(users) { users.associateBy { it.id } }
    val comments = remember(allComments, postId) { allComments.filter { it.postId == postId } }
    var commentText by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().imePadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Публикация", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = {}) {
                Icon(Icons.Filled.MoreVert, null, tint = MaterialTheme.colorScheme.onBackground)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            item {
                PostContent(
                    post = post,
                    author = author,
                    onOpenProfile = { onOpenProfile(post.userId) },
                )
            }
            items(comments, key = { it.id }) { comment ->
                CommentRow(comment, userById[comment.userId], onOpenProfile = { onOpenProfile(comment.userId) })
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                placeholder = { Text("Добавьте комментарий…") },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f),
                maxLines = 3,
            )
            TextButton(
                onClick = {
                    val t = commentText.trim()
                    if (t.isNotEmpty() && currentId != null) {
                        container.repository.addComment(post.id, currentId!!, t)
                        commentText = ""
                    }
                },
                enabled = commentText.isNotBlank(),
            ) {
                Text("Опубликовать", color = TricolorBlue, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun PostContent(post: Post, author: User?, onOpenProfile: () -> Unit) {
    val container = LocalAppContainer.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            author?.let { Avatar(user = it, size = 34.dp, onClick = onOpenProfile) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).clickableNoIndication(onOpenProfile)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(author?.username ?: "", fontWeight = FontWeight.SemiBold)
                    if (author?.isVerified == true) {
                        Icon(Icons.Filled.Verified, null, tint = TricolorBlue, modifier = Modifier.size(14.dp).padding(start = 3.dp))
                    }
                }
                if (post.location != null) {
                    Text(post.location, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(gradientFor(post.gradientIndex)),
        )

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { container.repository.toggleLike(post.id) }) {
                Icon(
                    if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    null,
                    tint = if (post.isLiked) TricolorRed else MaterialTheme.colorScheme.onBackground,
                )
            }
            IconButton(onClick = {}) {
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
            Text("Нравится: ${formatCount(post.likeCount)}", fontWeight = FontWeight.SemiBold)
            if (post.caption.isNotEmpty()) {
                Text("${author?.username ?: ""}  ${post.caption}")
            }
            Text(
                timeAgo(post.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun CommentRow(comment: com.example.insta.data.model.Comment, user: User?, onOpenProfile: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        user?.let { Avatar(user = it, size = 30.dp, onClick = onOpenProfile) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("${user?.username ?: "Пользователь"}  ${comment.text}")
            Text(
                "${timeAgo(comment.createdAt)}  •  Нравится: ${comment.likeCount}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

private fun Modifier.clickableNoIndication(onClick: () -> Unit): Modifier =
    this.then(androidx.compose.foundation.clickable(onClick = onClick))
