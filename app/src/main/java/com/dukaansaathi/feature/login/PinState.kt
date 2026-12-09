package com.dukaansaathi.feature.login

data class PinState(
    val phone: String,
    val returning: Boolean,
    val pin: String = "",
    val error: String = "",
    val busy: Boolean = false,
    // A new shop types its PIN twice: [confirming] is the second time, and [first] what it typed the first.
    val confirming: Boolean = false,
    val first: String = "",
)
