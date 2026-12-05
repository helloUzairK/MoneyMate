package com.moneymate.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    @Query(
        """
        SELECT a.*,
               a.openingBalanceMinor + COALESCE((
                   SELECT SUM(CASE
                       WHEN t.type = 'INCOME' AND t.accountId = a.id THEN t.amountMinor
                       WHEN t.type = 'EXPENSE' AND t.accountId = a.id THEN -t.amountMinor
                       WHEN t.type = 'TRANSFER' AND t.accountId = a.id THEN -t.amountMinor
                       WHEN t.type = 'TRANSFER' AND t.counterAccountId = a.id THEN COALESCE(t.convertedAmountMinor, t.amountMinor)
                       WHEN t.type = 'ADJUSTMENT' AND t.accountId = a.id THEN t.amountMinor
                       ELSE 0
                   END)
                   FROM transactions t
                   WHERE t.deletedAt IS NULL
                     AND t.isPlanned = 0
                     AND (t.accountId = a.id OR t.counterAccountId = a.id)
               ), 0) AS balanceMinor
        FROM accounts a
        WHERE a.archived = 0
        ORDER BY a.id
        """
    )
    fun observeAccountsWithBalance(): Flow<List<AccountWithBalance>>

    @Insert
    suspend fun insert(account: AccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<AccountEntity>)

    @Update
    suspend fun update(account: AccountEntity)

    @Query("UPDATE accounts SET archived = 1 WHERE id = :id")
    suspend fun archive(id: Long)

    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun count(): Int

    @Query("SELECT * FROM accounts ORDER BY id")
    suspend fun getAll(): List<AccountEntity>

    @Query("DELETE FROM accounts")
    suspend fun clear()
}

@Dao
interface TransactionDao {

    @Query(
        """
        SELECT t.id AS id,
               t.type AS type,
               t.amountMinor AS amountMinor,
               t.currencyCode AS currencyCode,
               t.convertedAmountMinor AS convertedAmountMinor,
               t.dateUtc AS dateUtc,
               t.note AS note,
               t.accountId AS accountId,
               a.name AS accountName,
               t.counterAccountId AS counterAccountId,
               ca.name AS counterAccountName,
               ca.currencyCode AS counterCurrencyCode,
               t.categoryId AS categoryId,
               c.name AS categoryName,
               c.colorHex AS categoryColorHex,
               c.emoji AS categoryEmoji,
               t.isPlanned AS isPlanned,
               t.remindAtUtc AS remindAtUtc,
               t.recurringId AS recurringId
        FROM transactions t
        JOIN accounts a ON a.id = t.accountId
        LEFT JOIN accounts ca ON ca.id = t.counterAccountId
        LEFT JOIN categories c ON c.id = t.categoryId
        WHERE t.deletedAt IS NULL
        ORDER BY t.dateUtc DESC, t.id DESC
        """
    )
    fun observeAllActive(): Flow<List<TransactionRow>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("UPDATE transactions SET deletedAt = :now WHERE id = :id")
    suspend fun softDelete(id: Long, now: Long)

    @Query("UPDATE transactions SET isPlanned = 0, remindAtUtc = NULL WHERE id = :id")
    suspend fun markRealized(id: Long)

    @Query("UPDATE transactions SET deletedAt = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("UPDATE transactions SET categoryId = NULL WHERE categoryId = :categoryId")
    suspend fun clearCategory(categoryId: Long)

    @Query("SELECT * FROM transactions WHERE deletedAt IS NULL ORDER BY id")
    suspend fun getAllActive(): List<TransactionEntity>

    @Query("DELETE FROM transactions")
    suspend fun clear()
}

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories ORDER BY type, sortOrder, name")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Upsert
    suspend fun upsert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    @Query("SELECT * FROM categories ORDER BY id")
    suspend fun getAll(): List<CategoryEntity>

    @Query("DELETE FROM categories")
    suspend fun clear()
}

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets ORDER BY categoryId IS NOT NULL, id")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Upsert
    suspend fun upsert(budget: BudgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(budgets: List<BudgetEntity>)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM budgets WHERE categoryId = :categoryId")
    suspend fun deleteForCategory(categoryId: Long)

    @Query("SELECT * FROM budgets ORDER BY id")
    suspend fun getAll(): List<BudgetEntity>

    @Query("DELETE FROM budgets")
    suspend fun clear()
}

@Dao
interface GoalDao {

    @Query("SELECT * FROM goals ORDER BY (savedMinor >= targetMinor), createdAt DESC")
    fun observeAll(): Flow<List<GoalEntity>>

    @Upsert
    suspend fun upsert(goal: GoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(goals: List<GoalEntity>)

    @Query("UPDATE goals SET savedMinor = MAX(0, savedMinor + :delta) WHERE id = :id")
    suspend fun addToSaved(id: Long, delta: Long)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM goals ORDER BY id")
    suspend fun getAll(): List<GoalEntity>

    @Query("DELETE FROM goals")
    suspend fun clear()
}

@Dao
interface RecurringDao {

    @Query("SELECT * FROM recurring ORDER BY active DESC, nextDateUtc")
    fun observeAll(): Flow<List<RecurringEntity>>

    @Query("SELECT * FROM recurring WHERE active = 1 AND nextDateUtc <= :now")
    suspend fun getDue(now: Long): List<RecurringEntity>

    @Upsert
    suspend fun upsert(rule: RecurringEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<RecurringEntity>)

    @Query("UPDATE recurring SET nextDateUtc = :next WHERE id = :id")
    suspend fun setNextDate(id: Long, next: Long)

    @Query("UPDATE recurring SET active = :active WHERE id = :id")
    suspend fun setActive(id: Long, active: Boolean)

    @Query("DELETE FROM recurring WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM recurring ORDER BY id")
    suspend fun getAll(): List<RecurringEntity>

    @Query("DELETE FROM recurring")
    suspend fun clear()
}

@Dao
interface ExchangeRateDao {

    @Query("SELECT * FROM exchange_rates ORDER BY currencyCode")
    fun observeAll(): Flow<List<ExchangeRateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rates: List<ExchangeRateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rate: ExchangeRateEntity)

    @Query("SELECT COUNT(*) FROM exchange_rates")
    suspend fun count(): Int

    @Query("SELECT * FROM exchange_rates")
    suspend fun getAll(): List<ExchangeRateEntity>
}
