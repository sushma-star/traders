package com.example.traders.feature.main.constants

import com.example.traders.core.constants.AppStrings
import com.example.traders.core.util.DateUtils
import com.example.traders.core.util.formatWeight

/** Success / error messages shown after saving (same wording as the web). */
object MessageStrings {
    const val ERROR_PREFIX = "Error: "
    const val ORDER_UPDATED = "Order updated successfully!"
    const val ORDER_DELETED = "Order deleted."
    const val PAYMENT_DELETED = "Transaction deleted."

    fun shopSaved(name: String) = "Point \"$name\" saved successfully!"
    fun shopDeleted(name: String) = "Point \"$name\" deleted."
    fun rateSaved(rate: Double, date: String) =
        "Farm Base Rate (${AppStrings.RUPEE}${formatWeight(rate)}${AppStrings.PER_KG}) saved for ${DateUtils.display(date)}!"
    fun rateSavedWithBills(rate: Double, count: Int) =
        "Base Rate ${AppStrings.RUPEE}${formatWeight(rate)} saved & $count weighed bill${if (count > 1) "s" else ""} calculated!"
    fun ordersSaved(shops: Int, boxes: Int, merged: Int) =
        "Saved $shops shop orders ($boxes ${AppStrings.BOXES})" + (if (merged > 0) " • $merged merged" else "") + "!"
    fun billSaved(total: String) = "Bill calculated & saved! Total: $total"
    fun weightSaved(weight: String, shop: String) = "Weight ($weight ${AppStrings.KG}) saved for $shop — awaiting evening rate."
    fun ordersDeleted(count: Int) = "$count orders deleted."
    fun paymentSaved(total: String) = "Payment of $total saved successfully!"
    fun paymentsSaved(count: Int, total: String) = "Saved $count payments (Total $total)!"
}
