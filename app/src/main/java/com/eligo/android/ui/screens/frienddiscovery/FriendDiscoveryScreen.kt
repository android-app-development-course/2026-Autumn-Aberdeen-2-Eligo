package com.eligo.android.ui.screens.frienddiscovery

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.eligo.android.data.model.FriendUser
import com.eligo.android.data.repository.ProfileRepository
import com.eligo.android.ui.theme.Primary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun FriendDiscoveryScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val repo = remember { ProfileRepository() }
    var tab by remember { mutableStateOf("following") } // following / followers
    var items by remember { mutableStateOf<List<FriendUser>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    suspend fun reload() {
        loading = true
        try {
            items = if (tab == "followers") repo.followers() else repo.following()
        } catch (_: Exception) {}
        loading = false
    }

    LaunchedEffect(tab) { reload() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("好友发现") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = tab == "following", onClick = { tab = "following" }, label = { Text("我关注的") })
                FilterChip(selected = tab == "followers", onClick = { tab = "followers" }, label = { Text("我的粉丝") })
            }

            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Primary) }
            } else if (items.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("暂无数据") }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    items(items) { f ->
                        RowDiscoveryItem(f, repo, onToast = { Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show() })
                    }
                }
            }
        }
    }
}

@Composable
private fun RowDiscoveryItem(f: FriendUser, repo: ProfileRepository, onToast: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(Primary.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(f.displayName.take(1), color = Primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(f.displayName, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            Text("ID: ${f.friendId}", fontSize = 12.sp, color = Color.Gray)
        }
        Button(onClick = {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                try {
                    repo.requestFriend(f.friendId)
                    onToast("好友请求已发送")
                } catch (e: Exception) {
                    onToast(e.message ?: "失败")
                }
            }
        }) { Text("加好友") }
    }
}
