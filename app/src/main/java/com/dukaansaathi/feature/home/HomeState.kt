package com.dukaansaathi.feature.home

import com.dukaansaathi.core.model.Distributor
import com.dukaansaathi.core.model.Order

data class HomeState(
    val shopName: String,
    val distributor: Distributor?,
    val distributors: List<Distributor>,
    val activeOrder: Order?,
    val history: List<Order>,
    val cartProducts: Int = 0,
    val loading: Boolean = false,
    val error: String = "",
)
