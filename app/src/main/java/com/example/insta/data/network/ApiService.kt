package com.example.insta.data.network

import com.example.insta.data.model.Comment
import com.example.insta.data.model.Message
import com.example.insta.data.model.NotificationItem
import com.example.insta.data.model.Post
import com.example.insta.data.model.Story
import com.example.insta.data.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** REST-эндпоинты бэкенда (PHP `api.php` на stanlyash.ru). */
interface ApiService {

    @GET("api.php?action=users")
    suspend fun users(): List<User>

    @GET("api.php?action=posts")
    suspend fun posts(): List<Post>

    @GET("api.php?action=stories")
    suspend fun stories(): List<Story>

    @GET("api.php?action=notifications")
    suspend fun notifications(): List<NotificationItem>

    @GET("api.php?action=comments")
    suspend fun comments(): List<Comment>

    @GET("api.php?action=messages")
    suspend fun messages(): List<Message>

    @POST("api.php?action=login")
    suspend fun login(@Body body: Map<String, String>): User

    @POST("api.php?action=signup")
    suspend fun signup(@Body body: Map<String, String>): User

    @POST("api.php?action=like")
    suspend fun like(@Body body: Map<String, String>): Map<String, Any>

    @POST("api.php?action=save")
    suspend fun save(@Body body: Map<String, String>): Map<String, Any>

    @POST("api.php?action=follow")
    suspend fun follow(@Body body: Map<String, String>): Map<String, Any>

    @POST("api.php?action=comment")
    suspend fun comment(@Body body: Map<String, String>): Map<String, Any>

    @POST("api.php?action=send_message")
    suspend fun sendMessage(@Body body: Map<String, String>): Map<String, Any>

    @POST("api.php?action=create_post")
    suspend fun createPost(@Body body: Map<String, String>): Map<String, Any>

    @POST("api.php?action=mark_read")
    suspend fun markRead(): Map<String, Any>
}
