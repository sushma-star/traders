package com.example.traders.core.constants

/** Strings shared by more than one screen. Define each text only once. */
object AppStrings {
    const val APP_NAME = "PoliNaidu Traders"
    const val APP_TAGLINE = "Daily Shop & Bill Book"
    const val APP_LOGO_EMOJI = "🐔"

    const val RUPEE = "₹"
    const val PER_KG = "/kg"
    const val KG = "kg"
    const val PLUS = "+"
    const val HASH = "#"
    const val PERCENT = "%"
    const val DOT_SEPARATOR = " • "
    const val EMPTY_VALUE = "-"
    const val ZERO = "0"
    const val NINE_PLUS = "9+"
    const val DASH = "—"

    const val BOX = "Box"
    const val BOXES = "Boxes"
    const val SHOP = "shop"
    const val SHOPS = "shops"
    const val ORDER = "order"
    const val ORDERS = "orders"

    const val SAVE = "Save"
    const val CANCEL = "Cancel"
    const val CLOSE = "Close"
    const val DELETE = "Delete"
    const val EDIT = "Edit"
    const val CLEAR = "Clear"
    const val TRY_AGAIN = "Try Again"
    const val SEARCH = "Search"
    const val SEARCH_SHOP = "Search shop name..."
    const val SELECT_DATE = "Select date"
    const val ALL = "All"
    const val OK = "OK"
    const val NO_OWNER = "No owner"
    const val NOT_AVAILABLE = "N/A"
    const val NO_MATCHES = "No matches found"
    const val EXCEL = "Excel"
    const val ADD_PAYMENT = "Add Payment"
    const val TAKE_ORDER = "Take Order"
    const val ADD_SHOP = "Add Shop"
    const val HISTORY = "History"
    const val WHATSAPP = "WhatsApp"
    const val CALL = "Call"
    const val MAP = "Map"
    const val CLEAR_FILTERS = "Clear Filters"
    const val FULL = "Full"
    const val DATE = "Date"
    const val SHOP_NAME = "Shop Name"
    const val PAID = "Paid"
    const val BILLED = "Billed"
    const val PENDING = "Pending"
    const val BALANCE = "Balance"

    const val GENERIC_ERROR = "Something went wrong"
    const val NO_APP_FOUND = "No app found to open this"
    const val LOAD_ERROR_PREFIX = "Error connecting to Supabase: "

    fun boxesLabel(count: Int) = if (count == 1) BOX else BOXES
    fun shopsLabel(count: Int) = if (count == 1) SHOP else SHOPS
    fun ordersLabel(count: Int) = if (count == 1) ORDER else ORDERS
}
