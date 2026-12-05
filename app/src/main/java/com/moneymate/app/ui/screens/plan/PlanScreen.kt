package com.moneymate.app.ui.screens.plan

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.moneymate.app.data.local.CategoryEntity
import com.moneymate.app.data.local.GoalEntity
import com.moneymate.app.data.local.RecurringEntity
import com.moneymate.app.domain.Currencies
import com.moneymate.app.domain.RepeatInterval
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.repeatIntervalOf
import com.moneymate.app.domain.transactionTypeOf
import com.moneymate.app.ui.components.IconMapper
import com.moneymate.app.ui.formatDate
import com.moneymate.app.ui.formatDisplayMoney
import com.moneymate.app.ui.theme.LocalSemanticColors
import com.moneymate.app.ui.viewModelFactory

@Composable
fun PlanScreen(repository: FinanceRepository, modifier: Modifier = Modifier) {
    val viewModel: PlanViewModel = viewModel(
        factory = viewModelFactory { PlanViewModel(repository) }
    )
    val budgets by viewModel.budgetItems.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val recurring by viewModel.recurring.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val baseCurrency by viewModel.baseCurrency.collectAsStateWithLifecycle()
    val hideBalances by viewModel.hideBalances.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddBudget by remember { mutableStateOf(false) }
    var showAddGoal by remember { mutableStateOf(false) }
    var fundingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var showAddRecurring by remember { mutableStateOf(false) }

    val expenseCategories = remember(categories) {
        categories.filter { it.type == TransactionType.EXPENSE.name }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Plan & Goals",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Budgets, savings targets & auto-bills",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = {
                        viewModel.clearError()
                        when (selectedTab) {
                            0 -> showAddBudget = true
                            1 -> showAddGoal = true
                            else -> showAddRecurring = true
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New")
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Budgets", "Goals", "Repeating").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(label) }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                if (budgets.isEmpty()) {
                    item { EmptyPlanCard("No monthly budgets yet.\nTap + New to cap spending in any category.") }
                } else {
                    items(budgets, key = { it.budget.id }) { item ->
                        BudgetCard(item, baseCurrency, hideBalances) {
                            viewModel.deleteBudget(item.budget.id)
                        }
                    }
                }
            }
            1 -> {
                if (goals.isEmpty()) {
                    item { EmptyPlanCard("No savings goals yet.\nTap + New to start saving for something special.") }
                } else {
                    items(goals, key = { it.id }) { goal ->
                        GoalCard(
                            goal = goal,
                            hideBalances = hideBalances,
                            onAddFunds = {
                                viewModel.clearError()
                                fundingGoal = goal
                            },
                            onDelete = { viewModel.deleteGoal(goal.id) }
                        )
                    }
                }
            }
            else -> {
                if (recurring.isEmpty()) {
                    item { EmptyPlanCard("No repeating bills or salary rules yet.\nTap + New to automate regular entries.") }
                } else {
                    items(recurring, key = { it.id }) { rule ->
                        val cat = categories.firstOrNull { it.id == rule.categoryId }
                        val acc = accounts.firstOrNull { it.account.id == rule.accountId }
                        RecurringCard(
                            rule = rule,
                            categoryName = cat?.name,
                            accountName = acc?.account?.name ?: "Account",
                            hideBalances = hideBalances,
                            onToggle = { viewModel.toggleRecurring(rule.id, it) },
                            onDelete = { viewModel.deleteRecurring(rule.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddBudget) {
        AddBudgetSheet(
            categories = expenseCategories,
            baseCurrency = baseCurrency,
            error = error,
            onDismiss = { showAddBudget = false },
            onSave = { catId, limit ->
                viewModel.saveBudget(catId, limit, baseCurrency) { showAddBudget = false }
            }
        )
    }

    if (showAddGoal) {
        AddGoalSheet(
            baseCurrency = baseCurrency,
            error = error,
            onDismiss = { showAddGoal = false },
            onSave = { name, iconKey, color, target ->
                viewModel.saveGoal(name, iconKey, color, target, baseCurrency) { showAddGoal = false }
            }
        )
    }

    fundingGoal?.let { goal ->
        AddGoalFundsSheet(
            goal = goal,
            error = error,
            onDismiss = { fundingGoal = null },
            onSave = { amount ->
                viewModel.addGoalFunds(goal, amount) { fundingGoal = null }
            }
        )
    }

    if (showAddRecurring) {
        AddRecurringSheet(
            accounts = accounts,
            categories = categories,
            error = error,
            onDismiss = { showAddRecurring = false },
            onSave = { type, amount, cur, accId, catId, note, interval ->
                viewModel.saveRecurring(type, amount, cur, accId, catId, note, interval) {
                    showAddRecurring = false
                }
            }
        )
    }
}

@Composable
private fun EmptyPlanCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BudgetCard(
    item: BudgetProgressItem,
    baseCurrency: String,
    hideBalances: Boolean,
    onDelete: () -> Unit
) {
    val semantics = LocalSemanticColors.current
    val pct = (item.progress * 100).toInt()
    val barColor = when {
        item.progress >= 1.0f -> semantics.expense
        item.progress >= 0.75f -> semantics.warning
        else -> semantics.income
    }
    val remaining = item.limitBaseMinor - item.spentBaseMinor

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(barColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(IconMapper.forCategory(item.emoji), contentDescription = null, tint = barColor, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("$pct% used", style = MaterialTheme.typography.labelSmall, color = barColor, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { item.progress.coerceIn(0f, 1f) },
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Spent: ${formatDisplayMoney(item.spentBaseMinor, baseCurrency, hideBalances)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (remaining >= 0) "Left: ${formatDisplayMoney(remaining, baseCurrency, hideBalances)}"
                    else "Over by: ${formatDisplayMoney(-remaining, baseCurrency, hideBalances)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (remaining >= 0) MaterialTheme.colorScheme.onSurface else semantics.expense
                )
            }
        }
    }
}

@Composable
private fun GoalCard(
    goal: GoalEntity,
    hideBalances: Boolean,
    onAddFunds: () -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (goal.targetMinor <= 0L) 0f else (goal.savedMinor.toFloat() / goal.targetMinor.toFloat()).coerceIn(0f, 1f)
    val pct = (progress * 100).toInt()
    val accent = Color(goal.colorHex)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(IconMapper.forCategory(goal.emoji), contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(goal.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("$pct% saved", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onAddFunds) { Text("+ Add") }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Saved: ${formatDisplayMoney(goal.savedMinor, goal.currencyCode, hideBalances)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Target: ${formatDisplayMoney(goal.targetMinor, goal.currencyCode, hideBalances)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun RecurringCard(
    rule: RecurringEntity,
    categoryName: String?,
    accountName: String,
    hideBalances: Boolean,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val semantics = LocalSemanticColors.current
    val type = transactionTypeOf(rule.type)
    val interval = repeatIntervalOf(rule.interval)
    val color = if (type == TransactionType.INCOME) semantics.income else semantics.expense

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(rule.note.ifBlank { categoryName ?: type.label }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("${interval.label} · $accountName · Next ${formatDate(rule.nextDateUtc)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatDisplayMoney(rule.amountMinor, rule.currencyCode, hideBalances), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
            }
            Switch(checked = rule.active, onCheckedChange = onToggle)
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBudgetSheet(
    categories: List<CategoryEntity>,
    baseCurrency: String,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (Long?, String) -> Unit
) {
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var limitInput by rememberSaveable { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val selectedName = selectedCategoryId?.let { id ->
        categories.firstOrNull { it.id == id }?.name
    } ?: "Overall Monthly Budget"

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("New Monthly Budget", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { expanded = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(selectedName, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Overall Monthly Budget") },
                        onClick = { selectedCategoryId = null; expanded = false }
                    )
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name) },
                            onClick = { selectedCategoryId = cat.id; expanded = false }
                        )
                    }
                }
            }
            OutlinedTextField(
                value = limitInput,
                onValueChange = { limitInput = it },
                label = { Text("Monthly limit ($baseCurrency)") },
                prefix = { Text(Currencies.symbolOf(baseCurrency) + " ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = { onSave(selectedCategoryId, limitInput) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) { Text("Save Budget") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddGoalSheet(
    baseCurrency: String,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var iconKey by remember { mutableStateOf("flag") }
    var colorHex by remember { mutableLongStateOf(DefaultData.palette.first()) }
    var target by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("New Savings Goal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(DefaultData.goalIcons) { key ->
                    val sel = iconKey == key
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (sel) Color(colorHex).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                            .then(if (sel) Modifier.border(2.dp, Color(colorHex), CircleShape) else Modifier)
                            .clickable { iconKey = key },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(IconMapper.forCategory(key), contentDescription = null, tint = if (sel) Color(colorHex) else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DefaultData.palette.take(8).forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .then(if (colorHex == hex) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable { colorHex = hex }
                    )
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Goal name (e.g. Emergency Fund)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = target,
                onValueChange = { target = it },
                label = { Text("Target ($baseCurrency)") },
                prefix = { Text(Currencies.symbolOf(baseCurrency) + " ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = { onSave(name, iconKey, colorHex, target) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) { Text("Create Goal") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGoalFundsSheet(
    goal: GoalEntity,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var amount by rememberSaveable { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Add to ${goal.name}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount (${goal.currencyCode})") },
                prefix = { Text(Currencies.symbolOf(goal.currencyCode) + " ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = { onSave(amount) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) { Text("Add Funds") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRecurringSheet(
    accounts: List<AccountWithBalance>,
    categories: List<CategoryEntity>,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (TransactionType, String, String, Long?, Long?, String, RepeatInterval) -> Unit
) {
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var interval by remember { mutableStateOf(RepeatInterval.MONTHLY) }
    val account = accounts.firstOrNull()
    val currency = account?.account?.currencyCode ?: "USD"
    val matchingCat = categories.firstOrNull { it.type == type.name }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("New Repeating Entry", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = type == TransactionType.EXPENSE, onClick = { type = TransactionType.EXPENSE }, label = { Text("Expense") })
                FilterChip(selected = type == TransactionType.INCOME, onClick = { type = TransactionType.INCOME }, label = { Text("Income") })
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Title (e.g. Rent, Internet, Salary)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount ($currency)") },
                prefix = { Text(Currencies.symbolOf(currency) + " ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RepeatInterval.entries) { item ->
                    FilterChip(selected = interval == item, onClick = { interval = item }, label = { Text(item.label) })
                }
            }
            if (error != null) Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = { onSave(type, amount, currency, account?.account?.id, matchingCat?.id, note, interval) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) { Text("Save Repeating Entry") }
        }
    }
}
