package com.moneytracker.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneytracker.app.data.db.entity.AccountColors
import com.moneytracker.app.data.db.entity.AccountEntity
import com.moneytracker.app.data.db.entity.AccountType
import com.moneytracker.app.data.db.entity.CategoryEntity
import com.moneytracker.app.data.db.entity.TicketDenominationEntity
import com.moneytracker.app.ui.components.CategoryIcons
import com.moneytracker.app.platform.LocalBiometricAuthenticator
import com.moneytracker.app.platform.PlatformDateFormat
import com.moneytracker.app.platform.rememberBackupFileLauncher
import com.moneytracker.app.ui.lock.LockViewModel
import com.moneytracker.app.ui.components.parseAccountColor
import com.moneytracker.app.util.CurrencyFormatter
import com.moneytracker.app.util.DateUtils
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)) {
    val state by viewModel.uiState.collectAsState()
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var deletingAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var addingAccount by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var addingCategory by remember { mutableStateOf(false) }
    var settingUpPin by remember { mutableStateOf(false) }
    var showDisableLockConfirm by remember { mutableStateOf(false) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    fun showMessage(message: String, long: Boolean = false) {
        scope.launch {
            snackbarHostState.showSnackbar(message, duration = if (long) SnackbarDuration.Long else SnackbarDuration.Short)
        }
    }

    val biometrics = LocalBiometricAuthenticator.current
    val biometricAvailable = remember { biometrics.isAvailable() }

    // Registered unconditionally at the top of the composition — on Android, registering from a
    // LazyColumn item (only composed once scrolled into view) throws because the Activity is
    // already RESUMED by then, and Activity Result APIs require registration before STARTED.
    val backupFiles = rememberBackupFileLauncher(
        onExportResult = { result ->
            result.fold(
                onSuccess = { showMessage("Backup saved") },
                onFailure = { e -> showMessage("Export failed: ${e.message}", long = true) },
            )
        },
        onImportPicked = { result ->
            result.fold(
                onSuccess = { json -> pendingImportJson = json },
                onFailure = { e -> showMessage("Import failed: ${e.message}", long = true) },
            )
        },
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Sources", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = { addingAccount = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "Add source")
                    }
                }
            }
            items(state.accounts, key = { "account_${it.id}" }) { account ->
                AccountSettingsRow(
                    account = account,
                    onEdit = { editingAccount = account },
                    onDelete = { deletingAccount = account },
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
                    Text("Categories", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = { addingCategory = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "Add category")
                    }
                }
            }
            items(state.categories, key = { "category_${it.id}" }) { category ->
                CategorySettingsRow(
                    category = category,
                    onEdit = { editingCategory = category },
                    onDelete = { viewModel.deleteCategory(category) },
                )
            }

            item {
                Text(
                    "Security",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 28.dp, bottom = 8.dp),
                )
            }
            item {
                SecuritySection(
                    lockEnabled = state.lockEnabled,
                    biometricEnabled = state.biometricEnabled,
                    biometricAvailable = biometricAvailable,
                    onToggleLock = { enabled ->
                        if (enabled) settingUpPin = true else showDisableLockConfirm = true
                    },
                    onToggleBiometric = viewModel::setBiometricEnabled,
                    onChangePin = { settingUpPin = true },
                )
            }

            item {
                Text(
                    "Data",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 28.dp, bottom = 8.dp),
                )
            }
            item {
                DataSection(
                    onExport = {
                        val fileName = "moneytracker-backup-" +
                            PlatformDateFormat.pattern(DateUtils.nowMillis(), "yyyyMMdd-HHmmss") +
                            ".json"
                        backupFiles.export(fileName) { viewModel.exportJson() }
                    },
                    onImport = { backupFiles.pickForImport() },
                )
            }
        }

        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }

    if (addingAccount) {
        AddAccountDialog(
            onDismiss = { addingAccount = false },
            onSave = { name, type, color ->
                viewModel.addAccount(name, type, color)
                addingAccount = false
            },
        )
    }

    editingAccount?.let { account ->
        EditAccountDialog(
            account = account,
            denominations = state.ticketDenominationsByAccount[account.id].orEmpty(),
            onDismiss = { editingAccount = null },
            onSave = { name, balanceInput, color ->
                viewModel.updateAccount(account, name, balanceInput, color)
                editingAccount = null
            },
            onAddDenomination = { faceValueInput -> viewModel.addDenomination(account.id, faceValueInput) },
            onDeleteDenomination = viewModel::deleteDenomination,
        )
    }

    deletingAccount?.let { account ->
        AlertDialog(
            onDismissRequest = { deletingAccount = null },
            title = { Text("Delete ${account.name}?") },
            text = { Text("This also deletes every transaction recorded against ${account.name}. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAccount(account)
                    deletingAccount = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingAccount = null }) { Text("Cancel") }
            },
        )
    }

    if (addingCategory) {
        EditCategoryDialog(
            initial = null,
            onDismiss = { addingCategory = false },
            onSave = { name, icon, forIncome, forExpense ->
                viewModel.addCategory(name, icon, forIncome, forExpense)
                addingCategory = false
            },
        )
    }

    editingCategory?.let { category ->
        EditCategoryDialog(
            initial = category,
            onDismiss = { editingCategory = null },
            onSave = { name, icon, forIncome, forExpense ->
                viewModel.updateCategory(category, name, icon, forIncome, forExpense)
                editingCategory = null
            },
        )
    }

    if (settingUpPin) {
        SetPinDialog(
            onDismiss = { settingUpPin = false },
            onConfirm = { pin ->
                if (state.lockEnabled) viewModel.changePin(pin) else viewModel.enableLock(pin)
                settingUpPin = false
            },
        )
    }

    if (showDisableLockConfirm) {
        AlertDialog(
            onDismissRequest = { showDisableLockConfirm = false },
            title = { Text("Turn off App Lock?") },
            text = { Text("You'll need to set a new PIN if you turn it back on.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.disableLock()
                    showDisableLockConfirm = false
                }) { Text("Turn off") }
            },
            dismissButton = {
                TextButton(onClick = { showDisableLockConfirm = false }) { Text("Cancel") }
            },
        )
    }

    pendingImportJson?.let { json ->
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            title = { Text("Replace all data?") },
            text = { Text("Importing a backup replaces everything currently in the app — accounts, categories, and transactions. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    pendingImportJson = null
                    scope.launch {
                        try {
                            viewModel.importJson(json)
                            showMessage("Backup restored")
                        } catch (e: Exception) {
                            showMessage("Import failed: ${e.message}", long = true)
                        }
                    }
                }) { Text("Replace") }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportJson = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ColorDot(colorHex: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(14.dp)
            .background(parseAccountColor(colorHex), CircleShape),
    )
}

@Composable
private fun ColorSwatchPicker(selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AccountColors.presets.forEach { hex ->
            val color = parseAccountColor(hex)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(color, CircleShape)
                    .clickable { onSelect(hex) },
                contentAlignment = Alignment.Center,
            ) {
                if (selected == hex) {
                    Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun AccountSettingsRow(account: AccountEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                ColorDot(account.colorHex, modifier = Modifier.padding(end = 12.dp))
                Column {
                    Text(account.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Starting balance: ${CurrencyFormatter.format(account.initialBalanceMillimes)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit ${account.name}")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete ${account.name}")
                }
            }
        }
    }
}

@Composable
private fun CategorySettingsRow(category: CategoryEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = CategoryIcons.iconFor(category.icon), contentDescription = null)
        Text(
            category.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        )
        if (!category.isSystemTransfer) {
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit ${category.name}") }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete ${category.name}") }
        }
    }
}

@Composable
private fun AddAccountDialog(onDismiss: () -> Unit, onSave: (String, AccountType, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(AccountType.BANK) }
    var color by remember { mutableStateOf(AccountColors.default) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add source") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })

                Text("Type", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == AccountType.CASH, onClick = { type = AccountType.CASH }, label = { Text("Cash") })
                    FilterChip(selected = type == AccountType.BANK, onClick = { type = AccountType.BANK }, label = { Text("Bank") })
                    FilterChip(selected = type == AccountType.TICKETS, onClick = { type = AccountType.TICKETS }, label = { Text("Tickets") })
                }

                Text("Color", style = MaterialTheme.typography.labelLarge)
                ColorSwatchPicker(selected = color, onSelect = { color = it })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, type, color) }) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun EditAccountDialog(
    account: AccountEntity,
    denominations: List<TicketDenominationEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
    onAddDenomination: (String) -> Unit,
    onDeleteDenomination: (TicketDenominationEntity) -> Unit,
) {
    var name by remember { mutableStateOf(account.name) }
    var balanceInput by remember { mutableStateOf((account.initialBalanceMillimes / 1000.0).toString()) }
    var color by remember { mutableStateOf(account.colorHex) }
    var newDenominationInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit source") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(
                    value = balanceInput,
                    onValueChange = { balanceInput = it },
                    label = { Text("Starting balance (DT)") },
                )

                Text("Color", style = MaterialTheme.typography.labelLarge)
                ColorSwatchPicker(selected = color, onSelect = { color = it })

                if (account.type == AccountType.TICKETS) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Ticket denominations", style = MaterialTheme.typography.labelLarge)
                    denominations.forEach { denomination ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(10.dp),
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                CurrencyFormatter.format(denomination.faceValueMillimes) + " ticket",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            IconButton(onClick = { onDeleteDenomination(denomination) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove denomination")
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newDenominationInput,
                            onValueChange = { newDenominationInput = it },
                            label = { Text("New denomination (DT)") },
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = {
                            onAddDenomination(newDenominationInput)
                            newDenominationInput = ""
                        }) {
                            Icon(Icons.Filled.Add, contentDescription = "Add denomination")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, balanceInput, color) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditCategoryDialog(
    initial: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Boolean, Boolean) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var icon by remember { mutableStateOf(initial?.icon ?: CategoryIcons.availableKeys.first()) }
    var forIncome by remember { mutableStateOf(initial?.forIncome ?: false) }
    var forExpense by remember { mutableStateOf(initial?.forExpense ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add category" else "Edit category") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })

                Text("Icon", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryIcons.availableKeys.forEach { key ->
                        FilterChip(
                            selected = icon == key,
                            onClick = { icon = key },
                            label = { Icon(CategoryIcons.iconFor(key), contentDescription = key) },
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = forExpense, onClick = { forExpense = !forExpense }, label = { Text("Expense") })
                    FilterChip(selected = forIncome, onClick = { forIncome = !forIncome }, label = { Text("Income") })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, icon, forIncome, forExpense) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun SecuritySection(
    lockEnabled: Boolean,
    biometricEnabled: Boolean,
    biometricAvailable: Boolean,
    onToggleLock: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onChangePin: () -> Unit,
) {
    val switchColors = SwitchDefaults.colors(
        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        uncheckedBorderColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("App Lock", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Require a PIN to open the app",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = lockEnabled, onCheckedChange = onToggleLock, colors = switchColors)
            }

            if (lockEnabled) {
                HorizontalDivider()

                if (biometricAvailable) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Use biometrics", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = biometricEnabled, onCheckedChange = onToggleBiometric, colors = switchColors)
                    }
                }

                TextButton(onClick = onChangePin) { Text("Change PIN") }
            }
        }
    }
}

@Composable
private fun DataSection(onExport: () -> Unit, onImport: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Back up all your accounts, categories, and transactions to a file, or restore from a previous backup.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onExport) { Text("Export data") }
                TextButton(onClick = onImport) { Text("Import data") }
            }
        }
    }
}

@Composable
private fun SetPinDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val pinLength = LockViewModel.PIN_LENGTH
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    val pinsMatch = pin.length == pinLength && pin == confirmPin
    val mismatch = confirmPin.length == pinLength && pin != confirmPin

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set a $pinLength-digit PIN") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= pinLength && it.all(Char::isDigit)) pin = it },
                    label = { Text("PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= pinLength && it.all(Char::isDigit)) confirmPin = it },
                    label = { Text("Confirm PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                )
                if (mismatch) {
                    Text(
                        "PINs don't match",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(pin) }, enabled = pinsMatch) { Text("Set PIN") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
