package com.example.insta.ui.screens.notifications

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.example.insta.data.model.NotificationItem
import com.example.insta.data.model.NotificationType
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.Avatar
import com.example.insta.ui.theme.TricolorRed
import com.example.insta.ui.util.timeAgo

@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    val container = LocalAppContainer.current
    val notifications by container.repository.notifications.collectAsState(initial = emptyList())
    val users by container.repository.users.collectAsState(initial = emptyList())
    val userById = remember(users) { users.associateBy { it.id } }

    LaunchedEffect(Unit) { container.repository.markNotificationsRead() }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Уведомления", style = MaterialTheme.typography.titleLarge)
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            items(notifications, key = { it.id }) { n ->
                NotificationRow(n, userById[n.actorUserId])
            }
        }
    }
}

@Composable
private fun NotificationRow(n: NotificationItem, actor: com.example.insta.data.model.User?) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (actor != null) {
            Avatar(user = actor, size = 44.dp)
        } else {
            Box(Modifier.size(44.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = "${actor?.username ?: "Кто-то"} ${n.text}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Icon(
                imageVector = n.type.icon(),
                contentDescription = null,
                tint = n.type.tint(),
                modifier = Modifier.size(24.dp),
            )
            Text(
                timeAgo(n.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun NotificationType.icon(): ImageVector = when (this) {
    NotificationType.LIKE -> Icons.Filled.Favorite
    NotificationType.COMMENT -> Icons.Outlined.ChatBubbleOutline
    NotificationType.FOLLOW -> Icons.Filled.PersonAdd
}

@Composable
private fun NotificationType.tint(): Color = when (this) {
    NotificationType.LIKE -> TricolorRed
    NotificationType.COMMENT -> MaterialTheme.colorScheme.onSurfaceVariant
    NotificationType.FOLLOW -> MaterialTheme.colorScheme.primary
}
