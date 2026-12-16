package com.eligo.android.data.api

import com.eligo.android.data.ApiResponse
import com.eligo.android.data.model.FriendUser
import com.eligo.android.data.model.UpdateProfileRequest
import com.eligo.android.data.model.UserInfo
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import okhttp3.MultipartBody

/** 个人资料 / 账号 API */
interface ProfileApi {

    @GET("users/me/profile")
    fun getMyProfile(): Call<ApiResponse<UserInfo>>

    @PUT("users/me/profile")
    fun updateProfile(@Body body: UpdateProfileRequest): Call<ApiResponse<UserInfo>>

    @Multipart
    @PUT("users/me/avatar")
    fun updateAvatar(@Part file: MultipartBody.Part): Call<ApiResponse<UserInfo>>

    /** 好友列表 */
    @GET("users/me/friends")
    fun getFriends(): Call<ApiResponse<List<FriendUser>>>

    /** 我关注的人 */
    @GET("users/me/following")
    fun getMyFollowing(): Call<ApiResponse<List<FriendUser>>>

    /** 我的粉丝 */
    @GET("users/me/followers")
    fun getMyFollowers(): Call<ApiResponse<List<FriendUser>>>

    /** 关注某人 */
    @PUT("follows/users/{userId}")
    fun followUser(@Path("userId") userId: Long): Call<ApiResponse<Any>>

    /** 取消关注 */
    @DELETE("follows/users/{userId}")
    fun unfollowUser(@Path("userId") userId: Long): Call<ApiResponse<Any>>

    /** 发起好友请求 */
    @POST("friends/{targetId}/request")
    fun requestFriend(@Path("targetId") targetId: Long): Call<ApiResponse<Any>>

    /** 退出登录 */
    @POST("auth/logout")
    fun logout(): Call<ApiResponse<Any>>

    /** 注销账号 */
    @POST("account/deactivation")
    fun deactivate(): Call<ApiResponse<Any>>

    /** 数据导出 */
    @POST("account/data-exports")
    fun exportData(): Call<ApiResponse<Any>>
}
