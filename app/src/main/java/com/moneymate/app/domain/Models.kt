package com.moneymate.app.domain

enum class AccountType(val label: String, val emoji: String, val isLiability: Boolean = false) {
    CASH("Cash", "💵"),
    BANK("Bank", "🏦"),
    WALLET("E-Wallet", "📱"),
    SAVINGS("Savings", "🐷"),
    CREDIT("Credit card", "💳", isLiability = true),
    LOAN("Loan", "📄", isLiability = true)
}

enum class TransactionType(val label: String) {
    EXPENSE("Expense"),
    INCOME("Income"),
    TRANSFER("Transfer"),
    ADJUSTMENT("Adjustment")
}

enum class ThemeMode(val label: String) {
    SYSTEM("Auto"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class RepeatInterval(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

enum class StatsPeriod(val label: String) {
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year")
}

fun accountTypeOf(raw: String): AccountType =
    runCatching { AccountType.valueOf(raw) }.getOrDefault(AccountType.CASH)

fun transactionTypeOf(raw: String): TransactionType =
    runCatching { TransactionType.valueOf(raw) }.getOrDefault(TransactionType.EXPENSE)

fun themeModeOf(raw: String): ThemeMode =
    runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)

fun repeatIntervalOf(raw: String): RepeatInterval =
    runCatching { RepeatInterval.valueOf(raw) }.getOrDefault(RepeatInterval.MONTHLY)
