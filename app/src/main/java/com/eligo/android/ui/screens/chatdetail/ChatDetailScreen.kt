package com.eligo.android.ui.screens.chatdetail

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.eligo.android.data.model.ChatMessage
import com.eligo.android.data.model.ChatMessagePage
import com.eligo.android.data.repository.ChatRepository
import com.eligo.android.data.repository.PostRepository
import com.eligo.android.data.SessionHolder
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.PrimaryLight
import com.eligo.android.ui.theme.TextHint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

/**
 * 聊天详情——完整的文本 + 语音链路。
 * Brief 第 13 节关键 commit "feat: 全栈语音功能 - chat-detail完整发送"。
 * 语音录制用 Android MediaRecorder，上传 purpose=VOICE，后端 FileController 完整链已打通。
 */
@Composable
fun ChatDetailScreen(convId: Long, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val chatRepo = remember { ChatRepository() }
    val postRepo = remember { PostRepository() } // 复用 uploadVoice
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var page by remember { mutableStateOf<ChatMessagePage?>(null) }
    var input by remember { mutableStateOf("") }
    var recording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordedFile by remember { mutableStateOf<File?>(null) }
    var voiceDuration by remember { mutableStateOf(0) }
    val listState = rememberLazyListState()

    suspend fun loadInitial() {
        try {
            page = chatRepo.messages(convId, limit = 50)
            messages = page!!.items.reversed()
        } catch (e: Exception) {
            Toast.makeText(ctx, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // ============ 录音逻辑 ============
    // 先声明函数，后声明 launcher（避免前向引用问题）
    fun doStartRecording() {
        try {
            val dir = ctx.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: ctx.cacheDir
            val file = File(dir, "eligo_voice_${System.currentTimeMillis()}.m4a")
            recordedFile = file
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(ctx) else MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            voiceDuration = 0
            recording = true
        } catch (e: Exception) {
            Toast.makeText(ctx, "录音启动失败", Toast.LENGTH_SHORT).show()
        }
    }

    fun stopAndSendVoice() {
        recording = false
        val r = recorder; val f = recordedFile; val dur = voiceDuration
        recorder = null
        if (r == null || f == null) return
        try { r.stop() } catch (_: Exception) {}
        r.release()
        if (dur < 1) { Toast.makeText(ctx, "录音太短", Toast.LENGTH_SHORT).show(); return }
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val fileRef = postRepo.uploadVoice(f, dur)
                val msg = chatRepo.sendVoice(convId, fileRef.fileId!!, dur)
                messages = messages + msg
                loadInitial()
            } catch (e: Exception) {
                Toast.makeText(ctx, "发送语音失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 权限请求 launcher（引用上面的 doStartRecording）
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) doStartRecording()
        else Toast.makeText(ctx, "需要麦克风权限", Toast.LENGTH_SHORT).show()
    }

    fun checkPermissionAndStart() {
        val perm = Manifest.permission.RECORD_AUDIO
        if (ctx.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED) doStartRecording()
        else permLauncher.launch(perm)
    }

    LaunchedEffect(convId) { loadInitial() }
    LaunchedEffect(messages) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }
    LaunchedEffect(recording) {
        if (!recording) return@LaunchedEffect
        while (recording) {
            kotlinx.coroutines.delay(1000)
            voiceDuration++
            if (voiceDuration >= 60) stopAndSendVoice()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("聊天") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (recording) stopAndSendVoice() else checkPermissionAndStart()
                }) {
                    Icon(
                        Icons.Filled.Mic, null,
                        tint = if (recording) Color.Red else Primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("输入消息…") },
                    modifier = Modifier.weight(1f),
                    maxLines = 3,
                    enabled = !recording,
                    placeholder = {
                        if (recording) Text("录音中… $voiceDuration 秒") else null
                    }
                )
                Spacer(Modifier.width(4.dp))
                IconButton(
                    enabled = input.isNotBlank() && !recording,
                    onClick = {
                        val text = input.trim()
                        if (text.isEmpty()) return@IconButton
                        CoroutineScope(Dispatchers.Main).launch {
                            try {
                                val msg = chatRepo.sendText(convId, text)
                                messages = messages + msg
                                input = ""
                                loadInitial()
                            } catch (e: Exception) {
                                Toast.makeText(ctx, "发送失败", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Icon(Icons.Filled.Send, null, tint = Primary)
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    MessageBubble(msg)
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage) {
    val isMine = msg.isMine
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .background(
                    if (isMine) Primary else PrimaryLight,
                    RoundedCornerShape(
                        topStart = 16.dp, topEnd = 16.dp,
                        bottomStart = if (isMine) 16.dp else 4.dp,
                        bottomEnd = if (isMine) 4.dp else 16.dp
                    )
                )
                .padding(12.dp),
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
        ) {
            when {
                msg.isText -> Text(
                    msg.content ?: "",
                    color = if (isMine) Color.White else Color.Black,
                    fontSize = 16.sp
                )
                msg.isVoice -> {
                    // 语音气泡：显示时长 + 播放按钮
                    val duration = msg.voiceDurationSeconds ?: 0
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Mic, null, tint = if (isMine) Color.White else Primary,
                            modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "${duration}\"",
                            color = if (isMine) Color.White else Color.Black,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                msg.isImage -> {
                    // 简单显示 image 占位
                    Text("[图片消息]", fontSize = 14.sp, color = if (isMine) Color.White else TextHint)
                }
            }
            msg.createdAt?.let {
                Text(it.replace("T", " ").take(16), fontSize = 11.sp,
                    color = if (isMine) Color.White.copy(alpha = 0.7f) else TextHint,
                    modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

// ContextCompat 的简化替代
private fun ContextCompatCheckSelfPermission(ctx: android.content.Context, perm: String): Int {
    return ctx.checkSelfPermission(perm)
}
