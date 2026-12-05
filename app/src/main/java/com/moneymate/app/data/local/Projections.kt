package com.moneymate.app.data.local

import androidx.room.Embedded

data class AccountWithBalance(
    @Embedded val account: AccountEntity,
    val balanceMinor: Long
)

data class TransactionRow(
    val id: Long,
    val type: String,
    val amountMinor: Long,
    val currencyCode: String,
    val convertedAmountMinor: Long?,
    val dateUtc: Long,
    val note: String,
    val accountId: Long,
    val accountName: String,
    val counterAccountId: Long?,
    val counterAccountName: String?,
    val counterCurrencyCode: String?,
    val categoryId: Long?,
    val categoryName: String?,
    val categoryColorHex: Long?,
    val categoryEmoji: String?,
    val isPlanned: Boolean,
    val remindAtUtc: Long?,
    val recurringId: Long?
)
