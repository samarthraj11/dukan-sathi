package com.dukaansaathi.feature.orderdetail

import com.dukaansaathi.core.model.Distributor
import com.dukaansaathi.core.model.Order
import com.dukaansaathi.core.model.OrderDetail

/** [order] is known at once from the list; [detail] (items and steps) follows from the server. */
data class OrderDetailState(
    val order: Order?,
    val distributor: Distributor?,
    val detail: OrderDetail? = null,
    val loading: Boolean = true,
    val error: String = "",
)
