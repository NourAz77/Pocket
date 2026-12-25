package com.moneytracker.app.data.repository

import com.moneytracker.app.data.db.dao.TicketDenominationDao
import com.moneytracker.app.data.db.entity.TicketDenominationEntity
import kotlinx.coroutines.flow.Flow

class TicketDenominationRepository(private val ticketDenominationDao: TicketDenominationDao) {
    val all: Flow<List<TicketDenominationEntity>> = ticketDenominationDao.getAll()

    fun forAccount(accountId: Long): Flow<List<TicketDenominationEntity>> =
        ticketDenominationDao.getForAccount(accountId)

    suspend fun add(accountId: Long, faceValueMillimes: Long, sortOrder: Int): Long =
        ticketDenominationDao.insert(
            TicketDenominationEntity(accountId = accountId, faceValueMillimes = faceValueMillimes, sortOrder = sortOrder),
        )

    suspend fun delete(denomination: TicketDenominationEntity) = ticketDenominationDao.delete(denomination)
}
