package com.example.traders.feature.payments.constants

object PaymentStrings {
    // List screen
    const val SUBTITLE = "All cash, PhonePe / GPay, and bank payments from shops"
    const val TOTAL_RECEIVED = "Total Received"
    const val CASH_PAYMENTS = "Cash Payments"
    const val DIGITAL_PAYMENTS = "PhonePe / Bank"
    fun across(count: Int) = "Across $count ${if (count == 1) "payment" else "payments"}"
    fun cashEntries(count: Int) = "$count cash entries"
    fun digitalEntries(count: Int) = "$count digital entries"
    const val MODE_TITLE = "Payment mode"
    const val NO_PAYMENTS_FOUND = "No payments found"
    const val NO_PAYMENTS_FILTERED = "Try clearing your search, date, or mode filter."
    const val NO_PAYMENTS_YET = "Tap \"Add Payment\" to record cash or UPI."
    const val DELETE_TITLE = "Delete Payment"
    fun deleteMessage(amount: String, shop: String) = "Delete payment of $amount for \"$shop\"?"

    // Single payment
    const val SHOP_NAME_LABEL = "Shop Name"
    const val BALANCE_DUE = "Balance Due"
    const val AMOUNT_PAID = "Amount Paid"
    fun fillFull(amount: String) = "Fill Full ($amount)"
    const val BALANCE_AFTER = "Balance left after payment:"
    const val PAID_FULL = "₹0 (Paid Full)"
    const val HOW_PAID = "How was it paid?"
    const val SAVE_PAYMENT = "Save Payment"
    const val ERR_AMOUNT = "Enter how much money was paid"

    // Bulk collect
    const val COLLECT_TITLE = "Collect Payments (All Shops)"
    const val COLLECT_SUBTITLE = "Type the money received next to each shop and save all at once."
    const val BALANCE_ONLY = "Balance Only"
    const val DEFAULT_MODE = "Default mode"
    const val NO_SHOPS = "No shops added yet."
    const val NO_SHOPS_MATCH = "No shops match your filter."
    fun balance(amount: String) = "Balance: $amount"
    fun paidShops(count: Int) = "$count ${if (count == 1) "Shop" else "Shops"}"
    fun savePayments(count: Int) = if (count > 0) "Save $count Payments" else "Save Payments"
    const val ERR_NO_AMOUNT = "Enter payment amount for at least 1 shop."

    // CSV export
    const val CSV_FILE = "payment_transactions.csv"
    val CSV_HEADER = listOf("Date", "Point Name", "Paid Amount", "Mode")
}
