package com.eligo.android.data

/** Session 持有器：全局当前登录用户。dev 模式下后端自动 userId=1。 */
object SessionHolder {
    private const val DEFAULT_USER_ID = 1L

    @Volatile
    var userId: Long = DEFAULT_USER_ID
    @Volatile
    var displayName: String = ""
    @Volatile
    var avatarUrl: String? = null

    fun isLoggedIn(): Boolean = userId > 0

    /** 匿名登录（dev 模式）——后端自动注入 userId=1 */
    fun anonymousLogin() {
        userId = DEFAULT_USER_ID
        displayName = ""
        avatarUrl = null
    }

    fun reset() {
        userId = DEFAULT_USER_ID
        displayName = ""
        avatarUrl = null
    }
}
