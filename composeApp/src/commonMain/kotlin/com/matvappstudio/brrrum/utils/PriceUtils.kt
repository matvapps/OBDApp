package com.matvappstudio.brrrum.utils


object PriceUtils {

    /**
     * Converts price in micros (e.g. 1_000_000 = 1.00) to a formatted price string.
     * @param priceAmountMicros Price in micro-units (1,000,000 micros = 1 unit).
     * @param currencyCode Currency code (e.g., "UAH", "USD", "EUR").
     * @return Formatted price string (e.g., "199.00 ₴").
     */
    fun formatPrice(priceAmountMicros: Long, currencyCode: String = "UAH", withoutCurrency: Boolean = false): String {
        val symbol = getCurrencySymbol(currencyCode)
        if (priceAmountMicros <= 0L) return "0.00 $symbol"

        val integerPart = priceAmountMicros / 1_000_000
        val fractionalPart = ((priceAmountMicros % 1_000_000) / 10_000).let { if (it < 0) -it else it }

        val formattedFraction = fractionalPart.toString().padStart(2, '0')
        return if (!withoutCurrency) "$integerPart.$formattedFraction$symbol"
            else "$integerPart.$formattedFraction"
    }

    private fun getCurrencySymbol(currencyCode: String): String {
        return when (currencyCode.uppercase()) {
            "UAH" -> "₴"
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            "PLN" -> "zł"
            else -> currencyCode
        }
    }
}
