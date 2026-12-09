package com.dukaansaathi.feature.orderdetail

import androidx.lifecycle.ViewModel
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class OrderDetailViewModel(private val orderId: String, private val repository: DukaanRepository) :
    ViewModel(), OrbitContainerHost<OrderDetailState, OrderDetailState, Nothing> {
    override val container = orbitContainer<OrderDetailState, Nothing>(
        repository.order(orderId).let { order ->
            OrderDetailState(order, order?.let { o -> repository.distributors().firstOrNull { it.id == o.distributorId } })
        },
    )

    fun load() = intent {
        reduce { state.copy(loading = true, error = "") }
        try {
            val detail = repository.orderDetail(orderId)
            reduce { state.copy(detail = detail, order = detail.order, loading = false) }
        } catch (e: ApiError) {
            reduce { state.copy(loading = false, error = e.message) }
        }
    }
}
