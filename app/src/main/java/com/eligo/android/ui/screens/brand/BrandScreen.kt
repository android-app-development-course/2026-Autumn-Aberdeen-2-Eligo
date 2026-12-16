package com.eligo.android.ui.screens.brand

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.PrimaryDark
import com.eligo.android.ui.theme.PrimaryLight
import kotlinx.coroutines.delay

/** 品牌/欢迎页 */
@Composable
fun BrandScreen(onNext: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(
        Brush.verticalGradient(listOf(PrimaryDark, Primary, PrimaryLight))
    )) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🌳",
                fontSize = 96.sp,
                color = Color.White
            )
            Text(
                text = "老有所乐",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "参加活动 · 结交朋友 · 分享生活",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }

    LaunchedEffect(Unit) {
        delay(1800)
        onNext()
    }
}
