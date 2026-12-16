package com.eligo.android.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.eligo.android.data.model.ActivityItem
import com.eligo.android.ui.theme.Accent
import com.eligo.android.ui.theme.Primary
import com.eligo.android.ui.theme.PrimaryDark
import com.eligo.android.ui.theme.SurfaceVariant
import com.eligo.android.ui.theme.TextHint
import com.eligo.android.ui.theme.TextPrimary

/**
 * 活动卡片——Brief 里提到的 ActivityCard。
 * 当 cover.url 为 null 时，显示渐变 placeholder。
 */
@Composable
fun ActivityCard(
    item: ActivityItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // 封面图 / placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                val coverUrl = item.cover?.url
                if (!coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = coverUrl,
                        contentDescription = "活动封面",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // 渐变 placeholder（Brief 里要求：cover 缺失时的 fallback）
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(PrimaryLightPlaceholder, PrimaryDark)
                                )
                            )
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.title.take(1).ifBlank { "活" },
                            color = Color.White,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 右上角 fee 标签
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (item.feeType == "PAID") Accent else PrimaryDark)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = item.feeText, color = Color.White, fontSize = 12.sp)
                }
            }

            // 文字信息
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = item.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.placeName ?: "地点待定",
                        fontSize = 14.sp,
                        color = TextHint
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${item.participantCount}/${item.capacity}",
                        fontSize = 14.sp,
                        color = Primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.owner?.displayName ?: "主办方",
                    fontSize = 14.sp,
                    color = TextHint
                )
            }
        }
    }
}

// placeholder 用的浅绿色
private val PrimaryLightPlaceholder = Color(0xFFA5D6A7)

/** 适老化友好的主按钮 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp), // 更大点击区（适老化）
        shape = RoundedCornerShape(27.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = Primary
        )
    ) {
        Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(25.dp)
    ) {
        Text(text = text, fontSize = 16.sp)
    }
}
