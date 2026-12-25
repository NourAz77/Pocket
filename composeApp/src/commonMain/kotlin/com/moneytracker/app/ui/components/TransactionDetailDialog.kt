package com.moneytracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moneytracker.app.data.db.entity.PaymentMethod
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.ui.theme.ExpenseRed
import com.moneytracker.app.ui.theme.IncomeGreen
import com.moneytracker.app.util.CurrencyFormatter
import com.moneytracker.app.util.DateUtils

@Composable
fun TransactionDetailDialog(
    transaction: TransactionUi,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val accentColor = if (transaction.type == TransactionType.INCOME) IncomeGreen else ExpenseRed
    val paymentLabel = when (transaction.paymentMethod) {
        PaymentMethod.CASH -> "Cash"
        PaymentMethod.ONLINE -> "Online"
        PaymentMethod.TICKETS -> "Tickets"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(accentColor.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = CategoryIcons.iconFor(transaction.categoryIconKey),
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = transaction.categoryName,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = CurrencyFormatter.format(
                        if (transaction.type == TransactionType.INCOME) transaction.amountMillimes else -transaction.amountMillimes,
                        showSign = true,
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    color = accentColor,
                )

                HorizontalDivider()

                DetailRow("Account", transaction.accountName)
                DetailRow("Payment method", paymentLabel)
                DetailRow(
                    "Date",
                    "${DateUtils.formatDayHeader(transaction.timestamp)} · ${DateUtils.formatTime(transaction.timestamp)}",
                )
                if (!transaction.note.isNullOrBlank()) {
                    DetailRow("Note", transaction.note)
                }

                HorizontalDivider()

                TextButton(onClick = onDelete) {
                    Text("Delete this transaction", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onEdit) { Text("Edit") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}
