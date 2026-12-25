package com.moneytracker.app.data.repository

import com.moneytracker.app.data.db.SeedData
import com.moneytracker.app.data.db.dao.CategoryDao
import com.moneytracker.app.data.db.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val categoryDao: CategoryDao) {
    val categories: Flow<List<CategoryEntity>> = categoryDao.getAll()

    suspend fun add(category: CategoryEntity): Long = categoryDao.insert(category)

    suspend fun update(category: CategoryEntity) = categoryDao.update(category)

    suspend fun delete(category: CategoryEntity) = categoryDao.delete(category)

    suspend fun ensureSeeded() {
        if (categoryDao.count() == 0) {
            categoryDao.insertAll(SeedData.defaultCategories())
        }
    }
}
