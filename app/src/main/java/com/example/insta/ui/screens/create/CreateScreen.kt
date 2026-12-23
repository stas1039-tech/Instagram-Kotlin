package com.example.insta.ui.screens.create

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.insta.data.model.PostType
import com.example.insta.ui.LocalAppContainer
import com.example.insta.ui.theme.AvatarGradients
import com.example.insta.ui.theme.TricolorBlue
import com.example.insta.ui.theme.gradientFor

@Composable
fun CreateScreen(onDone: () -> Unit) {
    val container = LocalAppContainer.current
    val selfId by container.repository.currentUserId.collectAsStateWithLifecycle()
    var caption by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(0) }
    var published by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(bottom = 84.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Создать пост", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
            Text("Шаг 1 из 1", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Box(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(gradientFor(selected)),
        )

        Spacer(Modifier.height(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(AvatarGradients.indices.toList()) { index ->
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(gradientFor(index))
                        .clickable { selected = index },
                ) {
                    if (selected == index) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.background),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            label = { Text("Подпись") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
        )

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                if (!published) {
                    container.repository.createPost(
                        caption = caption.trim(),
                        gradientIndex = selected,
                        type = PostType.POST,
                        userId = selfId ?: "u_self",
                    )
                    published = true
                }
                onDone()
            },
            enabled = caption.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TricolorBlue),
        ) {
            Text("Опубликовать", fontWeight = FontWeight.Bold)
        }
    }
}
