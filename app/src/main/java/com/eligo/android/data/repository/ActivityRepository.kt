package com.eligo.android.data.repository

import com.eligo.android.data.NetworkClient
import com.eligo.android.data.api.ActivityApi
import com.eligo.android.data.model.ActivityItem
import com.eligo.android.data.model.ActivityPage
import com.eligo.android.data.model.CommentItem
import com.eligo.android.data.model.CommentRequest
import com.eligo.android.data.model.Page
import com.eligo.android.data.model.ParticipationItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ActivityRepository(
    private val api: ActivityApi = NetworkClient.create()
) {
    suspend fun list(limit: Int = 10, cursor: String? = null): ActivityPage =
        withContext(Dispatchers.IO) { api.getActivities(limit, cursor).execute().body()!!.unwrap() }

    suspend fun detail(id: Long): ActivityItem =
        withContext(Dispatchers.IO) { api.getActivityDetail(id).execute().body()!!.unwrap() }

    suspend fun nearby(lat: Double, lng: Double, radius: Double = 5.0): List<ActivityItem> =
        withContext(Dispatchers.IO) { api.getNearbyActivities(lat, lng, radius).execute().body()!!.unwrap() }

    suspend fun register(id: Long): Unit = withContext(Dispatchers.IO) {
        api.toggleRegistration(id, false).execute()
    }

    suspend fun cancelRegister(id: Long): Unit = withContext(Dispatchers.IO) {
        api.toggleRegistration(id, true).execute()
    }

    suspend fun favorite(id: Long): Unit = withContext(Dispatchers.IO) {
        api.favorite(id).execute()
    }

    suspend fun unfavorite(id: Long): Unit = withContext(Dispatchers.IO) {
        api.unfavorite(id).execute()
    }

    suspend fun myParticipations(): List<ParticipationItem> = withContext(Dispatchers.IO) {
        api.getMyParticipations().execute().body()!!.unwrap().items
    }

    suspend fun myFavorites(): List<ActivityItem> = withContext(Dispatchers.IO) {
        api.getMyFavorites().execute().body()!!.unwrap().items
    }

    suspend fun comments(activityId: Long): List<CommentItem> =
        withContext(Dispatchers.IO) { api.getComments(activityId).execute().body()!!.unwrap() }

    suspend fun postComment(activityId: Long, content: String): CommentItem =
        withContext(Dispatchers.IO) {
            api.postComment(activityId, CommentRequest(content)).execute().body()!!.unwrap()
        }
}
