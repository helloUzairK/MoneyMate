package com.moneymate.app.data

import com.moneymate.app.data.local.CategoryEntity
import com.moneymate.app.domain.TransactionType

object DefaultData {

    /** Vibrant, accessible chart / category palette. */
    val palette: List<Long> = listOf(
        0xFF4F46E5, // indigo
        0xFFE11D48, // rose
        0xFF059669, // emerald
        0xFFD97706, // amber
        0xFF0891B2, // cyan
        0xFF7C3AED, // violet
        0xFFDB2777, // pink
        0xFF65A30D, // lime
        0xFFEA580C, // orange
        0xFF0D9488, // teal
        0xFF2563EB, // blue
        0xFF9333EA  // purple
    )

    val iconChoices: List<String> = listOf(
        "restaurant", "shopping_cart", "directions_car", "home", "bolt", "smartphone",
        "local_hospital", "shopping_bag", "movie", "school", "flight", "card_giftcard",
        "spa", "work", "trending_up", "laptop", "account_balance", "autorenew",
        "local_cafe", "fitness_center", "pets", "build", "receipt", "label"
    )

    val goalIcons: List<String> = listOf(
        "flag", "home", "directions_car", "flight", "school", "laptop", "smartphone", "shield"
    )

    fun categories(): List<CategoryEntity> {
        val expense = listOf(
            Triple("Food & Dining", "restaurant", 0xFFEA580C),
            Triple("Groceries", "shopping_cart", 0xFF059669),
            Triple("Transport", "directions_car", 0xFF2563EB),
            Triple("Rent & Housing", "home", 0xFF7C3AED),
            Triple("Bills & Utilities", "bolt", 0xFFD97706),
            Triple("Mobile & Internet", "smartphone", 0xFF0891B2),
            Triple("Health", "local_hospital", 0xFFE11D48),
            Triple("Shopping", "shopping_bag", 0xFFDB2777),
            Triple("Entertainment", "movie", 0xFF9333EA),
            Triple("Education", "school", 0xFF4F46E5),
            Triple("Travel", "flight", 0xFF0D9488),
            Triple("Gifts & Charity", "card_giftcard", 0xFFE11D48),
            Triple("Personal Care", "spa", 0xFF9333EA),
            Triple("Other", "label", 0xFF64748B)
        ).mapIndexed { i, (name, icon, color) ->
            CategoryEntity(name = name, type = TransactionType.EXPENSE.name, emoji = icon, colorHex = color, sortOrder = i)
        }
        val income = listOf(
            Triple("Salary", "work", 0xFF059669),
            Triple("Business", "trending_up", 0xFF4F46E5),
            Triple("Freelance", "laptop", 0xFF0891B2),
            Triple("Investments", "account_balance", 0xFF2563EB),
            Triple("Gifts", "card_giftcard", 0xFFDB2777),
            Triple("Refunds", "autorenew", 0xFFD97706),
            Triple("Other Income", "attach_money", 0xFF64748B)
        ).mapIndexed { i, (name, icon, color) ->
            CategoryEntity(name = name, type = TransactionType.INCOME.name, emoji = icon, colorHex = color, sortOrder = i)
        }
        return expense + income
    }
}
