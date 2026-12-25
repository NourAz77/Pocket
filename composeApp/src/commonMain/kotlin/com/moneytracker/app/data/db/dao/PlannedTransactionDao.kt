package com.moneytracker.app.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.moneytracker.app.data.db.entity.PlannedTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannedTransactionDao {
    @Query("SELECT * FROM planned_transactions ORDER BY timestamp DESC")
    fun getAll(): Flow<List<PlannedTransactionEntity>>

    @Insert
    suspend fun insert(transaction: PlannedTransactionEntity): Long

    @Insert
    suspend fun insertAll(transactions: List<PlannedTransactionEntity>)

    @Delete
    suspend fun delete(transaction: PlannedTransactionEntity)

    @Query("DELETE FROM planned_transactions")
    suspend fun clearAll()
}
