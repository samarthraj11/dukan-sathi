package com.dukaansaathi.feature.home

import com.dukaansaathi.core.model.Distributor
import com.dukaansaathi.core.model.Order
import com.dukaansaathi.core.model.Totals

data class HomeState(
    val shopName: String,
    val distributor: Distributor?,
    val distributors: List<Distributor>,
    val activeOrder: Order?,
    val lastOrder: Totals,
    val history: List<Order>,
    val loading: Boolean = false,
    val error: String = "",
)
