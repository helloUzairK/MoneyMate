package com.moneymate.app.ui.screens.add

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneymate.app.data.DefaultData
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.data.local.AccountWithBalance
import com.moneymate.app.data.local.CategoryEntity
import com.moneymate.app.domain.Calculator
import com.moneymate.app.domain.Currencies
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.transactionTypeOf
import com.moneymate.app.ui.components.IconMapper
import com.moneymate.app.ui.formatDate
import com.moneymate.app.ui.formatTime
import com.moneymate.app.ui.viewModelFactory
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(
    repository: FinanceRepository,
    initialType: TransactionType = TransactionType.EXPENSE,
    editTransactionId: Long? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewModel: AddTransactionViewModel = viewModel(
        factory = viewModelFactory { AddTransactionViewModel(repository) }
    )
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val exchangeRates by viewModel.exchangeRates.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var type by remember { mutableStateOf(initialType) }
    var amount by rememberSaveable { mutableStateOf("") }
    var convertedAmount by rememberSaveable { mutableStateOf("") }
    var accountId by remember { mutableStateOf<Long?>(null) }
    var counterAccountId by remember { mutableStateOf<Long?>(null) }
    var categoryId by remember { mutableStateOf<Long?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    var dateUtc by remember { mutableStateOf(System.currentTimeMillis()) }
    var isPlanned by remember { mutableStateOf(false) }
    var notifyMe by remember { mutableStateOf(false) }
    var loadedExisting by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCategorySheet by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) notifyMe = false
    }

    LaunchedEffect(editTransactionId) {
        if (editTransactionId != null && !loadedExisting) {
            viewModel.loadExisting(editTransactionId)?.let { existing ->
                type = transactionTypeOf(existing.type)
                amount = Money.formatPlainInput(existing.amountMinor, existing.currencyCode)
                accountId = existing.accountId
                counterAccountId = existing.counterAccountId
                categoryId = existing.categoryId
                note = existing.note
                dateUtc = existing.dateUtc
                isPlanned = existing.isPlanned
                notifyMe = existing.remindAtUtc != null
                if (existing.convertedAmountMinor != null) {
                    val destCur = accounts.firstOrNull { it.account.id == existing.counterAccountId }?.account?.currencyCode ?: "USD"
                    convertedAmount = Money.formatPlainInput(existing.convertedAmountMinor, destCur)
                }
                loadedExisting = true
            }
        }
    }

    LaunchedEffect(accounts) {
        if (accountId == null && accounts.isNotEmpty()) {
            accountId = accounts.first().account.id
        }
    }

    val selectedAccount = accounts.firstOrNull { it.account.id == accountId }
    val selectedCounterAccount = accounts.firstOrNull { it.account.id == counterAccountId }
    val sourceCurrency = selectedAccount?.account?.currencyCode ?: repository.prefs.baseCurrency.value
    val destCurrency = selectedCounterAccount?.account?.currencyCode
    val isCrossCurrencyTransfer = type == TransactionType.TRANSFER &&
        destCurrency != null &&
        !destCurrency.equals(sourceCurrency, ignoreCase = true)

    LaunchedEffect(amount, sourceCurrency, destCurrency, type, exchangeRates) {
        if (isCrossCurrencyTransfer && destCurrency != null) {
            val evaluated = if (Calculator.hasOperator(amount)) Calculator.evaluate(amount)?.toPlainString() ?: amount else amount
            val parsed = Money.parseToMinor(evaluated, sourceCurrency)
            if (parsed != null) {
                val est = Money.convert(parsed, sourceCurrency, destCurrency, exchangeRates)
                convertedAmount = Money.formatPlainInput(est, destCurrency)
            }
        }
    }

    val filteredCategories = categories.filter { it.type == type.name }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (editTransactionId != null) "Edit Transaction" else "New Transaction",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TransactionType.entries) { option ->
                FilterChip(
                    selected = type == option,
                    onClick = {
                        type = option
                        categoryId = null
                        counterAccountId = null
                        viewModel.clearError()
                    },
                    label = { Text(option.label) }
                )
            }
        }

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount ($sourceCurrency)") },
            prefix = { Text(Currencies.symbolOf(sourceCurrency) + " ") },
            placeholder = { Text("0.00 or 12+8") },
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineSmall,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("+", "−", "×", "÷").forEach { op ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            if (amount.isNotEmpty() && !Calculator.isOperator(amount.last())) {
                                amount += op
                            }
                        }
                ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(op, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        Calculator.evaluate(amount)?.let { amount = it.toPlainString() }
                    }
            ) {
                Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Text("=", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        AccountPicker(
            label = if (type == TransactionType.TRANSFER) "From account" else "Account",
            accounts = accounts,
            selectedId = accountId,
            onSelect = { accountId = it }
        )

        if (type == TransactionType.TRANSFER) {
            AccountPicker(
                label = "To account",
                accounts = accounts.filter { it.account.id != accountId },
                selectedId = counterAccountId,
                onSelect = { counterAccountId = it }
            )
            if (isCrossCurrencyTransfer && destCurrency != null) {
                OutlinedTextField(
                    value = convertedAmount,
                    onValueChange = { convertedAmount = it },
                    label = { Text("Destination amount ($destCurrency)") },
                    prefix = { Text(Currencies.symbolOf(destCurrency) + " ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else if (type != TransactionType.ADJUSTMENT) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Category", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val selectedCat = filteredCategories.firstOrNull { it.id == categoryId }
                    if (selectedCat != null) {
                        TextButton(
                            onClick = {
                                editingCategory = selectedCat
                                showCategorySheet = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rename")
                        }
                    }
                    TextButton(
                        onClick = {
                            editingCategory = null
                            showCategorySheet = true
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("New")
                    }
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredCategories.forEach { cat ->
                    val isSelected = categoryId == cat.id
                    val accent = Color(cat.colorHex)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) accent.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surface)
                            .then(if (isSelected) Modifier.border(1.5.dp, accent, RoundedCornerShape(12.dp)) else Modifier)
                            .clickable { categoryId = if (isSelected) null else cat.id }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = IconMapper.forCategory(cat.emoji),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = cat.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (optional)") },
            placeholder = { Text("e.g. Rent due, Expected Salary, Lunch") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // Date & Time selection (past, present, or future)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = false,
                onClick = {
                    dateUtc = System.currentTimeMillis()
                    isPlanned = false
                },
                label = { Text("Now") }
            )
            FilterChip(
                selected = false,
                onClick = {
                    dateUtc = System.currentTimeMillis() - 86_400_000L
                    isPlanned = false
                },
                label = { Text("Yesterday") }
            )
            FilterChip(
                selected = false,
                onClick = {
                    val cal = Calendar.getInstance().apply { add(Calendar.MONTH, 1) }
                    dateUtc = cal.timeInMillis
                    isPlanned = true
                },
                label = { Text("Next Month") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(formatDate(dateUtc))
            }
            OutlinedButton(
                onClick = {
                    val cal = Calendar.getInstance().apply { timeInMillis = dateUtc }
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            val updated = Calendar.getInstance().apply {
                                timeInMillis = dateUtc
                                set(Calendar.HOUR_OF_DAY, hour)
                                set(Calendar.MINUTE, minute)
                                set(Calendar.SECOND, 0)
                            }
                            dateUtc = updated.timeInMillis
                            if (dateUtc > System.currentTimeMillis() + 60_000L) isPlanned = true
                        },
                        cal.get(Calendar.HOUR_OF_DAY),
                        cal.get(Calendar.MINUTE),
                        false
                    ).show()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(formatTime(dateUtc))
            }
        }

        // Future / Planned & Notification Card
        if (type != TransactionType.ADJUSTMENT) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Planned / Future Entry", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Separate from real balance; shown in Estimated Balance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isPlanned,
                            onCheckedChange = {
                                isPlanned = it
                                if (!it) notifyMe = false
                            }
                        )
                    }
                    if (isPlanned) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Notify me at scheduled time", style = MaterialTheme.typography.bodyMedium)
                            }
                            Switch(
                                checked = notifyMe,
                                onCheckedChange = { enabled ->
                                    notifyMe = enabled
                                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (error != null) {
            Text(error ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                viewModel.save(
                    context = context,
                    editId = editTransactionId,
                    type = type,
                    amountInput = amount,
                    currencyCode = sourceCurrency,
                    convertedAmountInput = if (isCrossCurrencyTransfer) convertedAmount else null,
                    counterCurrencyCode = destCurrency,
                    accountId = accountId,
                    counterAccountId = counterAccountId,
                    categoryId = categoryId,
                    note = note,
                    dateUtc = dateUtc,
                    isPlanned = isPlanned,
                    notifyMe = notifyMe,
                    onSuccess = onSaved
                )
            },
            enabled = !saving && accounts.isNotEmpty(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            if (saving) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Text(if (editTransactionId != null) "Update Transaction" else "Save Transaction", style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateUtc)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { pickedDay ->
                            val oldCal = Calendar.getInstance().apply { timeInMillis = dateUtc }
                            val newCal = Calendar.getInstance().apply {
                                timeInMillis = pickedDay
                                set(Calendar.HOUR_OF_DAY, oldCal.get(Calendar.HOUR_OF_DAY))
                                set(Calendar.MINUTE, oldCal.get(Calendar.MINUTE))
                            }
                            dateUtc = newCal.timeInMillis
                            if (dateUtc > System.currentTimeMillis() + 60_000L) isPlanned = true
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }

    if (showCategorySheet) {
        QuickCategorySheet(
            existing = editingCategory,
            type = type,
            onDismiss = { showCategorySheet = false },
            onSave = { name, iconKey, colorHex ->
                viewModel.saveCategory(editingCategory, name, type, iconKey, colorHex)
                showCategorySheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun QuickCategorySheet(
    existing: CategoryEntity?,
    type: TransactionType,
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var iconKey by remember { mutableStateOf(existing?.emoji ?: "label") }
    var colorHex by remember { mutableLongStateOf(existing?.colorHex ?: DefaultData.palette.first()) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (existing != null) "Edit Category" else "New ${type.label} Category",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Category name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text("Icon", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(DefaultData.iconChoices) { key ->
                    val selected = iconKey == key
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) Color(colorHex).copy(alpha = 0.22f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .then(if (selected) Modifier.border(2.dp, Color(colorHex), CircleShape) else Modifier)
                            .clickable { iconKey = key },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = IconMapper.forCategory(key),
                            contentDescription = null,
                            tint = if (selected) Color(colorHex) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Text("Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DefaultData.palette.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .then(if (colorHex == hex) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { colorHex = hex }
                    )
                }
            }
            Button(
                onClick = { if (name.isNotBlank()) onSave(name, iconKey, colorHex) },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (existing != null) "Save Changes" else "Create Category")
            }
        }
    }
}

@Composable
private fun AccountPicker(
    label: String,
    accounts: List<AccountWithBalance>,
    selectedId: Long?,
    onSelect: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = accounts.firstOrNull { it.account.id == selectedId }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    selected?.let { "${it.account.name} (${it.account.currencyCode})" } ?: "Select account",
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1
                )
            }
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            accounts.forEach { account ->
                DropdownMenuItem(
                    text = { Text("${account.account.name} · ${Money.format(account.balanceMinor, account.account.currencyCode)}") },
                    onClick = { onSelect(account.account.id); expanded = false }
                )
            }
        }
    }
}
