package com.dukaansaathi.feature.orders

import com.dukaansaathi.core.model.*
import java.util.Calendar

const val ALL_DISTRIBUTORS = "all"

data class OrdersState(
    val distributors: List<Distributor>,
    val orders: List<Order>,
    val filter: String = ALL_DISTRIBUTORS,
    val error: String = "",
) {
    val active: List<Distributor> get() = distributors.filter { it.status == DistributorStatus.Active }
    private val thisMonth: List<Order>
        get() {
            val start = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            return orders.filter { it.placedAt >= start && !it.status.isDropped }
        }
    val monthTotal: Int get() = thisMonth.sumOf { it.amount }
    val perDistributor: List<Pair<Distributor, Int>>
        get() = active.map { d -> d to thisMonth.filter { it.distributorId == d.id }.sumOf { it.amount } }.filter { it.second > 0 }
    val shown: List<Order> get() = orders.filter { filter == ALL_DISTRIBUTORS || it.distributorId == filter }
}
