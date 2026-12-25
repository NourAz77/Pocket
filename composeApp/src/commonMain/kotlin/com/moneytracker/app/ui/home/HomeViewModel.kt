package com.moneytracker.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.moneytracker.app.data.db.entity.AccountType
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.data.repository.AccountBalance
import com.moneytracker.app.data.repository.AccountRepository
import com.moneytracker.app.data.repository.CategoryRepository
import com.moneytracker.app.data.repository.TicketDenominationRepository
import com.moneytracker.app.data.repository.TransactionRepository
import com.moneytracker.app.ui.components.TransactionUi
import com.moneytracker.app.ui.components.toUiList
import com.moneytracker.app.ui.appContainer
import com.moneytracker.app.util.CurrencyFormatter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val totalBalanceMillimes: Long = 0,
    val accountBalances: List<AccountBalance> = emptyList(),
    val recentTransactions: List<TransactionUi> = emptyList(),
    val ticketSummaries: Map<Long, String?> = emptyMap(),
)

class HomeViewModel(
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    ticketDenominationRepository: TicketDenominationRepository,
) : ViewModel() {

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch { transactionRepository.deleteById(transactionId) }
    }

    private val ticketDataFlow = combine(
        ticketDenominationRepository.all,
        transactionRepository.transactions,
    ) { denominations, transactions -> denominations to transactions }

    val uiState: StateFlow<HomeUiState> = combine(
        accountRepository.accountBalances,
        transactionRepository.recentTransactions(15),
        categoryRepository.categories,
        accountRepository.accounts,
        ticketDataFlow,
    ) { balances, recent, categories, accounts, (denominations, allTransactions) ->
        val ticketSummaries = accounts
            .filter { it.type == AccountType.TICKETS }
            .associate { account ->
                val accountDenominations = denominations.filter { it.accountId == account.id }.sortedBy { it.sortOrder }
                val parts = accountDenominations.mapNotNull { denomination ->
                    val count = allTransactions
                        .filter { it.ticketDenominationId == denomination.id }
                        .sumOf { tx -> if (tx.type == TransactionType.INCOME) (tx.ticketQuantity ?: 0) else -(tx.ticketQuantity ?: 0) }
                    "$count × ${CurrencyFormatter.format(denomination.faceValueMillimes)}"
                }
                account.id to parts.takeIf { it.isNotEmpty() }?.joinToString(", ")
            }
        HomeUiState(
            totalBalanceMillimes = balances.sumOf { it.balanceMillimes },
            accountBalances = balances,
            recentTransactions = recent.toUiList(categories, accounts),
            ticketSummaries = ticketSummaries,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = appContainer()
                HomeViewModel(
                    app.accountRepository,
                    app.categoryRepository,
                    app.transactionRepository,
                    app.ticketDenominationRepository,
                )
            }
        }
    }
}
