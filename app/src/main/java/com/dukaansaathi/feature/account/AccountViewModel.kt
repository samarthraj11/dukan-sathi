package com.dukaansaathi.feature.account

import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.core.designsystem.PIN_LENGTH
import androidx.lifecycle.ViewModel
import com.dukaansaathi.core.model.DistributorStatus
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class AccountViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<AccountState, AccountState, AccountSideEffect> {
    override val container = orbitContainer<AccountState, AccountSideEffect>(
        AccountState(repository.shopName().ifEmpty { tr("My shop", "मेरी दुकान") }, repository.phone(), active(), repository.address(), repository.selectedDistributor()?.id.orEmpty()),
    )

    private fun active() = repository.distributors().filter { it.status == DistributorStatus.Active }

    /** Picks up a distributor added since this screen was first opened. */
    fun refresh() = intent {
        reduce { state.copy(distributors = active(), selectedId = repository.selectedDistributor()?.id.orEmpty()) }
    }

    fun select(id: String) = intent {
        reduce { state.copy(selectedId = id) }
        try {
            repository.selectDistributor(id)
        } catch (e: ApiError) {
            // The choice is kept on the phone; Home loads its catalogue when it can.
        }
    }

    fun openDelete() = intent { reduce { state.copy(deleteOpen = true, pin = "", deleteError = "") } }

    fun closeDelete() = intent { if (!state.deleting) reduce { state.copy(deleteOpen = false, pin = "", deleteError = "") } }

    fun setPin(pin: String) = intent {
        if (state.deleting) return@intent
        reduce { state.copy(pin = pin, deleteError = "") }
    }

    fun confirmDelete() = intent {
        if (state.deleting || state.pin.length < PIN_LENGTH) return@intent
        reduce { state.copy(deleting = true, deleteError = "") }
        try {
            repository.deleteAccount(state.pin)
            postSideEffect(AccountSideEffect.LoggedOut)
        } catch (e: ApiError) {
            val message = if (e.code == "wrong_pin") tr("Wrong PIN. Try again.", "गलत पिन। फिर कोशिश करें।") else e.message
            reduce { state.copy(deleting = false, pin = "", deleteError = message) }
        }
    }

    fun openEditAddress() = intent { reduce { state.copy(editOpen = true, draft = state.address, editError = "") } }

    fun closeEditAddress() = intent { if (!state.saving) reduce { state.copy(editOpen = false, editError = "") } }

    fun setDraft(text: String) = intent { reduce { state.copy(draft = text, editError = "") } }

    fun saveAddress() = intent {
        if (state.saving) return@intent
        reduce { state.copy(saving = true, editError = "") }
        try {
            repository.updateAddress(state.draft)
            reduce { state.copy(saving = false, editOpen = false, address = repository.address()) }
        } catch (e: ApiError) {
            reduce { state.copy(saving = false, editError = e.message) }
        }
    }

    fun logOut() = intent {
        repository.signOut()
        postSideEffect(AccountSideEffect.LoggedOut)
    }
}
