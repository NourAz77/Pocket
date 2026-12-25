package com.moneytracker.app.ui.planning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.CategoryEntity
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.ui.components.CategoryIcons
import com.moneytracker.app.ui.theme.ExpenseRed
import com.moneytracker.app.ui.theme.IncomeGreen
import com.moneytracker.app.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanningScreen(viewModel: PlanningViewModel = viewModel(factory = PlanningViewModel.Factory)) {
    val state by viewModel.uiState.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add draft transaction")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Text(
                        text = "This is a what-if draft. Nothing here affects your real balances until you add a real transaction.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }

            item {
                Text(
                    text = "Projected balances",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
                )
            }

            items(state.projectedBalances, key = { it.account.id }) { projected ->
                val real = state.realBalances.find { it.account.id == projected.account.id }
                ProjectedBalanceRow(
                    accountName = projected.account.name,
                    realMillimes = real?.balanceMillimes ?: 0,
                    projectedMillimes = projected.balanceMillimes,
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Draft transactions", style = MaterialTheme.typography.titleLarge)
                    if (state.plannedItems.isNotEmpty()) {
                        TextButton(onClick = viewModel::clearAll) { Text("Clear all") }
                    }
                }
            }

            if (state.plannedItems.isEmpty()) {
                item {
                    Text(
                        text = "No drafts yet. Tap + to sketch out a hypothetical transaction.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(state.plannedItems, key = { it.entity.id }) { item ->
                    PlannedItemRow(item = item, onRemove = { viewModel.removeDraft(item) })
                }
            }
        }
    }

    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
        ) {
            AddDraftForm(
                accounts = state.accounts,
                categories = state.categories,
                onAdd = { type, accountId, categoryId, amount, note ->
                    viewModel.addDraft(type, accountId, categoryId, amount, note)
                    showAddSheet = false
                },
                onCancel = { showAddSheet = false },
            )
        }
    }
}

@Composable
private fun ProjectedBalanceRow(accountName: String, realMillimes: Long, projectedMillimes: Long) {
    val delta = projectedMillimes - realMillimes
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(accountName, style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(CurrencyFormatter.format(realMillimes), style = MaterialTheme.typography.bodyMedium)
                if (delta != 0L) {
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(horizontal = 6.dp))
                    Text(
                        CurrencyFormatter.format(projectedMillimes),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (delta >= 0) IncomeGreen else ExpenseRed,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlannedItemRow(item: PlannedItemUi, onRemove: () -> Unit) {
    val accentColor = if (item.entity.type == TransactionType.INCOME) IncomeGreen else ExpenseRed
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = CategoryIcons.iconFor(item.categoryIconKey),
            contentDescription = null,
            tint = accentColor,
        )
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(item.categoryName, style = MaterialTheme.typography.bodyLarge)
            Text(
                item.accountName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            CurrencyFormatter.format(
                if (item.entity.type == TransactionType.INCOME) item.entity.amountMillimes else -item.entity.amountMillimes,
                showSign = true,
            ),
            style = MaterialTheme.typography.titleMedium,
            color = accentColor,
        )
        IconButton(onClick = onRemove) {
            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove draft")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddDraftForm(
    accounts: List<AccountEntity>,
    categories: List<CategoryEntity>,
    onAdd: (TransactionType, Long, Long, String, String?) -> Unit,
    onCancel: () -> Unit,
) {
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedAccountId by remember(accounts) { mutableStateOf(accounts.firstOrNull()?.id) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val availableCategories = categories.filter { if (type == TransactionType.INCOME) it.forIncome else it.forExpense }
    if (selectedCategoryId == null || availableCategories.none { it.id == selectedCategoryId }) {
        selectedCategoryId = availableCategories.firstOrNull()?.id
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Draft transaction", style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = "Cancel") }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = type == TransactionType.EXPENSE,
                onClick = { type = TransactionType.EXPENSE },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            ) { Text("Expense") }
            SegmentedButton(
                selected = type == TransactionType.INCOME,
                onClick = { type = TransactionType.INCOME },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            ) { Text("Income") }
        }

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount (DT)") },
            modifier = Modifier.fillMaxWidth(),
        )

        Text("Account", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            accounts.forEach { account ->
                FilterChip(
                    selected = selectedAccountId == account.id,
                    onClick = { selectedAccountId = account.id },
                    label = { Text(account.name) },
                )
            }
        }

        Text("Category", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            availableCategories.forEach { category ->
                FilterChip(
                    selected = selectedCategoryId == category.id,
                    onClick = { selectedCategoryId = category.id },
                    label = { Text(category.name) },
                )
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = {
                val accountId = selectedAccountId ?: return@Button
                val categoryId = selectedCategoryId ?: return@Button
                onAdd(type, accountId, categoryId, amount, note)
            },
            enabled = selectedAccountId != null && selectedCategoryId != null && amount.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Add draft")
        }
    }
}
