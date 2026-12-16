package com.eligo.android.ui.screens.onboarding

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eligo.android.data.SessionHolder
import com.eligo.android.data.repository.ProfileRepository
import com.eligo.android.ui.components.PrimaryButton
import com.eligo.android.ui.theme.Background
import com.eligo.android.ui.theme.TextPrimary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 登录/引导页。dev 模式直接点"匿名登录"按钮即可进入主界面。
 * 后端自动注入 userId=1，所有接口直接可用。
 */
@Composable
fun OnboardingScreen(onLoggedIn: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { ProfileRepository() }
    var loading by remember { mutableStateOf(false) }

    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize().background(Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "欢迎来到 Eligo",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "点击下方按钮以测试账号进入",
                fontSize = 16.sp,
                color = com.eligo.android.ui.theme.TextHint,
                modifier = Modifier.padding(top = 8.dp, bottom = 48.dp)
            )

            PrimaryButton(
                text = if (loading) "登录中..." else "匿名登录（测试）",
                enabled = !loading,
                onClick = {
                    loading = true
                    SessionHolder.anonymousLogin()
                    CoroutineScope(Dispatchers.Main).launch {
                        try {
                            repository.me() // 拉一下真实资料
                            onLoggedIn()
                        } catch (e: Exception) {
                            // dev 模式后端可能没启动也能进
                            Toast.makeText(context, "登录失败（后端未启动？），仍然进入…", Toast.LENGTH_LONG).show()
                            onLoggedIn()
                        } finally {
                            loading = false
                        }
                    }
                }
            )

            androidx.compose.material3.TextButton(
                onClick = { onLoggedIn() },
                modifier = Modifier.padding(top = 16.dp).fillMaxWidth()
            ) {
                Text("跳过，直接进入")
            }
        }
    }
}
