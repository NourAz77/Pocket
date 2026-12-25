package com.moneytracker.app.ui.addtransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.AccountType
import com.moneytracker.app.data.db.entity.CategoryEntity
import com.moneytracker.app.data.db.entity.PaymentMethod
import com.moneytracker.app.data.db.entity.TicketDenominationEntity
import com.moneytracker.app.data.db.entity.TransactionEntity
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.data.db.entity.applyTicketReduction
import com.moneytracker.app.data.db.entity.defaultPaymentMethod
import com.moneytracker.app.data.repository.AccountBalance
import com.moneytracker.app.data.repository.AccountRepository
import com.moneytracker.app.data.repository.CategoryRepository
import com.moneytracker.app.data.repository.TicketDenominationRepository
import com.moneytracker.app.data.repository.TransactionRepository
import com.moneytracker.app.ui.appContainer
import com.moneytracker.app.util.CurrencyFormatter
import com.moneytracker.app.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddTransactionForm(
    val type: TransactionType = TransactionType.EXPENSE,
    val amountInput: String = "",
    val selectedAccountId: Long? = null,
    val selectedCategoryId: Long? = null,
    val selectedDenominationId: Long? = null,
    val ticketQuantityInput: String = "1",
    val billTargetInput: String = "",
    /** Only meaningful while paying (expense) with tickets — some merchants only credit a reduced amount. */
    val reductionPercentInput: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val paymentMethodManuallySet: Boolean = false,
    val dateMillis: Long = DateUtils.nowMillis(),
    val note: String = "",
    val saved: Boolean = false,
) {
    val ticketQuantity: Int
        get() = ticketQuantityInput.toIntOrNull() ?: 0

    val reductionPercent: Int
        get() = reductionPercentInput.toIntOrNull()?.coerceIn(0, 100) ?: 0
}

data class AddTransactionUiState(
    val accountBalances: List<AccountBalance> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val denominations: List<TicketDenominationEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val form: AddTransactionForm = AddTransactionForm(),
) {
    val accounts: List<AccountEntity>
        get() = accountBalances.map { it.account }

    val availableCategories: List<CategoryEntity>
        get() = categories.filter {
            !it.isSystemTransfer && (if (form.type == TransactionType.INCOME) it.forIncome else it.forExpense)
        }

    val selectedAccount: AccountEntity?
        get() = accounts.find { it.id == form.selectedAccountId }

    /** What's actually in the selected account right now — spending can never push this below zero. */
    val selectedAccountBalance: Long
        get() = accountBalances.find { it.account.id == form.selectedAccountId }?.balanceMillimes ?: 0

    val availableDenominations: List<TicketDenominationEntity>
        get() = denominations.filter { it.accountId == form.selectedAccountId }.sortedBy { it.sortOrder }

    val selectedDenomination: TicketDenominationEntity?
        get() = availableDenominations.find { it.id == form.selectedDenominationId }

    /** How many tickets of the selected denomination are left in the pool right now. */
    val selectedDenominationAvailableQuantity: Int
        get() {
            val denominationId = form.selectedDenominationId ?: return 0
            return transactions
                .filter { it.ticketDenominationId == denominationId }
                .sumOf { if (it.type == TransactionType.INCOME) (it.ticketQuantity ?: 0) else -(it.ticketQuantity ?: 0) }
        }

    /** Non-null when the current form would spend more than what's actually available. */
    val insufficientFundsMessage: String?
        get() {
            if (form.type == TransactionType.EXPENSE) {
                val account = selectedAccount ?: return null
                if (account.type == AccountType.TICKETS) {
                    if (form.ticketQuantity > 0 && form.ticketQuantity > selectedDenominationAvailableQuantity) {
                        return "Only $selectedDenominationAvailableQuantity ticket(s) left of this value"
                    }
                } else {
                    val amount = CurrencyFormatter.parseInputToMillimes(form.amountInput)
                    if (amount != null && amount > 0 && amount > selectedAccountBalance) {
                        return "Not enough balance — ${CurrencyFormatter.format(selectedAccountBalance)} available"
                    }
                }
            }
            return null
        }
}

class AddTransactionViewModel(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    ticketDenominationRepository: TicketDenominationRepository,
    private val editingTransactionId: Long? = null,
) : ViewModel() {

    val isEditing: Boolean get() = editingTransactionId != null

    private val form = MutableStateFlow(AddTransactionForm())

    init {
        editingTransactionId?.let { id ->
            viewModelScope.launch {
                val tx = transactionRepository.getById(id) ?: return@launch
                form.update {
                    it.copy(
                        type = tx.type,
                        amountInput = CurrencyFormatter.toInputString(tx.amountMillimes),
                        selectedAccountId = tx.accountId,
                        selectedCategoryId = tx.categoryId,
                        selectedDenominationId = tx.ticketDenominationId,
                        ticketQuantityInput = (tx.ticketQuantity ?: 1).toString(),
                        paymentMethod = tx.paymentMethod,
                        paymentMethodManuallySet = true,
                        dateMillis = tx.timestamp,
                        note = tx.note ?: "",
                    )
                }
            }
        }
    }

    private val balanceDataFlow = combine(
        accountRepository.accountBalances,
        transactionRepository.transactions,
    ) { balances, transactions -> balances to transactions }

    val uiState: StateFlow<AddTransactionUiState> = combine(
        balanceDataFlow,
        categoryRepository.categories,
        ticketDenominationRepository.all,
        form,
    ) { (balances, transactions), categories, denominations, form ->
        val accounts = balances.map { it.account }
        val effectiveForm = if (form.selectedAccountId == null && accounts.isNotEmpty()) {
            form.copy(selectedAccountId = accounts.first().id)
        } else {
            form
        }
        val withCategory = if (effectiveForm.selectedCategoryId == null) {
            val candidates = categories.filter {
                !it.isSystemTransfer && (if (effectiveForm.type == TransactionType.INCOME) it.forIncome else it.forExpense)
            }
            effectiveForm.copy(selectedCategoryId = candidates.firstOrNull()?.id)
        } else {
            effectiveForm
        }
        val accountDenominations = denominations.filter { it.accountId == withCategory.selectedAccountId }
        val withDenomination = if (withCategory.selectedDenominationId == null ||
            accountDenominations.none { it.id == withCategory.selectedDenominationId }
        ) {
            withCategory.copy(selectedDenominationId = accountDenominations.minByOrNull { it.sortOrder }?.id)
        } else {
            withCategory
        }
        AddTransactionUiState(
            accountBalances = balances,
            categories = categories,
            denominations = denominations,
            transactions = transactions,
            form = withDenomination,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AddTransactionUiState())

    fun setType(type: TransactionType) {
        form.update {
            it.copy(
                type = type,
                selectedCategoryId = null,
                billTargetInput = "",
                reductionPercentInput = "",
            )
        }
    }

    fun appendDigit(digit: String) {
        form.update {
            val current = it.amountInput
            if (digit == "." && current.contains(".")) return@update it
            if (current.contains(".") && current.substringAfter(".").length >= 3) return@update it
            if (current == "0" && digit != ".") return@update it.copy(amountInput = digit)
            it.copy(amountInput = current + digit)
        }
    }

    fun backspace() {
        form.update { it.copy(amountInput = it.amountInput.dropLast(1)) }
    }

    fun selectAccount(account: AccountEntity) {
        form.update {
            val newPayment = if (it.paymentMethodManuallySet) it.paymentMethod else account.type.defaultPaymentMethod()
            it.copy(
                selectedAccountId = account.id,
                paymentMethod = newPayment,
                selectedDenominationId = null,
                billTargetInput = "",
                reductionPercentInput = "",
            )
        }
    }

    fun selectCategory(category: CategoryEntity) {
        form.update { it.copy(selectedCategoryId = category.id) }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        form.update { it.copy(paymentMethod = method, paymentMethodManuallySet = true) }
    }

    fun selectDenomination(denomination: TicketDenominationEntity) {
        form.update { it.copy(selectedDenominationId = denomination.id) }
    }

    fun incrementTicketQuantity() {
        form.update { it.copy(ticketQuantityInput = (it.ticketQuantity + 1).toString()) }
    }

    fun decrementTicketQuantity() {
        form.update { it.copy(ticketQuantityInput = (it.ticketQuantity - 1).coerceAtLeast(1).toString()) }
    }

    fun setTicketQuantityInput(input: String) {
        if (input.isNotEmpty() && input.any { !it.isDigit() }) return
        form.update { it.copy(ticketQuantityInput = input) }
    }

    /** Optional, only relevant while paying — some merchants only credit a reduced amount per ticket. */
    fun setReductionPercentInput(input: String) {
        if (input.isNotEmpty() && !input.all { it.isDigit() }) return
        form.update { it.copy(reductionPercentInput = input) }
        recalculateFromBillTarget()
    }

    /** Lets you type a bill's total and get back how many tickets to hand over — rounded down so you never overpay. */
    fun setBillTargetInput(input: String) {
        if (input.isNotEmpty() && !input.matches(Regex("^\\d*\\.?\\d{0,3}$"))) return
        form.update { it.copy(billTargetInput = input) }
        recalculateFromBillTarget()
    }

    private fun recalculateFromBillTarget() {
        val state = uiState.value
        val denomination = state.selectedDenomination ?: return
        val targetMillimes = CurrencyFormatter.parseInputToMillimes(state.form.billTargetInput) ?: return
        val effectiveValue = applyTicketReduction(denomination.faceValueMillimes, state.form.reductionPercent)
        if (effectiveValue <= 0) return
        val count = (targetMillimes / effectiveValue).coerceAtLeast(0)
        form.update { it.copy(ticketQuantityInput = count.toString()) }
    }

    fun setDate(dateMillis: Long) {
        form.update { it.copy(dateMillis = dateMillis) }
    }

    fun setNote(note: String) {
        form.update { it.copy(note = note) }
    }

    fun canSave(state: AddTransactionUiState): Boolean {
        if (state.form.selectedCategoryId == null) return false
        val account = state.selectedAccount ?: return false
        val isExpense = state.form.type == TransactionType.EXPENSE
        return if (account.type == AccountType.TICKETS) {
            val hasSelection = state.form.selectedDenominationId != null && state.form.ticketQuantity > 0
            hasSelection && (!isExpense || state.form.ticketQuantity <= state.selectedDenominationAvailableQuantity)
        } else {
            val amount = CurrencyFormatter.parseInputToMillimes(state.form.amountInput)
            amount != null && amount > 0 && (!isExpense || amount <= state.selectedAccountBalance)
        }
    }

    fun save() {
        val state = uiState.value
        val account = state.selectedAccount ?: return
        val categoryId = state.form.selectedCategoryId ?: return

        val amount: Long
        val denominationId: Long?
        val quantity: Int?
        if (account.type == AccountType.TICKETS) {
            val denomination = state.denominations.find { it.id == state.form.selectedDenominationId } ?: return
            amount = denomination.faceValueMillimes * state.form.ticketQuantity
            denominationId = denomination.id
            quantity = state.form.ticketQuantity
        } else {
            amount = CurrencyFormatter.parseInputToMillimes(state.form.amountInput) ?: return
            denominationId = null
            quantity = null
        }

        val transaction = TransactionEntity(
            id = editingTransactionId ?: 0,
            accountId = account.id,
            categoryId = categoryId,
            type = state.form.type,
            paymentMethod = state.form.paymentMethod,
            amountMillimes = amount,
            timestamp = state.form.dateMillis,
            note = state.form.note.ifBlank { null },
            ticketDenominationId = denominationId,
            ticketQuantity = quantity,
        )

        viewModelScope.launch {
            if (editingTransactionId != null) {
                transactionRepository.update(transaction)
            } else {
                transactionRepository.add(transaction)
            }
            form.update { it.copy(saved = true) }
        }
    }

    fun delete() {
        val id = editingTransactionId ?: return
        viewModelScope.launch {
            transactionRepository.deleteById(id)
            form.update { it.copy(saved = true) }
        }
    }

    companion object {
        fun factory(transactionId: Long? = null) = viewModelFactory {
            initializer {
                val app = appContainer()
                AddTransactionViewModel(
                    app.accountRepository,
                    app.transactionRepository,
                    app.categoryRepository,
                    app.ticketDenominationRepository,
                    transactionId,
                )
            }
        }
    }
}
