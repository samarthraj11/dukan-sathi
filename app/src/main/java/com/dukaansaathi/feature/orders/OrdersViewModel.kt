package com.dukaansaathi.feature.orders

import androidx.lifecycle.ViewModel
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class OrdersViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<OrdersState, OrdersState, Nothing> {
    override val container = orbitContainer<OrdersState, Nothing>(OrdersState(repository.distributors(), repository.orders()))

    fun refresh() = intent {
        reduce { state.copy(distributors = repository.distributors(), orders = repository.orders(), error = "", refreshing = true) }
        try {
            repository.sync()
            reduce { state.copy(distributors = repository.distributors(), orders = repository.orders(), refreshing = false) }
        } catch (e: ApiError) {
            reduce { state.copy(error = e.message, refreshing = false) }
        }
    }
    fun setFilter(filter: String) = intent { reduce { state.copy(filter = filter) } }

    /** Tapping the chosen status again takes it off. */
    fun toggleStatus(status: StatusFilter) = intent {
        reduce { state.copy(status = if (state.status == status) StatusFilter.Any else status) }
    }

    fun showAll() = intent { reduce { state.copy(filter = ALL_DISTRIBUTORS, status = StatusFilter.Any) } }

    fun toggleSearch() = intent { reduce { state.copy(searching = !state.searching, query = "") } }

    fun setQuery(query: String) = intent { reduce { state.copy(query = query) } }
}
