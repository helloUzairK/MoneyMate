package com.moneymate.app.ui

import com.moneymate.app.domain.Money
import com.moneymate.app.domain.TransactionType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatDate(utc: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(utc))

fun formatTime(utc: Long): String =
    SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(utc))

fun formatDateTime(utc: Long): String =
    SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.getDefault()).format(Date(utc))

fun formatMonthYear(utc: Long): String =
    SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(utc))

fun formatMonthShort(utc: Long): String =
    SimpleDateFormat("MMM", Locale.getDefault()).format(Date(utc))

fun monthBounds(year: Int, monthZeroBased: Int): Pair<Long, Long> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val start = cal.timeInMillis
    cal.add(Calendar.MONTH, 1)
    val end = cal.timeInMillis - 1
    return start to end
}

fun maskedAmount(formatted: String, hide: Boolean): String =
    if (hide) "••••••" else formatted

fun formatDisplayMoney(minor: Long, currencyCode: String, hide: Boolean): String =
    maskedAmount(Money.format(minor, currencyCode), hide)

fun formatDisplaySigned(
    type: TransactionType,
    minor: Long,
    currencyCode: String,
    hide: Boolean
): String = maskedAmount(Money.formatSigned(type, minor, currencyCode), hide)
