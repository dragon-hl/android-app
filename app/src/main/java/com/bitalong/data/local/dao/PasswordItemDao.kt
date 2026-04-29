package com.bitalong.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.bitalong.data.local.entity.PasswordItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordItemDao {
    @Query(
        """
        SELECT * FROM password_items
        WHERE (:categoryId IS NULL OR categoryId = :categoryId)
          AND (
            :query = '' OR account LIKE '%' || :query || '%'
            OR website LIKE '%' || :query || '%'
            OR hint LIKE '%' || :query || '%'
            OR note LIKE '%' || :query || '%'
          )
        ORDER BY updatedAt DESC
        """
    )
    fun observeItems(query: String, categoryId: Long?): Flow<List<PasswordItemEntity>>

    @Query("SELECT * FROM password_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PasswordItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PasswordItemEntity): Long

    @Update
    suspend fun update(item: PasswordItemEntity)

    @Query("DELETE FROM password_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE password_items SET categoryId = :newCategoryId WHERE categoryId = :fromCategoryId")
    suspend fun reassignCategory(fromCategoryId: Long, newCategoryId: Long)

    @Query("SELECT * FROM password_items")
    suspend fun getAll(): List<PasswordItemEntity>
}
