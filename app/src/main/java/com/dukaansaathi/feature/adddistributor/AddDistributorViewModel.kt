package com.dukaansaathi.feature.adddistributor

import androidx.lifecycle.ViewModel
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class AddDistributorViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<AddDistributorState, AddDistributorState, Nothing> {
    override val container = orbitContainer<AddDistributorState, Nothing>(AddDistributorState())

    fun setNumber(number: String) = intent { reduce { state.copy(number = number, sent = false, error = "") } }

    fun send() = intent {
        if (!state.canSend) return@intent
        reduce { state.copy(busy = true, error = "") }
        try {
            repository.requestDistributor(state.number)
            reduce { state.copy(busy = false, sent = true) }
        } catch (e: ApiError) {
            reduce { state.copy(busy = false, error = e.message) }
        }
    }
}
