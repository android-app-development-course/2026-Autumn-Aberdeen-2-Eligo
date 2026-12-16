package com.eligo.android.ui.screens.plaza

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eligo.android.data.repository.ActivityRepository
import com.eligo.android.data.model.ActivityItem
import com.eligo.android.data.model.ActivityPage
import com.eligo.android.ui.components.ActivityCard
import com.eligo.android.ui.theme.Background
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.TextHint
import com.eligo.android.ui.theme.TextPrimary

/**
 * 活动广场——Tab 1 主页面。
 * 简单分页：首次 load 10 条，滚到底再 load more。
 */
@Composable
fun PlazaScreen(
    padding: PaddingValues,
    onOpenDetail: (Long) -> Unit,
    onOpenMap: () -> Unit
) {
    val repo = remember { ActivityRepository() }
    var items by remember { mutableStateOf<List<ActivityItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var hasMore by remember { mutableStateOf(true) }
    var cursor by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    suspend fun loadMore() {
        if (!hasMore) return
        try {
            val page: ActivityPage = repo.list(limit = 10, cursor = cursor)
            items = items + page.items
            hasMore = page.hasMore
            cursor = page.nextCursor
        } catch (e: Exception) { /* swallow */ }
    }

    LaunchedEffect(Unit) {
        loading = true
        try {
            val page = repo.list(limit = 10, cursor = null)
            items = page.items
            hasMore = page.hasMore
            cursor = page.nextCursor
        } catch (e: Exception) { /* show error later */ }
        loading = false
    }

    // 滚动到底部自动加载
    LaunchedEffect(listState) {
        while (true) {
            val visibleItems = listState.layoutInfo.visibleItemsInfo
            if (visibleItems.isNotEmpty() && visibleItems.last().index >= items.size - 3 && !loading && hasMore) {
                loading = true
                try { loadMore() } catch (_: Exception) {}
                loading = false
            }
            kotlinx.coroutines.delay(300)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().padding(padding),
        containerColor = Background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenMap,
                containerColor = Primary
            ) {
                Text("📍", fontSize = 24.sp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = "活动广场",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(16.dp)
            )

            if (loading && items.isEmpty()) {
                BoxCenter { CircularProgressIndicator(color = Primary) }
            } else if (items.isEmpty()) {
                BoxCenter {
                    Text("暂无活动，点击 📍 查看附近", color = TextHint, fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(items, key = { it.activityId }) { activity ->
                        ActivityCard(
                            item = activity,
                            onClick = { onOpenDetail(activity.activityId) }
                        )
                    }
                    if (loading) {
                        item { BoxCenter { CircularProgressIndicator(modifier = Modifier.padding(16.dp)) } }
                    } else if (!hasMore && items.isNotEmpty()) {
                        item { BoxCenter { Text("—— 到底啦 ——", modifier = Modifier.padding(16.dp), color = TextHint) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxCenter(content: @Composable () -> Unit) =
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) { content() }

