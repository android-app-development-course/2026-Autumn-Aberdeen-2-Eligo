package com.eligo.android.ui.screens.postcreate

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Resources
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.eligo.android.data.repository.PostRepository
import com.eligo.android.ui.components.PrimaryButton
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.TextPrimary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

/**
 * 创建动态页。
 * 支持：标题 + 正文 + 选图上传 + 语音转文字。
 */
@Composable
fun PostCreateScreen(
    onBack: () -> Unit,
    onPosted: () -> Unit
) {
    val ctx = LocalContext.current
    val repo = remember { PostRepository() }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var posting by remember { mutableStateOf(false) }

    // ============ 相册选图 ============
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { selectedImageUri = it }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) picker.launch("image/*")
        else Toast.makeText(ctx, "需要相册权限", Toast.LENGTH_SHORT).show()
    }

    // ============ 语音识别（完整链路） ============
    val voiceRecognitionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                val recognized = matches[0]
                content = if (content.isBlank()) recognized else "$content $recognized"
                Toast.makeText(ctx, "已识别", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(ctx, "语音识别已取消", Toast.LENGTH_SHORT).show()
        }
    }
    val voicePermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceRecognition(ctx, voiceRecognitionLauncher)
        else Toast.makeText(ctx, "需要麦克风权限", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("创建动态") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            Text("发布你的动态", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("标题") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("说说你的想法…") },
                modifier = Modifier.fillMaxWidth().height(180.dp),
                maxLines = 10
            )

            // 选图预览
            selectedImageUri?.let { uri ->
                AsyncImage(
                    model = uri, contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                        .background(Color.LightGray, RoundedCornerShape(12.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
                Spacer(Modifier.height(4.dp))
                Text("已选图片", fontSize = 12.sp, color = Primary)
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = {
                        val perm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
                        else Manifest.permission.READ_EXTERNAL_STORAGE
                        if (ContextCompat.checkSelfPermission(ctx, perm) == PackageManager.PERMISSION_GRANTED) {
                            picker.launch("image/*")
                        } else permissionLauncher.launch(perm)
                    },
                    modifier = Modifier.size(48.dp)
                        .background(Primary.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                ) {
                    Icon(Icons.Filled.Image, contentDescription = "选图", tint = Primary)
                }

                IconButton(
                    onClick = {
                        val perm = Manifest.permission.RECORD_AUDIO
                        if (ContextCompat.checkSelfPermission(ctx, perm) == PackageManager.PERMISSION_GRANTED) {
                            startVoiceRecognition(ctx, voiceRecognitionLauncher)
                        } else voicePermLauncher.launch(perm)
                    },
                    modifier = Modifier.size(48.dp)
                        .background(Primary.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = "语音输入", tint = Primary)
                }
                Text("语音转文字", fontSize = 12.sp, color = Color.Gray,
                    modifier = Modifier.align(Alignment.CenterVertically))
            }

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = if (posting) "发布中…" else "发布动态",
                enabled = !posting && title.isNotBlank() && content.isNotBlank(),
                onClick = {
                    posting = true
                    CoroutineScope(Dispatchers.Main).launch {
                        try {
                            // 如果有选图，先尝试上传（后端 PostController 不强依赖，但未来会用上）
                            selectedImageUri?.let { uri ->
                                try {
                                    val tempFile = uriToTempFile(ctx, uri)
                                    if (tempFile != null) {
                                        repo.uploadImage(tempFile, purpose = "POST")
                                    }
                                } catch (_: Exception) { /* 图片上传失败不阻塞发帖 */ }
                            }
                            repo.createPost(title, content)
                            Toast.makeText(ctx, "发布成功！", Toast.LENGTH_SHORT).show()
                            onPosted()
                        } catch (e: Exception) {
                            Toast.makeText(ctx, "发布失败: ${e.message}", Toast.LENGTH_SHORT).show()
                        } finally { posting = false }
                    }
                }
            )
        }
    }
}

/**
 * 启动 Android 系统语音识别 Intent，结果会通过 voiceLauncher 返回到 content 字段。
 */
private fun startVoiceRecognition(
    ctx: android.content.Context,
    launcher: androidx.activity.result.ActivityResultLauncher<android.content.Intent>
) {
    val intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
        putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "请说话…")
    }
    val info = ctx.packageManager.queryIntentActivities(intent, 0)
    if (info.isEmpty()) {
        Toast.makeText(ctx, "当前设备不支持语音识别", Toast.LENGTH_SHORT).show()
        return
    }
    launcher.launch(intent)
}

/** 将 Content URI 拷贝到临时 File，方便上传 */
private fun uriToTempFile(ctx: android.content.Context, uri: Uri): File? {
    return try {
        val dir = ctx.cacheDir
        val file = File(dir, "eligo_upload_${System.currentTimeMillis()}.img")
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        file
    } catch (_: Exception) { null }
}
