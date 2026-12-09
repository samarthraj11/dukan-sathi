package com.dukaansaathi.feature.account

import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.core.designsystem.PIN_LENGTH
import androidx.lifecycle.ViewModel
import com.dukaansaathi.core.model.DistributorStatus
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class AccountViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<AccountState, AccountState, AccountSideEffect> {
    override val container = orbitContainer<AccountState, AccountSideEffect>(
        AccountState(repository.shopName().ifEmpty { "My shop" }, repository.phone(), repository.distributors().filter { it.status == DistributorStatus.Active }),
    )

    fun openDelete() = intent { reduce { state.copy(deleteOpen = true, pin = "", deleteError = "") } }

    fun closeDelete() = intent { if (!state.deleting) reduce { state.copy(deleteOpen = false, pin = "", deleteError = "") } }

    fun onKey(key: String) = intent {
        if (state.deleting) return@intent
        val pin = if (key == "del") state.pin.dropLast(1) else if (state.pin.length < PIN_LENGTH) state.pin + key else state.pin
        reduce { state.copy(pin = pin, deleteError = "") }
    }

    fun confirmDelete() = intent {
        if (state.deleting || state.pin.length < PIN_LENGTH) return@intent
        reduce { state.copy(deleting = true, deleteError = "") }
        try {
            repository.deleteAccount(state.pin)
            postSideEffect(AccountSideEffect.LoggedOut)
        } catch (e: ApiError) {
            val message = if (e.code == "wrong_pin") "Wrong PIN. Try again." else e.message
            reduce { state.copy(deleting = false, pin = "", deleteError = message) }
        }
    }

    fun logOut() = intent {
        repository.signOut()
        postSideEffect(AccountSideEffect.LoggedOut)
    }
}
