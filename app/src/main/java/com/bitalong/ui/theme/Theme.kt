package com.bitalong.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── UI规范配色（深色优先） ──
// 背景 #0F1117 · 卡片 #1A1D27 · 主强调 #00D4AA
// 信息 #4A90D9 · 高危 #E85555 · 中危 #F5A623 · 安全 #2ECC71

private val DarkColors = darkColorScheme(
    primary = Color(0xFF00D4AA),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF005243),
    onPrimaryContainer = Color(0xFF6FFFD7),
    secondary = Color(0xFF4A90D9),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1A3A5C),
    onSecondaryContainer = Color(0xFFD1E4FF),
    tertiary = Color(0xFF2ECC71),
    background = Color(0xFF0F1117),
    onBackground = Color(0xFFE8E8ED),
    surface = Color(0xFF1A1D27),
    onSurface = Color(0xFFE8E8ED),
    surfaceVariant = Color(0xFF242732),
    onSurfaceVariant = Color(0xFF8C8FA3),
    outline = Color(0xFF3A3D47),
    outlineVariant = Color(0xFF2C2F3A),
    error = Color(0xFFE85555),
    onError = Color.White,
    errorContainer = Color(0xFF4A1C1C),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF00A67E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF6FFFD7),
    onPrimaryContainer = Color(0xFF002017),
    secondary = Color(0xFF4A90D9),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1E4FF),
    onSecondaryContainer = Color(0xFF001B3D),
    tertiary = Color(0xFF2ECC71),
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF1C1B1F),
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFF0F2F5),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFFD0D5DD),
    outlineVariant = Color(0xFFE0E3E7),
    error = Color(0xFFE85555),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

// JetBrains Mono 等宽字体用于密码字段
private val MonoFamily = FontFamily.Monospace

private val AppTypography = Typography(
    // 大标题 24sp / 500
    headlineLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 32.sp),
    // 模块标题 18sp / 500
    headlineSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 26.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 28.sp),
    // 列表主文 15sp / 400
    titleMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    // 辅助说明 12sp / 400
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    // 密码字段用等宽字体 16sp 字间距+2
    labelSmall = TextStyle(
        fontFamily = MonoFamily,
        fontSize = 16.sp,
        letterSpacing = 2.sp
    ),
)

@Composable
fun BitalongTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
