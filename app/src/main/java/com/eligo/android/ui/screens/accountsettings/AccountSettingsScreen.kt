package com.eligo.android.ui.screens.accountsettings

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eligo.android.data.repository.ProfileRepository
import com.eligo.android.ui.theme.Danger
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.TextHint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun AccountSettingsScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val ctx = LocalContext.current
    val repo = remember { ProfileRepository() }
    var showExitDialog by remember { mutableStateOf(false) }
    var showDeactivateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("账号设置") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("数据导出", fontWeight = FontWeight.Medium) },
                        supportingContent = { Text("下载你在 Eligo 的所有数据", color = TextHint) },
                        modifier = Modifier.clickable {
                            CoroutineScope(Dispatchers.Main).launch {
                                try {
                                    repo.exportData()
                                    Toast.makeText(ctx, "导出请求已提交", Toast.LENGTH_SHORT).show()
                                } catch (_: Exception) {
                                    Toast.makeText(ctx, "操作失败", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    Divider()
                    ListItem(
                        headlineContent = { Text("退出登录", color = Primary, fontWeight = FontWeight.Medium) },
                        modifier = Modifier.clickable { showExitDialog = true }
                    )
                    Divider()
                    ListItem(
                        headlineContent = { Text("注销账号", color = Danger, fontWeight = FontWeight.Medium) },
                        supportingContent = { Text("注销后无法恢复", color = TextHint) },
                        modifier = Modifier.clickable { showDeactivateDialog = true }
                    )
                }
            }

            Text("关于", fontSize = 14.sp, color = TextHint, modifier = Modifier.padding(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Eligo 适老化活动社交平台", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("版本 1.0.0", fontSize = 14.sp, color = TextHint)
                    Text("毕业设计项目", fontSize = 14.sp, color = TextHint, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("确认退出") },
            text = { Text("确定要退出登录吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    CoroutineScope(Dispatchers.Main).launch {
                        try { repo.logout() } catch (_: Exception) {}
                        onLoggedOut()
                    }
                }) { Text("退出") }
            },
            dismissButton = { TextButton(onClick = { showExitDialog = false }) { Text("取消") } }
        )
    }

    if (showDeactivateDialog) {
        AlertDialog(
            onDismissRequest = { showDeactivateDialog = false },
            title = { Text("注销账号", color = Danger, fontWeight = FontWeight.Bold) },
            text = { Text("此操作将永久删除你的账号和所有数据，且无法恢复。确定要继续吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showDeactivateDialog = false
                    CoroutineScope(Dispatchers.Main).launch {
                        try { repo.deactivate() } catch (_: Exception) {}
                        onLoggedOut()
                    }
                }) { Text("确认注销", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { showDeactivateDialog = false }) { Text("取消") } }
        )
    }
}
