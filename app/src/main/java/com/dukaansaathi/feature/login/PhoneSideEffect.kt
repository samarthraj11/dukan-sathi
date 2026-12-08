package com.dukaansaathi.feature.login

sealed interface PhoneSideEffect {
    data class OpenPin(val phone: String, val returning: Boolean, val name: String) : PhoneSideEffect
}
