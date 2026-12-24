package com.example.insta.data.local

import androidx.room.TypeConverter
import com.example.insta.data.model.NotificationType
import com.example.insta.data.model.PostType

class Converters {

    @TypeConverter
    fun postTypeToString(value: PostType): String = value.name

    @TypeConverter
    fun stringToPostType(value: String): PostType = PostType.valueOf(value)

    @TypeConverter
    fun notificationTypeToString(value: NotificationType): String = value.name

    @TypeConverter
    fun stringToNotificationType(value: String): NotificationType = NotificationType.valueOf(value)
}
