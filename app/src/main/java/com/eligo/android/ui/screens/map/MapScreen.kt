package com.eligo.android.ui.screens.map

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Card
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eligo.android.data.model.ActivityItem
import com.eligo.android.data.repository.ActivityRepository
import com.eligo.android.ui.theme.Accent
import com.eligo.android.ui.theme.Background
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.PrimaryLight
import com.eligo.android.ui.theme.TextHint
import com.eligo.android.ui.theme.TextPrimary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun MapScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val repo = remember { ActivityRepository() }
    var nearbyItems by remember { mutableStateOf<List<ActivityItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    fun doLoad() {
        loading = true
        CoroutineScope(Dispatchers.Main).launch {
            try {
                nearbyItems = repo.nearby(lat = 22.5431, lng = 114.0579, radius = 10.0)
            } catch (e: Exception) {
                try { nearbyItems = repo.list(limit = 20).items } catch (_: Exception) {}
            }
            loading = false
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) doLoad()
        else Toast.makeText(ctx, "需要位置权限", Toast.LENGTH_SHORT).show()
    }

    LaunchedEffect(Unit) {
        val granted = ctx.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (granted) doLoad() else launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("附近活动") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(Background)) {
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(PrimaryLight, Primary.copy(alpha = 0.5f)))
                )
            )

            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Text("📍 深圳 · 附近 ${nearbyItems.size} 个活动", fontSize = 14.sp, color = TextHint)
                Spacer(Modifier.height(8.dp))

                if (loading) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                } else if (nearbyItems.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("附近暂无活动", color = TextHint)
                } else {
                    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                        items(nearbyItems) { a -> NearbyRow(a) }
                    }
                }
            }
        }
    }
}

@Composable
private fun NearbyRow(a: ActivityItem) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp)
                    .background(Primary.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(a.title.take(1), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Primary)
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(a.title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                Text("${a.placeName ?: ""} · ${a.feeText}", fontSize = 13.sp, color = TextHint)
            }
            a.latitude?.let {
                Text("📍", fontSize = 20.sp, color = Accent)
            }
        }
    }
}
