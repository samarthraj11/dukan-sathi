package com.dukaansaathi.data.local

import android.content.Context

/** Remembers which number is signed in, so the app opens straight to Home next time. */
class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("dukaan_session", Context.MODE_PRIVATE)

    var phone: String
        get() = prefs.getString(KEY_PHONE, "").orEmpty()
        set(value) { prefs.edit().putString(KEY_PHONE, value).apply() }

    private companion object {
        const val KEY_PHONE = "phone"
    }
}
