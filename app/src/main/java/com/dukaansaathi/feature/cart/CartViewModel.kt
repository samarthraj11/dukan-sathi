package com.dukaansaathi.feature.cart

import androidx.lifecycle.ViewModel
import com.dukaansaathi.core.model.Qty
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class CartViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<CartState, CartState, CartSideEffect> {
    override val container = orbitContainer<CartState, CartSideEffect>(buildState())

    private fun buildState(error: String = "") =
        CartState(distributor = repository.selectedDistributor(), totals = repository.totals(), error = error)

    fun refresh() = intent { reduce { buildState() } }

    fun setQty(productId: String, qty: Qty) = intent {
        if (state.placing) return@intent
        repository.setQty(productId, qty)
        reduce { buildState() }
    }

    fun clearCart() = intent {
        if (state.placing) return@intent
        repository.clearCart()
        reduce { buildState() }
    }

    fun placeOrder() = intent {
        if (state.placing) return@intent
        reduce { state.copy(placing = true, error = "") }
        try {
            val order = repository.placeOrder()
            if (order != null) postSideEffect(CartSideEffect.OrderPlaced(order.id)) else reduce { buildState() }
        } catch (e: ApiError) {
            reduce { buildState(error = e.message) }
        }
    }
}
