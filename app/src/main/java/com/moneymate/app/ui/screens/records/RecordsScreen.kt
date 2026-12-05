package com.moneymate.app.ui.screens.records

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.data.local.TransactionRow
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.ui.components.TransactionDetailSheet
import com.moneymate.app.ui.components.TransactionRowItem
import com.moneymate.app.ui.formatDate
import com.moneymate.app.ui.formatDisplayMoney
import com.moneymate.app.ui.theme.LocalSemanticColors
import com.moneymate.app.ui.viewModelFactory

@Composable
fun RecordsScreen(
    repository: FinanceRepository,
    initialAccountId: Long? = null,
    onEditTransaction: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewModel: RecordsViewModel = viewModel(
        key = "records-${initialAccountId ?: "all"}",
        factory = viewModelFactory { RecordsViewModel(repository, initialAccountId) }
    )
    val transactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val selectedAccountId by viewModel.selectedAccountId.collectAsStateWithLifecycle()
    val onlyPlanned by viewModel.onlyPlanned.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val baseCurrency by viewModel.baseCurrency.collectAsStateWithLifecycle()
    val hideBalances by viewModel.hideBalances.collectAsStateWithLifecycle()

    val semantics = LocalSemanticColors.current
    var inspectedRow by remember { mutableStateOf<TransactionRow?>(null) }
    val grouped = remember(transactions) { transactions.groupBy { formatDate(it.dateUtc) } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            Text(
                text = "Transactions",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search notes, categories, accounts...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == null && !onlyPlanned,
                        onClick = { viewModel.setTypeFilter(null); viewModel.setOnlyPlanned(false) },
                        label = { Text("All") }
                    )
                }
                item {
                    FilterChip(
                        selected = onlyPlanned,
                        onClick = { viewModel.setOnlyPlanned(!onlyPlanned) },
                        label = { Text("Planned") }
                    )
                }
                items(TransactionType.entries) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { viewModel.setTypeFilter(if (selectedType == type) null else type) },
                        label = { Text(type.label) }
                    )
                }
            }
        }

        if (accounts.size > 1) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedAccountId == null,
                            onClick = { viewModel.setAccountFilter(null) },
                            label = { Text("All accounts") }
                        )
                    }
                    items(accounts, key = { it.account.id }) { acc ->
                        FilterChip(
                            selected = selectedAccountId == acc.account.id,
                            onClick = {
                                viewModel.setAccountFilter(
                                    if (selectedAccountId == acc.account.id) null else acc.account.id
                                )
                            },
                            label = { Text("${acc.account.name} (${acc.account.currencyCode})") }
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${summary.count} records",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "+${formatDisplayMoney(summary.inflowMinor, baseCurrency, hideBalances)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = semantics.income,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "-${formatDisplayMoney(summary.outflowMinor, baseCurrency, hideBalances)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = semantics.expense,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (transactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No matching transactions.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            grouped.forEach { (date, rows) ->
                item(key = "header-$date") {
                    Text(
                        text = date,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                    )
                }
                items(rows, key = { it.id }) { row ->
                    TransactionRowItem(
                        row = row,
                        baseCurrency = baseCurrency,
                        hideBalances = hideBalances,
                        onClick = { inspectedRow = row }
                    )
                }
            }
        }
    }

    inspectedRow?.let { row ->
        TransactionDetailSheet(
            row = row,
            onDismiss = { inspectedRow = null },
            onEdit = onEditTransaction,
            onDuplicate = { viewModel.duplicateTransaction(it) },
            onDelete = { viewModel.deleteTransaction(context, it) },
            onMarkRealized = { viewModel.markRealized(context, it) }
        )
    }
}
