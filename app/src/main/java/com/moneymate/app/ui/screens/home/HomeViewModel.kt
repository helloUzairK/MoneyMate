package com.moneymate.app.ui.screens.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.Periods
import com.moneymate.app.domain.StatsPeriod
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.transactionTypeOf
import com.moneymate.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeMonthStats(
    val incomeMinor: Long = 0L,
    val expenseMinor: Long = 0L
) {
    val netMinor: Long get() = incomeMinor - expenseMinor
    val savingsRate: Int
        get() = if (incomeMinor > 0L) (((incomeMinor - expenseMinor) * 100) / incomeMinor).toInt() else 0
}

data class PlannedSummary(
    val upcomingIncomeMinor: Long = 0L,
    val upcomingExpenseMinor: Long = 0L,
    val estimatedBalanceMinor: Long = 0L,
    val hasPlanned: Boolean = false
)

class HomeViewModel(private val repository: FinanceRepository) : ViewModel() {

    private val _monthOffset = MutableStateFlow(0)
    val monthRange = _monthOffset.map { Periods.range(StatsPeriod.MONTH, it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Periods.currentMonth())

    val baseCurrency = repository.prefs.baseCurrency
    val hideBalances = repository.prefs.hideBalances
    val userName = repository.prefs.userName

    val accounts = repository.accounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )
    val recent = repository.transactions.map { list ->
        list.filter { !it.isPlanned }.take(8)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val upcomingPlanned = repository.transactions.map { list ->
        list.filter { it.isPlanned }.sortedBy { it.dateUtc }.take(5)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalBalanceBase = combine(
        repository.accounts,
        repository.prefs.baseCurrency,
        repository.ratesMap
    ) { accs, base, rates ->
        accs.filter { it.account.includeInTotal }
            .sumOf { Money.convert(it.balanceMinor, it.account.currencyCode, base, rates) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val plannedSummary = combine(
        repository.transactions,
        totalBalanceBase,
        repository.prefs.baseCurrency,
        repository.ratesMap
    ) { txns, realBal, base, rates ->
        var inc = 0L
        var exp = 0L
        var count = 0
        txns.asSequence()
            .filter { it.isPlanned }
            .forEach { row ->
                count++
                val converted = Money.convert(row.amountMinor, row.currencyCode, base, rates)
                when (transactionTypeOf(row.type)) {
                    TransactionType.INCOME -> inc += converted
                    TransactionType.EXPENSE -> exp += converted
                    else -> Unit
                }
            }
        PlannedSummary(
            upcomingIncomeMinor = inc,
            upcomingExpenseMinor = exp,
            estimatedBalanceMinor = realBal + inc - exp,
            hasPlanned = count > 0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlannedSummary())

    val currencyCount = accounts.map { list ->
        list.map { it.account.currencyCode }.distinct().size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 1)

    val monthStats = combine(
        repository.transactions,
        monthRange,
        repository.prefs.baseCurrency,
        repository.ratesMap
    ) { txns, range, base, rates ->
        var inc = 0L
        var exp = 0L
        txns.asSequence()
            .filter { !it.isPlanned && it.dateUtc in range }
            .forEach { row ->
                val converted = Money.convert(row.amountMinor, row.currencyCode, base, rates)
                when (transactionTypeOf(row.type)) {
                    TransactionType.INCOME -> inc += converted
                    TransactionType.EXPENSE -> exp += converted
                    else -> Unit
                }
            }
        HomeMonthStats(inc, exp)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeMonthStats())

    fun shiftMonth(delta: Int) {
        _monthOffset.value += delta
    }

    fun toggleHideBalances() = repository.prefs.toggleHideBalances()

    fun duplicateTransaction(id: Long) {
        viewModelScope.launch { repository.duplicateTransaction(id) }
    }

    fun deleteTransaction(context: Context, id: Long) {
        ReminderScheduler.cancel(context, id)
        viewModelScope.launch { repository.deleteTransaction(id) }
    }

    fun markRealized(context: Context, id: Long) {
        ReminderScheduler.cancel(context, id)
        viewModelScope.launch { repository.markTransactionRealized(id) }
    }
}
