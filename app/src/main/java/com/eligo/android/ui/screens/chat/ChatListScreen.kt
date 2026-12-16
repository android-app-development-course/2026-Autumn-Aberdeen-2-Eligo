package com.eligo.android.ui.screens.chat

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eligo.android.data.repository.ChatRepository
import com.eligo.android.data.model.ChatConversation
import com.eligo.android.ui.theme.Background
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.TextHint
import com.eligo.android.ui.theme.TextPrimary

/**
 * 会话列表——Tab 2。
 * Brief B.5 提到 peerName 显示 "用户{userId}" —— ChatConversation.displayPeerName 已做兜底。
 */
@Composable
fun ChatListScreen(
    padding: PaddingValues,
    onOpenConversation: (Long) -> Unit
) {
    val ctx = LocalContext.current
    val repo = remember { ChatRepository() }
    var convs by remember { mutableStateOf<List<ChatConversation>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        try { convs = repo.conversations() }
        catch (e: Exception) { Toast.makeText(ctx, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show() }
        loading = false
    }

    Box(Modifier.fillMaxSize().padding(padding).background(Background)) {
        Column {
            Text("聊天", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary,
                modifier = Modifier.padding(16.dp))

            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else if (convs.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无会话", color = TextHint, fontSize = 16.sp)
                }
            } else {
                LazyColumn {
                    items(convs, key = { it.conversationId }) { conv ->
                        ConversationRow(conv, onClick = { onOpenConversation(conv.conversationId) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(conv: ChatConversation, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 头像
        Box(
            modifier = Modifier.size(52.dp)
                .background(Primary.copy(alpha = 0.2f), RoundedCornerShape(26.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                conv.displayPeerName.take(1),
                color = Primary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(conv.displayPeerName, fontWeight = FontWeight.Medium, color = TextPrimary, fontSize = 16.sp)
            Text(
                conv.lastMessage ?: "开始聊天吧",
                fontSize = 14.sp,
                color = TextHint,
                maxLines = 1
            )
        }
        conv.lastMessageAt?.let {
            Text(it.replace("T", " ").take(16), fontSize = 12.sp, color = TextHint)
        }
    }
}
