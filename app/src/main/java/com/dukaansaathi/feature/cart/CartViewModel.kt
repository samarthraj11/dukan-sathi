package com.dukaansaathi.feature.cart

import androidx.lifecycle.ViewModel
import com.dukaansaathi.core.model.Qty
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.syntax.Syntax
import org.orbitmvi.orbit.viewmodel.orbitContainer

class CartViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<CartState, CartState, CartSideEffect> {
    override val container = orbitContainer<CartState, CartSideEffect>(buildState())

    private fun buildState(error: String = "") =
        CartState(
            distributor = repository.selectedDistributor(),
            totals = repository.totals(),
            error = error,
            distributors = repository.distributors(),
        )

    fun refresh() = intent { reduce { buildState() } }

    fun selectDistributor(id: String) = intent { switch { repository.selectDistributor(id) } }

    fun retrySwitch() = intent { switch { repository.sync() } }

    private suspend fun Syntax<CartState, CartSideEffect>.switch(fetch: suspend () -> Unit) {
        if (state.placing || state.switching) return
        reduce { state.copy(switching = true, switchError = "") }
        try {
            fetch()
            reduce { buildState() }
        } catch (e: ApiError) {
            reduce { buildState().copy(switchError = e.message) }
        }
    }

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
        if (state.placing || state.switching) return@intent
        reduce { state.copy(placing = true, error = "") }
        try {
            val order = repository.placeOrder()
            if (order != null) postSideEffect(CartSideEffect.OrderPlaced(order.id)) else reduce { buildState() }
        } catch (e: ApiError) {
            reduce { buildState(error = e.message) }
        }
    }
}
