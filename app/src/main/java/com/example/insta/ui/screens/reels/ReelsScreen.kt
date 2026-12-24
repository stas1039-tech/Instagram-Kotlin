package com.example.insta.ui.screens.reels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.example.insta.data.model.Post
import com.example.insta.data.model.PostType
import com.example.insta.data.model.User
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.Avatar
import com.example.insta.ui.theme.TricolorRed
import com.example.insta.ui.theme.gradientFor
import com.example.insta.ui.util.formatCount

@Composable
fun ReelsScreen(onOpenProfile: (String) -> Unit) {
    val container = LocalAppContainer.current
    val posts by container.repository.posts.collectAsState(initial = emptyList())
    val users by container.repository.users.collectAsState(initial = emptyList())

    val reels = remember(posts) { posts.filter { it.type == PostType.REEL } }
    val userById = remember(users) { users.associateBy { it.id } }

    if (reels.isEmpty()) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Пока нет reels", color = Color.White)
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { reels.size })
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val reel = reels[page]
            val author = userById[reel.userId]
            ReelItem(reel = reel, author = author, onOpenProfile = { onOpenProfile(reel.userId) })
        }
    }
}

@Composable
private fun ReelItem(reel: Post, author: User?, onOpenProfile: () -> Unit) {
    val container = LocalAppContainer.current
    Box(
        Modifier
            .fillMaxSize()
            .background(gradientFor(reel.gradientIndex))
            .clickable(enabled = false, onClick = {}),
    ) {
        // нижний блок: автор + подпись
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 72.dp, bottom = 100.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onOpenProfile),
            ) {
                author?.let { Avatar(user = it, size = 34.dp) }
                Spacer(Modifier.width(8.dp))
                Text(
                    author?.username ?: "unknown",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
                if (author?.isVerified == true) {
                    Icon(
                        Icons.Filled.Verified, null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp).padding(start = 3.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "Подписаться",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (reel.caption.isNotEmpty()) {
                Text(
                    reel.caption,
                    color = Color.White,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        // правая колонка действий
        Column(
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ReelAction(
                icon = if (reel.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                tint = if (reel.isLiked) TricolorRed else Color.White,
                count = reel.likeCount,
                onClick = { container.repository.toggleLike(reel.id) },
            )
            ReelAction(Icons.Outlined.ChatBubbleOutline, Color.White, reel.commentCount) {}
            ReelAction(Icons.Filled.Send, Color.White, null) {}
            ReelAction(
                icon = if (reel.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                tint = Color.White,
                count = null,
                onClick = { container.repository.toggleSave(reel.id) },
            )
        }
    }
}

@Composable
private fun ReelAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    count: Int?,
    onClick: () -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(30.dp))
        if (count != null) {
            Text(formatCount(count), color = Color.White, style = MaterialTheme.typography.labelSmall)
        }
    }
}
