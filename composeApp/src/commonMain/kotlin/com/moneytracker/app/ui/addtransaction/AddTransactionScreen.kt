package com.moneytracker.app.ui.addtransaction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneytracker.app.data.db.entity.AccountType
import com.moneytracker.app.data.db.entity.PaymentMethod
import com.moneytracker.app.data.db.entity.TicketDenominationEntity
import com.moneytracker.app.data.db.entity.TransactionType
import com.moneytracker.app.data.db.entity.applyTicketReduction
import com.moneytracker.app.ui.components.CategoryIcons
import com.moneytracker.app.ui.components.parseAccountColor
import com.moneytracker.app.ui.theme.ExpenseRed
import com.moneytracker.app.ui.theme.IncomeGreen
import com.moneytracker.app.util.CurrencyFormatter
import com.moneytracker.app.util.DateUtils
import kotlinx.datetime.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(
    onDone: () -> Unit,
    transactionId: Long? = null,
    viewModel: AddTransactionViewModel = viewModel(factory = AddTransactionViewModel.factory(transactionId)),
) {
    val state by viewModel.uiState.collectAsState()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(state.form.saved) {
        if (state.form.saved) onDone()
    }

    var showDatePicker by remember { mutableStateOf(false) }
    val accentColor = if (state.form.type == TransactionType.INCOME) IncomeGreen else ExpenseRed

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Edit Transaction" else "Add Transaction") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                },
                actions = {
                    if (viewModel.isEditing) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete transaction")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = state.form.type == TransactionType.EXPENSE,
                    onClick = { viewModel.setType(TransactionType.EXPENSE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) { Text("Expense") }
                SegmentedButton(
                    selected = state.form.type == TransactionType.INCOME,
                    onClick = { viewModel.setType(TransactionType.INCOME) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) { Text("Income") }
            }

            val isTicketAccount = state.selectedAccount?.type == AccountType.TICKETS
            if (!isTicketAccount) {
                Text(
                    text = (state.form.amountInput.ifEmpty { "0" }) + " DT",
                    style = MaterialTheme.typography.displayLarge,
                    color = accentColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text("Account", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.accounts.forEach { account ->
                    FilterChip(
                        selected = state.form.selectedAccountId == account.id,
                        onClick = { viewModel.selectAccount(account) },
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

            Text("Category", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                state.availableCategories.chunked(4).forEach { rowCategories ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        rowCategories.forEach { category ->
                            val selected = state.form.selectedCategoryId == category.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(4.dp)
                                    .then(
                                        if (selected) {
                                            Modifier.background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                RoundedCornerShape(12.dp),
                                            )
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .padding(8.dp)
                                    .clickable { viewModel.selectCategory(category) },
                            ) {
                                Icon(
                                    imageVector = CategoryIcons.iconFor(category.icon),
                                    contentDescription = category.name,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        }
                        repeat(4 - rowCategories.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Text("Payment method", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.form.paymentMethod == PaymentMethod.CASH,
                    onClick = { viewModel.selectPaymentMethod(PaymentMethod.CASH) },
                    label = { Text("Cash") },
                )
                FilterChip(
                    selected = state.form.paymentMethod == PaymentMethod.ONLINE,
                    onClick = { viewModel.selectPaymentMethod(PaymentMethod.ONLINE) },
                    label = { Text("Online") },
                )
                FilterChip(
                    selected = state.form.paymentMethod == PaymentMethod.TICKETS,
                    onClick = { viewModel.selectPaymentMethod(PaymentMethod.TICKETS) },
                    label = { Text("Tickets") },
                )
            }

            Text("Date", style = MaterialTheme.typography.titleMedium)
            FilterChip(
                selected = false,
                onClick = { showDatePicker = true },
                leadingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                label = { Text(DateUtils.formatDayHeader(state.form.dateMillis)) },
            )

            OutlinedTextField(
                value = state.form.note,
                onValueChange = viewModel::setNote,
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
            )

            if (isTicketAccount) {
                TicketPicker(
                    denominations = state.availableDenominations,
                    selectedDenominationId = state.form.selectedDenominationId,
                    quantityInput = state.form.ticketQuantityInput,
                    quantity = state.form.ticketQuantity,
                    isPaying = state.form.type == TransactionType.EXPENSE,
                    reductionPercentInput = state.form.reductionPercentInput,
                    billTargetInput = state.form.billTargetInput,
                    onSelectDenomination = viewModel::selectDenomination,
                    onQuantityInputChange = viewModel::setTicketQuantityInput,
                    onIncrement = viewModel::incrementTicketQuantity,
                    onDecrement = viewModel::decrementTicketQuantity,
                    onReductionPercentInputChange = viewModel::setReductionPercentInput,
                    onBillTargetInputChange = viewModel::setBillTargetInput,
                )
            } else {
                NumericKeypad(
                    onDigit = viewModel::appendDigit,
                    onBackspace = viewModel::backspace,
                )
            }

            state.insufficientFundsMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExpenseRed,
                )
            }

            Button(
                onClick = viewModel::save,
                enabled = viewModel.canSave(state),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(if (viewModel.isEditing) "Update" else "Save")
            }
        }
    }

    if (showDeleteConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this transaction?") },
            text = { Text("This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.delete()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.toPickerMillis(DateUtils.toLocalDate(state.form.dateMillis)),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { pickedUtcMillis ->
                        val pickedDate = DateUtils.fromPickerMillis(pickedUtcMillis)
                        val now = DateUtils.toLocalDateTime(DateUtils.nowMillis())
                        val combined = LocalDateTime(pickedDate, now.time)
                        viewModel.setDate(DateUtils.toEpochMillis(combined))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            androidx.compose.material3.DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TicketPicker(
    denominations: List<TicketDenominationEntity>,
    selectedDenominationId: Long?,
    quantityInput: String,
    quantity: Int,
    isPaying: Boolean,
    reductionPercentInput: String,
    billTargetInput: String,
    onSelectDenomination: (TicketDenominationEntity) -> Unit,
    onQuantityInputChange: (String) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReductionPercentInputChange: (String) -> Unit,
    onBillTargetInputChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (denominations.isEmpty()) {
            Text(
                text = "This source has no ticket denominations yet — add some from Settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text("Ticket value", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                denominations.forEach { denomination ->
                    FilterChip(
                        selected = selectedDenominationId == denomination.id,
                        onClick = { onSelectDenomination(denomination) },
                        label = { Text(CurrencyFormatter.format(denomination.faceValueMillimes)) },
                    )
                }
            }

            val selected = denominations.find { it.id == selectedDenominationId }

            Text("How many tickets?", style = MaterialTheme.typography.labelLarge)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(onClick = onDecrement) {
                    Icon(Icons.Filled.Remove, contentDescription = "Fewer tickets")
                }
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = onQuantityInputChange,
                    label = { Text("Tickets") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.width(120.dp),
                )
                IconButton(onClick = onIncrement) {
                    Icon(Icons.Filled.Add, contentDescription = "More tickets")
                }
            }

            if (isPaying) {
                Text("Paying a bill? (optional)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = billTargetInput,
                        onValueChange = onBillTargetInputChange,
                        label = { Text("Bill amount (DT)") },
                        placeholder = { Text("e.g. 60") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        enabled = selected != null,
                    )
                    OutlinedTextField(
                        value = reductionPercentInput,
                        onValueChange = onReductionPercentInputChange,
                        label = { Text("Reduction %") },
                        placeholder = { Text("0") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(120.dp),
                        enabled = selected != null,
                    )
                }
                Text(
                    text = "Some places only credit part of the ticket's value — leave at 0 if this one doesn't.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (selected != null) {
                val reductionPercent = if (isPaying) reductionPercentInput.toIntOrNull()?.coerceIn(0, 100) ?: 0 else 0
                val faceTotal = selected.faceValueMillimes * quantity
                val realTotal = applyTicketReduction(selected.faceValueMillimes, reductionPercent) * quantity
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "$quantity × ${CurrencyFormatter.format(selected.faceValueMillimes)} = ${CurrencyFormatter.format(faceTotal)}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (reductionPercent > 0) {
                        Text(
                            text = "Real value: ${CurrencyFormatter.format(realTotal)} after ${reductionPercent}% reduction",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val billMillimes = if (isPaying) CurrencyFormatter.parseInputToMillimes(billTargetInput) else null
                    if (billMillimes != null && billMillimes > 0) {
                        val shortfall = billMillimes - realTotal
                        Text(
                            text = when {
                                shortfall > 0 ->
                                    "Covers ${CurrencyFormatter.format(realTotal)} of ${CurrencyFormatter.format(billMillimes)} — short ${CurrencyFormatter.format(shortfall)}"
                                shortfall < 0 ->
                                    "That's more than the ${CurrencyFormatter.format(billMillimes)} bill — try fewer tickets"
                                else -> "Covers the full ${CurrencyFormatter.format(billMillimes)} bill exactly"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericKeypad(onDigit: (String) -> Unit, onBackspace: () -> Unit) {
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "back")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        keys.chunked(3).forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowKeys.forEach { key ->
                    if (key == "back") {
                        IconButton(
                            onClick = onBackspace,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.6f),
                        ) {
                            Icon(Icons.Filled.Backspace, contentDescription = "Backspace")
                        }
                    } else {
                        TextButton(
                            onClick = { onDigit(key) },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.6f),
                        ) {
                            Text(key, style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                }
            }
        }
    }
}
