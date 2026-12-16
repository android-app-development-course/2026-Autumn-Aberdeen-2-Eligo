package com.eligo.android.data.repository

import com.eligo.android.data.NetworkClient
import com.eligo.android.data.api.PostApi
import com.eligo.android.data.api.FileApi
import com.eligo.android.data.model.CreatePostRequest
import com.eligo.android.data.model.FileRef
import com.eligo.android.data.model.PostItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class PostRepository(
    private val postApi: PostApi = NetworkClient.create(),
    private val fileApi: FileApi = NetworkClient.create()
) {
    suspend fun recommendedFeed(): List<PostItem> = withContext(Dispatchers.IO) {
        postApi.getRecommendedFeed().execute().body()!!.unwrap().items
    }
    suspend fun followingFeed(): List<PostItem> = withContext(Dispatchers.IO) {
        postApi.getFollowingFeed().execute().body()!!.unwrap().items
    }
    suspend fun createPost(title: String, content: String, activityId: Long? = null): PostItem =
        withContext(Dispatchers.IO) {
            postApi.createPost(CreatePostRequest(title, content, activityId)).execute().body()!!.unwrap()
        }
    suspend fun like(postId: Long): Unit = withContext(Dispatchers.IO) { postApi.like(postId).execute() }
    suspend fun unlike(postId: Long): Unit = withContext(Dispatchers.IO) { postApi.unlike(postId).execute() }

    suspend fun uploadImage(file: File, purpose: String = "POST"): FileRef = withContext(Dispatchers.IO) {
        val reqFile = file.asRequestBody("image/*".toMediaType())
        val part = MultipartBody.Part.createFormData("file", file.name, reqFile)
        fileApi.uploadImage(part, purpose.toRequestBody("text/plain".toMediaType())).execute().body()!!.unwrap()
    }
    suspend fun uploadVoice(file: File, durationSeconds: Int): FileRef = withContext(Dispatchers.IO) {
        val reqFile = file.asRequestBody("audio/*".toMediaType())
        val part = MultipartBody.Part.createFormData("file", file.name, reqFile)
        fileApi.uploadVoice(part, "VOICE".toRequestBody("text/plain".toMediaType())).execute().body()!!.unwrap()
    }
}
