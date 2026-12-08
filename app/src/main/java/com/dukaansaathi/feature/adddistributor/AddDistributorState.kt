package com.dukaansaathi.feature.adddistributor

import com.dukaansaathi.core.model.FoundDistributor

data class AddDistributorState(
    val query: String = "",
    val results: List<FoundDistributor> = emptyList(),
    val searching: Boolean = false,
    val searchError: String = "",
    // The distributor whose PIN is being typed, or null.
    val chosen: FoundDistributor? = null,
    val pin: String = "",
    val pinError: String = "",
    val joining: Boolean = false,
)
