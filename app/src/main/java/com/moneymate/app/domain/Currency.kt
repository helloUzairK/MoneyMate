package com.moneymate.app.domain

data class CurrencyInfo(
    val code: String,
    val name: String,
    val symbol: String,
    val flag: String,
    val minorDigits: Int = 2,
    val defaultRateToUsd: Double = 1.0
)

object Currencies {
    val all: List<CurrencyInfo> = listOf(
        CurrencyInfo("USD", "US Dollar", "$", "🇺🇸", 2, 1.0),
        CurrencyInfo("EUR", "Euro", "€", "🇪🇺", 2, 0.92),
        CurrencyInfo("GBP", "British Pound", "£", "🇬🇧", 2, 0.79),
        CurrencyInfo("NGN", "Nigerian Naira", "₦", "🇳🇬", 2, 1550.0),
        CurrencyInfo("PKR", "Pakistani Rupee", "₨", "🇵🇰", 2, 278.0),
        CurrencyInfo("INR", "Indian Rupee", "₹", "🇮🇳", 2, 84.0),
        CurrencyInfo("AED", "UAE Dirham", "د.إ", "🇦🇪", 2, 3.67),
        CurrencyInfo("SAR", "Saudi Riyal", "﷼", "🇸🇦", 2, 3.75),
        CurrencyInfo("CAD", "Canadian Dollar", "CA$", "🇨🇦", 2, 1.40),
        CurrencyInfo("AUD", "Australian Dollar", "A$", "🇦🇺", 2, 1.54),
        CurrencyInfo("JPY", "Japanese Yen", "¥", "🇯🇵", 0, 154.0),
        CurrencyInfo("CNY", "Chinese Yuan", "¥", "🇨🇳", 2, 7.24),
        CurrencyInfo("CHF", "Swiss Franc", "CHF", "🇨🇭", 2, 0.88),
        CurrencyInfo("ZAR", "South African Rand", "R", "🇿🇦", 2, 18.1),
        CurrencyInfo("KES", "Kenyan Shilling", "KSh", "🇰🇪", 2, 129.0),
        CurrencyInfo("GHS", "Ghanaian Cedi", "₵", "🇬🇭", 2, 15.8),
        CurrencyInfo("EGP", "Egyptian Pound", "E£", "🇪🇬", 2, 49.5),
        CurrencyInfo("BRL", "Brazilian Real", "R$", "🇧🇷", 2, 5.80),
        CurrencyInfo("MXN", "Mexican Peso", "MX$", "🇲🇽", 2, 20.3),
        CurrencyInfo("SGD", "Singapore Dollar", "S$", "🇸🇬", 2, 1.34),
        CurrencyInfo("MYR", "Malaysian Ringgit", "RM", "🇲🇾", 2, 4.46),
        CurrencyInfo("IDR", "Indonesian Rupiah", "Rp", "🇮🇩", 0, 15850.0),
        CurrencyInfo("PHP", "Philippine Peso", "₱", "🇵🇭", 2, 58.6),
        CurrencyInfo("TRY", "Turkish Lira", "₺", "🇹🇷", 2, 34.5),
        CurrencyInfo("KRW", "South Korean Won", "₩", "🇰🇷", 0, 1395.0),
        CurrencyInfo("SEK", "Swedish Krona", "kr", "🇸🇪", 2, 10.9),
        CurrencyInfo("NOK", "Norwegian Krone", "kr", "🇳🇴", 2, 11.0),
        CurrencyInfo("DKK", "Danish Krone", "kr", "🇩🇰", 2, 6.86),
        CurrencyInfo("PLN", "Polish Zloty", "zł", "🇵🇱", 2, 4.08),
        CurrencyInfo("THB", "Thai Baht", "฿", "🇹🇭", 2, 34.5),
        CurrencyInfo("VND", "Vietnamese Dong", "₫", "🇻🇳", 0, 25400.0),
        CurrencyInfo("BDT", "Bangladeshi Taka", "৳", "🇧🇩", 2, 119.5),
        CurrencyInfo("QAR", "Qatari Riyal", "QR", "🇶🇦", 2, 3.64),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "KD", "🇰🇼", 3, 0.307),
        CurrencyInfo("BHD", "Bahraini Dinar", "BD", "🇧🇭", 3, 0.376),
        CurrencyInfo("OMR", "Omani Rial", "OMR", "🇴🇲", 3, 0.385)
    )

    private val byCode = all.associateBy { it.code }

    fun of(code: String?): CurrencyInfo =
        byCode[code?.uppercase()] ?: byCode.getValue("USD")

    fun symbolOf(code: String?): String = of(code).symbol

    fun minorDigitsOf(code: String?): Int = of(code).minorDigits
}
