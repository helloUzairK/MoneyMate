package com.moneymate.app.data

import androidx.room.withTransaction
import com.moneymate.app.data.local.AccountEntity
import com.moneymate.app.data.local.AppDatabase
import com.moneymate.app.data.local.BudgetEntity
import com.moneymate.app.data.local.CategoryEntity
import com.moneymate.app.data.local.ExchangeRateEntity
import com.moneymate.app.data.local.GoalEntity
import com.moneymate.app.data.local.RecurringEntity
import com.moneymate.app.data.local.TransactionEntity
import com.moneymate.app.data.local.TransactionRow
import com.moneymate.app.domain.AccountType
import com.moneymate.app.domain.Currencies
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.Periods
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.repeatIntervalOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FinanceRepository(
    private val db: AppDatabase,
    val prefs: AppPreferences
) {

    val accounts = db.accountDao().observeAccountsWithBalance()
    val categories = db.categoryDao().observeAll()
    val transactions = db.transactionDao().observeAllActive()
    val budgets = db.budgetDao().observeAll()
    val goals = db.goalDao().observeAll()
    val recurring = db.recurringDao().observeAll()
    val exchangeRateEntities = db.exchangeRateDao().observeAll()

    val ratesMap: Flow<Map<String, Double>> = exchangeRateEntities.map { list ->
        val map = Currencies.all.associate { it.code to it.defaultRateToUsd }.toMutableMap()
        list.forEach { map[it.currencyCode] = it.rateToUsd }
        map
    }

    // ---------------- Accounts ----------------

    suspend fun addAccount(
        name: String,
        type: AccountType,
        currencyCode: String,
        colorHex: Long,
        openingBalanceMinor: Long,
        includeInTotal: Boolean = true
    ): Long {
        require(name.isNotBlank()) { "Please enter an account name" }
        return db.accountDao().insert(
            AccountEntity(
                name = name.trim(),
                type = type.name,
                currencyCode = currencyCode.uppercase(),
                colorHex = colorHex,
                openingBalanceMinor = openingBalanceMinor,
                includeInTotal = includeInTotal
            )
        )
    }

    suspend fun updateAccount(account: AccountEntity) {
        require(account.name.isNotBlank()) { "Please enter an account name" }
        db.accountDao().update(account.copy(name = account.name.trim()))
    }

    suspend fun archiveAccount(id: Long) = db.accountDao().archive(id)

    suspend fun adjustBalance(account: AccountEntity, diffMinor: Long) {
        if (diffMinor == 0L) return
        db.transactionDao().insert(
            TransactionEntity(
                type = TransactionType.ADJUSTMENT.name,
                amountMinor = diffMinor,
                currencyCode = account.currencyCode,
                accountId = account.id,
                note = "Balance correction",
                dateUtc = System.currentTimeMillis()
            )
        )
    }

    // ---------------- Transactions ----------------

    suspend fun getTransaction(id: Long): TransactionEntity? = db.transactionDao().getById(id)

    suspend fun saveTransaction(
        id: Long?,
        type: TransactionType,
        amountMinor: Long,
        currencyCode: String,
        convertedAmountMinor: Long?,
        accountId: Long,
        counterAccountId: Long?,
        categoryId: Long?,
        note: String,
        dateUtc: Long,
        isPlanned: Boolean = false,
        remindAtUtc: Long? = null
    ): Long {
        require(amountMinor > 0L) { "Amount must be greater than zero" }
        if (type == TransactionType.TRANSFER) {
            require(counterAccountId != null && counterAccountId != accountId) {
                "Pick a different account to transfer to"
            }
        }
        val isTransfer = type == TransactionType.TRANSFER
        val entity = TransactionEntity(
            id = id ?: 0,
            type = type.name,
            amountMinor = amountMinor,
            currencyCode = currencyCode.uppercase(),
            convertedAmountMinor = if (isTransfer) convertedAmountMinor else null,
            accountId = accountId,
            counterAccountId = if (isTransfer) counterAccountId else null,
            categoryId = if (isTransfer) null else categoryId,
            note = note.trim(),
            dateUtc = dateUtc,
            isPlanned = isPlanned,
            remindAtUtc = if (isPlanned) remindAtUtc else null
        )
        return if (id != null) {
            val existing = db.transactionDao().getById(id)
            db.transactionDao().update(
                entity.copy(createdAt = existing?.createdAt ?: entity.createdAt, recurringId = existing?.recurringId)
            )
            id
        } else {
            db.transactionDao().insert(entity)
        }
    }

    suspend fun markTransactionRealized(id: Long) = db.transactionDao().markRealized(id)

    suspend fun duplicateTransaction(id: Long) {
        val t = db.transactionDao().getById(id) ?: return
        db.transactionDao().insert(
            t.copy(id = 0, dateUtc = System.currentTimeMillis(), createdAt = System.currentTimeMillis(), recurringId = null, deletedAt = null)
        )
    }

    suspend fun deleteTransaction(id: Long) =
        db.transactionDao().softDelete(id, System.currentTimeMillis())

    suspend fun restoreTransaction(id: Long) = db.transactionDao().restore(id)

    // ---------------- Categories ----------------

    suspend fun saveCategory(category: CategoryEntity) {
        require(category.name.isNotBlank()) { "Please enter a category name" }
        db.categoryDao().upsert(category.copy(name = category.name.trim()))
    }

    suspend fun deleteCategory(id: Long) {
        db.withTransaction {
            db.transactionDao().clearCategory(id)
            db.budgetDao().deleteForCategory(id)
            db.categoryDao().deleteById(id)
        }
    }

    // ---------------- Budgets ----------------

    suspend fun saveBudget(id: Long?, categoryId: Long?, limitMinor: Long, currencyCode: String) {
        require(limitMinor > 0L) { "Budget must be greater than zero" }
        db.budgetDao().upsert(
            BudgetEntity(
                id = id ?: 0,
                categoryId = categoryId,
                limitMinor = limitMinor,
                currencyCode = currencyCode.uppercase()
            )
        )
    }

    suspend fun deleteBudget(id: Long) = db.budgetDao().deleteById(id)

    // ---------------- Goals ----------------

    suspend fun saveGoal(goal: GoalEntity) {
        require(goal.name.isNotBlank()) { "Please name your goal" }
        require(goal.targetMinor > 0L) { "Target must be greater than zero" }
        db.goalDao().upsert(goal.copy(name = goal.name.trim()))
    }

    suspend fun addToGoal(id: Long, deltaMinor: Long) = db.goalDao().addToSaved(id, deltaMinor)

    suspend fun deleteGoal(id: Long) = db.goalDao().deleteById(id)

    // ---------------- Recurring ----------------

    suspend fun saveRecurring(rule: RecurringEntity) {
        require(rule.amountMinor > 0L) { "Amount must be greater than zero" }
        db.recurringDao().upsert(rule)
        processDueRecurring()
    }

    suspend fun setRecurringActive(id: Long, active: Boolean) = db.recurringDao().setActive(id, active)

    suspend fun deleteRecurring(id: Long) = db.recurringDao().deleteById(id)

    /** Posts every repeating transaction that has come due. Safe to call often. */
    suspend fun processDueRecurring(now: Long = System.currentTimeMillis()) {
        val due = db.recurringDao().getDue(now)
        if (due.isEmpty()) return
        db.withTransaction {
            due.forEach { rule ->
                var next = rule.nextDateUtc
                var guard = 0
                while (next <= now && guard < 400) {
                    db.transactionDao().insert(
                        TransactionEntity(
                            type = rule.type,
                            amountMinor = rule.amountMinor,
                            currencyCode = rule.currencyCode,
                            accountId = rule.accountId,
                            categoryId = rule.categoryId,
                            note = rule.note,
                            dateUtc = next,
                            recurringId = rule.id
                        )
                    )
                    next = Periods.advance(next, repeatIntervalOf(rule.interval))
                    guard++
                }
                db.recurringDao().setNextDate(rule.id, next)
            }
        }
    }

    // ---------------- Exchange rates ----------------

    suspend fun updateExchangeRate(currencyCode: String, rateToUsd: Double) {
        require(rateToUsd > 0.0) { "Rate must be positive" }
        db.exchangeRateDao().upsert(ExchangeRateEntity(currencyCode.uppercase(), rateToUsd))
    }

    suspend fun resetDefaultRates() {
        db.exchangeRateDao().upsertAll(Currencies.all.map { ExchangeRateEntity(it.code, it.defaultRateToUsd) })
    }

    // ---------------- Setup ----------------

    suspend fun seedIfEmpty(baseCurrency: String = prefs.baseCurrency.value, cashOpeningMinor: Long = 0L) {
        db.withTransaction {
            if (db.accountDao().count() == 0) {
                db.accountDao().insert(
                    AccountEntity(
                        name = "Cash",
                        type = AccountType.CASH.name,
                        currencyCode = baseCurrency,
                        colorHex = 0xFF10B981,
                        openingBalanceMinor = cashOpeningMinor
                    )
                )
            }
            if (db.categoryDao().count() == 0) {
                db.categoryDao().insertAll(DefaultData.categories())
            }
            if (db.exchangeRateDao().count() == 0) {
                db.exchangeRateDao().upsertAll(Currencies.all.map { ExchangeRateEntity(it.code, it.defaultRateToUsd) })
            }
        }
    }

    suspend fun deleteAllData() {
        db.withTransaction {
            db.transactionDao().clear()
            db.recurringDao().clear()
            db.budgetDao().clear()
            db.goalDao().clear()
            db.categoryDao().clear()
            db.accountDao().clear()
        }
        prefs.resetAll()
    }

    // ---------------- Export / backup ----------------

    fun buildCsv(rows: List<TransactionRow>): String {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fun q(s: String?) = "\"" + (s ?: "").replace("\"", "\"\"") + "\""
        val sb = StringBuilder()
        sb.appendLine("Date,Type,Account,To Account,Category,Amount,Currency,Note")
        rows.forEach { r ->
            sb.appendLine(
                listOf(
                    dateFmt.format(Date(r.dateUtc)),
                    r.type,
                    q(r.accountName),
                    q(r.counterAccountName),
                    q(r.categoryName),
                    Money.formatPlainInput(r.amountMinor, r.currencyCode),
                    r.currencyCode,
                    q(r.note)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    suspend fun exportBackupJson(): String = BackupCodec.encode(
        accounts = db.accountDao().getAll(),
        transactions = db.transactionDao().getAllActive(),
        categories = db.categoryDao().getAll(),
        budgets = db.budgetDao().getAll(),
        goals = db.goalDao().getAll(),
        recurring = db.recurringDao().getAll(),
        rates = db.exchangeRateDao().getAll(),
        baseCurrency = prefs.baseCurrency.value,
        userName = prefs.userName.value
    )

    suspend fun restoreBackupJson(json: String) {
        val data = BackupCodec.decode(json)
        db.withTransaction {
            db.transactionDao().clear()
            db.recurringDao().clear()
            db.budgetDao().clear()
            db.goalDao().clear()
            db.categoryDao().clear()
            db.accountDao().clear()
            db.accountDao().insertAll(data.accounts)
            db.categoryDao().insertAll(data.categories)
            db.transactionDao().insertAll(data.transactions)
            db.budgetDao().insertAll(data.budgets)
            db.goalDao().insertAll(data.goals)
            db.recurringDao().insertAll(data.recurring)
            if (data.rates.isNotEmpty()) db.exchangeRateDao().upsertAll(data.rates)
        }
        data.baseCurrency?.let { prefs.setBaseCurrency(it) }
        data.userName?.let { if (it.isNotBlank()) prefs.setUserName(it) }
        prefs.completeOnboarding()
    }
}
