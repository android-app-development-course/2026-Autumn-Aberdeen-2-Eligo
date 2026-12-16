package com.eligo.android.ui

/**
 * 导航路由常量——集中管理避免字符串硬编码。
 * 参考 AGENT_BRIEF 第七节前端页面清单。
 */
object Routes {
    // 启动流
    const val LAUNCH = "launch"
    const val BRAND = "brand"
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"

    // 主 Tab（底部导航 4 个）
    const val PLAZA = "plaza"         // Tab 1: 活动广场
    const val DYNAMIC = "dynamic"     // Tab 0: 动态 / 推荐 feed
    const val CHAT = "chat"           // Tab 2: 会话列表
    const val MINE = "mine"           // Tab 3: 个人中心

    // 详情 & 子页面
    const val DETAIL = "detail/{activityId}"
    const val POST_CREATE = "post_create"
    const val CHAT_DETAIL = "chat_detail/{convId}"
    const val MAP = "map"
    const val FRIEND_DISCOVERY = "friend_discovery"
    const val PROFILE_EDIT = "profile_edit"
    const val MY_PARTICIPATIONS = "my_participations"
    const val MY_FAVORITES = "my_favorites"
    const val MY_FRIENDS = "my_friends"
    const val ACCOUNT_SETTINGS = "account_settings"

    // 帮助函数
    fun detail(activityId: Long) = "detail/$activityId"
    fun chatDetail(convId: Long) = "chat_detail/$convId"
}

/** 底部 Tab 定义 */
enum class BottomTab(val route: String, val label: String) {
    DYNAMIC(Routes.DYNAMIC, "动态"),
    PLAZA(Routes.PLAZA, "活动"),
    CHAT(Routes.CHAT, "聊天"),
    MINE(Routes.MINE, "我的")
}
