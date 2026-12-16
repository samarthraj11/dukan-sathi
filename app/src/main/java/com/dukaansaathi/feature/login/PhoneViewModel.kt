package com.dukaansaathi.feature.login

import androidx.lifecycle.ViewModel
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class PhoneViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<PhoneState, PhoneState, PhoneSideEffect> {
    override val container = orbitContainer<PhoneState, PhoneSideEffect>(PhoneState())

    fun setPhone(phone: String) = intent {
        // A changed number has to be checked again.
        reduce { state.copy(phone = phone, isNew = state.isNew && phone == state.phone, error = "") }
    }

    fun setName(name: String) = intent { reduce { state.copy(name = name) } }

    fun setAddress(address: String) = intent { reduce { state.copy(address = address) } }

    /** A number with a PIN goes straight on. A new one is first offered the optional name and address. */
    fun continueToPin() = intent {
        if (!state.ready) return@intent
        if (state.isNew) {
            postSideEffect(PhoneSideEffect.OpenPin(state.phone, returning = false, name = state.name.trim(), address = state.address.trim()))
        } else {
            check()
        }
    }

    /** A number picked from the phone's own list needs no Continue tap: it is checked straight away. */
    fun pickPhone(phone: String) = intent {
        reduce { state.copy(phone = phone, isNew = false, error = "") }
        check()
    }

    private suspend fun org.orbitmvi.orbit.syntax.Syntax<PhoneState, PhoneSideEffect>.check() {
        val phone = state.phone
        if (!state.ready) return
        reduce { state.copy(busy = true, error = "") }
        try {
            val returning = repository.isRegistered(phone)
            reduce { state.copy(busy = false, isNew = !returning) }
            if (returning) postSideEffect(PhoneSideEffect.OpenPin(phone, returning = true, name = ""))
        } catch (e: ApiError) {
            reduce { state.copy(busy = false, error = e.message) }
        }
    }
}
