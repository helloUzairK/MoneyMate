package com.moneymate.app.ui.screens.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneymate.app.data.DefaultData
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.data.local.AccountWithBalance
import com.moneymate.app.domain.AccountType
import com.moneymate.app.domain.Currencies
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.accountTypeOf
import com.moneymate.app.ui.components.CurrencyPickerDialog
import com.moneymate.app.ui.components.IconMapper
import com.moneymate.app.ui.formatDisplayMoney
import com.moneymate.app.ui.theme.LocalSemanticColors
import com.moneymate.app.ui.viewModelFactory

@Composable
fun AccountsScreen(repository: FinanceRepository, modifier: Modifier = Modifier) {
    val viewModel: AccountsViewModel = viewModel(
        factory = viewModelFactory { AccountsViewModel(repository) }
    )
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val baseCurrency by viewModel.baseCurrency.collectAsStateWithLifecycle()
    val hideBalances by viewModel.hideBalances.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var showAddSheet by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<AccountWithBalance?>(null) }
    val semantics = LocalSemanticColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Accounts", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("${accounts.size} active", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = { viewModel.clearError(); showAddSheet = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Assets", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatDisplayMoney(summary.assetsMinor, baseCurrency, hideBalances), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = semantics.income)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Liabilities", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatDisplayMoney(summary.liabilitiesMinor, baseCurrency, hideBalances), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = semantics.expense)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Net Worth", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatDisplayMoney(summary.netWorthMinor, baseCurrency, hideBalances), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(accounts, key = { it.account.id }) { account ->
            AccountListCard(account, hideBalances) {
                viewModel.clearError()
                editingAccount = account
            }
        }
    }

    if (showAddSheet) {
        AddAccountSheet(
            defaultCurrency = baseCurrency,
            error = error,
            onDismiss = { showAddSheet = false; viewModel.clearError() },
            onSave = { name, type, currency, color, opening ->
                viewModel.addAccount(name, type, currency, color, opening) { showAddSheet = false }
            }
        )
    }

    editingAccount?.let { item ->
        EditAccountSheet(
            item = item,
            error = error,
            onDismiss = { editingAccount = null; viewModel.clearError() },
            onSave = { newName, newType, newColor ->
                viewModel.updateAccount(item.account, newName, newType, newColor) { editingAccount = null }
            },
            onReconcile = { targetText ->
                viewModel.reconcileBalance(item.account, item.balanceMinor, targetText) { editingAccount = null }
            },
            onArchive = {
                viewModel.archiveAccount(item.account.id)
                editingAccount = null
            }
        )
    }
}

@Composable
private fun AccountListCard(account: AccountWithBalance, hideBalances: Boolean, onClick: () -> Unit) {
    val accent = Color(account.account.colorHex)
    val info = Currencies.of(account.account.currencyCode)
    val typeInfo = accountTypeOf(account.account.type)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(IconMapper.forAccount(typeInfo), contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(account.account.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("${typeInfo.label} · ${info.flag} ${info.code}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                formatDisplayMoney(account.balanceMinor, account.account.currencyCode, hideBalances),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAccountSheet(
    defaultCurrency: String,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, AccountType, String, Long, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var type by remember { mutableStateOf(AccountType.BANK) }
    var currencyCode by rememberSaveable { mutableStateOf(defaultCurrency) }
    var colorHex by remember { mutableLongStateOf(DefaultData.palette.first()) }
    var opening by rememberSaveable { mutableStateOf("") }
    var showCurrencyPicker by remember { mutableStateOf(false) }

    val curInfo = Currencies.of(currencyCode)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("New Account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Account name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = { showCurrencyPicker = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Currency: ${curInfo.flag} ${curInfo.code} (${curInfo.symbol})")
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AccountType.entries) { accountType ->
                    FilterChip(
                        selected = type == accountType,
                        onClick = { type = accountType },
                        leadingIcon = { Icon(IconMapper.forAccount(accountType), contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(accountType.label) }
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(DefaultData.palette.take(8)) { hex ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .then(if (colorHex == hex) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { colorHex = hex }
                    )
                }
            }
            OutlinedTextField(
                value = opening,
                onValueChange = { opening = it },
                label = { Text("Opening balance (optional)") },
                singleLine = true,
                prefix = { Text("${curInfo.symbol} ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = { onSave(name, type, currencyCode, colorHex, opening) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) { Text("Add Account") }
        }
    }

    if (showCurrencyPicker) {
        CurrencyPickerDialog(
            selectedCode = currencyCode,
            onSelect = { currencyCode = it.code },
            onDismiss = { showCurrencyPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditAccountSheet(
    item: AccountWithBalance,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, AccountType, Long) -> Unit,
    onReconcile: (String) -> Unit,
    onArchive: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf(item.account.name) }
    var type by remember { mutableStateOf(accountTypeOf(item.account.type)) }
    var colorHex by remember { mutableLongStateOf(item.account.colorHex) }
    var reconcileInput by rememberSaveable {
        mutableStateOf(Money.formatPlainInput(item.balanceMinor, item.account.currencyCode))
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Manage Account", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onArchive) {
                    Text("Archive", color = MaterialTheme.colorScheme.error)
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Account name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AccountType.entries) { accountType ->
                    FilterChip(
                        selected = type == accountType,
                        onClick = { type = accountType },
                        leadingIcon = { Icon(IconMapper.forAccount(accountType), contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(accountType.label) }
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(DefaultData.palette.take(8)) { hex ->
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .then(if (colorHex == hex) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { colorHex = hex }
                    )
                }
            }
            Text("Adjust real balance (${item.account.currencyCode})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = reconcileInput,
                    onValueChange = { reconcileInput = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { onReconcile(reconcileInput) }, shape = RoundedCornerShape(12.dp)) { Text("Adjust") }
            }
            if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = { onSave(name, type, colorHex) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) { Text("Save Changes") }
        }
    }
}
