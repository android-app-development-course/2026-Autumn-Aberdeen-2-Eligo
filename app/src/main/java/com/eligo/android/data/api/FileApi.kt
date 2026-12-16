package com.eligo.android.data.api

import com.eligo.android.data.ApiResponse
import com.eligo.android.data.model.FileRef
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * 文件上传 API —— 对应后端 FileController
 * 后端支持 purpose: AVATAR / ACTIVITY / POST / VOICE
 * VOICE 支持 mp3/wav/m4a/aac/ogg/webm/mp4/amr/silk
 */
interface FileApi {

    @Multipart
    @POST("files/images")
    fun uploadImage(
        @Part file: MultipartBody.Part,
        @Part("purpose") purpose: RequestBody
    ): Call<ApiResponse<FileRef>>

    @Multipart
    @POST("files/images")
    fun uploadVoice(
        @Part file: MultipartBody.Part,
        @Part("purpose") purpose: RequestBody
    ): Call<ApiResponse<FileRef>>
}
