package com.dukaansaathi.core.i18n

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * The language of the whole app. It is Compose state, so every screen that reads text through [tr]
 * redraws the moment it changes, and it is saved so the app opens in the same language next time.
 */
object AppLanguage {
    private const val FILE = "dukaan_settings" // apart from the login, which is wiped on log out
    private var context: Context? = null

    var hindi by mutableStateOf(false)
        private set

    fun init(context: Context) {
        this.context = context.applicationContext
        hindi = prefs()?.getBoolean("hindi", false) ?: false
    }

    fun choose(hindi: Boolean) {
        this.hindi = hindi
        prefs()?.edit()?.putBoolean("hindi", hindi)?.apply()
    }

    val locale: Locale get() = if (hindi) Locale("hi", "IN") else Locale.ENGLISH

    private fun prefs() = context?.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}

/** The English text, or the Hindi one when the app is in Hindi. */
fun tr(english: String, hindi: String): String = if (AppLanguage.hindi) hindi else english

/** "Today" or a short date such as "Tue 9 Dec" in the app's language. */
fun dayText(time: Long): String {
    val then = Calendar.getInstance().apply { timeInMillis = time }
    val now = Calendar.getInstance()
    val today = then.get(Calendar.YEAR) == now.get(Calendar.YEAR) && then.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
    return if (today) tr("Today", "आज") else SimpleDateFormat("EEE d MMM", AppLanguage.locale).format(then.time)
}

/** "4:13 PM" in the app's language. */
fun timeText(time: Long): String = SimpleDateFormat("h:mm a", AppLanguage.locale).format(Date(time))

/** "9 Dec, 4:13 PM" in the app's language. */
fun dayAndTimeText(time: Long): String = SimpleDateFormat("d MMM, h:mm a", AppLanguage.locale).format(Date(time))
