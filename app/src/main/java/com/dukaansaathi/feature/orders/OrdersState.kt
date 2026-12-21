package com.dukaansaathi.feature.orders

import com.dukaansaathi.core.model.*
import java.util.Calendar

const val ALL_DISTRIBUTORS = "all"

enum class StatusFilter(val statuses: List<OrderStatus>) {
    Any(OrderStatus.entries),
    Pending(listOf(OrderStatus.Placed, OrderStatus.Confirmed, OrderStatus.Packed)),
    OnTheWay(listOf(OrderStatus.OnTheWay)),
    Delivered(listOf(OrderStatus.Delivered)),
}

data class OrdersState(
    val distributors: List<Distributor>,
    val orders: List<Order>,
    val filter: String = ALL_DISTRIBUTORS,
    val status: StatusFilter = StatusFilter.Any,
    val searching: Boolean = false,
    val query: String = "",
    val error: String = "",
    val refreshing: Boolean = false,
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
    val monthOrders: Int get() = thisMonth.size
    val monthPcs: Int get() = thisMonth.sumOf { it.pcs }
    val perDistributor: List<Pair<Distributor, Int>>
        get() = active.map { d -> d to thisMonth.filter { it.distributorId == d.id }.sumOf { it.pcs } }.filter { it.second > 0 }
    /** Narrowed by distributor, by status, and by the order number or distributor name typed into search. */
    val shown: List<Order>
        get() = orders.filter { o ->
            (filter == ALL_DISTRIBUTORS || o.distributorId == filter) &&
                o.status in status.statuses &&
                (query.isBlank() || o.number.contains(query.trim(), ignoreCase = true) ||
                    distributors.any { it.id == o.distributorId && it.name.contains(query.trim(), ignoreCase = true) })
        }
}
