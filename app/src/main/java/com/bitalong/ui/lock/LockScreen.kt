package com.bitalong.ui.lock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── 徽标：几何锁形图标 ──
@Composable
fun LockIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "⬡",
            fontSize = 36.sp,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// ── 水平抖动动画 ──
@Composable
fun ShakeAnimation(
    trigger: Boolean,
    content: @Composable () -> Unit
) {
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger) {
            // 8dp 振幅，300ms
            val amplitude = 8f
            offsetX.animateTo(-amplitude, animationSpec = tween(50, easing = FastOutLinearInEasing))
            offsetX.animateTo(amplitude, animationSpec = tween(50))
            offsetX.animateTo(-amplitude * 0.6f, animationSpec = tween(50))
            offsetX.animateTo(amplitude * 0.6f, animationSpec = tween(50))
            offsetX.animateTo(-amplitude * 0.3f, animationSpec = tween(50))
            offsetX.animateTo(0f, animationSpec = tween(50))
        }
    }

    Box(modifier = Modifier.padding(start = offsetX.value.dp)) {
        content()
    }
}

@Composable
fun SetupPinScreen(
    pin: String,
    confirmPin: String,
    error: String?,
    onPinChange: (String) -> Unit,
    onConfirmPinChange: (String) -> Unit,
    onConfirm: () -> Unit
) {
    LockContent(
        title = "设置PIN码",
        subtitle = "设置4-6位数字PIN码保护你的密码",
        error = error,
        buttonText = "保存并进入",
        onAction = onConfirm
    ) {
        PinTextField(
            value = pin,
            onValueChange = onPinChange,
            label = "输入PIN"
        )
        Spacer(Modifier.height(4.dp))
        PinTextField(
            value = confirmPin,
            onValueChange = onConfirmPinChange,
            label = "确认PIN"
        )
    }
}

@Composable
fun VerifyPinScreen(
    pin: String,
    error: String?,
    onPinChange: (String) -> Unit,
    onVerify: () -> Unit
) {
    val hasError = error != null && error.contains("错误")

    LockContent(
        title = "输入PIN解锁",
        subtitle = "10分钟内免重复输入",
        error = error,
        buttonText = "解锁",
        onAction = onVerify,
        shake = hasError
    ) {
        PinTextField(
            value = pin,
            onValueChange = onPinChange,
            label = "PIN"
        )
    }
}

@Composable
private fun PinTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { newVal ->
                val filtered = newVal.filter { it.isDigit() }.take(6)
                onValueChange(filtered)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            label = { Text(label) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                letterSpacing = 8.sp,
                textAlign = TextAlign.Center
            )
        )

        // 覆盖显示圆点（更美观的圆点效果）
        if (value.isNotEmpty()) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(value.length) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun LockContent(
    title: String,
    subtitle: String = "",
    error: String?,
    buttonText: String,
    onAction: () -> Unit,
    shake: Boolean = false,
    fields: @Composable () -> Unit
) {
    ShakeAnimation(trigger = shake) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background) // 全屏深色背景
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App 徽标
            LockIcon()

            Spacer(Modifier.height(24.dp))

            // App 名称
            Text(
                text = "bit Along",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(28.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                fields()
            }

            if (error != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(buttonText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
