package com.example.insta.ui.screens.direct

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.example.insta.data.model.User
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.components.Avatar
import com.example.insta.ui.util.timeAgo

@Composable
fun DirectScreen(onBack: () -> Unit, onOpenChat: (String) -> Unit) {
    val container = LocalAppContainer.current
    val messages by container.repository.messages.collectAsState(initial = emptyList())
    val users by container.repository.users.collectAsState(initial = emptyList())

    val threads = remember(messages, users) {
        messages
            .groupBy { it.threadUserId }
            .mapNotNull { (threadId, msgs) ->
                val user = users.firstOrNull { it.id == threadId } ?: return@mapNotNull null
                val last = msgs.maxByOrNull { it.createdAt } ?: return@mapNotNull null
                user to last
            }
            .sortedByDescending { it.second.createdAt }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Direct", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = {}) {
                Icon(Icons.Filled.Edit, null, tint = MaterialTheme.colorScheme.onBackground)
            }
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            items(threads, key = { it.first.id }) { (user, last) ->
                ThreadRow(user = user, lastText = last.text, lastTime = last.createdAt, onClick = { onOpenChat(user.id) })
            }
        }
    }
}

@Composable
private fun ThreadRow(user: User, lastText: String, lastTime: Long, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(user = user, size = 52.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(user.username, fontWeight = FontWeight.SemiBold)
            Text(
                lastText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Text(
            timeAgo(lastTime),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
