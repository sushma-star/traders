package com.example.traders.feature.auth.dashboard.constants

object DashboardStrings {
    // Header
    const val HEADING = "Today's Summary"
    const val SUBHEADING = "Check today's box load, cash collected, and shop balances"
    const val COLLECT_PAYMENT = "Collect Payment"

    // Overview cards
    const val PENDING_DUES = "Market Pending Dues"
    const val PENDING_HINT = "Total outstanding balance"
    const val ALL_CLEARED_HINT = "All store dues cleared"
    const val TODAY_COLLECTIONS = "Today's Collections"
    const val COLLECTIONS_HINT = "Cash & online received today"
    const val TODAY_LOAD = "Today's Total Load"
    const val LOAD_HINT = "Total boxes to deliver today"

    // Weighing progress
    const val WEIGHING_TITLE = "Today's Weighing Progress"
    const val NO_ORDERS_TODAY = "No orders added today"
    const val OPEN_LOAD = "Today's Load"
    fun shopsDone(done: Int, total: Int, left: Int) = "$done of $total shops done ($left left)"

    // Top balance shops
    const val TOP_BALANCE_TITLE = "Top Balance Shops"
    const val VIEW_ALL = "View All"
    const val COLLECT = "Collect"
    const val ALL_DUES_CLEARED = "All Dues Cleared!"
    const val ALL_DUES_CLEARED_SUB = "Every registered store currently has a ₹0 balance."

    // Recent payments
    const val RECENT_PAYMENTS_TITLE = "Recent Payments"
    const val ALL_PAYMENTS = "All Payments"
    const val NO_PAYMENTS_TITLE = "No payments yet"
    const val NO_PAYMENTS = "No payment collections recorded yet. Tap \"Collect Payment\" above to log one."

    const val TOP_SHOPS_LIMIT = 5
    const val RECENT_PAYMENTS_LIMIT = 5
}
