package com.bitalong.ui

import android.content.Context
import com.bitalong.data.local.AppDatabase
import com.bitalong.data.repo.CategoryRepository
import com.bitalong.data.repo.PasswordRepository
import com.bitalong.security.CryptoManager
import com.bitalong.security.PinManager

class AppContainer(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val cryptoManager = CryptoManager()
    val pinManager = PinManager(context)
    val categoryRepository = CategoryRepository(db.categoryDao())
    val passwordRepository = PasswordRepository(db.passwordItemDao(), cryptoManager)
}
