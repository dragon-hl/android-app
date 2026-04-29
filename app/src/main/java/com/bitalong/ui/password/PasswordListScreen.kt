package com.bitalong.ui.password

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FileCopy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitalong.data.local.entity.CategoryEntity
import com.bitalong.data.repo.PasswordItem

// ── 密码强度评级 ──
enum class PasswordStrength {
    WEAK, MEDIUM, STRONG
}

fun evaluatePasswordStrength(password: String): PasswordStrength {
    var score = 0
    if (password.length >= 8) score++
    if (password.length >= 12) score++
    if (password.any { it.isUpperCase() }) score++
    if (password.any { it.isLowerCase() }) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++

    return when {
        score >= 5 -> PasswordStrength.STRONG
        score >= 3 -> PasswordStrength.MEDIUM
        else -> PasswordStrength.WEAK
    }
}

private fun strengthColor(strength: PasswordStrength): Color = when (strength) {
    PasswordStrength.WEAK -> Color(0xFFE85555)    // 红色
    PasswordStrength.MEDIUM -> Color(0xFFF5A623)  // 橙色
    PasswordStrength.STRONG -> Color(0xFF2ECC71)  // 绿色
}

// ── 首字母彩色头像 ──
private val avatarColors = listOf(
    Color(0xFF00D4AA), Color(0xFF4A90D9), Color(0xFFE85555),
    Color(0xFFF5A623), Color(0xFF2ECC71), Color(0xFF9B59B6),
    Color(0xFF1ABC9C), Color(0xFFE67E22)
)

@Composable
private fun AvatarLetter(name: String, modifier: Modifier = Modifier) {
    val letter = name.firstOrNull()?.uppercase() ?: "?"
    val colorIndex = name.hashCode().let { (it and Int.MAX_VALUE) % avatarColors.size }
    val bgColor = avatarColors[colorIndex]

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bgColor.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = bgColor,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

// ── 强度指示点 ──
@Composable
private fun StrengthDot(strength: PasswordStrength, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(strengthColor(strength))
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordListScreen(
    items: List<PasswordItem>,
    categories: List<CategoryEntity>,
    searchQuery: String,
    selectedCategoryId: Long?,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onDelete: (PasswordItem) -> Unit,
    onEdit: (Long) -> Unit,
    onCreate: () -> Unit,
    onManageCategories: () -> Unit,
    onCopyAccount: (PasswordItem) -> Unit,
    onCopyPassword: (PasswordItem) -> Unit,
    onCopyAll: (PasswordItem) -> Unit
) {
    val visiblePasswords = remember { mutableStateMapOf<Long, Boolean>() }
    var deleteTarget by remember { mutableStateOf<PasswordItem?>(null) }

    // ── 删除确认弹窗 ──
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("确认删除", fontWeight = FontWeight.SemiBold) },
            text = {
                Text("确定要删除「${target.account}」的密码记录吗？此操作不可恢复。")
            },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(target)
                    deleteTarget = null
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("取消") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("bit Along", fontWeight = FontWeight.Bold)
                },
                actions = {
                    TextButton(onClick = onManageCategories) {
                        Text("分类管理", fontWeight = FontWeight.Medium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreate,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增密码")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // ── 搜索框 ──
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("搜索账号/网站/备注") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            // ── 分类筛选 Chip ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.material3.FilterChip(
                    onClick = { onCategorySelected(null) },
                    label = { Text("全部") },
                    selected = selectedCategoryId == null
                )
                categories.forEach { category ->
                    androidx.compose.material3.FilterChip(
                        onClick = { onCategorySelected(category.id) },
                        label = { Text(category.name) },
                        selected = selectedCategoryId == category.id
                    )
                }
            }

            if (items.isEmpty()) {
                // ── 空状态 ──
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "暂无密码记录",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "点击右下角 + 新增你的第一条密码",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                // ── 密码列表（68dp 高度项目） ──
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        val strength = evaluatePasswordStrength(item.password)
                        var showMenu by remember { mutableStateOf(false) }

                        // Card 高度约 68dp 紧凑布局
                        androidx.compose.material3.Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEdit(item.id) },
                            shape = RoundedCornerShape(12.dp),
                            colors = androidx.compose.material3.CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 首字母头像
                                AvatarLetter(item.account)

                                Spacer(Modifier.width(12.dp))

                                // 中间内容
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.account,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    // 第二行：网站/分类
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (item.website.isNotBlank()) {
                                            Text(
                                                text = item.website,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                        }

                                        // 分类标签
                                        val catName = categories.firstOrNull { it.id == item.categoryId }?.name ?: ""
                                        if (catName.isNotBlank()) {
                                            Text(
                                                text = catName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.width(8.dp))

                                // 强度指示点
                                StrengthDot(strength)

                                Spacer(Modifier.width(4.dp))

                                // 更多按钮
                                Box {
                                    IconButton(
                                        onClick = { showMenu = true },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.MoreVert, contentDescription = "更多",
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    DropdownMenu(
                                        expanded = showMenu,
                                        onDismissRequest = { showMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("复制账号", color = MaterialTheme.colorScheme.onSurface) },
                                            leadingIcon = {
                                                Icon(Icons.Outlined.ContentCopy, contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            },
                                            onClick = {
                                                showMenu = false
                                                onCopyAccount(item)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("复制密码", color = MaterialTheme.colorScheme.onSurface) },
                                            leadingIcon = {
                                                Icon(Icons.Outlined.FileCopy, contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            },
                                            onClick = {
                                                showMenu = false
                                                onCopyPassword(item)
                                            }
                                        )
                                        HorizontalDivider()
                                        DropdownMenuItem(
                                            text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                                            leadingIcon = {
                                                Icon(Icons.Default.Delete, contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error)
                                            },
                                            onClick = {
                                                showMenu = false
                                                deleteTarget = item
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
