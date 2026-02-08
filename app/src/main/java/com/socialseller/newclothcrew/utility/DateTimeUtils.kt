package com.socialseller.newclothcrew.utility

import java.text.SimpleDateFormat
import java.util.*

object DateTimeUtils {

    /**
     * Convert ISO 8601 date string (e.g., "2025-09-10T12:04:10.968Z")
     * into local date string in given format.
     *
     * @param isoDate ISO string from API
     * @param pattern Desired output format, default = "dd MMM yyyy"
     */

    private const val INPUT_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
    fun formatToLocalDate(
        isoDate: String?,
        pattern: String = "dd MMM yyyy",
        locale: Locale = Locale.ENGLISH
    ): String {
        if (isoDate.isNullOrEmpty()) return ""

        return try {
            val inputFormat = SimpleDateFormat(INPUT_PATTERN, Locale.ENGLISH)
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")

            val date: Date = inputFormat.parse(isoDate)!!

            val outputFormat = SimpleDateFormat(pattern, locale)
            outputFormat.timeZone = TimeZone.getDefault()

            outputFormat.format(date)
        } catch (e: Exception) {
            isoDate // fallback
        }
    }

    fun formatToLocalTime(
        isoDate: String?,
        pattern: String = "hh:mm a",
        locale: Locale = Locale.ENGLISH
    ): String {
        if (isoDate.isNullOrEmpty()) return ""

        return try {
            val inputFormat = SimpleDateFormat(INPUT_PATTERN, Locale.ENGLISH)
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")

            val date: Date = inputFormat.parse(isoDate)!!

            val outputFormat = SimpleDateFormat(pattern, locale)
            outputFormat.timeZone = TimeZone.getDefault()

            outputFormat.format(date)
        } catch (e: Exception) {
            isoDate
        }
    }

    /**
     * Add return days to created date and format
     */
    fun calculateReturnDate(
        isoDate: String?,
        returnDays: Int,
        pattern: String = "dd MMM yyyy",
        locale: Locale = Locale.ENGLISH
    ): String {
        if (isoDate.isNullOrEmpty()) return ""
        return try {
            val inputFormat = SimpleDateFormat(INPUT_PATTERN, Locale.ENGLISH)
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")

            val date: Date = inputFormat.parse(isoDate)!!

            // Add returnDays
            val calendar = Calendar.getInstance()
            calendar.time = date
            calendar.add(Calendar.DAY_OF_YEAR, returnDays)

            val outputFormat = SimpleDateFormat(pattern, locale)
            outputFormat.timeZone = TimeZone.getDefault()

            outputFormat.format(calendar.time)
        } catch (e: Exception) {
            isoDate
        }
    }
}