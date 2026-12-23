package com.example.insta.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.insta.data.AppContainer

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer не предоставлен")
}
