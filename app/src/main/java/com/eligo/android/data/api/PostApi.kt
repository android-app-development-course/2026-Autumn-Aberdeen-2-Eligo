package com.eligo.android.data.api

import com.eligo.android.data.ApiResponse
import com.eligo.android.data.model.CreatePostRequest
import com.eligo.android.data.model.Page
import com.eligo.android.data.model.PostItem
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** 帖子 / 动态 API —— 对应后端 PostController / FeedController */
interface PostApi {

    /** 推荐 feed */
    @GET("feed/recommended")
    fun getRecommendedFeed(): Call<ApiResponse<Page<PostItem>>>

    /** 关注 feed */
    @GET("feed/following")
    fun getFollowingFeed(): Call<ApiResponse<Page<PostItem>>>

    /** 发帖 */
    @POST("users/me/posts")
    fun createPost(@Body body: CreatePostRequest): Call<ApiResponse<PostItem>>

    /** 点赞 */
    @POST("posts/{postId}/like")
    fun like(@Path("postId") postId: Long): Call<ApiResponse<Any>>

    /** 取消点赞 */
    @DELETE("posts/{postId}/like")
    fun unlike(@Path("postId") postId: Long): Call<ApiResponse<Any>>
}
