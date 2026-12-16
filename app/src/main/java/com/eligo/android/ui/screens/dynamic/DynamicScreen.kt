package com.eligo.android.ui.screens.dynamic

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.eligo.android.data.repository.PostRepository
import com.eligo.android.data.model.PostItem
import com.eligo.android.ui.theme.Accent
import com.eligo.android.ui.theme.Background
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.TextHint
import com.eligo.android.ui.theme.TextPrimary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 动态列表——Tab 0 主页面。
 * 支持推荐 / 关注切换，浮动 + 号跳转发帖页。
 */
@Composable
fun DynamicScreen(
    padding: PaddingValues,
    onCreatePost: () -> Unit,
    onOpenActivityDetail: (Long) -> Unit = {}
) {
    val ctx = LocalContext.current
    val repo = remember { PostRepository() }
    var feed by remember { mutableStateOf<List<PostItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var tab by remember { mutableStateOf("recommended") } // recommended / following

    suspend fun reload() {
        loading = true
        try {
            feed = if (tab == "following") repo.followingFeed() else repo.recommendedFeed()
        } catch (e: Exception) {
            Toast.makeText(ctx, "加载失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
        loading = false
    }

    LaunchedEffect(tab) { reload() }

    Scaffold(
        modifier = Modifier.fillMaxSize().padding(padding),
        containerColor = Background,
        floatingActionButton = {
            FloatingActionButton(onClick = onCreatePost, containerColor = Primary) {
                Icon(Icons.Filled.Add, contentDescription = "发帖", tint = androidx.compose.ui.graphics.Color.White)
            }
        }
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner)) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = tab == "recommended",
                    onClick = { tab = "recommended" },
                    label = { Text("推荐") }
                )
                FilterChip(
                    selected = tab == "following",
                    onClick = { tab = "following" },
                    label = { Text("关注") }
                )
            }

            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else if (feed.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无动态，点击右下角发帖", color = TextHint, fontSize = 16.sp)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(feed, key = { it.postId }) { post ->
                        PostCard(
                            post = post,
                            repo = repo,
                            onOpenActivity = { id -> onOpenActivityDetail(id) },
                            onToast = { Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PostCard(
    post: PostItem,
    repo: PostRepository,
    onOpenActivity: (Long) -> Unit,
    onToast: (String) -> Unit
) {
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 作者行
            Row(verticalAlignment = Alignment.CenterVertically) {
                post.author?.let { a ->
                    Box(
                        modifier = Modifier.size(40.dp)
                            .background(Primary.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(a.displayName.take(1), color = Primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Spacer(Modifier.size(8.dp))
                    Column {
                        Text(a.displayName, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(
                            post.publishedAt?.replace("T", " ")?.take(16) ?: "",
                            fontSize = 12.sp, color = TextHint
                        )
                    }
                }
            }

            Spacer(Modifier.size(8.dp))
            Text(post.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(Modifier.size(4.dp))
            Text(
                post.content,
                fontSize = 15.sp, color = TextPrimary,
                maxLines = 4, overflow = TextOverflow.Ellipsis
            )

            // 关联活动卡片（可点击跳转）
            post.activity?.let { act ->
                Spacer(Modifier.size(10.dp))
                androidx.compose.material3.Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenActivity(act.activityId) },
                    shape = RoundedCornerShape(10.dp),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = Primary.copy(alpha = 0.08f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp)
                                .background(Primary.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(act.title.take(1), color = Primary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Spacer(Modifier.size(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(act.title, fontWeight = FontWeight.Medium, color = TextPrimary, fontSize = 15.sp)
                            Text(
                                act.placeName ?: "",
                                fontSize = 12.sp, color = TextHint
                            )
                        }
                        Text("详情 ›", fontSize = 13.sp, color = Primary)
                    }
                }
            }

            // 图片
            post.media?.firstOrNull()?.url?.let { url ->
                AsyncImage(
                    model = url, contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                        .background(Primary.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }

            Spacer(Modifier.size(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable {
                    CoroutineScope(Dispatchers.Main).launch {
                        try {
                            if (post.likedByMe == true) repo.unlike(post.postId) else repo.like(post.postId)
                            onToast("操作成功")
                        } catch (e: Exception) { onToast(e.message ?: "失败") }
                    }
                }) {
                Icon(
                    if (post.likedByMe == true) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = null,
                    tint = if (post.likedByMe == true) Accent else TextHint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.size(4.dp))
                Text("${post.likeCount ?: 0}", fontSize = 14.sp, color = TextHint)
            }
        }
    }
}
