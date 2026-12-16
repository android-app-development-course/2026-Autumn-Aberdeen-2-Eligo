package com.eligo.android.data.repository

import com.eligo.android.data.NetworkClient
import com.eligo.android.data.api.ChatApi
import com.eligo.android.data.model.ChatConversation
import com.eligo.android.data.model.ChatMessage
import com.eligo.android.data.model.ChatMessagePage
import com.eligo.android.data.model.SendMessageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChatRepository(private val api: ChatApi = NetworkClient.create()) {

    suspend fun conversations(): List<ChatConversation> = withContext(Dispatchers.IO) {
        api.getConversations().execute().body()!!.unwrap()
    }

    suspend fun messages(convId: Long, cursor: String? = null, limit: Int = 50): ChatMessagePage =
        withContext(Dispatchers.IO) {
            api.getMessages(convId, cursor, limit).execute().body()!!.unwrap()
        }

    suspend fun sendText(convId: Long, content: String): ChatMessage =
        withContext(Dispatchers.IO) {
            api.sendMessage(convId, SendMessageRequest(content = content, messageType = 1))
                .execute().body()!!.unwrap()
        }

    suspend fun sendVoice(convId: Long, fileId: Long, duration: Int): ChatMessage =
        withContext(Dispatchers.IO) {
            api.sendMessage(
                convId, SendMessageRequest(
                    messageType = 3,
                    voiceFileId = fileId,
                    voiceDurationSeconds = duration
                )
            ).execute().body()!!.unwrap()
        }
}
