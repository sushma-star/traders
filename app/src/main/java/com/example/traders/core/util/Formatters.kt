package com.example.traders.core.util

import android.icu.text.NumberFormat
import android.icu.util.ULocale
import com.example.traders.core.constants.AppStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

private val indianNumber: NumberFormat by lazy {
    NumberFormat.getNumberInstance(ULocale("en", "IN")).apply { maximumFractionDigits = 2 }
}

/** 125000 -> "1,25,000" (Indian grouping, up to 2 decimals). */
fun formatNumber(value: Double): String = indianNumber.format(value)

/** 125000 -> "₹1,25,000". Negative values keep their sign. */
fun formatRupees(amount: Double): String {
    val sign = if (amount < 0) "-" else ""
    return sign + AppStrings.RUPEE + indianNumber.format(abs(amount))
}

/** Absolute amount, like the web's Math.abs display: -500 -> "₹500". */
fun formatRupeesAbs(amount: Double): String = AppStrings.RUPEE + indianNumber.format(abs(amount))

/** 1500.0 -> "1500", 82.5 -> "82.5" (no grouping; for input boxes and CSV). */
fun formatPlain(value: Double): String =
    if (value == Math.floor(value) && !value.isInfinite()) value.toLong().toString()
    else String.format(java.util.Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')

/** 82.0 -> "82", 82.5 -> "82.5". */
fun formatWeight(value: Double): String = indianNumber.format(value)

object DateUtils {
    private const val ISO = "yyyy-MM-dd"

    private fun isoFormat(utc: Boolean = false) = SimpleDateFormat(ISO, Locale.US).apply {
        if (utc) timeZone = TimeZone.getTimeZone("UTC")
    }

    fun todayIso(): String = isoFormat().format(Date())

    fun yesterdayIso(): String {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return isoFormat().format(cal.time)
    }

    /** "2026-12-08" -> "08-12-2026" (same as the web). */
    fun display(raw: String?): String {
        if (raw.isNullOrBlank()) return AppStrings.EMPTY_VALUE
        val datePart = raw.trim().substringBefore("T")
        var parts = datePart.split("-")
        if (parts.size != 3) parts = datePart.split("/")
        if (parts.size == 3) {
            val (a, b, c) = parts
            if (a.length == 4) return "${c.padStart(2, '0')}-${b.padStart(2, '0')}-$a"
            if (c.length == 4) return "${a.padStart(2, '0')}-${b.padStart(2, '0')}-$c"
        }
        return datePart
    }

    /** Date picker millis (UTC midnight) -> "yyyy-MM-dd". */
    fun isoFromPickerMillis(millis: Long): String = isoFormat(utc = true).format(Date(millis))

    /** "yyyy-MM-dd" -> date picker millis (UTC midnight). */
    fun pickerMillisFromIso(iso: String): Long? =
        runCatching { isoFormat(utc = true).parse(iso)?.time }.getOrNull()
}

object NameUtils {
    /** "Srinivas Chicken" -> "SC", "Ravi" -> "RA". */
    fun initials(name: String): String {
        val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            words.isEmpty() -> "DP"
            words.size >= 2 -> "${words[0][0]}${words[1][0]}".uppercase()
            else -> words[0].take(2).uppercase()
        }
    }

    /** Same hash as the web so each shop keeps the same colour everywhere. */
    fun colorIndex(name: String, paletteSize: Int): Int {
        var hash = 0
        name.forEach { ch -> hash = ch.code + ((hash shl 5) - hash) }
        return abs(hash % paletteSize)
    }
}

/** Parses user input like "82.5"; returns 0.0 when empty or invalid. */
fun String.toAmount(): Double = trim().toDoubleOrNull() ?: 0.0
