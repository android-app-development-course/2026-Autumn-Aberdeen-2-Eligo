package com.eligo.android.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.eligo.android.ui.components.BottomNavBar
import com.eligo.android.ui.theme.EligoTheme
import com.eligo.android.ui.screens.brand.BrandScreen
import com.eligo.android.ui.screens.chat.ChatListScreen
import com.eligo.android.ui.screens.chatdetail.ChatDetailScreen
import com.eligo.android.ui.screens.detail.DetailScreen
import com.eligo.android.ui.screens.dynamic.DynamicScreen
import com.eligo.android.ui.screens.launch.LaunchScreen
import com.eligo.android.ui.screens.mine.MineScreen
import com.eligo.android.ui.screens.onboarding.OnboardingScreen
import com.eligo.android.ui.screens.plaza.PlazaScreen
import com.eligo.android.ui.screens.postcreate.PostCreateScreen
import com.eligo.android.ui.screens.accountsettings.AccountSettingsScreen
import com.eligo.android.ui.screens.profileedit.ProfileEditScreen
import com.eligo.android.ui.screens.myparticipations.MyParticipationsScreen
import com.eligo.android.ui.screens.myfavorites.MyFavoritesScreen
import com.eligo.android.ui.screens.myfriends.MyFriendsScreen
import com.eligo.android.ui.screens.frienddiscovery.FriendDiscoveryScreen
import com.eligo.android.ui.screens.map.MapScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EligoTheme {
                AppRoot()
            }
        }
    }
}

/**
 * 应用根导航。
 * 启动流：Launch → Brand → Onboarding → 主 Scaffold
 * 主 Scaffold 里：底部 Nav + 子页面导航
 */
@Composable
fun AppRoot() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LAUNCH) {

        // -------- 启动流 --------
        composable(Routes.LAUNCH) {
            LaunchScreen(onNext = {
                navController.navigate(Routes.BRAND) { popUpTo(0) }
            })
        }
        composable(Routes.BRAND) {
            BrandScreen(onNext = {
                navController.navigate(Routes.ONBOARDING) { popUpTo(0) }
            })
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onLoggedIn = {
                navController.navigate(Routes.MAIN) { popUpTo(0) }
            })
        }

        // -------- 主框架 --------
        composable(Routes.MAIN) {
            MainScaffold(onSubNavigate = { route -> navController.navigate(route) })
        }

        // -------- 详情 & 子页面（全用独立 composable，不带底部栏） --------
        composable(Routes.DETAIL) { backStack ->
            val id = backStack.arguments?.getString("activityId")?.toLongOrNull() ?: 0L
            DetailScreen(activityId = id, onBack = { navController.popBackStack() })
        }
        composable(Routes.POST_CREATE) {
            PostCreateScreen(
                onBack = { navController.popBackStack() },
                onPosted = { navController.popBackStack() }
            )
        }
        composable(Routes.CHAT_DETAIL) { backStack ->
            val convId = backStack.arguments?.getString("convId")?.toLongOrNull() ?: 0L
            ChatDetailScreen(convId = convId, onBack = { navController.popBackStack() })
        }
        composable(Routes.MAP) { MapScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.FRIEND_DISCOVERY) { FriendDiscoveryScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.PROFILE_EDIT) { ProfileEditScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.MY_PARTICIPATIONS) { MyParticipationsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.MY_FAVORITES) { MyFavoritesScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.MY_FRIENDS) { MyFriendsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.ACCOUNT_SETTINGS) {
            AccountSettingsScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Routes.ONBOARDING) { popUpTo(0) }
                }
            )
        }
    }
}

/** 主 Scaffold：底部 4 Tab + 主内容 */
@Composable
fun MainScaffold(
    onSubNavigate: (String) -> Unit
) {
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomNavBar(navController = navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DYNAMIC,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.DYNAMIC) {
                DynamicScreen(
                    padding = innerPadding,
                    onCreatePost = { onSubNavigate(Routes.POST_CREATE) }
                )
            }
            composable(Routes.PLAZA) {
                PlazaScreen(
                    padding = innerPadding,
                    onOpenDetail = { id -> onSubNavigate(Routes.detail(id)) },
                    onOpenMap = { onSubNavigate(Routes.MAP) }
                )
            }
            composable(Routes.CHAT) {
                ChatListScreen(
                    padding = innerPadding,
                    onOpenConversation = { convId -> onSubNavigate(Routes.chatDetail(convId)) }
                )
            }
            composable(Routes.MINE) {
                MineScreen(
                    padding = innerPadding,
                    onOpenProfileEdit = { onSubNavigate(Routes.PROFILE_EDIT) },
                    onOpenParticipations = { onSubNavigate(Routes.MY_PARTICIPATIONS) },
                    onOpenFavorites = { onSubNavigate(Routes.MY_FAVORITES) },
                    onOpenFriends = { onSubNavigate(Routes.MY_FRIENDS) },
                    onOpenFriendDiscovery = { onSubNavigate(Routes.FRIEND_DISCOVERY) },
                    onOpenSettings = { onSubNavigate(Routes.ACCOUNT_SETTINGS) }
                )
            }
        }
    }
}
