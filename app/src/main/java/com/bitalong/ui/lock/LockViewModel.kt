package com.bitalong.ui.lock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.bitalong.security.PinManager

class LockViewModel(private val pinManager: PinManager) : ViewModel() {
    var pinInput by mutableStateOf("")
    var pinConfirmInput by mutableStateOf("")
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // PIN 10 分钟免输入
    private var lastUnlockTime = 0L
    private val unlockTimeout = 10 * 60 * 1000L

    // ── 安全规范：5次失败冷却30s ──
    private var failCount = 0
    private var cooldownUntil = 0L
    var isCooldown by mutableStateOf(false)
        private set

    fun hasPin(): Boolean = pinManager.hasPin()

    fun isSessionActive(): Boolean {
        if (!hasPin()) return true
        return System.currentTimeMillis() - lastUnlockTime < unlockTimeout
    }

    fun markUnlocked() {
        lastUnlockTime = System.currentTimeMillis()
        pinInput = ""
    }

    fun invalidateSession() {
        lastUnlockTime = 0
    }

    // ── 规范要求：离开App 60s后触发锁屏 ──
    private var lastOnPauseTime = 0L
    private val autoLockTimeout = 60 * 1000L // 60秒

    fun onAppPaused() {
        lastOnPauseTime = System.currentTimeMillis()
    }

    fun onAppResumed(): Boolean {
        if (!hasPin()) return true
        // 如果已经 unlock 且离开超过60s，需要重新锁定
        if (lastUnlockTime > 0 && lastOnPauseTime > lastUnlockTime) {
            if (System.currentTimeMillis() - lastOnPauseTime >= autoLockTimeout) {
                invalidateSession()
                return false
            }
        }
        return isSessionActive()
    }

    fun onPinInputChanged(value: String) {
        pinInput = value.filter(Char::isDigit).take(6)
        errorMessage = null
    }

    fun onPinConfirmChanged(value: String) {
        pinConfirmInput = value.filter(Char::isDigit).take(6)
        errorMessage = null
    }

    fun setupPin(): Boolean {
        if (pinInput.length < 4) {
            errorMessage = "PIN至少4位数字"
            return false
        }
        if (pinInput != pinConfirmInput) {
            errorMessage = "两次输入不一致"
            return false
        }
        pinManager.setPin(pinInput)
        pinInput = ""
        pinConfirmInput = ""
        markUnlocked()
        return true
    }

    fun verifyPin(): Boolean {
        // 检查冷却
        if (isCooldown) {
            val remaining = (cooldownUntil - System.currentTimeMillis()) / 1000
            if (remaining > 0) {
                errorMessage = "请 ${remaining} 秒后再试"
                return false
            }
            isCooldown = false
            failCount = 0
        }

        if (pinInput.length < 4) {
            errorMessage = "请输入正确PIN"
            return false
        }

        val success = pinManager.verifyPin(pinInput)
        if (!success) {
            failCount++
            pinInput = ""
            if (failCount >= 5) {
                isCooldown = true
                cooldownUntil = System.currentTimeMillis() + 30_000L // 30s冷却
                errorMessage = "错误次数过多，请30秒后再试"
            } else {
                errorMessage = "PIN错误 (${failCount}/5)"
            }
            return false
        }

        // 成功
        failCount = 0
        isCooldown = false
        cooldownUntil = 0L
        pinInput = ""
        markUnlocked()
        return true
    }
}
