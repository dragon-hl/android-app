package com.bitalong.ui.password

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitalong.data.local.entity.CategoryEntity
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordEditScreen(
    title: String,
    categories: List<CategoryEntity>,
    selectedCategoryId: Long?,
    account: String,
    password: String,
    website: String,
    hint: String,
    note: String,
    error: String?,
    onCategoryChanged: (Long) -> Unit,
    onAccountChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onWebsiteChanged: (String) -> Unit,
    onHintChanged: (String) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSave: () -> Unit
) {
    val expanded = remember { mutableStateOf(false) }
    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }
    var passwordVisible by remember { mutableStateOf(false) }

    // ── 密码生成器状态 ──
    var showGenerator by remember { mutableStateOf(false) }
    var genLength by remember { mutableFloatStateOf(16f) }
    var genUpper by remember { mutableStateOf(true) }
    var genLower by remember { mutableStateOf(true) }
    var genDigits by remember { mutableStateOf(true) }
    var genSymbols by remember { mutableStateOf(false) }

    // ── 密码生成器 BottomSheet ──
    if (showGenerator) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showGenerator = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            PasswordGeneratorSheet(
                length = genLength,
                onLengthChange = { genLength = it },
                useUpper = genUpper,
                onUpperChange = { genUpper = it },
                useLower = genLower,
                onLowerChange = { genLower = it },
                useDigits = genDigits,
                onDigitsChange = { genDigits = it },
                useSymbols = genSymbols,
                onSymbolsChange = { genSymbols = it },
                onGenerate = {
                    val generated = generatePassword(
                        length = genLength.toInt().coerceIn(8, 32),
                        useUpper = genUpper,
                        useLower = genLower,
                        useDigits = genDigits,
                        useSymbols = genSymbols
                    )
                    onPasswordChanged(generated)
                    showGenerator = false
                },
                onDismiss = { showGenerator = false }
            )
        }
    }

    val isFormValid = selectedCategoryId != null && account.isNotBlank() && password.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 滚动表单区域
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium
            )

            // ── 分类选择 ──
            ExposedDropdownMenuBox(
                expanded = expanded.value,
                onExpandedChange = { expanded.value = !expanded.value }
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth(),
                    value = selectedCategory?.name ?: "请选择分类",
                    onValueChange = {},
                    label = { Text("分类") },
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded.value) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
                DropdownMenu(
                    expanded = expanded.value,
                    onDismissRequest = { expanded.value = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = {
                                onCategoryChanged(category.id)
                                expanded.value = false
                            }
                        )
                    }
                }
            }

            // ── 账号 ──
            OutlinedTextField(
                value = account,
                onValueChange = onAccountChanged,
                label = { Text("用户名/账号*") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            // ── 密码（内嵌生成按钮） ──
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChanged,
                label = { Text("密码*") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors(),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                trailingIcon = {
                    Row {
                        // 生成按钮
                        IconButton(onClick = { showGenerator = true }) {
                            Icon(Icons.Default.Casino, contentDescription = "生成密码",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                        // 可见切换
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "切换可见",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )

            // ── 网站 ──
            OutlinedTextField(
                value = website,
                onValueChange = onWebsiteChanged,
                label = { Text("网站") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next)
            )

            // ── 提示词 ──
            OutlinedTextField(
                value = hint,
                onValueChange = onHintChanged,
                label = { Text("提示词") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            // ── 备注 ──
            OutlinedTextField(
                value = note,
                onValueChange = onNoteChanged,
                label = { Text("备注") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )

            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // ── 底部固定保存按钮 ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = isFormValid,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                )
            ) {
                Text("保存", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PasswordGeneratorSheet(
    length: Float,
    onLengthChange: (Float) -> Unit,
    useUpper: Boolean,
    onUpperChange: (Boolean) -> Unit,
    useLower: Boolean,
    onLowerChange: (Boolean) -> Unit,
    useDigits: Boolean,
    onDigitsChange: (Boolean) -> Unit,
    useSymbols: Boolean,
    onSymbolsChange: (Boolean) -> Unit,
    onGenerate: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "密码生成器",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Medium
        )

        HorizontalDivider()

        // 长度滑块
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("长度", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "${length.toInt()} 位",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = length,
                onValueChange = onLengthChange,
                valueRange = 8f..32f,
                steps = 23,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 字符类型复选
        Text("包含字符类型", style = MaterialTheme.typography.bodyMedium)
        CheckOption("大写字母 (A-Z)", useUpper, onUpperChange)
        CheckOption("小写字母 (a-z)", useLower, onLowerChange)
        CheckOption("数字 (0-9)", useDigits, onDigitsChange)
        CheckOption("符号 (!@#\$%^&*)", useSymbols, onSymbolsChange)

        Spacer(Modifier.height(8.dp))

        // 实时预览
        val preview = remember(length.toInt(), useUpper, useLower, useDigits, useSymbols) {
            generatePassword(length.toInt().coerceIn(8, 32), useUpper, useLower, useDigits, useSymbols)
        }
        Text(
            text = "预览",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = preview,
            style = MaterialTheme.typography.bodyLarge.copy(
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    RoundedCornerShape(8.dp)
                )
                .padding(12.dp)
        )

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f)
            ) { Text("取消") }
            Button(
                onClick = onGenerate,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) { Text("使用此密码") }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CheckOption(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    cursorColor = MaterialTheme.colorScheme.primary,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
)

private fun generatePassword(
    length: Int,
    useUpper: Boolean,
    useLower: Boolean,
    useDigits: Boolean,
    useSymbols: Boolean
): String {
    val upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val lower = "abcdefghijklmnopqrstuvwxyz"
    val digits = "0123456789"
    val symbols = "!@#\$%^&*()-_=+[]{}|;:,.<>?"

    val pool = buildString {
        if (useUpper) append(upper)
        if (useLower) append(lower)
        if (useDigits) append(digits)
        if (useSymbols) append(symbols)
    }

    if (pool.isEmpty()) return ""

    // 确保每种选中类型至少包含一个字符
    val result = mutableListOf<Char>()
    if (useUpper) result.add(upper.random())
    if (useLower) result.add(lower.random())
    if (useDigits) result.add(digits.random())
    if (useSymbols) result.add(symbols.random())

    // 补充剩余长度
    while (result.size < length) {
        result.add(pool.random())
    }

    return result.shuffled().joinToString("")
}
