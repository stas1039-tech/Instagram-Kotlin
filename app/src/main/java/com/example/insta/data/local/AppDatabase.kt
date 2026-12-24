package com.example.insta.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.insta.data.model.Comment
import com.example.insta.data.model.Message
import com.example.insta.data.model.NotificationItem
import com.example.insta.data.model.Post
import com.example.insta.data.model.Story
import com.example.insta.data.model.User

@Database(
    entities = [
        User::class,
        Post::class,
        Story::class,
        Comment::class,
        Message::class,
        NotificationItem::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun postDao(): PostDao
    abstract fun storyDao(): StoryDao
    abstract fun commentDao(): CommentDao
    abstract fun messageDao(): MessageDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "instagram.db",
                ).build().also { INSTANCE = it }
            }
    }
}
