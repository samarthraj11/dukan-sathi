package com.dukaansaathi.feature.adddistributor

import com.dukaansaathi.core.model.FoundDistributor

data class AddDistributorState(
    val query: String = "",
    val results: List<FoundDistributor> = emptyList(),
    // True from the start: the first thing the page does is load the full list.
    val searching: Boolean = true,
    val searchError: String = "",
    // The distributor whose PIN is being typed, or null.
    val chosen: FoundDistributor? = null,
    val pin: String = "",
    val pinError: String = "",
    val joining: Boolean = false,
)
