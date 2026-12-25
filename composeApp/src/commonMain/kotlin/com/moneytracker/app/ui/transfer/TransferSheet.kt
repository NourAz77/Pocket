package com.moneytracker.app.ui.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneytracker.app.ui.components.parseAccountColor
import com.moneytracker.app.ui.theme.ExpenseRed

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransferSheet(
    onDismiss: () -> Unit,
    viewModel: TransferViewModel = viewModel(factory = TransferViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.form.done) {
        if (state.form.done) onDismiss()
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Transfer money", style = MaterialTheme.typography.titleLarge)

            Text("From", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.accounts.forEach { account ->
                    FilterChip(
                        selected = state.form.fromAccountId == account.id,
                        onClick = { viewModel.selectFrom(account.id) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(parseAccountColor(account.colorHex), CircleShape),
                            )
                        },
                        label = { Text(account.name) },
                    )
                }
            }

            Icon(
                Icons.Filled.ArrowDownward,
                contentDescription = null,
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .size(20.dp),
            )

            Text("To", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.accounts.filter { it.id != state.form.fromAccountId }.forEach { account ->
                    FilterChip(
                        selected = state.form.toAccountId == account.id,
                        onClick = { viewModel.selectTo(account.id) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(parseAccountColor(account.colorHex), CircleShape),
                            )
                        },
                        label = { Text(account.name) },
                    )
                }
            }

            OutlinedTextField(
                value = state.form.amountInput,
                onValueChange = viewModel::setAmountInput,
                label = { Text("Amount (DT)") },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = state.form.note,
                onValueChange = viewModel::setNote,
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
            )

            state.insufficientFundsMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExpenseRed,
                )
            }

            Button(
                onClick = viewModel::confirm,
                enabled = state.canConfirm,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Confirm transfer")
            }
        }
    }
}
