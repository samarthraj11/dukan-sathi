package com.dukaansaathi.data.local

import android.content.Context

/** What is remembered on this phone, so the app opens straight to Home next time. */
class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("dukaan_session", Context.MODE_PRIVATE)

    var token: String by Pref("token")
    var phone: String by Pref("phone")
    var shopName: String by Pref("shopName")
    var address: String by Pref("address")
    var distributorId: String by Pref("distributorId")

    // Kept apart from the login so signing out (or an expired login) still leaves the shop recognisable.
    private val remembered = context.getSharedPreferences("dukaan_remembered", Context.MODE_PRIVATE)

    var lastPhone: String
        get() = remembered.getString("phone", "").orEmpty()
        set(value) = remembered.edit().putString("phone", value).apply()
    var lastShopName: String
        get() = remembered.getString("shopName", "").orEmpty()
        set(value) = remembered.edit().putString("shopName", value).apply()

    fun forgetLastShop() = remembered.edit().clear().apply()

    fun clear() = prefs.edit().clear().apply()

    private inner class Pref(private val key: String) {
        operator fun getValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>): String =
            prefs.getString(key, "").orEmpty()

        operator fun setValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>, value: String) =
            prefs.edit().putString(key, value).apply()
    }
}
