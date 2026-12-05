package com.moneymate.app.ui.screens.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.data.local.BudgetEntity
import com.moneymate.app.data.local.GoalEntity
import com.moneymate.app.data.local.RecurringEntity
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.Periods
import com.moneymate.app.domain.RepeatInterval
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.transactionTypeOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BudgetProgressItem(
    val budget: BudgetEntity,
    val title: String,
    val emoji: String,
    val limitBaseMinor: Long,
    val spentBaseMinor: Long
) {
    val progress: Float
        get() = if (limitBaseMinor <= 0L) 0f else (spentBaseMinor.toFloat() / limitBaseMinor.toFloat()).coerceAtLeast(0f)
}

class PlanViewModel(private val repository: FinanceRepository) : ViewModel() {

    val baseCurrency = repository.prefs.baseCurrency
    val hideBalances = repository.prefs.hideBalances

    val accounts = repository.accounts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val categories = repository.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val goals = repository.goals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val recurring = repository.recurring.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    val budgetItems = combine(
        repository.budgets,
        repository.categories,
        repository.transactions,
        repository.prefs.baseCurrency,
        repository.ratesMap
    ) { budgets, cats, txns, base, rates ->
        val range = Periods.currentMonth()
        val monthExpenses = txns.filter {
            it.dateUtc in range && transactionTypeOf(it.type) == TransactionType.EXPENSE
        }
        val catMap = cats.associateBy { it.id }

        budgets.map { b ->
            val limitBase = Money.convert(b.limitMinor, b.currencyCode, base, rates)
            val spentBase = monthExpenses
                .filter { b.categoryId == null || it.categoryId == b.categoryId }
                .sumOf { Money.convert(it.amountMinor, it.currencyCode, base, rates) }
            val cat = b.categoryId?.let { catMap[it] }
            BudgetProgressItem(
                budget = b,
                title = cat?.name ?: "Overall Monthly Budget",
                emoji = cat?.emoji ?: "📊",
                limitBaseMinor = limitBase,
                spentBaseMinor = spentBase
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveBudget(categoryId: Long?, limitInput: String, currencyCode: String, onSuccess: () -> Unit) {
        val limit = Money.parseToMinor(limitInput, currencyCode)
        if (limit == null) {
            _error.value = "Enter a valid budget limit"
            return
        }
        viewModelScope.launch {
            repository.saveBudget(null, categoryId, limit, currencyCode)
            _error.value = null
            onSuccess()
        }
    }

    fun deleteBudget(id: Long) = viewModelScope.launch { repository.deleteBudget(id) }

    fun saveGoal(name: String, emoji: String, colorHex: Long, targetInput: String, currencyCode: String, onSuccess: () -> Unit) {
        if (name.isBlank()) {
            _error.value = "Enter a goal name"
            return
        }
        val target = Money.parseToMinor(targetInput, currencyCode)
        if (target == null) {
            _error.value = "Enter a valid target amount"
            return
        }
        viewModelScope.launch {
            repository.saveGoal(
                GoalEntity(
                    name = name.trim(),
                    emoji = emoji,
                    colorHex = colorHex,
                    targetMinor = target,
                    currencyCode = currencyCode
                )
            )
            _error.value = null
            onSuccess()
        }
    }

    fun addGoalFunds(goal: GoalEntity, amountInput: String, onSuccess: () -> Unit) {
        val delta = Money.parseToMinor(amountInput, goal.currencyCode)
        if (delta == null) {
            _error.value = "Enter a valid amount"
            return
        }
        viewModelScope.launch {
            repository.addToGoal(goal.id, delta)
            _error.value = null
            onSuccess()
        }
    }

    fun deleteGoal(id: Long) = viewModelScope.launch { repository.deleteGoal(id) }

    fun saveRecurring(
        type: TransactionType,
        amountInput: String,
        currencyCode: String,
        accountId: Long?,
        categoryId: Long?,
        note: String,
        interval: RepeatInterval,
        onSuccess: () -> Unit
    ) {
        val amount = Money.parseToMinor(amountInput, currencyCode)
        if (amount == null) {
            _error.value = "Enter a valid amount"
            return
        }
        if (accountId == null) {
            _error.value = "Select an account"
            return
        }
        viewModelScope.launch {
            repository.saveRecurring(
                RecurringEntity(
                    type = type.name,
                    amountMinor = amount,
                    currencyCode = currencyCode,
                    accountId = accountId,
                    categoryId = categoryId,
                    note = note.trim(),
                    interval = interval.name,
                    nextDateUtc = System.currentTimeMillis()
                )
            )
            _error.value = null
            onSuccess()
        }
    }

    fun toggleRecurring(id: Long, active: Boolean) = viewModelScope.launch {
        repository.setRecurringActive(id, active)
    }

    fun deleteRecurring(id: Long) = viewModelScope.launch { repository.deleteRecurring(id) }

    fun clearError() {
        _error.value = null
    }
}
