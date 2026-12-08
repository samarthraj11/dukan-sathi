package com.dukaansaathi.feature.login

data class PhoneState(val phone: String = "", val busy: Boolean = false, val error: String = "") {
    val ready: Boolean get() = phone.length == 10 && !busy
}
