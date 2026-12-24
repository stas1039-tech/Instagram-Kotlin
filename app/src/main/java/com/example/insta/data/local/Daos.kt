package com.example.insta.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.insta.data.model.Comment
import com.example.insta.data.model.Message
import com.example.insta.data.model.NotificationItem
import com.example.insta.data.model.Post
import com.example.insta.data.model.Story
import com.example.insta.data.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun all(): Flow<List<User>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<User>)

    @Query(
        "UPDATE users SET " +
            "isFollowing = CASE WHEN isFollowing = 0 THEN 1 ELSE 0 END, " +
            "followersCount = followersCount + CASE WHEN isFollowing = 0 THEN 1 ELSE -1 END " +
            "WHERE id = :id"
    )
    suspend fun toggleFollow(id: String)

    @Query("UPDATE users SET postsCount = postsCount + 1 WHERE id = :id")
    suspend fun incrementPostsCount(id: String)
}

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    fun allOrdered(): Flow<List<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: Post)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<Post>)

    @Query(
        "UPDATE posts SET " +
            "isLiked = CASE WHEN isLiked = 0 THEN 1 ELSE 0 END, " +
            "likeCount = likeCount + CASE WHEN isLiked = 0 THEN 1 ELSE -1 END " +
            "WHERE id = :id"
    )
    suspend fun toggleLike(id: String)

    @Query("UPDATE posts SET isSaved = CASE WHEN isSaved = 0 THEN 1 ELSE 0 END WHERE id = :id")
    suspend fun toggleSave(id: String)

    @Query("UPDATE posts SET commentCount = commentCount + 1 WHERE id = :id")
    suspend fun incrementCommentCount(id: String)
}

@Dao
interface StoryDao {
    @Query("SELECT * FROM stories")
    fun all(): Flow<List<Story>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stories: List<Story>)
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments ORDER BY createdAt DESC")
    fun all(): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(comment: Comment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(comments: List<Comment>)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages")
    fun all(): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: Message)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<Message>)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun allOrdered(): Flow<List<NotificationItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<NotificationItem>)

    @Query("UPDATE notifications SET isRead = 1 WHERE isRead = 0")
    suspend fun markAllRead()
}
