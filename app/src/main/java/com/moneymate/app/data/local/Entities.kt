package com.moneymate.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val currencyCode: String = "USD",
    val colorHex: Long = 0xFF6366F1,
    val openingBalanceMinor: Long = 0,
    val includeInTotal: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val archived: Boolean = false
)

@Entity(
    tableName = "transactions",
    indices = [
        Index("accountId"),
        Index("counterAccountId"),
        Index("categoryId"),
        Index("dateUtc")
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amountMinor: Long,
    val currencyCode: String = "USD",
    val convertedAmountMinor: Long? = null,
    val accountId: Long,
    val counterAccountId: Long? = null,
    val categoryId: Long? = null,
    val note: String = "",
    val dateUtc: Long,
    val isPlanned: Boolean = false,
    val remindAtUtc: Long? = null,
    val recurringId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val emoji: String = "🏷️",
    val colorHex: Long = 0xFF6366F1,
    val sortOrder: Int = 0
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** null = overall monthly budget */
    val categoryId: Long? = null,
    val limitMinor: Long,
    val currencyCode: String = "USD",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val emoji: String = "🎯",
    val colorHex: Long = 0xFF6366F1,
    val targetMinor: Long,
    val savedMinor: Long = 0,
    val currencyCode: String = "USD",
    val deadlineUtc: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recurring")
data class RecurringEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amountMinor: Long,
    val currencyCode: String,
    val accountId: Long,
    val categoryId: Long? = null,
    val note: String = "",
    val interval: String,
    val nextDateUtc: Long,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exchange_rates")
data class ExchangeRateEntity(
    @PrimaryKey val currencyCode: String,
    val rateToUsd: Double,
    val updatedAt: Long = System.currentTimeMillis()
)
