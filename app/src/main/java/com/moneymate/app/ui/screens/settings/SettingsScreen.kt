package com.moneymate.app.ui.screens.settings

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moneymate.app.data.DefaultData
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.data.local.CategoryEntity
import com.moneymate.app.domain.Currencies
import com.moneymate.app.domain.ThemeMode
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.ui.components.CurrencyPickerDialog
import com.moneymate.app.ui.components.IconMapper
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    repository: FinanceRepository,
    onBack: () -> Unit,
    onOpenHelp: () -> Unit,
    onResetComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val baseCurrency by repository.prefs.baseCurrency.collectAsStateWithLifecycle()
    val themeMode by repository.prefs.themeMode.collectAsStateWithLifecycle()
    val hideBalances by repository.prefs.hideBalances.collectAsStateWithLifecycle()
    val userName by repository.prefs.userName.collectAsStateWithLifecycle()
    val pinEnabled by repository.prefs.pinEnabled.collectAsStateWithLifecycle()
    val biometricEnabled by repository.prefs.biometricEnabled.collectAsStateWithLifecycle()
    val categories by repository.categories.collectAsStateWithLifecycle(initialValue = emptyList())
    val rates by repository.exchangeRateEntities.collectAsStateWithLifecycle(initialValue = emptyList())
    val allTransactions by repository.transactions.collectAsStateWithLifecycle(initialValue = emptyList())

    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showRatesDialog by remember { mutableStateOf(false) }
    var showCategoriesDialog by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Could not read file")
                    repository.restoreBackupJson(json)
                    Toast.makeText(context, "Backup restored successfully!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, e.message ?: "Invalid backup file", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val curInfo = Currencies.of(baseCurrency)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        item {
            SectionHeader("Profile & Guide")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsRow(
                        title = "Your Name",
                        subtitle = userName.ifBlank { "Tap to personalize greeting" },
                        trailing = if (userName.isBlank()) "Set" else userName,
                        onClick = { showNameDialog = true }
                    )
                    SettingsRow(
                        title = "How to Use MoneyMate",
                        subtitle = "Step-by-step guide & tips",
                        trailing = "Open",
                        onClick = onOpenHelp
                    )
                }
            }
        }

        item {
            SectionHeader("Currency & Rates")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsRow(
                        title = "Main Display Currency",
                        subtitle = "Totals & charts convert to this",
                        trailing = "${curInfo.flag} ${curInfo.code}",
                        onClick = { showCurrencyPicker = true }
                    )
                    SettingsRow(
                        title = "Exchange Rates",
                        subtitle = "Customize offline FX rates (vs 1 USD)",
                        trailing = "${rates.size}",
                        onClick = { showRatesDialog = true }
                    )
                }
            }
        }

        item {
            SectionHeader("Appearance & Security")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Theme", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = { repository.prefs.setThemeMode(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hide Balances", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("Mask amounts on dashboards", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = hideBalances, onCheckedChange = { repository.prefs.setHideBalances(it) })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("4-Digit PIN Lock", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Text("Require PIN when opening MoneyMate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = pinEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) showPinDialog = true else repository.prefs.clearPin()
                            }
                        )
                    }
                    if (pinEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Fingerprint / Face Unlock", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text("Use device biometrics with PIN fallback", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = biometricEnabled, onCheckedChange = { repository.prefs.setBiometricEnabled(it) })
                        }
                    }
                }
            }
        }

        item {
            SectionHeader("Categories & Data Backup")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    SettingsRow(
                        title = "Manage Categories",
                        subtitle = "Add or remove income & expense categories",
                        trailing = "${categories.size}",
                        onClick = { showCategoriesDialog = true }
                    )
                    SettingsRow(
                        title = "Export CSV Spreadsheet",
                        subtitle = "Share ${allTransactions.size} transactions",
                        trailing = "Share",
                        onClick = {
                            val csv = repository.buildCsv(allTransactions)
                            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                            val file = File(dir, "moneymate_transactions.csv")
                            file.writeText(csv)
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Export MoneyMate CSV"))
                        }
                    )
                    SettingsRow(
                        title = "Export Full Backup (JSON)",
                        subtitle = "Save accounts, budgets, goals & history",
                        trailing = "Backup",
                        onClick = {
                            scope.launch {
                                val json = repository.exportBackupJson()
                                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                                val file = File(dir, "moneymate_backup.json")
                                file.writeText(json)
                                repository.prefs.markBackupDone()
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Save MoneyMate Backup"))
                            }
                        }
                    )
                    SettingsRow(
                        title = "Restore from Backup",
                        subtitle = "Import a MoneyMate JSON backup file",
                        trailing = "Restore",
                        onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) }
                    )
                    SettingsRow(
                        title = "Reset All App Data",
                        subtitle = "Erase everything and start fresh",
                        trailing = "Reset",
                        isDanger = true,
                        onClick = { showResetConfirm = true }
                    )
                }
            }
        }
    }

    if (showCurrencyPicker) {
        CurrencyPickerDialog(
            selectedCode = baseCurrency,
            onSelect = { repository.prefs.setBaseCurrency(it.code) },
            onDismiss = { showCurrencyPicker = false }
        )
    }

    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(userName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Your First Name") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { repository.prefs.setUserName(nameInput); showNameDialog = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showNameDialog = false }) { Text("Cancel") } }
        )
    }

    if (showPinDialog) {
        var pinInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit PIN") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                    label = { Text("4 digits") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    enabled = pinInput.length == 4,
                    onClick = { repository.prefs.setPin(pinInput); showPinDialog = false }
                ) { Text("Enable PIN") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset all data?") },
            text = { Text("This permanently deletes all accounts, transactions, budgets, and goals.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        scope.launch {
                            repository.deleteAllData()
                            onResetComplete()
                        }
                    }
                ) { Text("Reset", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showRatesDialog) {
        var editingCode by remember { mutableStateOf<String?>(null) }
        var rateInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showRatesDialog = false },
            title = { Text("FX Rates (1 USD =)") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(rates, key = { it.currencyCode }) { rate ->
                        val info = Currencies.of(rate.currencyCode)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (rate.currencyCode != "USD") {
                                        editingCode = rate.currencyCode
                                        rateInput = rate.rateToUsd.toString()
                                    }
                                }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${info.flag} ${rate.currencyCode}")
                            Text(rate.rateToUsd.toString(), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRatesDialog = false }) { Text("Done") } },
            dismissButton = {
                TextButton(onClick = { scope.launch { repository.resetDefaultRates() } }) { Text("Reset Defaults") }
            }
        )

        editingCode?.let { code ->
            AlertDialog(
                onDismissRequest = { editingCode = null },
                title = { Text("1 USD in $code") },
                text = {
                    OutlinedTextField(
                        value = rateInput,
                        onValueChange = { rateInput = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        rateInput.toDoubleOrNull()?.takeIf { it > 0.0 }?.let { parsed ->
                            scope.launch { repository.updateExchangeRate(code, parsed); editingCode = null }
                        }
                    }) { Text("Save") }
                },
                dismissButton = { TextButton(onClick = { editingCode = null }) { Text("Cancel") } }
            )
        }
    }

    if (showCategoriesDialog) {
        var newName by remember { mutableStateOf("") }
        var newIconKey by remember { mutableStateOf("label") }
        var newColor by remember { mutableLongStateOf(DefaultData.palette.first()) }
        var newType by remember { mutableStateOf(TransactionType.EXPENSE) }
        var editingCat by remember { mutableStateOf<CategoryEntity?>(null) }

        ModalBottomSheet(onDismissRequest = { showCategoriesDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (editingCat != null) "Edit Category" else "Manage Categories",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = newType == TransactionType.EXPENSE, onClick = { newType = TransactionType.EXPENSE; editingCat = null }, label = { Text("Expense") })
                    FilterChip(selected = newType == TransactionType.INCOME, onClick = { newType = TransactionType.INCOME; editingCat = null }, label = { Text("Income") })
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DefaultData.iconChoices) { key ->
                        val sel = newIconKey == key
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (sel) Color(newColor).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                                .then(if (sel) Modifier.border(2.dp, Color(newColor), CircleShape) else Modifier)
                                .clickable { newIconKey = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(IconMapper.forCategory(key), contentDescription = null, tint = if (sel) Color(newColor) else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DefaultData.palette) { hex ->
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .then(if (newColor == hex) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                .clickable { newColor = hex }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text(if (editingCat != null) "Rename category" else "New category name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        enabled = newName.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        onClick = {
                            scope.launch {
                                val target = editingCat
                                if (target != null) {
                                    repository.saveCategory(target.copy(name = newName, emoji = newIconKey, colorHex = newColor))
                                } else {
                                    repository.saveCategory(CategoryEntity(name = newName, type = newType.name, emoji = newIconKey, colorHex = newColor))
                                }
                                newName = ""
                                editingCat = null
                            }
                        }
                    ) {
                        Text(if (editingCat != null) "Save" else "Add")
                    }
                }
                LazyColumn(modifier = Modifier.heightIn(max = 240.dp)) {
                    items(categories.filter { it.type == newType.name }, key = { it.id }) { cat ->
                        val c = Color(cat.colorHex)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(c.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(IconMapper.forCategory(cat.emoji), contentDescription = null, tint = c, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(cat.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                editingCat = cat
                                newName = cat.name
                                newIconKey = cat.emoji
                                newColor = cat.colorHex
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { scope.launch { repository.deleteCategory(cat.id) } }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    trailing: String,
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
    )
}
