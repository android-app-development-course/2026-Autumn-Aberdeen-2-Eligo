package com.eligo.android.data.api

import com.eligo.android.data.ApiResponse
import com.eligo.android.data.model.ActivityItem
import com.eligo.android.data.model.ActivityPage
import com.eligo.android.data.model.CommentItem
import com.eligo.android.data.model.CommentRequest
import com.eligo.android.data.model.Page
import com.eligo.android.data.model.ParticipationItem
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 活动相关 API —— 对应后端 ActivityController / ParticipationController /
 * ActivityFavoriteController / ActivityCommentController。
 */
interface ActivityApi {

    /** 活动列表（分页） */
    @GET("activities")
    fun getActivities(
        @Query("limit") limit: Int = 10,
        @Query("cursor") cursor: String? = null
    ): Call<ApiResponse<ActivityPage>>

    /** 活动详情 */
    @GET("activities/{activityId}")
    fun getActivityDetail(
        @Path("activityId") activityId: Long
    ): Call<ApiResponse<ActivityItem>>

    /** 附近活动（地图） */
    @GET("activities/map")
    fun getNearbyActivities(
        @Query("latitude") lat: Double,
        @Query("longitude") lng: Double,
        @Query("radius") radiusKm: Double = 5.0
    ): Call<ApiResponse<List<ActivityItem>>>

    /** 报名 / 取消报名 */
    @PUT("activities/{activityId}/registration")
    fun toggleRegistration(
        @Path("activityId") activityId: Long,
        @Query("cancel") cancel: Boolean = false
    ): Call<ApiResponse<Any>>

    /** 收藏活动 */
    @PUT("activities/{activityId}/favorite")
    fun favorite(@Path("activityId") activityId: Long): Call<ApiResponse<Any>>

    /** 取消收藏 */
    @DELETE("activities/{activityId}/favorite")
    fun unfavorite(@Path("activityId") activityId: Long): Call<ApiResponse<Any>>

    /** 我的报名 */
    @GET("users/me/participations")
    fun getMyParticipations(): Call<ApiResponse<Page<ParticipationItem>>>

    /** 我的收藏 */
    @GET("users/me/favorite-activities")
    fun getMyFavorites(): Call<ApiResponse<Page<ActivityItem>>>

    // ---------- 评论 ----------

    @GET("activities/{activityId}/comments")
    fun getComments(@Path("activityId") activityId: Long): Call<ApiResponse<List<CommentItem>>>

    @POST("activities/{activityId}/comments")
    fun postComment(
        @Path("activityId") activityId: Long,
        @Body body: CommentRequest
    ): Call<ApiResponse<CommentItem>>
}
