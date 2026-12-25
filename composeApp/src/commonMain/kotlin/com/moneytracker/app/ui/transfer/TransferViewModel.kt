package com.moneytracker.app.ui.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.repository.AccountBalance
import com.moneytracker.app.data.repository.AccountRepository
import com.moneytracker.app.data.repository.CategoryRepository
import com.moneytracker.app.data.repository.TransactionRepository
import com.moneytracker.app.ui.appContainer
import com.moneytracker.app.util.CurrencyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransferForm(
    val fromAccountId: Long? = null,
    val toAccountId: Long? = null,
    val amountInput: String = "",
    val note: String = "",
    val done: Boolean = false,
)

data class TransferUiState(
    val accountBalances: List<AccountBalance> = emptyList(),
    val form: TransferForm = TransferForm(),
) {
    val accounts: List<AccountEntity>
        get() = accountBalances.map { it.account }

    /** What's actually in the "from" account right now — a transfer can never push this below zero. */
    val fromAccountBalance: Long
        get() = accountBalances.find { it.account.id == form.fromAccountId }?.balanceMillimes ?: 0

    val canConfirm: Boolean
        get() {
            if (form.fromAccountId == null || form.toAccountId == null) return false
            if (form.fromAccountId == form.toAccountId) return false
            val amount = CurrencyFormatter.parseInputToMillimes(form.amountInput)
            return amount != null && amount > 0 && amount <= fromAccountBalance
        }

    /** Non-null when the current amount would overdraw the "from" account. */
    val insufficientFundsMessage: String?
        get() {
            val amount = CurrencyFormatter.parseInputToMillimes(form.amountInput) ?: return null
            return if (amount > 0 && amount > fromAccountBalance) {
                "Not enough balance — ${CurrencyFormatter.format(fromAccountBalance)} available"
            } else {
                null
            }
        }
}

class TransferViewModel(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val form = MutableStateFlow(TransferForm())

    val uiState: StateFlow<TransferUiState> = combine(
        accountRepository.accountBalances,
        form,
    ) { balances, form ->
        val accounts = balances.map { it.account }
        val effectiveForm = if (form.fromAccountId == null && accounts.isNotEmpty()) {
            form.copy(fromAccountId = accounts.first().id)
        } else {
            form
        }
        val withTo = if (effectiveForm.toAccountId == null || effectiveForm.toAccountId == effectiveForm.fromAccountId) {
            effectiveForm.copy(toAccountId = accounts.firstOrNull { it.id != effectiveForm.fromAccountId }?.id)
        } else {
            effectiveForm
        }
        TransferUiState(accountBalances = balances, form = withTo)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransferUiState())

    fun selectFrom(accountId: Long) {
        form.update { it.copy(fromAccountId = accountId, toAccountId = if (it.toAccountId == accountId) null else it.toAccountId) }
    }

    fun selectTo(accountId: Long) {
        form.update { it.copy(toAccountId = accountId) }
    }

    fun setAmountInput(input: String) {
        form.update { it.copy(amountInput = input) }
    }

    fun setNote(note: String) {
        form.update { it.copy(note = note) }
    }

    fun confirm() {
        val state = uiState.value
        if (!state.canConfirm) return
        val fromAccount = state.accounts.find { it.id == state.form.fromAccountId } ?: return
        val toAccount = state.accounts.find { it.id == state.form.toAccountId } ?: return
        val amount = CurrencyFormatter.parseInputToMillimes(state.form.amountInput) ?: return
        viewModelScope.launch {
            val transferCategoryId = categoryRepository.categories.first().find { it.isSystemTransfer }?.id
            transactionRepository.transfer(
                fromAccount = fromAccount,
                toAccount = toAccount,
                amountMillimes = amount,
                transferCategoryId = transferCategoryId,
                note = state.form.note.ifBlank { null },
            )
            form.update { it.copy(done = true) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = appContainer()
                TransferViewModel(app.accountRepository, app.transactionRepository, app.categoryRepository)
            }
        }
    }
}
