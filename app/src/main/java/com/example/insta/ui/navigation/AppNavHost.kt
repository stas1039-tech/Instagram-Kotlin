package com.example.insta.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.insta.ui.screens.auth.AuthScreen
import com.example.insta.ui.screens.create.CreateScreen
import com.example.insta.ui.screens.direct.ChatScreen
import com.example.insta.ui.screens.direct.DirectScreen
import com.example.insta.ui.screens.explore.ExploreScreen
import com.example.insta.ui.screens.home.HomeScreen
import com.example.insta.ui.screens.notifications.NotificationsScreen
import com.example.insta.ui.screens.post.PostDetailScreen
import com.example.insta.ui.screens.profile.ProfileScreen
import com.example.insta.ui.screens.reels.ReelsScreen
import com.example.insta.ui.screens.settings.SettingsScreen
import com.example.insta.ui.screens.story.StoryViewerScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String,
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.AUTH) {
            AuthScreen(onLoggedIn = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.AUTH) { inclusive = true }
                }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(
                onOpenStory = { userId -> navController.navigate(Routes.story(userId)) },
                onOpenPost = { postId -> navController.navigate(Routes.post(postId)) },
                onOpenProfile = { userId -> navController.navigate(Routes.profileUser(userId)) },
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onOpenDirect = { navController.navigate(Routes.DIRECT) },
            )
        }
        composable(Routes.EXPLORE) {
            ExploreScreen(
                onOpenPost = { postId -> navController.navigate(Routes.post(postId)) },
                onOpenProfile = { userId -> navController.navigate(Routes.profileUser(userId)) },
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onOpenDirect = { navController.navigate(Routes.DIRECT) },
            )
        }
        composable(Routes.REELS) {
            ReelsScreen(onOpenProfile = { userId -> navController.navigate(Routes.profileUser(userId)) })
        }
        composable(Routes.CREATE) {
            CreateScreen(onDone = {
                navController.navigate(Routes.PROFILE) {
                    popUpTo(Routes.HOME) { inclusive = false }
                }
            })
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                userId = null,
                onOpenStory = { userId -> navController.navigate(Routes.story(userId)) },
                onOpenPost = { postId -> navController.navigate(Routes.post(postId)) },
                onOpenChat = { userId -> navController.navigate(Routes.chat(userId)) },
                onLogout = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(
            Routes.PROFILE_USER,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { entry ->
            val userId = entry.arguments?.getString("userId") ?: return@composable
            ProfileScreen(
                userId = userId,
                onOpenStory = { id -> navController.navigate(Routes.story(id)) },
                onOpenPost = { postId -> navController.navigate(Routes.post(postId)) },
                onOpenChat = { id -> navController.navigate(Routes.chat(id)) },
                onLogout = {},
                onOpenSettings = {},
            )
        }
        composable(
            Routes.STORY,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { entry ->
            val userId = entry.arguments?.getString("userId") ?: return@composable
            StoryViewerScreen(userId = userId, onBack = { navController.popBackStack() })
        }
        composable(
            Routes.POST,
            arguments = listOf(navArgument("postId") { type = NavType.StringType }),
        ) { entry ->
            val postId = entry.arguments?.getString("postId") ?: return@composable
            PostDetailScreen(
                postId = postId,
                onBack = { navController.popBackStack() },
                onOpenProfile = { userId -> navController.navigate(Routes.profileUser(userId)) },
            )
        }
        composable(Routes.DIRECT) {
            DirectScreen(
                onBack = { navController.popBackStack() },
                onOpenChat = { userId -> navController.navigate(Routes.chat(userId)) },
            )
        }
        composable(
            Routes.CHAT,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { entry ->
            val userId = entry.arguments?.getString("userId") ?: return@composable
            ChatScreen(userId = userId, onBack = { navController.popBackStack() })
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
    }
}
