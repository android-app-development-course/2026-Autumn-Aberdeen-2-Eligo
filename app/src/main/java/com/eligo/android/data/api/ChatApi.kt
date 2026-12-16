package com.eligo.android.data.api

import com.eligo.android.data.ApiResponse
import com.eligo.android.data.model.ChatConversation
import com.eligo.android.data.model.ChatMessage
import com.eligo.android.data.model.ChatMessagePage
import com.eligo.android.data.model.SendMessageRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** 聊天 API —— 对应后端 ChatController */
interface ChatApi {

    /** 会话列表 */
    @GET("chat/conversations")
    fun getConversations(): Call<ApiResponse<List<ChatConversation>>>

    /** 会话消息 */
    @GET("chat/conversations/{convId}/messages")
    fun getMessages(
        @Path("convId") convId: Long,
        @Query("cursor") cursor: String? = null,
        @Query("limit") limit: Int = 50
    ): Call<ApiResponse<ChatMessagePage>>

    /** 发送消息 */
    @POST("chat/conversations/{convId}/messages")
    fun sendMessage(
        @Path("convId") convId: Long,
        @Body body: SendMessageRequest
    ): Call<ApiResponse<ChatMessage>>
}
