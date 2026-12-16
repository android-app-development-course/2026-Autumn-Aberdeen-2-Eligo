package com.eligo.android.ui.screens.mine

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eligo.android.data.SessionHolder
import com.eligo.android.data.model.UserInfo
import com.eligo.android.data.repository.ProfileRepository
import com.eligo.android.ui.theme.Background
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.TextHint
import com.eligo.android.ui.theme.TextPrimary

/**
 * 我的主页——Tab 3。
 * 顶部用户信息卡 + 4 个宫格快捷入口（报名/收藏/好友/发现）+ 设置列表。
 */
@Composable
fun MineScreen(
    padding: PaddingValues,
    onOpenProfileEdit: () -> Unit,
    onOpenParticipations: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenFriends: () -> Unit,
    onOpenFriendDiscovery: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val ctx = LocalContext.current
    val repo = remember { ProfileRepository() }
    var profile by remember { mutableStateOf<UserInfo?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        loading = true
        try { profile = repo.me() }
        catch (e: Exception) { Toast.makeText(ctx, "加载失败", Toast.LENGTH_SHORT).show() }
        loading = false
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().padding(padding),
        containerColor = Background
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner)) {
            Text("我的", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary,
                modifier = Modifier.padding(16.dp))

            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else {
                // 用户卡片
                androidx.compose.material3.Card(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Primary)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 头像
                        Box(
                            modifier = Modifier.size(64.dp)
                                .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(32.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                profile?.avatarInitial() ?: "E",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.size(16.dp))
                        Column {
                            Text(
                                profile?.displayName?.ifBlank { "Eligo 用户" } ?: "Eligo 用户",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                profile?.bio ?: "欢迎来到 Eligo 适老化社区",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // 4 个快捷宫格
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickEntry("我的报名", Icons.Filled.ArrowForward, Modifier.weight(1f).clickable { onOpenParticipations() })
                    QuickEntry("我的收藏", Icons.Filled.ArrowForward, Modifier.weight(1f).clickable { onOpenFavorites() })
                }
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickEntry("我的好友", Icons.Filled.ArrowForward, Modifier.weight(1f).clickable { onOpenFriends() })
                    QuickEntry("好友发现", Icons.Filled.ArrowForward, Modifier.weight(1f).clickable { onOpenFriendDiscovery() })
                }

                Spacer(Modifier.height(24.dp))

                // 设置列表
                Text("账号与设置", fontSize = 14.sp, color = TextHint, modifier = Modifier.padding(horizontal = 16.dp))
                androidx.compose.material3.Card(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        ListItem(
                            headlineContent = { Text("编辑资料") },
                            trailingContent = { Icon(Icons.Filled.ArrowForward, null, tint = TextHint) },
                            modifier = Modifier.clickable { onOpenProfileEdit() }
                        )
                        ListItem(
                            headlineContent = { Text("账号设置") },
                            trailingContent = { Icon(Icons.Filled.ArrowForward, null, tint = TextHint) },
                            modifier = Modifier.clickable { onOpenSettings() }
                        )
                    }
                }

                Spacer(Modifier.weight(1f))
                Text(
                    "Eligo v1.0.0 — 适老化活动社交平台",
                    fontSize = 12.sp, color = TextHint,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickEntry(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(72.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.size(8.dp))
            Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
    }
}
