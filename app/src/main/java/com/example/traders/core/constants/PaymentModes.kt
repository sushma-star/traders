package com.example.traders.core.constants

/** Payment mode values stored in the transactions table, with their display labels. */
object PaymentModes {
    const val CASH = "Cash"
    const val UPI = "PhonePe/GPay"
    const val BANK = "Bank Transfer"

    const val CASH_LABEL = "Cash"
    const val UPI_LABEL = "PhonePe / GPay"
    const val BANK_LABEL = "Bank"
    const val UPI_SHORT = "UPI"

    val all = listOf(CASH, UPI, BANK)

    fun label(mode: String): String = when (mode) {
        UPI -> UPI_LABEL
        BANK -> BANK_LABEL
        else -> mode
    }

    fun shortLabel(mode: String): String = when (mode) {
        UPI -> UPI_SHORT
        BANK -> BANK_LABEL
        else -> mode
    }
}
