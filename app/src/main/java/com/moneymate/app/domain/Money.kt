package com.moneymate.app.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

/**
 * All money is stored as minor units in a Long (e.g. cents for USD, kobo for NGN, yen for JPY).
 * Never use Double for storing balances or transaction amounts.
 */
object Money {

    private val symbols = DecimalFormatSymbols(Locale.US)
    private val fmt0 = DecimalFormat("#,##0", symbols)
    private val fmt2 = DecimalFormat("#,##0.00", symbols)
    private val fmt3 = DecimalFormat("#,##0.000", symbols)

    @Synchronized
    fun format(minor: Long, currencyCode: String = "USD"): String {
        val info = Currencies.of(currencyCode)
        val sign = if (minor < 0) "-" else ""
        val value = BigDecimal(abs(minor)).movePointLeft(info.minorDigits)
        val formatted = when (info.minorDigits) {
            0 -> fmt0.format(value)
            3 -> fmt3.format(value)
            else -> fmt2.format(value)
        }
        return "$sign${info.symbol}$formatted"
    }

    @Synchronized
    fun formatPlainInput(minor: Long, currencyCode: String): String {
        val digits = Currencies.minorDigitsOf(currencyCode)
        val value = BigDecimal(minor).movePointLeft(digits)
        return value.toPlainString()
    }

    fun formatSigned(type: TransactionType, minor: Long, currencyCode: String = "USD"): String {
        val sign = when (type) {
            TransactionType.INCOME -> "+"
            TransactionType.EXPENSE -> "-"
            TransactionType.TRANSFER -> ""
            TransactionType.ADJUSTMENT -> if (minor < 0) "-" else "+"
        }
        return sign + format(abs(minor), currencyCode)
    }

    /** Backwards-compatible helper */
    fun formatNaira(minor: Long): String = format(minor, "NGN")

    /** Parses a positive amount like "12,500.50" into minor units for the given currency. */
    fun parseToMinor(input: String, currencyCode: String = "USD"): Long? {
        val parsed = parse(input, currencyCode) ?: return null
        if (parsed <= 0L) return null
        return parsed
    }

    /** Parses a signed amount, allowing negative opening balances or adjustments. */
    fun parseSignedToMinor(input: String, currencyCode: String = "USD"): Long? =
        parse(input, currencyCode)

    fun convert(
        amountMinor: Long,
        fromCurrency: String,
        toCurrency: String,
        ratesToUsd: Map<String, Double>
    ): Long {
        if (fromCurrency.equals(toCurrency, ignoreCase = true)) return amountMinor
        val fromInfo = Currencies.of(fromCurrency)
        val toInfo = Currencies.of(toCurrency)
        val fromRate = ratesToUsd[fromInfo.code] ?: fromInfo.defaultRateToUsd
        val toRate = ratesToUsd[toInfo.code] ?: toInfo.defaultRateToUsd
        if (fromRate <= 0.0 || toRate <= 0.0) return amountMinor

        val fromMajor = amountMinor.toDouble() / 10.0.pow(fromInfo.minorDigits)
        val inUsd = fromMajor / fromRate
        val toMajor = inUsd * toRate
        return BigDecimal.valueOf(toMajor)
            .movePointRight(toInfo.minorDigits)
            .setScale(0, RoundingMode.HALF_UP)
            .longValueExact()
    }

    private fun parse(input: String, currencyCode: String): Long? {
        val digits = Currencies.minorDigitsOf(currencyCode)
        val cleaned = input.trim()
            .replace(",", "")
            .replace(" ", "")
            .replace(Currencies.symbolOf(currencyCode), "")
        if (cleaned.isEmpty() || cleaned == "-") return null
        return try {
            val value = BigDecimal(cleaned)
            if (value.scale() > digits) return null
            value.movePointRight(digits)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
        } catch (_: Exception) {
            null
        }
    }
}
