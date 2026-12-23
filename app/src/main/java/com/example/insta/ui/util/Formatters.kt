package com.example.insta.ui.util

import java.util.Locale

fun timeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / 60_000
    return when {
        minutes < 1 -> "сейчас"
        minutes < 60 -> "${minutes} мин"
        minutes < 24 * 60 -> "${minutes / 60} ч"
        minutes < 24 * 60 * 7 -> "${minutes / (24 * 60)} д"
        else -> "${minutes / (24 * 60 * 7)} нед"
    }
}

fun formatCount(n: Int): String = when {
    n >= 1_000_000 -> String.format(Locale.US, "%.1f млн", n / 1_000_000.0).replace('.', ',')
    n >= 1_000 -> String.format(Locale.US, "%.1f тыс", n / 1_000.0).replace('.', ',')
    else -> n.toString()
}
