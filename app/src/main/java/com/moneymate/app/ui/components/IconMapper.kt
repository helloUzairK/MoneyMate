package com.moneymate.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.moneymate.app.domain.AccountType

object IconMapper {

    fun forCategory(key: String?): ImageVector = when (key) {
        "restaurant", "🍔" -> Icons.Default.Restaurant
        "shopping_cart", "🛒" -> Icons.Default.ShoppingCart
        "directions_car", "🚗" -> Icons.Default.DirectionsCar
        "home", "🏠" -> Icons.Default.Home
        "bolt", "💡" -> Icons.Default.Bolt
        "smartphone", "📱" -> Icons.Default.Smartphone
        "local_hospital", "💊" -> Icons.Default.LocalHospital
        "shopping_bag", "🛍️" -> Icons.Default.ShoppingBag
        "movie", "🎬" -> Icons.Default.Movie
        "school", "📚" -> Icons.Default.School
        "flight", "✈️" -> Icons.Default.Flight
        "card_giftcard", "🎁" -> Icons.Default.CardGiftcard
        "spa", "💇" -> Icons.Default.Spa
        "work", "💼" -> Icons.Default.Work
        "trending_up", "📈" -> Icons.AutoMirrored.Filled.TrendingUp
        "laptop", "💻" -> Icons.Default.Laptop
        "account_balance", "🏦" -> Icons.Default.AccountBalance
        "autorenew", "🔁" -> Icons.Default.Autorenew
        "attach_money", "💰", "💵" -> Icons.Default.AttachMoney
        "local_cafe", "☕" -> Icons.Default.LocalCafe
        "fitness_center", "🏋️" -> Icons.Default.FitnessCenter
        "pets", "🐶" -> Icons.Default.Pets
        "build", "🔧" -> Icons.Default.Build
        "receipt", "🧾" -> Icons.AutoMirrored.Filled.ReceiptLong
        "flag", "🎯" -> Icons.Default.Flag
        "shield", "🛡️" -> Icons.Default.Security
        else -> Icons.Default.Label
    }

    fun forAccount(type: AccountType): ImageVector = when (type) {
        AccountType.CASH -> Icons.Default.Payments
        AccountType.BANK -> Icons.Default.AccountBalance
        AccountType.WALLET -> Icons.Default.AccountBalanceWallet
        AccountType.SAVINGS -> Icons.Default.Savings
        AccountType.CREDIT -> Icons.Default.CreditCard
        AccountType.LOAN -> Icons.Default.Description
    }
}
