package com.bitalong.ui.security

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitalong.data.repo.PasswordItem
import com.bitalong.ui.password.PasswordStrength
import com.bitalong.ui.password.evaluatePasswordStrength

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityCenterScreen(
    items: List<PasswordItem>,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onItemClick: (Long) -> Unit
) {
    // 计算各种统计
    val weakPasswords = items.filter { evaluatePasswordStrength(it.password) == PasswordStrength.WEAK }
    val mediumPasswords = items.filter { evaluatePasswordStrength(it.password) == PasswordStrength.MEDIUM }

    // 检查重复密码
    val passwordCounts = items.groupBy { it.password }
    val duplicatedPasswords = passwordCounts.filter { it.value.size > 1 }.values.flatten().distinct()

    // 安全评分 (0-100)
    val total = items.size
    val score = if (total == 0) 100 else {
        val weakScore = (total - weakPasswords.size) * 30 / total
        val medScore = (total - mediumPasswords.size) * 20 / total
        val dupPenalty = if (duplicatedPasswords.isNotEmpty()) 15 else 0
        val noDataPenalty = if (total == 0) 0 else 0
        (weakScore + medScore - dupPenalty).coerceIn(0, 100)
    }

    // 评分等级
    val scoreColor = when {
        score >= 80 -> Color(0xFF2ECC71)
        score >= 50 -> Color(0xFFF5A623)
        else -> Color(0xFFE85555)
    }
    val scoreLabel = when {
        score >= 80 -> "安全"
        score >= 50 -> "一般"
        else -> "危险"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("安全中心", fontWeight = FontWeight.Medium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新")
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
        ) {
            // ── 安全评分圆环 ──
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 大号数字评分
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(scoreColor.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$score",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontSize = 42.sp
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = scoreColor
                                )
                                Text(
                                    text = scoreLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scoreColor,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = if (total == 0) "暂无密码数据"
                                   else "共 $total 条密码记录",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "上次扫描: 刚刚",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            // ── 问题统计 ──
            item {
                Text(
                    text = "安全问题",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Medium
                )
            }

            // 弱密码
            item {
                IssueCard(
                    icon = Icons.Default.Warning,
                    title = "弱密码",
                    count = weakPasswords.size,
                    color = Color(0xFFE85555),
                    priority = "高危",
                    items = weakPasswords,
                    onItemClick = onItemClick
                )
            }

            // 中等强度密码
            item {
                IssueCard(
                    icon = Icons.Default.Warning,
                    title = "中等强度密码",
                    count = mediumPasswords.size,
                    color = Color(0xFFF5A623),
                    priority = "中危",
                    items = mediumPasswords,
                    onItemClick = onItemClick
                )
            }

            // 重复密码
            item {
                IssueCard(
                    icon = Icons.Default.Warning,
                    title = "重复使用的密码",
                    count = duplicatedPasswords.size,
                    color = Color(0xFFF5A623),
                    priority = "中危",
                    items = duplicatedPasswords,
                    onItemClick = onItemClick
                )
            }

            // 底部留白
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun IssueCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    count: Int,
    color: Color,
    priority: String,
    items: List<PasswordItem>,
    onItemClick: (Long) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${count} 条",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // 优先级标签
                Text(
                    text = priority,
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(color.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            if (items.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                items.take(3).forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.account,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1
                        )
                        Text(
                            text = "查看",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
                if (items.size > 3) {
                    Text(
                        text = "还有 ${items.size - 3} 条...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                }
            }
        }
    }
}
