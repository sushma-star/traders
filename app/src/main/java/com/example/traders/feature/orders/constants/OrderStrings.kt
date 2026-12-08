package com.example.traders.feature.orders.constants

object OrderStrings {
    // Today's Load
    const val ORDER_DATE = "Order Date"
    const val TODAY = "Today"
    const val YESTERDAY = "Yesterday"
    const val TAKE_NEW_ORDERS = "Take New Orders"
    const val TOTAL_BOXES = "Total Boxes"
    const val TOTAL_WEIGHT = "Total Weight"
    const val TOTAL_BILL = "Total Bill"
    const val COMPANY_RATE = "Company Rate"
    const val RATE_HINT = "Add when company gives rate"
    const val RATE_PLACEHOLDER = "100"
    const val SAVE_RATE = "Save Rate"
    const val RATE_SAVED = "Saved!"
    const val ENTER_RATE = "Enter rate"
    fun savedRate(rate: String) = "Saved: ₹$rate/kg"
    fun left(count: Int) = "($count left)"
    fun showing(count: Int) = "Showing $count ${if (count == 1) "shop" else "shops"}"
    fun noOrdersFor(date: String) = "No orders for $date"
    const val NO_ORDERS_HINT = "Tap \"Take New Orders\" above to enter boxes for your shops."
    const val SELECT_ALL = "Select all"
    fun selected(count: Int) = "$count selected"
    fun deleteSelected(count: Int) = "Delete Selected ($count)"
    const val ADD_WEIGHT = "Add Weight"
    const val EDIT_WEIGHT = "Edit Weight"
    const val SEND_BILL = "Send Bill"
    const val WEIGHT_NOT_ADDED = "Weight not added"
    const val WAITING_RATE = "Waiting rate"
    const val WEIGHT_PREFIX = "Weight: "

    // Delete
    const val DELETE_ORDER_TITLE = "Delete Order"
    fun deleteOrdersTitle(count: Int) = "Delete $count Orders"
    fun deleteOrderMessage(shop: String, date: String) = "Delete order for \"$shop\" on $date?"
    fun deleteOrdersMessage(count: Int) = "Are you sure you want to delete $count selected orders?"

    // Past Orders
    const val PAST_SUBTITLE = "Check all previous box deliveries, weights, and bills"
    const val ACROSS = "Across "
    const val NOT_BILLED_YET = "Not Billed Yet"
    const val TAP_TO_FILTER_PENDING = "Tap to filter pending"
    const val TOTAL_BILL_VALUE = "Total Bill Value"
    fun kgDelivered(weight: String) = "$weight kg delivered"
    const val STATUS_TITLE = "Order status"
    const val NO_ORDERS_FOUND = "No orders found"
    const val NO_ORDERS_FILTERED = "Try clearing your search or date filter."
    const val NO_ORDERS_YET = "Past box orders will show up here."
    const val ENTER_BILL = "Enter Weight & Bill"
    const val EDIT_BILL = "Edit Bill"
    const val EDIT_BOX_COUNT = "Edit Box Count"
    const val NOT_WEIGHED = "Not weighed"
    const val AT = "@ "

    // Take orders (bulk)
    const val TAKE_TITLE = "Take Orders (All Shops)"
    const val TAKE_SUBTITLE = "Type how many boxes each shop wants and click Save."
    const val PREVIOUS_DAY = "Add Previous Day Orders"
    const val FILTER_STORES = "Filter stores..."
    const val NO_STORES = "No delivery points registered yet. Add stores first."
    const val NO_STORES_MATCH = "No stores match your search."
    const val ALREADY = "Already: "
    fun stores(count: Int) = "$count Stores"
    fun saveOrders(count: Int) = if (count > 0) "Save $count Orders" else "Save Orders"
    const val ERR_DATE = "Please select a delivery date."
    const val ERR_PAST_DATE = "Turn on \"Add Previous Day Orders\" to enter past date orders."
    const val ERR_NO_BOXES = "Enter box count for at least one store."

    // Edit order
    const val EDIT_TITLE = "Edit Order"
    const val EDIT_SUBTITLE = "Change the date, shop, or boxes for this order."
    const val DATE_LABEL = "Order Date"
    const val POINT_LABEL = "Delivery Point"
    const val POINT_HINT = "Search & select delivery point..."
    const val BOXES_LABEL = "Boxes Ordered"
    const val BOXES_HINT = "Ex: 4"
    const val SAVE_CHANGES = "Save Changes"
    const val ERR_EDIT = "Please select a date, store, and valid box count."

    // Weight & bill
    const val WEIGHT_TITLE = "Add Weight & Bill"
    const val DATE_PREFIX = "Date: "
    fun rateLine(base: String, extra: String, total: String) = "Rate: ₹$base + Shop Extra (₹$extra) = ₹$total/Kg"
    const val NO_RATE_YET = "No rate set yet — save weight now, bills will calculate when evening rate is added."
    const val WEIGHT_LABEL = "Weight (in Kg)"
    const val WEIGHT_HINT = "Ex: 82.5"
    const val SPECIAL_RATE_LABEL = "Special Rate (Optional — leave empty for normal rate)"
    const val SPECIAL_RATE_HINT = "Leave empty for normal rate"
    const val TOTAL_BILL_AMOUNT = "Total Bill Amount"
    const val SAVE_BILL = "Save Bill"
    const val SAVE_WEIGHT = "Save Weight"
    const val SAVE_NEXT = "Save & Next"
    const val SAVE_WEIGHT_NEXT = "Save Weight & Next"
    const val ERR_WEIGHT = "Please enter a valid weighed weight in Kgs."

    /** WhatsApp bill text for one order. */
    fun billMessage(shop: String, date: String, boxes: Int, weight: String, rate: String, total: String) =
        "*Delivery Bill - $shop*\nDate: $date\nBoxes: $boxes\nWeight: $weight Kg\nRate: ₹$rate/Kg\n" +
            "----------------------------\n*Total Bill: $total*\n----------------------------\n\nThank you!"

    // CSV export
    const val CSV_FILE = "orders_history.csv"
    val CSV_HEADER = listOf("Date", "Point Name", "Boxes", "Weight (Kgs)", "Rate/Kg", "Total Bill")
}
