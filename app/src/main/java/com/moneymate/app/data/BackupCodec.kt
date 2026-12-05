package com.moneymate.app.data

import com.moneymate.app.data.local.AccountEntity
import com.moneymate.app.data.local.BudgetEntity
import com.moneymate.app.data.local.CategoryEntity
import com.moneymate.app.data.local.ExchangeRateEntity
import com.moneymate.app.data.local.GoalEntity
import com.moneymate.app.data.local.RecurringEntity
import com.moneymate.app.data.local.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject

data class BackupData(
    val accounts: List<AccountEntity>,
    val transactions: List<TransactionEntity>,
    val categories: List<CategoryEntity>,
    val budgets: List<BudgetEntity>,
    val goals: List<GoalEntity>,
    val recurring: List<RecurringEntity>,
    val rates: List<ExchangeRateEntity>,
    val baseCurrency: String?,
    val userName: String?
)

/** Versioned, human-readable JSON backup format. */
object BackupCodec {
    private const val FORMAT = "moneymate-backup"
    private const val VERSION = 1

    fun encode(
        accounts: List<AccountEntity>,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        budgets: List<BudgetEntity>,
        goals: List<GoalEntity>,
        recurring: List<RecurringEntity>,
        rates: List<ExchangeRateEntity>,
        baseCurrency: String,
        userName: String
    ): String {
        val root = JSONObject()
        root.put("format", FORMAT)
        root.put("version", VERSION)
        root.put("createdAt", System.currentTimeMillis())
        root.put("baseCurrency", baseCurrency)
        root.put("userName", userName)
        root.put("accounts", JSONArray().apply {
            accounts.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("type", it.type)
                    put("currencyCode", it.currencyCode); put("colorHex", it.colorHex)
                    put("openingBalanceMinor", it.openingBalanceMinor)
                    put("includeInTotal", it.includeInTotal)
                    put("createdAt", it.createdAt); put("archived", it.archived)
                })
            }
        })
        root.put("categories", JSONArray().apply {
            categories.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("type", it.type)
                    put("emoji", it.emoji); put("colorHex", it.colorHex); put("sortOrder", it.sortOrder)
                })
            }
        })
        root.put("transactions", JSONArray().apply {
            transactions.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("type", it.type); put("amountMinor", it.amountMinor)
                    put("currencyCode", it.currencyCode)
                    putOpt("convertedAmountMinor", it.convertedAmountMinor)
                    put("accountId", it.accountId)
                    putOpt("counterAccountId", it.counterAccountId)
                    putOpt("categoryId", it.categoryId)
                    put("note", it.note); put("dateUtc", it.dateUtc)
                    put("isPlanned", it.isPlanned)
                    putOpt("remindAtUtc", it.remindAtUtc)
                    putOpt("recurringId", it.recurringId)
                    put("createdAt", it.createdAt)
                })
            }
        })
        root.put("budgets", JSONArray().apply {
            budgets.forEach {
                put(JSONObject().apply {
                    put("id", it.id); putOpt("categoryId", it.categoryId)
                    put("limitMinor", it.limitMinor); put("currencyCode", it.currencyCode)
                    put("createdAt", it.createdAt)
                })
            }
        })
        root.put("goals", JSONArray().apply {
            goals.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("emoji", it.emoji)
                    put("colorHex", it.colorHex); put("targetMinor", it.targetMinor)
                    put("savedMinor", it.savedMinor); put("currencyCode", it.currencyCode)
                    putOpt("deadlineUtc", it.deadlineUtc); put("createdAt", it.createdAt)
                })
            }
        })
        root.put("recurring", JSONArray().apply {
            recurring.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("type", it.type); put("amountMinor", it.amountMinor)
                    put("currencyCode", it.currencyCode); put("accountId", it.accountId)
                    putOpt("categoryId", it.categoryId); put("note", it.note)
                    put("interval", it.interval); put("nextDateUtc", it.nextDateUtc)
                    put("active", it.active); put("createdAt", it.createdAt)
                })
            }
        })
        root.put("rates", JSONArray().apply {
            rates.forEach {
                put(JSONObject().apply {
                    put("currencyCode", it.currencyCode); put("rateToUsd", it.rateToUsd)
                    put("updatedAt", it.updatedAt)
                })
            }
        })
        return root.toString(2)
    }

    fun decode(json: String): BackupData {
        val root = JSONObject(json)
        require(root.optString("format") == FORMAT) { "This file is not a MoneyMate backup" }

        fun JSONObject.optLongOrNull(key: String): Long? = if (has(key) && !isNull(key)) getLong(key) else null
        fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }
        fun arr(key: String) = root.optJSONArray(key) ?: JSONArray()

        return BackupData(
            accounts = arr("accounts").objects().map {
                AccountEntity(
                    id = it.getLong("id"), name = it.getString("name"), type = it.getString("type"),
                    currencyCode = it.getString("currencyCode"), colorHex = it.getLong("colorHex"),
                    openingBalanceMinor = it.getLong("openingBalanceMinor"),
                    includeInTotal = it.optBoolean("includeInTotal", true),
                    createdAt = it.optLong("createdAt"), archived = it.optBoolean("archived")
                )
            },
            categories = arr("categories").objects().map {
                CategoryEntity(
                    id = it.getLong("id"), name = it.getString("name"), type = it.getString("type"),
                    emoji = it.optString("emoji", "🏷️"), colorHex = it.getLong("colorHex"),
                    sortOrder = it.optInt("sortOrder")
                )
            },
            transactions = arr("transactions").objects().map {
                TransactionEntity(
                    id = it.getLong("id"), type = it.getString("type"), amountMinor = it.getLong("amountMinor"),
                    currencyCode = it.getString("currencyCode"),
                    convertedAmountMinor = it.optLongOrNull("convertedAmountMinor"),
                    accountId = it.getLong("accountId"),
                    counterAccountId = it.optLongOrNull("counterAccountId"),
                    categoryId = it.optLongOrNull("categoryId"),
                    note = it.optString("note"), dateUtc = it.getLong("dateUtc"),
                    isPlanned = it.optBoolean("isPlanned", false),
                    remindAtUtc = it.optLongOrNull("remindAtUtc"),
                    recurringId = it.optLongOrNull("recurringId"),
                    createdAt = it.optLong("createdAt")
                )
            },
            budgets = arr("budgets").objects().map {
                BudgetEntity(
                    id = it.getLong("id"), categoryId = it.optLongOrNull("categoryId"),
                    limitMinor = it.getLong("limitMinor"), currencyCode = it.getString("currencyCode"),
                    createdAt = it.optLong("createdAt")
                )
            },
            goals = arr("goals").objects().map {
                GoalEntity(
                    id = it.getLong("id"), name = it.getString("name"), emoji = it.optString("emoji", "🎯"),
                    colorHex = it.getLong("colorHex"), targetMinor = it.getLong("targetMinor"),
                    savedMinor = it.getLong("savedMinor"), currencyCode = it.getString("currencyCode"),
                    deadlineUtc = it.optLongOrNull("deadlineUtc"), createdAt = it.optLong("createdAt")
                )
            },
            recurring = arr("recurring").objects().map {
                RecurringEntity(
                    id = it.getLong("id"), type = it.getString("type"), amountMinor = it.getLong("amountMinor"),
                    currencyCode = it.getString("currencyCode"), accountId = it.getLong("accountId"),
                    categoryId = it.optLongOrNull("categoryId"), note = it.optString("note"),
                    interval = it.getString("interval"), nextDateUtc = it.getLong("nextDateUtc"),
                    active = it.optBoolean("active", true), createdAt = it.optLong("createdAt")
                )
            },
            rates = arr("rates").objects().map {
                ExchangeRateEntity(
                    currencyCode = it.getString("currencyCode"), rateToUsd = it.getDouble("rateToUsd"),
                    updatedAt = it.optLong("updatedAt")
                )
            },
            baseCurrency = root.optString("baseCurrency").takeIf { it.isNotBlank() },
            userName = root.optString("userName").takeIf { it.isNotBlank() }
        )
    }
}
