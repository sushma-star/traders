package com.example.traders.core.network

/** All Supabase REST endpoints and query values used by the app. */
object ApiEndpoints {
    const val DELIVERY_POINTS = "rest/v1/delivery_points"
    const val TRANSACTIONS = "rest/v1/transactions"
    const val ORDERS = "rest/v1/orders"
    const val DAILY_RATES = "rest/v1/daily_rates"

    const val SELECT_ALL = "*"
    const val ORDER_POINTS = "created_at.asc,name.asc"
    const val ORDER_LATEST_FIRST = "created_at.desc"

    const val CONFLICT_RATE_DATE = "rate_date"
    const val CONFLICT_ID = "id"

    const val HEADER_RETURN = "Prefer: return=representation"
    const val HEADER_UPSERT = "Prefer: resolution=merge-duplicates,return=representation"

    /** PostgREST filter helpers. */
    fun eq(value: String) = "eq.$value"
    fun inList(values: List<String>) = "in.(${values.joinToString(",")})"
    fun idOrName(id: String, name: String) =
        "(id.eq.$id,name.eq.\"${name.replace("\"", "\\\"")}\")"
}
