package com.example.insta.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.insta.ui.theme.TricolorBlue
import com.example.insta.ui.theme.TricolorRed
import com.example.insta.ui.theme.TricolorWhite

/** Цвет полупрозрачного «морозного» стекла. */
@Composable
fun glassFill(): Color =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xE614141A) else Color(0xE6FFFFFF)

/** Тонкая линия-волосок с градиентом триколора (синий → белый → красный). */
val tricolorHairline: Brush = Brush.horizontalGradient(
    listOf(TricolorBlue, TricolorWhite, TricolorRed),
)

/** Прозрачное «жидкое стекло» для карточек и баров. */
@Composable
fun Modifier.glass(shape: Shape = RoundedCornerShape(20.dp)): Modifier {
    val borderColor = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0x2EFFFFFF) else Color(0x33FFFFFF)
    return this
        .background(glassFill(), shape)
        .border(1.dp, borderColor, shape)
}

/** Контейнер-«стекло» для оверлеев (снизу/сверху). */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier.glass(shape)) {
        content()
    }
}
