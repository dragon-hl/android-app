package com.bitalong.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bitalong.data.local.dao.CategoryDao
import com.bitalong.data.local.dao.PasswordItemDao
import com.bitalong.data.local.entity.CategoryEntity
import com.bitalong.data.local.entity.PasswordItemEntity

@Database(
    entities = [CategoryEntity::class, PasswordItemEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun passwordItemDao(): PasswordItemDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "password_manager.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
        }
    }
}
