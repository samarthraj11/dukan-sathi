package com.dukaansaathi.feature.home

import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.model.Art
import androidx.lifecycle.ViewModel
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class HomeViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<HomeState, HomeState, Nothing> {
    // Declared before the container: its first state is built from this.
    private val artCache = mutableMapOf<String, List<Art>>()

    override val container = orbitContainer<HomeState, Nothing>(buildState(loading = repository.selectedDistributor() == null))

    private fun buildState(loading: Boolean = false, error: String = ""): HomeState {
        val distributor = repository.selectedDistributor()
        val history = repository.orders().filter { it.distributorId == distributor?.id }
        return HomeState(
            shopName = repository.shopName().ifEmpty { tr("My shop", "मेरी दुकान") },
            distributor = distributor,
            distributors = repository.distributors(),
            activeOrder = history.firstOrNull { it.status.isOpen },
            history = history,
            cartProducts = repository.totals().lines.size,
            arts = artCache.toMap(),
            loading = loading,
            error = error,
        )
    }

    fun refresh() = intent {
        load { repository.sync() }
        loadArts()
    }

    fun selectDistributor(id: String) = intent { load { repository.selectDistributor(id) } }

    /** The little pack pictures on recent orders. A failure only leaves them out. */
    private suspend fun org.orbitmvi.orbit.syntax.Syntax<HomeState, Nothing>.loadArts() {
        val missing = state.history.take(6).filter { it.id !in artCache }
        if (missing.isEmpty()) return
        for (order in missing) {
            try {
                artCache[order.id] = repository.orderDetail(order.id).lines.map { it.art }.distinct()
            } catch (e: ApiError) {
                break
            }
        }
        reduce { state.copy(arts = artCache.toMap()) }
    }

    private suspend fun org.orbitmvi.orbit.syntax.Syntax<HomeState, Nothing>.load(fetch: suspend () -> Unit) {
        reduce { buildState(loading = true) }
        try {
            fetch()
            reduce { buildState() }
        } catch (e: ApiError) {
            reduce { buildState(error = e.message) }
        }
    }
}
