package com.moneytracker.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.AccountType
import com.moneytracker.app.data.db.entity.CategoryEntity
import com.moneytracker.app.data.db.entity.TicketDenominationEntity
import com.moneytracker.app.data.repository.AccountRepository
import com.moneytracker.app.data.repository.BackupRepository
import com.moneytracker.app.data.repository.CategoryRepository
import com.moneytracker.app.data.repository.TicketDenominationRepository
import com.moneytracker.app.data.security.SecurityRepository
import com.moneytracker.app.ui.appContainer
import com.moneytracker.app.util.CurrencyFormatter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val ticketDenominationsByAccount: Map<Long, List<TicketDenominationEntity>> = emptyMap(),
    val lockEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
)

class SettingsViewModel(
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val ticketDenominationRepository: TicketDenominationRepository,
    private val securityRepository: SecurityRepository,
    private val backupRepository: BackupRepository,
) : ViewModel() {

    suspend fun exportJson(): String = backupRepository.exportJson()

    suspend fun importJson(json: String) = backupRepository.importJson(json)

    val uiState: StateFlow<SettingsUiState> = combine(
        accountRepository.accounts,
        categoryRepository.categories,
        ticketDenominationRepository.all,
        securityRepository.lockEnabled,
        securityRepository.biometricEnabled,
    ) { accounts, categories, denominations, lockEnabled, biometricEnabled ->
        SettingsUiState(
            accounts = accounts,
            categories = categories,
            ticketDenominationsByAccount = denominations.groupBy { it.accountId },
            lockEnabled = lockEnabled,
            biometricEnabled = biometricEnabled,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun addAccount(name: String, type: AccountType, colorHex: String) {
        if (name.isBlank()) return
        viewModelScope.launch { accountRepository.addAccount(name.trim(), type, colorHex) }
    }

    fun deleteAccount(account: AccountEntity) {
        viewModelScope.launch { accountRepository.deleteAccount(account) }
    }

    fun updateAccount(account: AccountEntity, newName: String, newBalanceInput: String, colorHex: String) {
        val name = newName.trim()
        if (name.isBlank()) return
        val millimes = CurrencyFormatter.parseInputToMillimes(newBalanceInput) ?: return
        viewModelScope.launch { accountRepository.updateAccount(account, name, millimes, colorHex) }
    }

    fun addDenomination(accountId: Long, faceValueInput: String) {
        val millimes = CurrencyFormatter.parseInputToMillimes(faceValueInput) ?: return
        if (millimes <= 0) return
        val currentCount = uiState.value.ticketDenominationsByAccount[accountId]?.size ?: 0
        viewModelScope.launch { ticketDenominationRepository.add(accountId, millimes, currentCount) }
    }

    fun deleteDenomination(denomination: TicketDenominationEntity) {
        viewModelScope.launch { ticketDenominationRepository.delete(denomination) }
    }

    fun addCategory(name: String, iconKey: String, forIncome: Boolean, forExpense: Boolean) {
        if (name.isBlank()) return
        viewModelScope.launch {
            categoryRepository.add(
                CategoryEntity(
                    name = name.trim(),
                    icon = iconKey,
                    forIncome = forIncome,
                    forExpense = forExpense,
                    sortOrder = uiState.value.categories.size,
                ),
            )
        }
    }

    fun updateCategory(category: CategoryEntity, name: String, iconKey: String, forIncome: Boolean, forExpense: Boolean) {
        if (name.isBlank()) return
        viewModelScope.launch {
            categoryRepository.update(
                category.copy(name = name.trim(), icon = iconKey, forIncome = forIncome, forExpense = forExpense),
            )
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch { categoryRepository.delete(category) }
    }

    /** Turns on App Lock with a fresh PIN — any previously set PIN is replaced. */
    fun enableLock(pin: String) {
        securityRepository.setPin(pin)
        securityRepository.setLockEnabled(true)
    }

    fun disableLock() {
        securityRepository.setLockEnabled(false)
    }

    fun changePin(pin: String) {
        securityRepository.setPin(pin)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        securityRepository.setBiometricEnabled(enabled)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = appContainer()
                SettingsViewModel(
                    app.accountRepository,
                    app.categoryRepository,
                    app.ticketDenominationRepository,
                    app.securityRepository,
                    app.backupRepository,
                )
            }
        }
    }
}
