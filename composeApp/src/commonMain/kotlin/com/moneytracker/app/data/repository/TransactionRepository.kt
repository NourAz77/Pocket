package com.moneytracker.app.data.repository

import com.moneytracker.app.data.db.dao.TransactionDao
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.TransactionEntity
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.data.db.entity.defaultPaymentMethod
import com.moneytracker.app.util.DateUtils
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val transactionDao: TransactionDao) {
    val transactions: Flow<List<TransactionEntity>> = transactionDao.getAll()

    fun recentTransactions(limit: Int): Flow<List<TransactionEntity>> = transactionDao.getRecent(limit)

    fun transactionsBetween(startMillis: Long, endMillis: Long): Flow<List<TransactionEntity>> =
        transactionDao.getBetween(startMillis, endMillis)

    suspend fun add(transaction: TransactionEntity): Long = transactionDao.insert(transaction)

    suspend fun update(transaction: TransactionEntity) = transactionDao.update(transaction)

    suspend fun delete(transaction: TransactionEntity) = transactionDao.delete(transaction)

    suspend fun deleteById(id: Long) = transactionDao.deleteById(id)

    suspend fun getById(id: Long): TransactionEntity? = transactionDao.getById(id)

    /** Moves money between two of the user's own accounts — recorded as a linked expense/income pair, never touched separately. */
    suspend fun transfer(
        fromAccount: AccountEntity,
        toAccount: AccountEntity,
        amountMillimes: Long,
        transferCategoryId: Long?,
        note: String?,
    ) {
        val timestamp = DateUtils.nowMillis()
        val expenseLeg = TransactionEntity(
            accountId = fromAccount.id,
            categoryId = transferCategoryId,
            type = TransactionType.EXPENSE,
            paymentMethod = fromAccount.type.defaultPaymentMethod(),
            amountMillimes = amountMillimes,
            timestamp = timestamp,
            note = note,
        )
        val incomeLeg = TransactionEntity(
            accountId = toAccount.id,
            categoryId = transferCategoryId,
            type = TransactionType.INCOME,
            paymentMethod = toAccount.type.defaultPaymentMethod(),
            amountMillimes = amountMillimes,
            timestamp = timestamp,
            note = note,
        )
        transactionDao.insertTransferPair(expenseLeg, incomeLeg)
    }
}
