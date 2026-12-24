package com.example.insta.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.insta.data.network.ApiClient
import com.example.insta.data.repository.AppRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "insta_prefs")

class AppContainer(private val context: Context) {

    val repository = AppRepository(ApiClient.api)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    /** Инициализация: восстановление сессии + первичная загрузка данных. */
    suspend fun init() {
        restoreSession()
        restoreTheme()
        repository.refresh()
    }

    private suspend fun restoreSession() {
        val id = context.dataStore.data.map { it[SESSION_KEY] }.first()
        if (!id.isNullOrEmpty()) repository.login(id)
    }

    private suspend fun restoreTheme() {
        val name = context.dataStore.data.map { it[THEME_KEY] }.first()
        _themeMode.value = ThemeMode.entries.firstOrNull { it.name == name } ?: ThemeMode.SYSTEM
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        scope.launch {
            context.dataStore.edit { it[THEME_KEY] = mode.name }
        }
    }

    fun login(userId: String) {
        repository.login(userId)
        scope.launch {
            context.dataStore.edit { it[SESSION_KEY] = userId }
        }
    }

    fun logout() {
        repository.logout()
        scope.launch {
            context.dataStore.edit { it.remove(SESSION_KEY) }
        }
    }

    companion object {
        private val SESSION_KEY = stringPreferencesKey("session_user_id")
        private val THEME_KEY = stringPreferencesKey("theme_mode")
    }
}
