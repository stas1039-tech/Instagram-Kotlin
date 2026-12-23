package com.example.insta.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.insta.data.model.User
import com.example.insta.ui.theme.TricolorBlue
import com.example.insta.ui.theme.TricolorDiagonal
import com.example.insta.ui.theme.gradientFor

/** Круглый аватар-градиент с инициалом. */
@Composable
fun Avatar(
    user: User,
    size: Dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(gradientFor(user.gradientIndex))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = user.displayName.take(1).uppercase(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp,
        )
    }
}

/** Кольцо story с градиентом триколора. */
@Composable
fun StoryRing(
    user: User,
    size: Dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier.size(size).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(TricolorDiagonal),
        )
        Box(
            Modifier
                .size(size - 6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.background),
        )
        Avatar(user = user, size = size - 12.dp)
    }
}

/** Логотип-надпись с градиентом триколора. */
@Composable
fun TricolorLogo(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 27.sp,
) {
    Text(
        text = "Instagram",
        modifier = modifier,
        style = TextStyle(
            brush = TricolorDiagonal,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            letterSpacing = (-0.5).sp,
        ),
    )
}
