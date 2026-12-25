package com.moneytracker.app.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.moneytracker.app.data.db.entity.TicketDenominationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketDenominationDao {
    @Query("SELECT * FROM ticket_denominations ORDER BY accountId, sortOrder ASC")
    fun getAll(): Flow<List<TicketDenominationEntity>>

    @Query("SELECT * FROM ticket_denominations WHERE accountId = :accountId ORDER BY sortOrder ASC")
    fun getForAccount(accountId: Long): Flow<List<TicketDenominationEntity>>

    @Insert
    suspend fun insert(denomination: TicketDenominationEntity): Long

    @Insert
    suspend fun insertAll(denominations: List<TicketDenominationEntity>)

    @Delete
    suspend fun delete(denomination: TicketDenominationEntity)

    @Query("DELETE FROM ticket_denominations")
    suspend fun deleteAll()
}
