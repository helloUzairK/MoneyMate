package com.moneymate.app.ui.screens.add

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.DefaultData
import com.moneymate.app.data.FinanceRepository
import com.moneymate.app.data.local.CategoryEntity
import com.moneymate.app.data.local.TransactionEntity
import com.moneymate.app.domain.Calculator
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AddTransactionViewModel(private val repository: FinanceRepository) : ViewModel() {

    val accounts = repository.accounts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val categories = repository.categories.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val exchangeRates = repository.ratesMap.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyMap()
    )

    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    suspend fun loadExisting(id: Long): TransactionEntity? = repository.getTransaction(id)

    fun saveCategory(existing: CategoryEntity?, name: String, type: TransactionType, iconKey: String, colorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val entity = existing?.copy(name = name.trim(), emoji = iconKey, colorHex = colorHex)
                ?: CategoryEntity(
                    name = name.trim(),
                    type = type.name,
                    emoji = iconKey,
                    colorHex = colorHex.takeIf { it != 0L } ?: DefaultData.palette.first()
                )
            repository.saveCategory(entity)
        }
    }

    fun save(
        context: Context,
        editId: Long?,
        type: TransactionType,
        amountInput: String,
        currencyCode: String,
        convertedAmountInput: String?,
        counterCurrencyCode: String?,
        accountId: Long?,
        counterAccountId: Long?,
        categoryId: Long?,
        note: String,
        dateUtc: Long,
        isPlanned: Boolean,
        notifyMe: Boolean,
        onSuccess: () -> Unit
    ) {
        val evaluated = if (Calculator.hasOperator(amountInput)) {
            Calculator.evaluate(amountInput)?.toPlainString() ?: amountInput
        } else amountInput

        val amount = if (type == TransactionType.ADJUSTMENT) {
            Money.parseSignedToMinor(evaluated, currencyCode)
        } else {
            Money.parseToMinor(evaluated, currencyCode)
        }
        if (amount == null || amount == 0L) {
            _error.value = "Please enter a valid amount"
            return
        }
        if (accountId == null) {
            _error.value = "Please select an account"
            return
        }
        if (type == TransactionType.TRANSFER &&
            (counterAccountId == null || counterAccountId == accountId)
        ) {
            _error.value = "Pick a different destination account"
            return
        }

        val convertedMinor: Long? = if (
            type == TransactionType.TRANSFER &&
            counterCurrencyCode != null &&
            !counterCurrencyCode.equals(currencyCode, ignoreCase = true)
        ) {
            val parsed = convertedAmountInput?.let { Money.parseToMinor(it, counterCurrencyCode) }
            if (parsed == null) {
                _error.value = "Enter a valid destination amount in $counterCurrencyCode"
                return
            }
            parsed
        } else null

        val remindAt = if (isPlanned && notifyMe) dateUtc else null

        viewModelScope.launch {
            _saving.value = true
            try {
                val savedId = repository.saveTransaction(
                    id = editId,
                    type = type,
                    amountMinor = amount,
                    currencyCode = currencyCode,
                    convertedAmountMinor = convertedMinor,
                    accountId = accountId,
                    counterAccountId = counterAccountId,
                    categoryId = categoryId,
                    note = note,
                    dateUtc = dateUtc,
                    isPlanned = isPlanned,
                    remindAtUtc = remindAt
                )
                if (remindAt != null && remindAt > System.currentTimeMillis()) {
                    val formatted = Money.format(amount, currencyCode)
                    val title = if (type == TransactionType.INCOME) "Expected Income: $formatted"
                    else "Upcoming ${type.label}: $formatted"
                    val body = note.ifBlank { "Tap to review and mark as completed in MoneyMate." }
                    ReminderScheduler.schedule(context, savedId, remindAt, title, body)
                } else if (editId != null) {
                    ReminderScheduler.cancel(context, editId)
                }
                _error.value = null
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Could not save transaction"
            } finally {
                _saving.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
