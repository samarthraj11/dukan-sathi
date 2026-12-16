package com.dukaansaathi.feature.home

import com.dukaansaathi.core.model.Art
import com.dukaansaathi.core.model.Distributor
import com.dukaansaathi.core.model.Order

data class HomeState(
    val shopName: String,
    val distributor: Distributor?,
    val distributors: List<Distributor>,
    val activeOrder: Order?,
    val history: List<Order>,
    val cartProducts: Int = 0,
    /** The pack pictures of recent orders, filled in a moment after the list appears. */
    val arts: Map<String, List<Art>> = emptyMap(),
    val loading: Boolean = false,
    val error: String = "",
)
