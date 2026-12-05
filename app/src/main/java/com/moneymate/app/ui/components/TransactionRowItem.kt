package com.moneymate.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moneymate.app.data.local.TransactionRow
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.transactionTypeOf
import com.moneymate.app.ui.formatDateTime
import com.moneymate.app.ui.formatDisplaySigned
import com.moneymate.app.ui.theme.LocalSemanticColors

@Composable
fun TransactionRowItem(
    row: TransactionRow,
    modifier: Modifier = Modifier,
    baseCurrency: String = row.currencyCode,
    hideBalances: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val semantics = LocalSemanticColors.current
    val type = transactionTypeOf(row.type)
    val title = when (type) {
        TransactionType.TRANSFER -> "${row.accountName} → ${row.counterAccountName ?: "?"}"
        TransactionType.ADJUSTMENT -> "Balance adjustment · ${row.accountName}"
        else -> row.categoryName ?: row.note.ifBlank { type.label }
    }
    val subtitle = buildList {
        if (type != TransactionType.TRANSFER && type != TransactionType.ADJUSTMENT) {
            add(row.accountName)
        }
        if (row.note.isNotBlank()) add(row.note)
        add(formatDateTime(row.dateUtc))
    }.joinToString(" · ")

    val amountColor = when (type) {
        TransactionType.INCOME -> semantics.income
        TransactionType.EXPENSE -> semantics.expense
        TransactionType.TRANSFER -> semantics.transfer
        TransactionType.ADJUSTMENT -> MaterialTheme.colorScheme.onSurface
    }

    val badgeColor = when (type) {
        TransactionType.TRANSFER -> semantics.transfer
        TransactionType.ADJUSTMENT -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> Color(row.categoryColorHex ?: 0xFF4F46E5)
    }

    val icon = when (type) {
        TransactionType.TRANSFER -> Icons.Default.SwapHoriz
        TransactionType.ADJUSTMENT -> Icons.Default.Balance
        else -> IconMapper.forCategory(row.categoryEmoji)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(badgeColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = badgeColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (row.isPlanned) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = semantics.warning.copy(alpha = 0.16f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            if (row.remindAtUtc != null) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = semantics.warning,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                            Text(
                                text = "Planned",
                                style = MaterialTheme.typography.labelSmall,
                                color = semantics.warning,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatDisplaySigned(type, row.amountMinor, row.currencyCode, hideBalances),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = amountColor,
                maxLines = 1
            )
            if (!row.currencyCode.equals(baseCurrency, ignoreCase = true) ||
                (type == TransactionType.TRANSFER && row.convertedAmountMinor != null && row.counterCurrencyCode != null && row.counterCurrencyCode != row.currencyCode)
            ) {
                val badgeText = if (type == TransactionType.TRANSFER && row.convertedAmountMinor != null && row.counterCurrencyCode != null && !hideBalances) {
                    "→ ${Money.format(row.convertedAmountMinor, row.counterCurrencyCode)}"
                } else {
                    row.currencyCode
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}
