package com.moneymate.app.ui.screens.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.data.local.AccountEntity
import com.moneymate.app.domain.AccountType
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.accountTypeOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

data class AccountsSummary(
    val netWorthMinor: Long = 0L,
    val assetsMinor: Long = 0L,
    val liabilitiesMinor: Long = 0L
)

class AccountsViewModel(private val repository: FinanceRepository) : ViewModel() {

    val baseCurrency = repository.prefs.baseCurrency
    val hideBalances = repository.prefs.hideBalances
    val accounts = repository.accounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val summary = combine(
        repository.accounts,
        repository.prefs.baseCurrency,
        repository.ratesMap
    ) { list, base, rates ->
        var assets = 0L
        var liabilities = 0L
        list.filter { it.account.includeInTotal }.forEach { item ->
            val converted = Money.convert(item.balanceMinor, item.account.currencyCode, base, rates)
            val t = accountTypeOf(item.account.type)
            if (t.isLiability || converted < 0) liabilities += abs(converted) else assets += converted
        }
        AccountsSummary(assets - liabilities, assets, liabilities)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountsSummary())

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun addAccount(
        name: String,
        type: AccountType,
        currencyCode: String,
        colorHex: Long,
        openingInput: String,
        onSuccess: () -> Unit
    ) {
        if (name.isBlank()) {
            _error.value = "Enter an account name"
            return
        }
        val opening = if (openingInput.isBlank()) 0L else Money.parseSignedToMinor(openingInput, currencyCode)
        if (opening == null) {
            _error.value = "Enter a valid opening balance"
            return
        }
        viewModelScope.launch {
            try {
                repository.addAccount(name, type, currencyCode, colorHex, opening)
                _error.value = null
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Could not add account"
            }
        }
    }

    fun updateAccount(account: AccountEntity, newName: String, newType: AccountType, newColorHex: Long, onSuccess: () -> Unit) {
        if (newName.isBlank()) {
            _error.value = "Enter an account name"
            return
        }
        viewModelScope.launch {
            repository.updateAccount(account.copy(name = newName.trim(), type = newType.name, colorHex = newColorHex))
            _error.value = null
            onSuccess()
        }
    }

    fun reconcileBalance(account: AccountEntity, currentBalanceMinor: Long, targetInput: String, onSuccess: () -> Unit) {
        val target = Money.parseSignedToMinor(targetInput, account.currencyCode)
        if (target == null) {
            _error.value = "Enter a valid balance"
            return
        }
        viewModelScope.launch {
            repository.adjustBalance(account, target - currentBalanceMinor)
            _error.value = null
            onSuccess()
        }
    }

    fun archiveAccount(id: Long) = viewModelScope.launch { repository.archiveAccount(id) }

    fun clearError() {
        _error.value = null
    }
}
