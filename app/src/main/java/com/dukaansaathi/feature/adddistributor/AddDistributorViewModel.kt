package com.dukaansaathi.feature.adddistributor

import androidx.lifecycle.ViewModel
import com.dukaansaathi.core.designsystem.PIN_LENGTH
import com.dukaansaathi.core.model.FoundDistributor
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import kotlinx.coroutines.delay
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

private const val MIN_SEARCH = 2
private const val TYPING_PAUSE_MS = 350L

class AddDistributorViewModel(private val repository: DukaanRepository) :
    ViewModel(), OrbitContainerHost<AddDistributorState, AddDistributorState, AddDistributorSideEffect> {
    override val container = orbitContainer<AddDistributorState, AddDistributorSideEffect>(AddDistributorState())

    fun setQuery(query: String) = intent {
        val enough = query.trim().length >= MIN_SEARCH
        reduce { state.copy(query = query, searching = enough, searchError = "", results = if (enough) state.results else emptyList()) }
        if (!enough) return@intent
        delay(TYPING_PAUSE_MS)
        if (state.query != query) return@intent // still typing
        search(query)
    }

    fun retry() = intent { search(state.query) }

    private suspend fun org.orbitmvi.orbit.syntax.Syntax<AddDistributorState, AddDistributorSideEffect>.search(query: String) {
        reduce { state.copy(searching = true, searchError = "") }
        try {
            val found = repository.searchDistributors(query.trim())
            if (state.query == query) reduce { state.copy(results = found, searching = false) }
        } catch (e: ApiError) {
            if (state.query == query) reduce { state.copy(results = emptyList(), searching = false, searchError = e.message) }
        }
    }

    fun choose(distributor: FoundDistributor) = intent { reduce { state.copy(chosen = distributor, pin = "", pinError = "") } }

    fun dismiss() = intent { reduce { state.copy(chosen = null, pin = "", pinError = "") } }

    fun onKey(key: String) = intent {
        if (state.joining) return@intent
        val pin = if (key == "del") state.pin.dropLast(1) else if (state.pin.length < PIN_LENGTH) state.pin + key else state.pin
        reduce { state.copy(pin = pin, pinError = "") }
    }

    fun join() = intent {
        val chosen = state.chosen ?: return@intent
        if (state.joining || state.pin.length < PIN_LENGTH) return@intent
        reduce { state.copy(joining = true, pinError = "") }
        try {
            repository.joinDistributor(chosen.id, state.pin)
            postSideEffect(AddDistributorSideEffect.Added)
        } catch (e: ApiError) {
            reduce { state.copy(joining = false, pin = "", pinError = e.message) }
        }
    }
}
