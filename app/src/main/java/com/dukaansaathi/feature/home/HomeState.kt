package com.dukaansaathi.feature.home

import com.dukaansaathi.core.model.Distributor
import com.dukaansaathi.core.model.Order
import com.dukaansaathi.core.model.OrderLine

data class HomeState(
    val shopName: String,
    val distributor: Distributor?,
    val distributors: List<Distributor>,
    val activeOrder: Order?,
    val history: List<Order>,
    val cartProducts: Int = 0,
    /** The product lines of recent orders, filled in a moment after the list appears. */
    val lines: Map<String, List<OrderLine>> = emptyMap(),
    val loading: Boolean = false,
    val error: String = "",
)
