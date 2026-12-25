package com.moneytracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
fun TransactionRow(
    categoryIconKey: String,
    categoryName: String,
    accountName: String,
    accountColorHex: String,
    paymentMethod: PaymentMethod,
    type: TransactionType,
    amountMillimes: Long,
    timestamp: Long,
    note: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val accentColor = if (type == TransactionType.INCOME) IncomeGreen else ExpenseRed

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(accentColor.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = CategoryIcons.iconFor(categoryIconKey),
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
        ) {
            Text(text = categoryName, style = MaterialTheme.typography.bodyLarge)
            val paymentLabel = when (paymentMethod) {
                PaymentMethod.CASH -> "Cash"
                PaymentMethod.ONLINE -> "Online"
                PaymentMethod.TICKETS -> "Tickets"
            }
            val subtitle = if (note.isNullOrBlank()) {
                "$accountName · $paymentLabel"
            } else {
                "$accountName · $paymentLabel · $note"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(parseAccountColor(accountColorHex), CircleShape),
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = CurrencyFormatter.format(
                    if (type == TransactionType.INCOME) amountMillimes else -amountMillimes,
                    showSign = true,
                ),
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
            )
            Text(
                text = DateUtils.formatTime(timestamp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
