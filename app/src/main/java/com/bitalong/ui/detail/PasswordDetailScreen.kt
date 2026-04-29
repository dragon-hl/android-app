package com.bitalong.ui.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bitalong.data.repo.PasswordItem
import com.bitalong.ui.password.PasswordStrength
import com.bitalong.ui.password.evaluatePasswordStrength
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordDetailScreen(
    item: PasswordItem?,
    categoryName: String,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onCopy: (String, String) -> Unit
) {
    if (item == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("加载中...", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    var showPassword by remember { mutableStateOf(false) }
    val strength = evaluatePasswordStrength(item.password)
    val strengthColors = mapOf(
        PasswordStrength.WEAK to Color(0xFFE85555),
        PasswordStrength.MEDIUM to Color(0xFFF5A623),
        PasswordStrength.STRONG to Color(0xFF2ECC71)
    )
    val strengthLabels = mapOf(
        PasswordStrength.WEAK to "弱",
        PasswordStrength.MEDIUM to "中",
        PasswordStrength.STRONG to "强"
    )
    val strengthProgress = mapOf(
        PasswordStrength.WEAK to 0.33f,
        PasswordStrength.MEDIUM to 0.66f,
        PasswordStrength.STRONG to 1f
    )

    // 复制反馈状态
    var copiedField by remember { mutableStateOf<String?>(null) }

    // 10s自动隐藏密码
    LaunchedEffect(showPassword) {
        if (showPassword) {
            delay(10_000)
            showPassword = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("密码详情", fontWeight = FontWeight.Medium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { onEdit(item.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = "编辑")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── 服务名称 + 图标 ──
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.account.firstOrNull()?.uppercase() ?: "?",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = item.account,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Medium
                    )
                    if (item.website.isNotBlank()) {
                        Text(
                            text = item.website,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // ── 密码强度 ──
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("密码强度", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = strengthLabels[strength] ?: "",
                            color = strengthColors[strength] ?: Color.Gray,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { strengthProgress[strength] ?: 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = strengthColors[strength] ?: Color.Gray,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }

            // ── 字段卡片：账号 ──
            DetailFieldCard(
                label = "用户名/账号",
                value = item.account,
                isPassword = false,
                onCopy = {
                    onCopy("账号", item.account)
                    copiedField = "账号"
                },
                copied = copiedField == "账号"
            )

            // ── 字段卡片：密码 ──
            DetailFieldCard(
                label = "密码",
                value = item.password,
                isPassword = true,
                showPassword = showPassword,
                onToggleVisibility = { showPassword = !showPassword },
                onCopy = {
                    onCopy("密码", item.password)
                    copiedField = "密码"
                },
                copied = copiedField == "密码"
            )

            // ── 字段卡片：网站 ──
            if (item.website.isNotBlank()) {
                DetailFieldCard(
                    label = "网站",
                    value = item.website,
                    isPassword = false,
                    onCopy = {
                        onCopy("网站", item.website)
                        copiedField = "网站"
                    },
                    copied = copiedField == "网站"
                )
            }

            // ── 字段卡片：提示词 ──
            if (item.hint.isNotBlank()) {
                DetailFieldCard(
                    label = "提示词",
                    value = item.hint,
                    isPassword = false,
                    onCopy = {
                        onCopy("提示词", item.hint)
                        copiedField = "提示词"
                    },
                    copied = copiedField == "提示词"
                )
            }

            // ── 字段卡片：备注 ──
            if (item.note.isNotBlank()) {
                DetailFieldCard(
                    label = "备注",
                    value = item.note,
                    isPassword = false,
                    onCopy = {
                        onCopy("备注", item.note)
                        copiedField = "备注"
                    },
                    copied = copiedField == "备注"
                )
            }

            // ── 额外信息 ──
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InfoRow("分类", categoryName)
                    Spacer(Modifier.height(6.dp))
                    InfoRow("创建时间", formatTime(item.createdAt))
                    Spacer(Modifier.height(6.dp))
                    InfoRow("最后修改", formatTime(item.updatedAt))
                }
            }
        }
    }
}

@Composable
private fun DetailFieldCard(
    label: String,
    value: String,
    isPassword: Boolean,
    showPassword: Boolean = false,
    onToggleVisibility: () -> Unit = {},
    onCopy: () -> Unit,
    copied: Boolean
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPassword && !showPassword) "● ● ● ● ● ●" else value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (isPassword) {
                    IconButton(onClick = onToggleVisibility, modifier = Modifier.size(36.dp)) {
                        Icon(
                            if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "切换密码可见",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 复制按钮（点击后变勾 1.5s）
                IconButton(onClick = onCopy, modifier = Modifier.size(36.dp)) {
                    AnimatedVisibility(
                        visible = copied,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "已复制",
                            tint = MaterialTheme.colorScheme.primary)
                    }
                    AnimatedVisibility(
                        visible = !copied,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "复制",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun formatTime(millis: Long): String {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(millis))
}
