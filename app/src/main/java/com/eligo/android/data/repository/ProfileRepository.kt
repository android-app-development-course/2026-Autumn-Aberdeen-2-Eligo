package com.eligo.android.data.repository

import com.eligo.android.data.NetworkClient
import com.eligo.android.data.SessionHolder
import com.eligo.android.data.api.ProfileApi
import com.eligo.android.data.model.FriendUser
import com.eligo.android.data.model.UpdateProfileRequest
import com.eligo.android.data.model.UserInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ProfileRepository(private val api: ProfileApi = NetworkClient.create()) {
    suspend fun me(): UserInfo = withContext(Dispatchers.IO) {
        api.getMyProfile().execute().body()!!.unwrap().also {
            SessionHolder.displayName = it.displayName; SessionHolder.avatarUrl = it.avatar?.url
        }
    }
    suspend fun update(nickname: String? = null, bio: String? = null): UserInfo =
        withContext(Dispatchers.IO) {
            api.updateProfile(UpdateProfileRequest(nickname = nickname, bio = bio)).execute().body()!!.unwrap()
        }
    suspend fun updateAvatar(file: File): UserInfo = withContext(Dispatchers.IO) {
        val part = MultipartBody.Part.createFormData("file", file.name, file.asRequestBody("image/*".toMediaType()))
        api.updateAvatar(part).execute().body()!!.unwrap()
    }
    suspend fun friends(): List<FriendUser> = withContext(Dispatchers.IO) { api.getFriends().execute().body()!!.unwrap() }
    suspend fun following(): List<FriendUser> = withContext(Dispatchers.IO) { api.getMyFollowing().execute().body()!!.unwrap() }
    suspend fun followers(): List<FriendUser> = withContext(Dispatchers.IO) { api.getMyFollowers().execute().body()!!.unwrap() }
    suspend fun follow(userId: Long): Unit = withContext(Dispatchers.IO) { api.followUser(userId).execute() }
    suspend fun unfollow(userId: Long): Unit = withContext(Dispatchers.IO) { api.unfollowUser(userId).execute() }
    suspend fun requestFriend(targetId: Long): Unit = withContext(Dispatchers.IO) { api.requestFriend(targetId).execute() }
    suspend fun logout(): Unit = withContext(Dispatchers.IO) { api.logout().execute(); SessionHolder.reset() }
    suspend fun deactivate(): Unit = withContext(Dispatchers.IO) { api.deactivate().execute(); SessionHolder.reset() }
    suspend fun exportData(): Unit = withContext(Dispatchers.IO) { api.exportData().execute() }
}
