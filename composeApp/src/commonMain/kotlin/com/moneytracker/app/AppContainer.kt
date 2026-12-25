package com.moneytracker.app

import com.moneytracker.app.data.db.AppDatabase
import com.moneytracker.app.data.db.entity.AccountType
import com.moneytracker.app.data.repository.AccountRepository
import com.moneytracker.app.data.repository.BackupRepository
import com.moneytracker.app.data.repository.CategoryRepository
import com.moneytracker.app.data.repository.PlanningRepository
import com.moneytracker.app.data.repository.TicketDenominationRepository
import com.moneytracker.app.data.repository.TransactionRepository
import com.moneytracker.app.data.security.SecurityRepository
import com.moneytracker.app.platform.SecureStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Manual dependency container shared by Android and iOS. Each platform calls [initialize] once at startup. */
class AppContainer(
    databaseFactory: () -> AppDatabase,
    secureStoreFactory: () -> SecureStore,
) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val database: AppDatabase by lazy(databaseFactory)

    val accountRepository: AccountRepository by lazy {
        AccountRepository(database.accountDao(), database.transactionDao())
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database.categoryDao())
    }

    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(database.transactionDao())
    }

    val ticketDenominationRepository: TicketDenominationRepository by lazy {
        TicketDenominationRepository(database.ticketDenominationDao())
    }

    val planningRepository: PlanningRepository by lazy {
        PlanningRepository(database.plannedTransactionDao(), accountRepository)
    }

    val securityRepository: SecurityRepository by lazy { SecurityRepository(secureStoreFactory()) }

    val backupRepository: BackupRepository by lazy { BackupRepository(database) }

    private fun seedDefaults() {
        applicationScope.launch {
            val seededAccounts = accountRepository.ensureSeeded()
            categoryRepository.ensureSeeded()
            seededAccounts.find { it.type == AccountType.TICKETS }?.let { ticketsAccount ->
                ticketDenominationRepository.add(ticketsAccount.id, faceValueMillimes = 7_000, sortOrder = 0)
                ticketDenominationRepository.add(ticketsAccount.id, faceValueMillimes = 9_000, sortOrder = 1)
            }
        }
    }

    companion object {
        private var _instance: AppContainer? = null

        val instance: AppContainer
            get() = checkNotNull(_instance) { "AppContainer.initialize() must be called at app startup" }

        fun initialize(databaseFactory: () -> AppDatabase, secureStoreFactory: () -> SecureStore) {
            if (_instance != null) return
            _instance = AppContainer(databaseFactory, secureStoreFactory).also { it.seedDefaults() }
        }
    }
}
