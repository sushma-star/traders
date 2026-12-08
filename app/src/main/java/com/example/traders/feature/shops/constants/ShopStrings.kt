package com.example.traders.feature.shops.constants

object ShopStrings {
    // List screen
    const val SUBTITLE = "Your shop list, phone numbers, and balance money"
    const val TOTAL_SHOPS = "Total Shops"
    const val BALANCE_TO_GET = "Balance to Get"
    const val NO_BALANCE = "No Balance"
    const val PAID_FULL = "Paid Full"
    const val SEARCH_HINT = "Search shop name, owner, phone, or area..."
    const val FILTER_TITLE = "Show shops"
    const val FILTER_HAS_DUE = "Balance Left"
    const val SORT_TITLE = "Sort shops"
    const val SORT_DUE_DESC = "Highest Balance First"
    const val SORT_DUE_ASC = "Lowest Balance First"
    const val SORT_SHOP_NO = "Shop Number (1 → 50)"
    const val SORT_NAME = "Shop Name (A–Z)"
    const val SORT_OWNER = "Owner Name (A–Z)"
    const val NO_SHOPS_FOUND = "No shops found"
    const val NO_SHOPS_FILTERED = "Try clearing your search or switching back to \"All\" shops."
    const val NO_SHOPS_YET = "Get started by adding your first chicken shop."
    const val SHOW_ALL = "Show All Shops"
    const val ADD_FIRST = "Add First Shop"
    const val INACTIVE = "Inactive"
    const val ACTIVE = "Active"
    const val NORMAL_RATE = "Normal"
    const val CURRENT_BALANCE = "Current Balance"
    const val DUE = "Due"
    const val ADVANCE = "Advance"
    const val BILL_LABEL = "Bill: "
    const val PAID_LABEL = "Paid: "
    const val STATEMENT = "Statement"
    const val CANNOT_DELETE = "This shop has pending balance, so it cannot be deleted."
    const val DELETE_TITLE = "Delete Delivery Point"
    const val DELETE_BUTTON = "Delete Point"
    fun deleteMessage(name: String) = "Are you sure you want to delete \"$name\"?"
    fun fromShops(count: Int) = "From $count ${if (count == 1) "shop" else "shops"}"
    fun extraRate(rate: String) = "+₹$rate/kg"

    // Form
    const val ADD_TITLE = "Add New Delivery Point"
    const val EDIT_TITLE = "Edit Delivery Point"
    const val FORM_SUBTITLE = "Enter shop details below to enable billing and WhatsApp statements"
    const val NAME_LABEL = "Point / Shop Name"
    const val NAME_HINT = "Ex: Srinivas Chicken Center"
    const val OWNER_LABEL = "Owner Name"
    const val OWNER_HINT = "Enter owner name"
    const val PHONE_LABEL = "Mobile / WhatsApp"
    const val PHONE_HINT = "9876543210"
    const val PHONE_PREFIX = "+91 "
    const val LOCATION_LABEL = "Shop Location / Area"
    const val LOCATION_HINT = "Enter village name"
    const val EXTRA_RATE_LABEL = "Extra Rate per Kg (₹)"
    const val PER_KG_SUFFIX = "/ kg"
    const val STATUS_LABEL = "Shop Status"
    const val STATUS_ACTIVE_HINT = "Active — shown when taking new orders"
    const val STATUS_INACTIVE_HINT = "Inactive — hidden from new orders"
    const val SAVE_NEW = "Save Delivery Point"
    const val SAVE_EDIT = "Update Point"
    const val ERR_NAME = "Please enter the shop or point name"
    const val ERR_OWNER = "Please enter the owner name"
    const val ERR_PHONE_EMPTY = "Please enter a mobile number"
    const val ERR_PHONE_SHORT = "Mobile number must be 10 digits"
    val EXTRA_RATE_CHIPS = listOf(0, 5, 8, 10)

    // History
    const val OWNER_PREFIX = "Owner: "
    const val NORMAL_RATE_TAG = "Normal Rate"
    fun extraRateTag(rate: String) = "+₹$rate/kg Extra"
    const val OPEN_MAP = "Open Map"
    const val BALANCE_DUE = "Balance Due"
    const val ACCOUNT_CLEAR = "Account Clear"
    const val TOTAL_BILL = "Total Bill"
    const val TOTAL_PAID = "Total Paid"
    const val TOTAL_DELIVERED = "Total Delivered"
    const val SEND_WHATSAPP = "Send on WhatsApp"
    const val TAB_LEDGER = "Full Account"
    const val TAB_ORDERS = "Box Orders"
    const val TAB_PAYMENTS = "Payments"
    const val TYPE_ORDER = "Order"
    const val WEIGHT_PENDING = "Weight pending"
    const val BILL_PREFIX = "Bill: "
    const val PAID_PREFIX = "Paid: +"
    const val DUE_PREFIX = "Due: "
    const val RECEIVED = "✓ Received"
    const val FILTER_BY_DATE = "Filter by date"
    const val NO_PHONE = "Add a phone number to this shop to send WhatsApp messages."
    fun paidVia(mode: String) = "Paid via $mode"
    fun noRecords(name: String) = "No records found for $name."
    fun noOrders(name: String) = "No orders found for $name."
    fun noPayments(name: String) = "No payments recorded yet for $name."

    /** WhatsApp account summary (same text as the web). */
    fun statement(
        name: String, owner: String, totalBill: String, totalPaid: String, due: String,
        orders: Int, boxes: Int, weight: String
    ) = "*Shop Account Summary - $name*\nOwner: $owner\nTotal Bill: $totalBill\nTotal Paid: $totalPaid\n" +
        "----------------------------\n*Balance Due: $due*\n----------------------------\n" +
        "Total Orders: $orders ($boxes Boxes, $weight Kg)\n\nThank you!"

    // CSV export
    const val CSV_FILE = "delivery_points.csv"
    val CSV_HEADER = listOf("S.No", "Point Name", "Location", "Owner Name", "Phone Number", "Extra Rate", "Current Due")
}
