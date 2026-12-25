package com.moneytracker.app.data.repository

import com.moneytracker.app.data.db.SeedData
import com.moneytracker.app.data.db.dao.AccountDao
import com.moneytracker.app.data.db.dao.TransactionDao
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.AccountType
import com.moneytracker.app.data.db.entity.TransactionEntity
import com.moneytracker.app.data.db.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class AccountBalance(val account: AccountEntity, val balanceMillimes: Long)

class AccountRepository(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
) {
    val accounts: Flow<List<AccountEntity>> = accountDao.getAll()

    val accountBalances: Flow<List<AccountBalance>> =
        combine(accountDao.getAll(), transactionDao.getAll()) { accounts, transactions ->
            accounts.map { account -> AccountBalance(account, balanceFor(account, transactions)) }
        }

    suspend fun addAccount(name: String, type: AccountType, colorHex: String, initialBalanceMillimes: Long = 0): Long {
        return accountDao.insert(
            AccountEntity(
                name = name,
                type = type,
                initialBalanceMillimes = initialBalanceMillimes,
                colorHex = colorHex,
            ),
        )
    }

    suspend fun deleteAccount(account: AccountEntity) {
        accountDao.delete(account)
    }

    suspend fun updateAccount(
        account: AccountEntity,
        newName: String,
        newInitialBalanceMillimes: Long,
        colorHex: String,
    ) {
        accountDao.update(
            account.copy(name = newName, initialBalanceMillimes = newInitialBalanceMillimes, colorHex = colorHex),
        )
    }

    /** Returns the seeded accounts (with generated ids) if this was a fresh install, or an empty list otherwise. */
    suspend fun ensureSeeded(): List<AccountEntity> {
        if (accountDao.count() != 0) return emptyList()
        return SeedData.defaultAccounts().map { account ->
            val id = accountDao.insert(account)
            account.copy(id = id)
        }
    }

    private fun balanceFor(account: AccountEntity, transactions: List<TransactionEntity>): Long {
        val delta = transactions
            .asSequence()
            .filter { it.accountId == account.id }
            .sumOf { if (it.type == TransactionType.INCOME) it.amountMillimes else -it.amountMillimes }
        return account.initialBalanceMillimes + delta
    }
}
