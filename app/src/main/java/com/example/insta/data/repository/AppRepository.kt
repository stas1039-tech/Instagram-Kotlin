package com.example.insta.data.repository

import com.example.insta.data.SeedData
import com.example.insta.data.model.Comment
import com.example.insta.data.model.Message
import com.example.insta.data.model.NotificationItem
import com.example.insta.data.model.NotificationType
import com.example.insta.data.model.Post
import com.example.insta.data.model.PostType
import com.example.insta.data.model.Story
import com.example.insta.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * Единый in-memory источник данных. На MVP работает офлайн на сид-данных;
 * позднее сюда подключается Room + сетевой бэкенд без изменения интерфейса.
 */
class AppRepository {

    private val _users = MutableStateFlow(SeedData.users)
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _posts = MutableStateFlow(SeedData.posts)
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    private val _stories = MutableStateFlow(SeedData.stories)
    val stories: StateFlow<List<Story>> = _stories.asStateFlow()

    private val _notifications = MutableStateFlow(SeedData.notifications)
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _comments = MutableStateFlow(SeedData.comments)
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _messages = MutableStateFlow(SeedData.messages)
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    fun userById(id: String?): User? = _users.value.firstOrNull { it.id == id }

    val currentUser: User?
        get() = userById(_currentUserId.value)

    // ----- Аутентификация -----
    fun login(userId: String) {
        _currentUserId.value = userId
    }

    fun signUp(username: String, displayName: String): User {
        val user = User(
            id = UUID.randomUUID().toString(),
            username = username,
            displayName = displayName,
            isSelf = true,
            gradientIndex = _users.value.size % 12,
        )
        _users.update { listOf(user) + it }
        _currentUserId.value = user.id
        return user
    }

    fun logout() {
        _currentUserId.value = null
    }

    // ----- Социальные действия -----
    fun toggleLike(postId: String) {
        _posts.update { list ->
            list.map {
                if (it.id == postId) {
                    it.copy(
                        isLiked = !it.isLiked,
                        likeCount = it.likeCount + if (it.isLiked) -1 else 1,
                    )
                } else it
            }
        }
    }

    fun toggleSave(postId: String) {
        _posts.update { list ->
            list.map { if (it.id == postId) it.copy(isSaved = !it.isSaved) else it }
        }
    }

    fun toggleFollow(userId: String) {
        _users.update { list ->
            list.map {
                if (it.id == userId) {
                    it.copy(
                        isFollowing = !it.isFollowing,
                        followersCount = it.followersCount + if (it.isFollowing) -1 else 1,
                    )
                } else it
            }
        }
    }

    fun addComment(postId: String, userId: String, text: String) {
        val comment = Comment(
            id = UUID.randomUUID().toString(),
            postId = postId,
            userId = userId,
            text = text,
        )
        _comments.update { it + comment }
        _posts.update { list ->
            list.map { if (it.id == postId) it.copy(commentCount = it.commentCount + 1) else it }
        }
    }

    fun sendMessage(threadUserId: String, text: String) {
        _messages.update {
            it + Message(
                id = UUID.randomUUID().toString(),
                threadUserId = threadUserId,
                fromMe = true,
                text = text,
            )
        }
    }

    fun markNotificationsRead() {
        _notifications.update { list -> list.map { it.copy(read = true) } }
    }

    fun createPost(caption: String, gradientIndex: Int, type: PostType, userId: String) {
        val post = Post(
            id = UUID.randomUUID().toString(),
            userId = userId,
            type = type,
            gradientIndex = gradientIndex,
            caption = caption,
        )
        _posts.update { listOf(post) + it }
        _users.update { list ->
            list.map { if (it.id == userId) it.copy(postsCount = it.postsCount + 1) else it }
        }
    }

    fun createStory(userId: String, gradientIndex: Int, caption: String?) {
        val story = Story(
            id = UUID.randomUUID().toString(),
            userId = userId,
            gradientIndex = gradientIndex,
            caption = caption,
        )
        _stories.update { listOf(story) + it }
    }

    fun messagesWith(userId: String): List<Message> =
        _messages.value.filter { it.threadUserId == userId }.sortedBy { it.createdAt }
}
