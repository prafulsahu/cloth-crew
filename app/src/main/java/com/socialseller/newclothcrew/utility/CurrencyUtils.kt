package com.socialseller.newclothcrew.utility

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    private val indiaLocale: Locale = Locale.Builder()
        .setLanguage("en")
        .setRegion("IN")
        .build()

    private val formatter: NumberFormat = NumberFormat.getCurrencyInstance(indiaLocale)

    // Extension for Int?
    fun Int?.toRupee(): String {
        return this?.let { formatter.format(it) } ?: "N/A"
    }

    // Extension for Double?
    fun Double?.toRupee(): String {
        return this?.let { formatter.format(it) } ?: "N/A"
    }

    // Extension for String?
    fun String?.toRupee(): String {
        return this?.toDoubleOrNull()?.let { formatter.format(it) } ?: "N/A"
    }
}