package com.example.insta.ui.navigation

object Routes {
    const val AUTH = "auth"
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val REELS = "reels"
    const val CREATE = "create"
    const val PROFILE = "profile"
    const val STORY = "story/{userId}"
    const val POST = "post/{postId}"
    const val COMMENTS = "comments/{postId}"
    const val DIRECT = "direct"
    const val CHAT = "chat/{userId}"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE_USER = "user/{userId}"
    const val SETTINGS = "settings"

    fun story(userId: String) = "story/$userId"
    fun post(postId: String) = "post/$postId"
    fun comments(postId: String) = "comments/$postId"
    fun chat(userId: String) = "chat/$userId"
    fun profileUser(userId: String) = "user/$userId"

    val mainTabs = setOf(HOME, EXPLORE, REELS, CREATE, PROFILE)
}
