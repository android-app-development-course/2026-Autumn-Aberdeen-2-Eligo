package com.eligo.android.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.eligo.android.ui.BottomTab

/** 底部导航栏 —— 4 个 Tab：动态 / 活动 / 聊天 / 我的 */
@Composable
fun BottomNavBar(navController: NavController) {
    val tabs = listOf(
        BottomTab.DYNAMIC,
        BottomTab.PLAZA,
        BottomTab.CHAT,
        BottomTab.MINE
    )
    val icons = listOf(
        Icons.Filled.DynamicFeed,
        Icons.Filled.EventAvailable,
        Icons.Filled.ChatBubble,
        Icons.Filled.Person
    )

    NavigationBar {
        tabs.forEachIndexed { index, tab ->
            NavigationBarItem(
                selected = navController.currentBackStackEntry?.destination?.route == tab.route,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icons[index], contentDescription = tab.label) },
                label = { Text(tab.label) }
            )
        }
    }
}
