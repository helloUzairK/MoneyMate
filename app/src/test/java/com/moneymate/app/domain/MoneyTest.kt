package com.moneymate.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class MoneyTest {

    @Test
    fun parse_acceptsGroupingAndDecimals() {
        assertEquals(1_250_050L, Money.parseToMinor("12,500.50", "USD"))
        assertEquals(100_000L, Money.parseToMinor("1000", "USD"))
        assertEquals(1L, Money.parseToMinor("0.01", "USD"))
    }

    @Test
    fun parse_supportsZeroAndThreeDecimalCurrencies() {
        assertEquals(1500L, Money.parseToMinor("1,500", "JPY"))
        assertNull(Money.parseToMinor("150.5", "JPY"))
        assertEquals(1250L, Money.parseToMinor("1.250", "KWD"))
    }

    @Test
    fun parse_rejectsInvalidOrNonPositiveAmounts() {
        assertNull(Money.parseToMinor("", "USD"))
        assertNull(Money.parseToMinor("0", "USD"))
        assertNull(Money.parseToMinor("-5", "USD"))
        assertNull(Money.parseToMinor("1.234", "USD"))
        assertNull(Money.parseToMinor("abc", "USD"))
    }

    @Test
    fun signedOpeningBalance_allowsNegative() {
        assertEquals(-250_000L, Money.parseSignedToMinor("-2,500", "USD"))
        assertEquals(0L, Money.parseSignedToMinor("0", "USD"))
    }

    @Test
    fun format_placesSignBeforeSymbol() {
        assertEquals("₦12,500.50", Money.formatNaira(1_250_050L))
        assertEquals("-₦2,500.00", Money.formatNaira(-250_000L))
        assertEquals("$1,250.50", Money.format(125_050L, "USD"))
        assertEquals("¥1,500", Money.format(1500L, "JPY"))
        assertEquals("KD1.250", Money.format(1250L, "KWD"))
    }

    @Test
    fun convert_handlesCrossCurrencyRates() {
        val rates = mapOf("USD" to 1.0, "EUR" to 0.90, "JPY" to 150.0)
        assertEquals(9_000L, Money.convert(10_000L, "USD", "EUR", rates))
        assertEquals(1_500L, Money.convert(1_000L, "USD", "JPY", rates))
    }

    @Test
    fun calculator_evaluatesExpressions() {
        assertEquals(BigDecimal("20"), Calculator.evaluate("12+8"))
        assertEquals(BigDecimal("26"), Calculator.evaluate("10+4×4"))
        assertEquals(BigDecimal("12.5"), Calculator.evaluate("25÷2"))
        assertNull(Calculator.evaluate("10÷0"))
    }
}
