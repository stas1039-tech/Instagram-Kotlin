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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "insta_prefs")

class AppContainer(private val context: Context) {

    val repository = AppRepository(ApiClient.api)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Инициализация: восстановление сессии + первичная загрузка данных. */
    suspend fun init() {
        restoreSession()
        repository.refresh()
    }

    private suspend fun restoreSession() {
        val id = context.dataStore.data.map { it[SESSION_KEY] }.first()
        if (!id.isNullOrEmpty()) repository.login(id)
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
    }
}
