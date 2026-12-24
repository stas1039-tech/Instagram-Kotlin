package com.example.insta.data.repository

import com.example.insta.data.model.Comment
import com.example.insta.data.model.Message
import com.example.insta.data.model.NotificationItem
import com.example.insta.data.model.Post
import com.example.insta.data.model.PostType
import com.example.insta.data.model.Story
import com.example.insta.data.model.User
import com.example.insta.data.network.ApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Единая точка доступа к данным поверх REST-бэкенда (stanlyash.ru).
 * Чтение — реактивные StateFlow, наполняемые с сервера; запись — через
 * внутренний scope (Dispatcher.IO), поэтому сигнатуры методов синхронны для UI.
 */
class AppRepository(private val api: ApiService) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _stories = MutableStateFlow<List<Story>>(emptyList())
    val stories: StateFlow<List<Story>> = _stories.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    /** Загружает все данные с сервера. */
    fun refresh() {
        scope.launch {
            runCatching { api.users() }.onSuccess { _users.value = it }
            runCatching { api.posts() }.onSuccess { _posts.value = it }
            runCatching { api.stories() }.onSuccess { _stories.value = it }
            runCatching { api.notifications() }.onSuccess { _notifications.value = it }
            runCatching { api.comments() }.onSuccess { _comments.value = it }
            runCatching { api.messages() }.onSuccess { _messages.value = it }
        }
    }

    private fun refreshUsers() {
        scope.launch { runCatching { api.users() }.onSuccess { _users.value = it } }
    }

    private fun refreshPosts() {
        scope.launch { runCatching { api.posts() }.onSuccess { _posts.value = it } }
    }

    private fun refreshNotifications() {
        scope.launch { runCatching { api.notifications() }.onSuccess { _notifications.value = it } }
    }

    private fun refreshComments() {
        scope.launch { runCatching { api.comments() }.onSuccess { _comments.value = it } }
    }

    private fun refreshMessages() {
        scope.launch { runCatching { api.messages() }.onSuccess { _messages.value = it } }
    }

    // ----- Аутентификация -----
    fun login(userId: String) {
        _currentUserId.value = userId
    }

    fun logout() {
        _currentUserId.value = null
    }

    fun signUp(username: String, displayName: String) {
        scope.launch {
            val u = runCatching {
                api.signup(mapOf("username" to username, "display_name" to displayName))
            }.getOrNull()
            if (u != null) {
                _currentUserId.value = u.id
                refreshUsers()
            }
        }
    }

    // ----- Социальные действия (fire-and-forget) -----
    fun toggleLike(postId: String) {
        scope.launch {
            runCatching { api.like(mapOf("post_id" to postId)) }
            refreshPosts()
        }
    }

    fun toggleSave(postId: String) {
        scope.launch {
            runCatching { api.save(mapOf("post_id" to postId)) }
            refreshPosts()
        }
    }

    fun toggleFollow(userId: String) {
        scope.launch {
            runCatching { api.follow(mapOf("user_id" to userId)) }
            refreshUsers()
        }
    }

    fun addComment(postId: String, userId: String, text: String) {
        scope.launch {
            runCatching {
                api.comment(mapOf("post_id" to postId, "user_id" to userId, "text" to text))
            }
            refreshComments()
            refreshPosts()
        }
    }

    fun sendMessage(threadUserId: String, text: String) {
        scope.launch {
            runCatching { api.sendMessage(mapOf("thread_user_id" to threadUserId, "text" to text)) }
            refreshMessages()
        }
    }

    fun markNotificationsRead() {
        scope.launch {
            runCatching { api.markRead() }
            refreshNotifications()
        }
    }

    fun createPost(caption: String, gradientIndex: Int, type: PostType, userId: String) {
        scope.launch {
            runCatching {
                api.createPost(
                    mapOf(
                        "user_id" to userId,
                        "caption" to caption,
                        "gradient_index" to gradientIndex.toString(),
                        "type" to type.name,
                    )
                )
            }
            refreshPosts()
            refreshUsers()
        }
    }
}
