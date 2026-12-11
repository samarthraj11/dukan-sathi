package com.dukaansaathi.feature.home

import com.dukaansaathi.core.i18n.tr
import androidx.lifecycle.ViewModel
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class HomeViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<HomeState, HomeState, Nothing> {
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
            loading = loading,
            error = error,
        )
    }

    fun refresh() = intent { load { repository.sync() } }

    fun selectDistributor(id: String) = intent { load { repository.selectDistributor(id) } }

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
