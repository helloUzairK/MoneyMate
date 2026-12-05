package com.moneymate.app.ui.screens.help

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class GuideTopic(
    val emoji: String,
    val title: String,
    val body: String
)

private val guideTopics = listOf(
    GuideTopic(
        "🚀",
        "Getting Started in 60 Seconds",
        "1. Open the Accounts tab to add your bank accounts, cards, or e-wallets.\n" +
            "2. Tap the + button at the bottom anytime to record an expense, income, or transfer.\n" +
            "3. Check Home for your total balance and Insights for visual charts."
    ),
    GuideTopic(
        "💸",
        "Expenses, Income & Transfers",
        "• Expense: Money going out (food, rent, shopping).\n" +
            "• Income: Money coming in (salary, freelance, gifts).\n" +
            "• Transfer: Moving money between two of your own accounts (e.g., Bank → Cash) without counting it as spending.\n" +
            "• Built-in Calculator: Use +, −, ×, ÷ right inside the amount box!"
    ),
    GuideTopic(
        "🌍",
        "Multi-Currency & Exchange Rates",
        "Each account can have its own currency (USD, EUR, GBP, PKR, NGN, AED, JPY, etc.).\n\n" +
            "Your Home screen automatically converts all balances into your main currency. " +
            "You can update offline exchange rates anytime in Settings → Exchange Rates."
    ),
    GuideTopic(
        "🎯",
        "Monthly Budgets & Savings Goals",
        "Open the Plan tab to:\n" +
            "• Set monthly spending limits per category (or an overall cap). The bar turns amber at 75% and red if you exceed 100%.\n" +
            "• Create Savings Goals (e.g., Emergency Fund, Laptop, Vacation) and tap + Add to track your progress."
    ),
    GuideTopic(
        "🔁",
        "Repeating Bills & Subscriptions",
        "In Plan → Repeating, add monthly rent, internet bills, salary, or subscriptions. " +
            "MoneyMate automatically posts them on schedule so you never have to enter them manually."
    ),
    GuideTopic(
        "🔒",
        "PIN Lock, Privacy & Backups",
        "• Tap the eye icon on Home to hide all balances in public.\n" +
            "• Enable a 4-digit PIN + Fingerprint lock in Settings → Security.\n" +
            "• Export a full JSON backup or CSV spreadsheet anytime in Settings → Data & Backup."
    )
)

@Composable
fun HelpGuideScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedIndex by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        text = "How to Use MoneyMate",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Quick guide for new & pro users",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        itemsIndexed(guideTopics) { idx, topic ->
            val isOpen = expandedIndex == idx
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { expandedIndex = if (isOpen) -1 else idx },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(topic.emoji, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = topic.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                        )
                        Icon(
                            imageVector = if (isOpen) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(visible = isOpen) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = topic.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
