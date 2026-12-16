package com.dukaansaathi.feature.login

/** [isNew] is set once the server says the number has no PIN yet; the name and address fields then appear. */
data class PhoneState(
    val phone: String = "",
    val name: String = "",
    val address: String = "",
    val isNew: Boolean = false,
    val busy: Boolean = false,
    val error: String = "",
) {
    val ready: Boolean get() = phone.length == 10 && !busy
}
