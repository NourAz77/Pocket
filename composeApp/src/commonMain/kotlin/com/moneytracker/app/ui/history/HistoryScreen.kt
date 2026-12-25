package com.moneytracker.app.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneytracker.app.data.db.entity.PaymentMethod
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.ui.components.TransactionDetailDialog
import com.moneytracker.app.ui.components.TransactionRow
import com.moneytracker.app.ui.components.TransactionUi
import com.moneytracker.app.util.CurrencyFormatter
import com.moneytracker.app.util.DateUtils

@Composable
fun HistoryScreen(
    onEditTransaction: (Long) -> Unit = {},
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsState()
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var selectedTransaction by remember { mutableStateOf<TransactionUi?>(null) }
    var deletingTransaction by remember { mutableStateOf<TransactionUi?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
    ) {
        item {
            Text("Filters", style = MaterialTheme.typography.titleMedium)
        }
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(listOf(null) + state.accounts.map { it.id }) { accountId ->
                    val label = state.accounts.find { it.id == accountId }?.name ?: "All accounts"
                    FilterChip(
                        selected = state.filters.accountId == accountId,
                        onClick = { viewModel.setAccountFilter(accountId) },
                        label = { Text(label) },
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                FilterChip(
                    selected = state.filters.type == null,
                    onClick = { viewModel.setTypeFilter(null) },
                    label = { Text("All") },
                )
                FilterChip(
                    selected = state.filters.type == TransactionType.INCOME,
                    onClick = { viewModel.setTypeFilter(TransactionType.INCOME) },
                    label = { Text("Income") },
                )
                FilterChip(
                    selected = state.filters.type == TransactionType.EXPENSE,
                    onClick = { viewModel.setTypeFilter(TransactionType.EXPENSE) },
                    label = { Text("Expense") },
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                FilterChip(
                    selected = state.filters.paymentMethod == null,
                    onClick = { viewModel.setPaymentMethodFilter(null) },
                    label = { Text("Any payment") },
                )
                FilterChip(
                    selected = state.filters.paymentMethod == PaymentMethod.CASH,
                    onClick = { viewModel.setPaymentMethodFilter(PaymentMethod.CASH) },
                    label = { Text("Cash") },
                )
                FilterChip(
                    selected = state.filters.paymentMethod == PaymentMethod.ONLINE,
                    onClick = { viewModel.setPaymentMethodFilter(PaymentMethod.ONLINE) },
                    label = { Text("Online") },
                )
                FilterChip(
                    selected = state.filters.paymentMethod == PaymentMethod.TICKETS,
                    onClick = { viewModel.setPaymentMethodFilter(PaymentMethod.TICKETS) },
                    label = { Text("Tickets") },
                )
            }
        }
        item {
            val categoryLabel = state.categories.find { it.id == state.filters.categoryId }?.name ?: "All categories"
            Row(modifier = Modifier.padding(bottom = 16.dp)) {
                FilterChip(
                    selected = state.filters.categoryId != null,
                    onClick = { categoryMenuExpanded = true },
                    label = { Text(categoryLabel) },
                )
                DropdownMenu(expanded = categoryMenuExpanded, onDismissRequest = { categoryMenuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("All categories") },
                        onClick = { viewModel.setCategoryFilter(null); categoryMenuExpanded = false },
                    )
                    state.categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = { viewModel.setCategoryFilter(category.id); categoryMenuExpanded = false },
                        )
                    }
                }
            }
        }

        if (state.groups.isEmpty()) {
            item {
                Text(
                    text = "No transactions match these filters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                )
            }
        }

        state.groups.forEach { group ->
            item(key = "header_${group.dateMillis}") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(DateUtils.formatDayHeader(group.dateMillis), style = MaterialTheme.typography.titleMedium)
                    Text(
                        CurrencyFormatter.format(group.netMillimes, showSign = true),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(group.transactions, key = { it.id }) { tx ->
                TransactionRow(
                    categoryIconKey = tx.categoryIconKey,
                    categoryName = tx.categoryName,
                    accountName = tx.accountName,
                    accountColorHex = tx.accountColorHex,
                    paymentMethod = tx.paymentMethod,
                    type = tx.type,
                    amountMillimes = tx.amountMillimes,
                    timestamp = tx.timestamp,
                    note = tx.note,
                    onClick = { selectedTransaction = tx },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            }
        }
    }

    selectedTransaction?.let { tx ->
        TransactionDetailDialog(
            transaction = tx,
            onDismiss = { selectedTransaction = null },
            onEdit = {
                selectedTransaction = null
                onEditTransaction(tx.id)
            },
            onDelete = {
                selectedTransaction = null
                deletingTransaction = tx
            },
        )
    }

    deletingTransaction?.let { tx ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { deletingTransaction = null },
            title = { Text("Delete this transaction?") },
            text = { Text("This can't be undone.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.deleteTransaction(tx.id)
                    deletingTransaction = null
                }) { Text("Delete") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { deletingTransaction = null }) { Text("Cancel") }
            },
        )
    }
}
