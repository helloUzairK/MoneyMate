package com.moneymate.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.moneymate.app.data.local.TransactionRow
import com.moneymate.app.domain.Money
import com.moneymate.app.domain.TransactionType
import com.moneymate.app.domain.transactionTypeOf
import com.moneymate.app.ui.formatDateTime
import com.moneymate.app.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    row: TransactionRow,
    onDismiss: () -> Unit,
    onEdit: (Long) -> Unit,
    onDuplicate: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onMarkRealized: ((Long) -> Unit)? = null
) {
    var confirmDelete by remember { mutableStateOf(false) }
    val semantics = LocalSemanticColors.current
    val type = transactionTypeOf(row.type)
    val amountColor = when (type) {
        TransactionType.INCOME -> semantics.income
        TransactionType.EXPENSE -> semantics.expense
        TransactionType.TRANSFER -> semantics.transfer
        TransactionType.ADJUSTMENT -> MaterialTheme.colorScheme.onSurface
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = type.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (row.isPlanned) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = semantics.warning.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Planned / Upcoming",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantics.warning,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = Money.formatSigned(type, row.amountMinor, row.currencyCode),
                style = MaterialTheme.typography.headlineLarge,
                color = amountColor,
                fontWeight = FontWeight.Bold
            )
            if (type == TransactionType.TRANSFER && row.convertedAmountMinor != null && row.counterCurrencyCode != null) {
                Text(
                    text = "Received: ${Money.format(row.convertedAmountMinor, row.counterCurrencyCode)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            HorizontalDivider()
            DetailRow("Account", "${row.accountName} (${row.currencyCode})")
            if (type == TransactionType.TRANSFER && row.counterAccountName != null) {
                DetailRow("Destination", "${row.counterAccountName} (${row.counterCurrencyCode ?: row.currencyCode})")
            }
            if (row.categoryName != null) {
                DetailRow("Category", row.categoryName)
            }
            DetailRow("Date & Time", formatDateTime(row.dateUtc))
            if (row.remindAtUtc != null) {
                DetailRow("Reminder", formatDateTime(row.remindAtUtc))
            }
            if (row.note.isNotBlank()) {
                DetailRow("Note", row.note)
            }

            if (row.isPlanned && onMarkRealized != null) {
                Button(
                    onClick = {
                        onDismiss()
                        onMarkRealized(row.id)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (type == TransactionType.INCOME) "Mark as Received" else "Mark as Paid")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete")
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onDuplicate(row.id)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Repeat")
                }
                Button(
                    onClick = {
                        onDismiss()
                        onEdit(row.id)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this record?") },
            text = { Text("Your account balance will be updated automatically.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDismiss()
                        onDelete(row.id)
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
