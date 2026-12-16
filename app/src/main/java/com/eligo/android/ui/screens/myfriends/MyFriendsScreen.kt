package com.eligo.android.ui.screens.myfriends

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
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

@Composable
fun MyFriendsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val repo = remember { ProfileRepository() }
    var items by remember { mutableStateOf<List<FriendUser>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        try { items = repo.friends() }
        catch (e: Exception) { Toast.makeText(ctx, "加载失败", Toast.LENGTH_SHORT).show() }
        loading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的好友") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (loading) CircularProgressIndicator(modifier = Modifier.padding(16.dp).align(Alignment.Center))
            else if (items.isEmpty()) Text("暂无好友", modifier = Modifier.align(Alignment.Center))
            else LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items) { f ->
                    RowFriendItem(f)
                }
            }
        }
    }
}

@Composable
private fun RowFriendItem(f: FriendUser) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(Primary.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(f.displayName.take(1), color = Primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
        Column {
            Text(f.displayName, fontWeight = FontWeight.Medium, fontSize = 16.sp)
            Text("ID: ${f.friendId}", fontSize = 12.sp, color = Color.Gray)
        }
    }
}
