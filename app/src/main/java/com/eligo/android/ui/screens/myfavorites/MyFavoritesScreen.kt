package com.eligo.android.ui.screens.myfavorites

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.eligo.android.data.model.ActivityItem
import com.eligo.android.data.repository.ActivityRepository
import com.eligo.android.ui.components.ActivityCard
import com.eligo.android.ui.theme.Primary

@Composable
fun MyFavoritesScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val repo = remember { ActivityRepository() }
    var items by remember { mutableStateOf<List<ActivityItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        try { items = repo.myFavorites() }
        catch (e: Exception) { Toast.makeText(ctx, "加载失败", Toast.LENGTH_SHORT).show() }
        loading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的收藏") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (loading) CircularProgressIndicator(modifier = Modifier.padding(16.dp).align(Alignment.Center))
            else if (items.isEmpty()) Text("暂无收藏", modifier = Modifier.align(Alignment.Center))
            else LazyColumn {
                items(items) { a -> ActivityCard(a, onClick = {}) }
            }
        }
    }
}
