package com.dukaansaathi.feature.account

import com.dukaansaathi.core.model.Distributor

data class AccountState(
    val shopName: String,
    val phone: String,
    val distributors: List<Distributor>,
    val address: String = "",
    // The delete account sheet: open, the PIN typed so far, and the server's answer.
    val deleteOpen: Boolean = false,
    val pin: String = "",
    val deleteError: String = "",
    val deleting: Boolean = false,
)
