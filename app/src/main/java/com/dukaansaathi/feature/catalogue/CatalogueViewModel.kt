package com.dukaansaathi.feature.catalogue

import androidx.lifecycle.ViewModel
import com.dukaansaathi.core.model.Qty
import com.dukaansaathi.core.model.Taste
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.syntax.Syntax
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class CatalogueViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<CatalogueState, CatalogueState, Nothing> {
    override val container = orbitContainer<CatalogueState, Nothing>(buildState(CatalogueState(repository.selectedDistributor(), repository.distributors(), totals = repository.totals(), loading = repository.selectedDistributor() == null)))

    private fun buildState(base: CatalogueState): CatalogueState {
        val all = repository.products()
        val items = all
            .filter {
                when (base.filter) {
                    CatalogueFilter.All -> true
                    CatalogueFilter.Sweet -> it.taste == Taste.Sweet
                    CatalogueFilter.Salty -> it.taste == Taste.Salty
                }
            }
            .filter { it.name.contains(base.query.trim(), ignoreCase = true) }
        return base.copy(
            distributor = repository.selectedDistributor(),
            distributors = repository.distributors(),
            items = items,
            quantities = all.associate { it.id to repository.qty(it.id) },
            totals = repository.totals(),
        )
    }

    fun refresh() = intent { load { repository.sync() } }
    fun setQuery(query: String) = intent { reduce { buildState(state.copy(query = query)) } }
    fun setFilter(filter: CatalogueFilter) = intent { reduce { buildState(state.copy(filter = filter)) } }

    fun setQty(productId: String, qty: Qty) = intent {
        repository.setQty(productId, qty)
        reduce { buildState(state) }
    }

    fun selectDistributor(id: String) = intent { load { repository.selectDistributor(id) } }

    private suspend fun Syntax<CatalogueState, Nothing>.load(fetch: suspend () -> Unit) {
        reduce { buildState(state.copy(loading = true, error = "")) }
        try {
            fetch()
            reduce { buildState(state.copy(loading = false)) }
        } catch (e: ApiError) {
            reduce { buildState(state.copy(loading = false, error = e.message)) }
        }
    }
}
