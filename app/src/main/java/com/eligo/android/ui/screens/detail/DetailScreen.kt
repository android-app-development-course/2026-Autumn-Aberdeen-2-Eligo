package com.eligo.android.ui.screens.detail

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FollowTheSigns
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.eligo.android.data.repository.ActivityRepository
import com.eligo.android.data.repository.ProfileRepository
import com.eligo.android.data.model.ActivityItem
import com.eligo.android.data.model.CommentItem
import com.eligo.android.ui.components.PrimaryButton
import com.eligo.android.ui.theme.Accent
import com.eligo.android.ui.theme.Background
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.PrimaryDark
import com.eligo.android.ui.theme.PrimaryLight
import com.eligo.android.ui.theme.TextHint
import com.eligo.android.ui.theme.TextPrimary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 活动详情页——Brief 提到的报名/收藏/评论/关注/分享都要接真实后端。
 */
@Composable
fun DetailScreen(
    activityId: Long,
    onBack: () -> Unit
) {
    val ctx = LocalContext.current
    val activityRepo = remember { ActivityRepository() }
    val profileRepo = remember { ProfileRepository() }

    var detail by remember { mutableStateOf<ActivityItem?>(null) }
    var loading by remember { mutableStateOf(true) }
    var comments by remember { mutableStateOf<List<CommentItem>>(emptyList()) }
    var commentInput by remember { mutableStateOf("") }
    var favorite by remember { mutableStateOf(false) }
    var registering by remember { mutableStateOf(false) }

    LaunchedEffect(activityId) {
        loading = true
        try {
            detail = activityRepo.detail(activityId)
            comments = activityRepo.comments(activityId)
            favorite = detail?.favoriteStatus ?: false
        } catch (e: Exception) {
            Toast.makeText(ctx, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
        loading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("活动详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val url = "http://localhost:3003/#/activity/$activityId"
                        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, "Eligo 活动邀请：$url")
                        }
                        ctx.startActivity(android.content.Intent.createChooser(shareIntent, "分享"))
                    }) { Icon(Icons.Filled.Share, contentDescription = "分享") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
            )
        },
        containerColor = Background
    ) { padding ->
        if (loading || detail == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
        } else {
            val item = detail!!
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                // 封面
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    ) {
                        if (!item.cover?.url.isNullOrBlank()) {
                            AsyncImage(
                                model = item.cover!!.url,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize()
                                    .background(Brush.linearGradient(listOf(PrimaryLight, PrimaryDark)))
                            )
                        }
                    }
                }

                // 标题和基本信息
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = item.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📍 ${item.placeName ?: ""}", fontSize = 15.sp, color = TextHint)
                            Spacer(Modifier.width(16.dp))
                            Text(item.feeText, fontSize = 15.sp, color = Primary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "🕐 ${item.startsAt?.replace("T", " ")?.take(16) ?: "时间待定"}",
                            fontSize = 15.sp, color = TextHint
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("👥 ${item.participantCount}/${item.capacity} 人", fontSize = 15.sp, color = TextHint)
                    }
                }

                // 主办方 + 关注
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val organizer = item.organizer
                        Column(modifier = Modifier.weight(1f)) {
                            Text("主办方", fontSize = 13.sp, color = TextHint)
                            Text(
                                organizer?.displayName ?: item.owner?.displayName ?: "主办方",
                                fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary
                            )
                        }
                        androidx.compose.material3.Button(
                            onClick = {
                                organizer?.organizerId?.let { uid ->
                                    CoroutineScope(Dispatchers.Main).launch {
                                        try {
                                            profileRepo.follow(uid)
                                            Toast.makeText(ctx, "已关注", Toast.LENGTH_SHORT).show()
                                        } catch (e: Exception) {
                                            Toast.makeText(ctx, "关注失败: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Accent)
                        ) {
                            Icon(Icons.Filled.FollowTheSigns, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("关注")
                        }
                    }
                }

                // 详情描述
                item {
                    Text(
                        text = item.description ?: "暂无活动描述",
                        fontSize = 15.sp,
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                // 评论区
                item {
                    Text("活动评论 (${comments.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.padding(16.dp))
                }

                items(comments) { c ->
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .padding(12.dp)
                    ) {
                        Text(c.authorName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Primary)
                        Text(c.content, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.padding(top = 4.dp))
                        c.createdAt?.let {
                            Text(it.replace("T", " ").take(16), fontSize = 12.sp, color = TextHint, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }

                // 评论输入框
                item {
                    OutlinedTextField(
                        value = commentInput,
                        onValueChange = { commentInput = it },
                        label = { Text("写一条评论…") },
                        modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(12.dp)),
                        minLines = 2
                    )
                }
                item {
                    PrimaryButton(
                        text = "发表评论",
                        onClick = {
                            val text = commentInput.trim()
                            if (text.isEmpty()) {
                                Toast.makeText(ctx, "评论不能为空", Toast.LENGTH_SHORT).show()
                                return@PrimaryButton
                            }
                            CoroutineScope(Dispatchers.Main).launch {
                                try {
                                    val c = activityRepo.postComment(activityId, text)
                                    comments = comments + c
                                    commentInput = ""
                                } catch (e: Exception) {
                                    Toast.makeText(ctx, "评论失败", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // 底部占位
                item { Spacer(Modifier.height(100.dp)) }
            }
        }
    }

    // 底部悬浮操作栏：收藏 + 报名/取消
    if (detail != null) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                androidx.compose.material3.OutlinedButton(
                    onClick = {
                        favorite = !favorite
                        CoroutineScope(Dispatchers.Main).launch {
                            try {
                                if (favorite) activityRepo.favorite(activityId)
                                else activityRepo.unfavorite(activityId)
                            } catch (_: Exception) { favorite = !favorite }
                        }
                    },
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(27.dp)
                ) {
                    Icon(
                        if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = if (favorite) Color.Red else Primary
                    )
                    Text(if (favorite) "已收藏" else "收藏", color = if (favorite) Color.Red else Primary)
                }

                PrimaryButton(
                    text = if (registering) "处理中…" else (if (detail!!.registrationStatus) "取消报名" else "立即报名"),
                    enabled = !registering,
                    modifier = Modifier.weight(2f).height(54.dp),
                    onClick = {
                        registering = true
                        CoroutineScope(Dispatchers.Main).launch {
                            try {
                                if (detail!!.registrationStatus) {
                                    activityRepo.cancelRegister(activityId)
                                    Toast.makeText(ctx, "已取消报名", Toast.LENGTH_SHORT).show()
                                } else {
                                    activityRepo.register(activityId)
                                    Toast.makeText(ctx, "报名成功！", Toast.LENGTH_SHORT).show()
                                }
                                detail = detail!!.copy(registrationStatus = !detail!!.registrationStatus)
                            } catch (e: Exception) {
                                Toast.makeText(ctx, "操作失败: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                            registering = false
                        }
                    }
                )
            }
        }
    }
}
