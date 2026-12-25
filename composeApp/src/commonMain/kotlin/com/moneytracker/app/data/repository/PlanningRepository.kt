package com.moneytracker.app.data.repository

import com.moneytracker.app.data.db.dao.PlannedTransactionDao
import com.moneytracker.app.data.db.entity.PlannedTransactionEntity
import com.moneytracker.app.data.db.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class PlanningRepository(
    private val plannedTransactionDao: PlannedTransactionDao,
    accountRepository: AccountRepository,
) {
    val plannedTransactions: Flow<List<PlannedTransactionEntity>> = plannedTransactionDao.getAll()

    /** Real account balances with all draft planned transactions layered on top. Never touches the real ledger. */
    val projectedBalances: Flow<List<AccountBalance>> =
        combine(accountRepository.accountBalances, plannedTransactionDao.getAll()) { balances, planned ->
            balances.map { balance ->
                val delta = planned
                    .asSequence()
                    .filter { it.accountId == balance.account.id }
                    .sumOf { if (it.type == TransactionType.INCOME) it.amountMillimes else -it.amountMillimes }
                balance.copy(balanceMillimes = balance.balanceMillimes + delta)
            }
        }

    suspend fun addPlanned(transaction: PlannedTransactionEntity): Long = plannedTransactionDao.insert(transaction)

    suspend fun deletePlanned(transaction: PlannedTransactionEntity) = plannedTransactionDao.delete(transaction)

    suspend fun clearAll() = plannedTransactionDao.clearAll()
}
