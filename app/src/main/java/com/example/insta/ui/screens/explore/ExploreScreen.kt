package com.example.insta.ui.screens.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.insta.data.model.PostType
import com.example.insta.data.model.User
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.Avatar
import com.example.insta.ui.theme.gradientFor
import com.example.insta.ui.util.formatCount

@Composable
fun ExploreScreen(
    onOpenPost: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenDirect: () -> Unit,
) {
    val container = LocalAppContainer.current
    val posts by container.repository.posts.collectAsState(initial = emptyList())
    val users by container.repository.users.collectAsState(initial = emptyList())
    var query by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Поиск") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onOpenNotifications) {
                Icon(Icons.Outlined.FavoriteBorder, null, tint = MaterialTheme.colorScheme.onBackground)
            }
            IconButton(onClick = onOpenDirect) {
                Icon(Icons.Filled.Send, null, tint = MaterialTheme.colorScheme.onBackground)
            }
        }

        if (query.isBlank()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(bottom = 84.dp),
            ) {
                items(posts, key = { it.id }) { post ->
                    Box(
                        Modifier
                            .aspectRatio(1f)
                            .background(gradientFor(post.gradientIndex))
                            .clickable { onOpenPost(post.id) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (post.type == PostType.REEL) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }
                }
            }
        } else {
            val results = remember(users, query) {
                users.filter {
                    it.username.contains(query, ignoreCase = true) ||
                        it.displayName.contains(query, ignoreCase = true)
                }
            }
            LazyColumn(contentPadding = PaddingValues(bottom = 84.dp)) {
                items(results, key = { it.id }) { user ->
                    SearchUserRow(user, onClick = { onOpenProfile(user.id) })
                }
            }
        }
    }
}

@Composable
private fun SearchUserRow(user: User, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(user = user, size = 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(user.username, fontWeight = FontWeight.SemiBold)
                if (user.isVerified) {
                    Icon(
                        Icons.Filled.Verified, null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp).padding(start = 3.dp),
                    )
                }
            }
            Text(
                "${user.displayName} • ${formatCount(user.followersCount)} подписчиков",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
