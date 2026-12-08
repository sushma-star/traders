package com.example.traders.core.session

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

/**
 * Shop numbers and Active/Inactive status kept on the phone, used when the
 * delivery_points table has no shop_number / is_active columns
 * (the web portal keeps the same data in browser storage).
 */
class ShopLocalStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun numbers(): MutableMap<String, Int> = readMap(KEY_NUMBERS) { obj, key -> obj.getInt(key) }

    fun saveNumbers(map: Map<String, Int>) = writeMap(KEY_NUMBERS, map)

    fun activeMap(): MutableMap<String, Boolean> = readMap(KEY_ACTIVE) { obj, key -> obj.getBoolean(key) }

    fun setActive(shopName: String, active: Boolean) {
        val map = activeMap()
        map[shopName] = active
        writeMap(KEY_ACTIVE, map)
    }

    private fun <T> readMap(key: String, read: (JSONObject, String) -> T): MutableMap<String, T> {
        val json = runCatching { JSONObject(prefs.getString(key, null) ?: "{}") }.getOrElse { JSONObject() }
        val result = mutableMapOf<String, T>()
        json.keys().forEach { k -> runCatching { result[k] = read(json, k) } }
        return result
    }

    private fun writeMap(key: String, map: Map<String, Any>) {
        prefs.edit().putString(key, JSONObject(map).toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "pv_shop_store"
        const val KEY_NUMBERS = "pv_shop_number_map"
        const val KEY_ACTIVE = "pv_shop_active_map"
    }
}
