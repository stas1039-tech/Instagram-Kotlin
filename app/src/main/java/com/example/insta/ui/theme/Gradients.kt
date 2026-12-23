package com.example.insta.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Набор градиентов для аватаров и медиа-заглушек.
 * Индекс 0–2 — фирменный триколор; остальные — разнообразные, как «фото».
 */
val AvatarGradients: List<List<Color>> = listOf(
    listOf(TricolorBlue, TricolorRed),           // 0 триколор
    listOf(TricolorRed, TricolorBlue),           // 1 триколор (реверс)
    listOf(TricolorBlue, TricolorWhite),         // 2 синий → белый
    listOf(Color(0xFF6A11CB), Color(0xFF2575FC)),// 3
    listOf(Color(0xFFFF512F), Color(0xFFDD2476)),// 4
    listOf(Color(0xFF11998E), Color(0xFF38EF7D)),// 5
    listOf(Color(0xFFF953C6), Color(0xFFB91D73)),// 6
    listOf(Color(0xFFFF8008), Color(0xFFFFC837)),// 7
    listOf(Color(0xFF373B44), Color(0xFF4286F4)),// 8
    listOf(Color(0xFF00B4DB), Color(0xFF0083B0)),// 9
    listOf(Color(0xFF7F00FF), Color(0xFFE100FF)),// 10
    listOf(Color(0xFFD52B1E), Color(0xFF7A0C00)),// 11
)

fun gradientFor(index: Int, reverse: Boolean = false): Brush {
    val g = AvatarGradients[((index % AvatarGradients.size) + AvatarGradients.size) % AvatarGradients.size]
    val colors = if (reverse) listOf(g[1], g[0]) else g
    return Brush.linearGradient(colors)
}

/** Диагональный фирменный градиент триколора (логотип, кольца stories). */
val TricolorDiagonal: Brush = Brush.linearGradient(
    listOf(TricolorBlue, TricolorWhite, TricolorRed),
    start = androidx.compose.ui.geometry.Offset(0f, 0f),
    end = androidx.compose.ui.geometry.Offset(1000f, 1000f),
)

/** Вертикальный градиент как сам флаг России. */
val TricolorVertical: Brush = Brush.verticalGradient(
    listOf(TricolorWhite, TricolorBlue, TricolorRed),
)
