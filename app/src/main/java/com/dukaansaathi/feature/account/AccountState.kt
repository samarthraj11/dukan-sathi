package com.dukaansaathi.feature.account

import com.dukaansaathi.core.model.Distributor

data class AccountState(
    val shopName: String,
    val phone: String,
    val distributors: List<Distributor>,
    val address: String = "",
    /** The distributor Home orders from. */
    val selectedId: String = "",
    // The delete account sheet: open, the PIN typed so far, and the server's answer.
    val deleteOpen: Boolean = false,
    val pin: String = "",
    val deleteError: String = "",
    val deleting: Boolean = false,
    // The edit address sheet: open, the text typed so far, saving, and the server's answer.
    val editOpen: Boolean = false,
    val draft: String = "",
    val saving: Boolean = false,
    val editError: String = "",
)
