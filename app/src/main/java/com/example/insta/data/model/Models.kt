package com.example.insta.data.model

enum class PostType { POST, REEL }

enum class NotificationType { LIKE, COMMENT, FOLLOW }

data class User(
    val id: String,
    val username: String,
    val displayName: String,
    val bio: String = "",
    val gradientIndex: Int = 0,
    val isVerified: Boolean = false,
    val isFollowing: Boolean = false,
    val isSelf: Boolean = false,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val postsCount: Int = 0,
)

data class Post(
    val id: String,
    val userId: String,
    val type: PostType = PostType.POST,
    val gradientIndex: Int = 0,
    val caption: String = "",
    val location: String? = null,
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
)

data class Story(
    val id: String,
    val userId: String,
    val gradientIndex: Int = 0,
    val caption: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

data class Comment(
    val id: String,
    val postId: String,
    val userId: String,
    val text: String,
    val likeCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

data class Message(
    val id: String,
    val threadUserId: String,
    val fromMe: Boolean,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class NotificationItem(
    val id: String,
    val type: NotificationType,
    val actorUserId: String,
    val postId: String? = null,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val read: Boolean = false,
)
