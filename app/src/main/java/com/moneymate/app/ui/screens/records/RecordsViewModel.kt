package com.moneymate.app.ui.screens.records

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.transactionTypeOf
import com.moneymate.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecordsSummary(
    val count: Int = 0,
    val inflowMinor: Long = 0L,
    val outflowMinor: Long = 0L
)

class RecordsViewModel(
    private val repository: FinanceRepository,
    initialAccountId: Long? = null
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedType = MutableStateFlow<TransactionType?>(null)
    val selectedType = _selectedType.asStateFlow()

    private val _selectedAccountId = MutableStateFlow<Long?>(initialAccountId)
    val selectedAccountId = _selectedAccountId.asStateFlow()

    private val _onlyPlanned = MutableStateFlow(false)
    val onlyPlanned = _onlyPlanned.asStateFlow()

    val baseCurrency = repository.prefs.baseCurrency
    val hideBalances = repository.prefs.hideBalances
    val accounts = repository.accounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val filteredTransactions = combine(
        repository.transactions,
        _searchQuery,
        _selectedType,
        _selectedAccountId,
        _onlyPlanned
    ) { all, query, type, accId, plannedOnly ->
        val q = query.trim().lowercase()
        all.filter { row ->
            val plannedMatch = !plannedOnly || row.isPlanned
            val typeMatch = type == null || row.type == type.name
            val accMatch = accId == null || row.accountId == accId || row.counterAccountId == accId
            val queryMatch = q.isEmpty() ||
                row.note.lowercase().contains(q) ||
                (row.categoryName?.lowercase()?.contains(q) == true) ||
                row.accountName.lowercase().contains(q) ||
                (row.counterAccountName?.lowercase()?.contains(q) == true) ||
                row.currencyCode.lowercase().contains(q)
            plannedMatch && typeMatch && accMatch && queryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val summary = combine(
        filteredTransactions,
        repository.prefs.baseCurrency,
        repository.ratesMap
    ) { rows, base, rates ->
        var inflow = 0L
        var outflow = 0L
        rows.forEach { row ->
            val converted = Money.convert(row.amountMinor, row.currencyCode, base, rates)
            when (transactionTypeOf(row.type)) {
                TransactionType.INCOME -> inflow += converted
                TransactionType.EXPENSE -> outflow += converted
                else -> Unit
            }
        }
        RecordsSummary(rows.size, inflow, outflow)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordsSummary())

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setTypeFilter(type: TransactionType?) {
        _selectedType.value = type
    }

    fun setAccountFilter(accountId: Long?) {
        _selectedAccountId.value = accountId
    }

    fun setOnlyPlanned(planned: Boolean) {
        _onlyPlanned.value = planned
    }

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
