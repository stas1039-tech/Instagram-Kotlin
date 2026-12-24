package com.example.insta.data.repository

import com.example.insta.data.local.AppDatabase
import com.example.insta.data.model.Comment
import com.example.insta.data.model.Message
import com.example.insta.data.model.NotificationItem
import com.example.insta.data.model.Post
import com.example.insta.data.model.PostType
import com.example.insta.data.model.Story
import com.example.insta.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Единая точка доступа к данным поверх SQLite (Room).
 * Чтение — реактивные Flow из БД; запись — через внутренний scope (Dispatcher.IO),
 * поэтому сигнатуры методов остаются синхронными для UI.
 */
class AppRepository(private val db: AppDatabase) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val users: Flow<List<User>> = db.userDao().all()
    val posts: Flow<List<Post>> = db.postDao().allOrdered()
    val stories: Flow<List<Story>> = db.storyDao().all()
    val notifications: Flow<List<NotificationItem>> = db.notificationDao().allOrdered()
    val comments: Flow<List<Comment>> = db.commentDao().all()
    val messages: Flow<List<Message>> = db.messageDao().all()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    // ----- Аутентификация -----
    fun login(userId: String) {
        _currentUserId.value = userId
    }

    fun logout() {
        _currentUserId.value = null
    }

    fun signUp(username: String, displayName: String): User {
        val user = User(
            id = UUID.randomUUID().toString(),
            username = username,
            displayName = displayName,
            isSelf = true,
            gradientIndex = (System.currentTimeMillis() % 12).toInt(),
        )
        _currentUserId.value = user.id
        scope.launch { db.userDao().insert(user) }
        return user
    }

    // ----- Социальные действия (fire-and-forget) -----
    fun toggleLike(postId: String) {
        scope.launch { db.postDao().toggleLike(postId) }
    }

    fun toggleSave(postId: String) {
        scope.launch { db.postDao().toggleSave(postId) }
    }

    fun toggleFollow(userId: String) {
        scope.launch { db.userDao().toggleFollow(userId) }
    }

    fun addComment(postId: String, userId: String, text: String) {
        scope.launch {
            db.commentDao().insert(
                Comment(
                    id = UUID.randomUUID().toString(),
                    postId = postId,
                    userId = userId,
                    text = text,
                )
            )
            db.postDao().incrementCommentCount(postId)
        }
    }

    fun sendMessage(threadUserId: String, text: String) {
        scope.launch {
            db.messageDao().insert(
                Message(
                    id = UUID.randomUUID().toString(),
                    threadUserId = threadUserId,
                    fromMe = true,
                    text = text,
                )
            )
        }
    }

    fun markNotificationsRead() {
        scope.launch { db.notificationDao().markAllRead() }
    }

    fun createPost(caption: String, gradientIndex: Int, type: PostType, userId: String) {
        scope.launch {
            db.postDao().insert(
                Post(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    type = type,
                    gradientIndex = gradientIndex,
                    caption = caption,
                )
            )
            db.userDao().incrementPostsCount(userId)
        }
    }
}
