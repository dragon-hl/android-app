package com.bitalong.data.repo

import com.bitalong.data.local.dao.PasswordItemDao
import com.bitalong.data.local.entity.PasswordItemEntity
import com.bitalong.security.CryptoManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class PasswordItem(
    val id: Long = 0,
    val categoryId: Long,
    val account: String,
    val password: String,
    val website: String = "",
    val hint: String = "",
    val note: String = "",
    val createdAt: Long,
    val updatedAt: Long
)

class PasswordRepository(
    private val dao: PasswordItemDao,
    private val cryptoManager: CryptoManager
) {
    fun observeItems(query: String, categoryId: Long?): Flow<List<PasswordItem>> =
        dao.observeItems(query.trim(), categoryId).map { list -> list.map(::toDomain) }

    suspend fun getById(id: Long): PasswordItem? = dao.getById(id)?.let(::toDomain)

    suspend fun insertOrUpdate(item: PasswordItem) {
        val now = System.currentTimeMillis()
        if (item.id == 0L) {
            dao.insert(
                PasswordItemEntity(
                    categoryId = item.categoryId,
                    account = item.account.trim(),
                    passwordCiphertext = cryptoManager.encrypt(item.password),
                    website = item.website.trim(),
                    hint = item.hint.trim(),
                    note = item.note.trim(),
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            dao.update(
                PasswordItemEntity(
                    id = item.id,
                    categoryId = item.categoryId,
                    account = item.account.trim(),
                    passwordCiphertext = cryptoManager.encrypt(item.password),
                    website = item.website.trim(),
                    hint = item.hint.trim(),
                    note = item.note.trim(),
                    createdAt = item.createdAt,
                    updatedAt = now
                )
            )
        }
    }

    suspend fun delete(item: PasswordItem) {
        dao.deleteById(item.id)
    }

    suspend fun reassignCategory(fromCategoryId: Long, toCategoryId: Long) {
        dao.reassignCategory(fromCategoryId, toCategoryId)
    }

    private fun toDomain(entity: PasswordItemEntity): PasswordItem {
        return PasswordItem(
            id = entity.id,
            categoryId = entity.categoryId,
            account = entity.account,
            password = cryptoManager.decrypt(entity.passwordCiphertext),
            website = entity.website,
            hint = entity.hint,
            note = entity.note,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
}
