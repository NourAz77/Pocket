package com.moneytracker.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.CategoryEntity
import com.moneytracker.app.data.db.entity.PaymentMethod
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.data.repository.AccountRepository
import com.moneytracker.app.data.repository.CategoryRepository
import com.moneytracker.app.data.repository.TransactionRepository
import com.moneytracker.app.ui.components.TransactionUi
import com.moneytracker.app.ui.components.toUiList
import com.moneytracker.app.ui.appContainer
import com.moneytracker.app.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryFilters(
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val paymentMethod: PaymentMethod? = null,
    val type: TransactionType? = null,
)

data class DayGroup(val dateMillis: Long, val transactions: List<TransactionUi>, val netMillimes: Long)

data class HistoryUiState(
    val groups: List<DayGroup> = emptyList(),
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val filters: HistoryFilters = HistoryFilters(),
)

class HistoryViewModel(
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
) : ViewModel() {

    private val filters = MutableStateFlow(HistoryFilters())

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch { transactionRepository.deleteById(transactionId) }
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        transactionRepository.transactions,
        categoryRepository.categories,
        accountRepository.accounts,
        filters,
    ) { transactions, categories, accounts, filters ->
        val filtered = transactions.filter { tx ->
            (filters.accountId == null || tx.accountId == filters.accountId) &&
                (filters.categoryId == null || tx.categoryId == filters.categoryId) &&
                (filters.paymentMethod == null || tx.paymentMethod == filters.paymentMethod) &&
                (filters.type == null || tx.type == filters.type)
        }
        val groups = filtered
            .groupBy { DateUtils.toLocalDate(it.timestamp) }
            .entries
            .sortedByDescending { it.key }
            .map { (_, txs) ->
                val ui = txs.toUiList(categories, accounts)
                val net = txs.sumOf { if (it.type == TransactionType.INCOME) it.amountMillimes else -it.amountMillimes }
                DayGroup(dateMillis = txs.first().timestamp, transactions = ui, netMillimes = net)
            }
        HistoryUiState(groups = groups, accounts = accounts, categories = categories, filters = filters)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HistoryUiState())

    fun setAccountFilter(accountId: Long?) = filters.update { it.copy(accountId = accountId) }
    fun setCategoryFilter(categoryId: Long?) = filters.update { it.copy(categoryId = categoryId) }
    fun setPaymentMethodFilter(method: PaymentMethod?) = filters.update { it.copy(paymentMethod = method) }
    fun setTypeFilter(type: TransactionType?) = filters.update { it.copy(type = type) }
    fun clearFilters() = filters.update { HistoryFilters() }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = appContainer()
                HistoryViewModel(app.accountRepository, app.categoryRepository, app.transactionRepository)
            }
        }
    }
}
