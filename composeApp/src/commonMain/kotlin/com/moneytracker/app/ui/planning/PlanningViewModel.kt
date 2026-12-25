package com.moneytracker.app.ui.planning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.CategoryEntity
import com.moneytracker.app.data.db.entity.PlannedTransactionEntity
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.data.repository.AccountBalance
import com.moneytracker.app.data.repository.AccountRepository
import com.moneytracker.app.data.repository.CategoryRepository
import com.moneytracker.app.data.repository.PlanningRepository
import com.moneytracker.app.ui.appContainer
import com.moneytracker.app.util.CurrencyFormatter
import com.moneytracker.app.util.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlannedItemUi(
    val entity: PlannedTransactionEntity,
    val accountName: String,
    val categoryName: String,
    val categoryIconKey: String,
)

data class PlanningUiState(
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val realBalances: List<AccountBalance> = emptyList(),
    val projectedBalances: List<AccountBalance> = emptyList(),
    val plannedItems: List<PlannedItemUi> = emptyList(),
)

class PlanningViewModel(
    private val planningRepository: PlanningRepository,
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
) : ViewModel() {

    val uiState: StateFlow<PlanningUiState> = combine(
        accountRepository.accounts,
        categoryRepository.categories,
        accountRepository.accountBalances,
        planningRepository.projectedBalances,
        planningRepository.plannedTransactions,
    ) { accounts, categories, real, projected, planned ->
        PlanningUiState(
            accounts = accounts,
            categories = categories,
            realBalances = real,
            projectedBalances = projected,
            plannedItems = planned.map { item ->
                PlannedItemUi(
                    entity = item,
                    accountName = accounts.find { it.id == item.accountId }?.name ?: "—",
                    categoryName = categories.find { it.id == item.categoryId }?.name ?: "Other",
                    categoryIconKey = categories.find { it.id == item.categoryId }?.icon ?: "more_horiz",
                )
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlanningUiState())

    fun addDraft(type: TransactionType, accountId: Long, categoryId: Long, amountInput: String, note: String?) {
        val amount = CurrencyFormatter.parseInputToMillimes(amountInput) ?: return
        if (amount <= 0) return
        viewModelScope.launch {
            planningRepository.addPlanned(
                PlannedTransactionEntity(
                    accountId = accountId,
                    categoryId = categoryId,
                    type = type,
                    paymentMethod = com.moneytracker.app.data.db.entity.PaymentMethod.CASH,
                    amountMillimes = amount,
                    timestamp = DateUtils.nowMillis(),
                    note = note?.ifBlank { null },
                ),
            )
        }
    }

    fun removeDraft(item: PlannedItemUi) {
        viewModelScope.launch { planningRepository.deletePlanned(item.entity) }
    }

    fun clearAll() {
        viewModelScope.launch { planningRepository.clearAll() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = appContainer()
                PlanningViewModel(app.planningRepository, app.accountRepository, app.categoryRepository)
            }
        }
    }
}
