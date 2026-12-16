package com.eligo.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Eligo 主题色板——对齐 H5 遗产设计系统（橙色系）
 * 主色 #fe5f02，主渐变 linear-gradient(140deg, #f56551 → #ffb149)
 * 背景 #f6f7fb，卡片白 #ffffff
 */

val Primary = Color(0xFFFE5F02)          // 主色 亮橙
val PrimaryDeep = Color(0xFFF56551)       // 橙红（渐变起点）
val PrimaryWarm = Color(0xFFFFB149)       // 橙黄（渐变终点）
val PrimaryDark = Color(0xFFE14800)       // 主色暗色
val PrimaryLight = Color(0xFFFFE8D6)      // 主色浅色容器

val Accent = Color(0xFF26A69A)            // 成功绿（遗产 #26a69a）

val Background = Color(0xFFF6F7FB)        // 页面背景
val Surface = Color(0xFFFFFFFF)           // 卡片白
val SurfaceVariant = Color(0xFFF2F3F5)    // 浅灰底（输入框/标签）
val Divider = Color(0xFFEEEEEE)           // 分割线 #eee

val TextPrimary = Color(0xFF1A1A1A)       // 主文字（遗产 #1a1a1a）
val TextSecondary = Color(0xFF666666)     // 辅助灰 #666
val TextTertiary = Color(0xFF888888)     // 次级灰 #888
val TextHint = Color(0xFF999999)          // 占位 #999
val TextPlaceholder = Color(0xFFB8BCC2)   // placeholder #b8bcc2

val Danger = Color(0xFFD9402A)            // 危险红（遗产 #d9402a）
val Success = Color(0xFF26A69A)           // 成功绿
val Star = Color(0xFFFFB347)              // 星标

// ============ 遗产文档 5 种 placeholder 渐变 ============
val PlaceholderWarmStart = Color(0xFFFFB149)   // 暖橙 → 橙红
val PlaceholderWarmEnd = Color(0xFFF56551)
val PlaceholderCoolStart = Color(0xFF4A90E2)   // 冷蓝
val PlaceholderCoolEnd = Color(0xFF357ABD)
val PlaceholderSoftStart = Color(0xFFC39BD3)   // 紫
val PlaceholderSoftEnd = Color(0xFFA569BD)
val PlaceholderFreshStart = Color(0xFF48C9B0)  // 青
val PlaceholderFreshEnd = Color(0xFF26A69A)
val PlaceholderDefaultStart = Color(0xFFE8EBEF) // 冷灰
val PlaceholderDefaultEnd = Color(0xFFD8DDE3)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = PrimaryDark,
    secondary = Accent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD4F4EE),
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = Danger,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Danger
)

private val DarkColors = darkColorScheme(
    primary = PrimaryWarm,
    onPrimary = Color(0xFF3E1400),
    primaryContainer = Primary,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF48C9B0),
    background = Color(0xFF1A1C1E),
    onBackground = Color(0xFFE2E2E6),
    surface = Color(0xFF262626),
    onSurface = Color(0xFFE2E2E6),
    surfaceVariant = Color(0xFF3A3A3A),
    onSurfaceVariant = Color(0xFFB8BCC2),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3E0000),
    errorContainer = Danger,
    onErrorContainer = Color.White
)

@Composable
fun EligoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = EligoTypography,
        content = content
    )
}

/** 适老化——字体偏大 */
val EligoTypography = Typography(
    displayLarge = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 18.sp),
    bodyMedium = TextStyle(fontSize = 16.sp),
    labelLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium)
)
