package com.moneytracker.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneytracker.app.ui.components.AccountCard
import com.moneytracker.app.ui.components.TransactionDetailDialog
import com.moneytracker.app.ui.components.TransactionRow
import com.moneytracker.app.ui.components.TransactionUi
import com.moneytracker.app.ui.transfer.TransferSheet
import com.moneytracker.app.util.CurrencyFormatter

@Composable
fun HomeScreen(
    onEditTransaction: (Long) -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsState()
    var showTransferSheet by remember { mutableStateOf(false) }
    var selectedTransaction by remember { mutableStateOf<TransactionUi?>(null) }
    var deletingTransaction by remember { mutableStateOf<TransactionUi?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Total balance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                IconButton(onClick = { showTransferSheet = true }) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = "Transfer money")
                }
            }
            Text(
                text = CurrencyFormatter.format(state.totalBalanceMillimes),
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp),
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.accountBalances, key = { it.account.id }) { balance ->
                    AccountCard(
                        name = balance.account.name,
                        type = balance.account.type,
                        colorHex = balance.account.colorHex,
                        balanceMillimes = balance.balanceMillimes,
                        ticketSummary = state.ticketSummaries[balance.account.id],
                    )
                }
            }
        }

        item {
            Text(
                text = "Recent activity",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 28.dp, bottom = 4.dp),
            )
        }

        if (state.recentTransactions.isEmpty()) {
            item {
                Text(
                    text = "No transactions yet — tap + to add your first one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                )
            }
        } else {
            items(state.recentTransactions, key = { it.id }) { tx ->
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

    if (showTransferSheet) {
        TransferSheet(onDismiss = { showTransferSheet = false })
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
