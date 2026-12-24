package com.example.insta.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PostType { POST, REEL }

enum class NotificationType { LIKE, COMMENT, FOLLOW }

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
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

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey val id: String,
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

@Entity(tableName = "stories")
data class Story(
    @PrimaryKey val id: String,
    val userId: String,
    val gradientIndex: Int = 0,
    val caption: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey val id: String,
    val postId: String,
    val userId: String,
    val text: String,
    val likeCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey val id: String,
    val threadUserId: String,
    val fromMe: Boolean,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey val id: String,
    val type: NotificationType,
    val actorUserId: String,
    val postId: String? = null,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
)
