package com.bitalong.data.repo

import com.bitalong.data.local.dao.CategoryDao
import com.bitalong.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val categoryDao: CategoryDao) {
    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeCategories()

    suspend fun seedDefaultsIfNeeded() {
        if (categoryDao.count() > 0) return
        categoryDao.insertAll(
            listOf(
                CategoryEntity(name = "银行卡密码", isDefault = true),
                CategoryEntity(name = "APP密码", isDefault = true),
                CategoryEntity(name = "游戏密码", isDefault = true),
                CategoryEntity(name = "网站密码", isDefault = true)
            )
        )
    }

    suspend fun addCategory(name: String) {
        categoryDao.insert(CategoryEntity(name = name.trim(), isDefault = false))
    }

    suspend fun updateCategory(category: CategoryEntity) = categoryDao.update(category)

    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.delete(category)
}
