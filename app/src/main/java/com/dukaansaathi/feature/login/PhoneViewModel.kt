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

    fun setName(name: String) = intent { reduce { state.copy(name = name.take(MAX_NAME_LENGTH)) } }

    /** A number with a PIN goes straight on. A new one is first offered the optional name. */
    fun continueToPin() = intent {
        if (!state.ready) return@intent
        val phone = state.phone
        if (state.isNew) {
            postSideEffect(PhoneSideEffect.OpenPin(phone, returning = false, name = state.name.trim()))
            return@intent
        }
        reduce { state.copy(busy = true, error = "") }
        try {
            val returning = repository.isRegistered(phone)
            reduce { state.copy(busy = false, isNew = !returning) }
            if (returning) postSideEffect(PhoneSideEffect.OpenPin(phone, returning = true, name = ""))
        } catch (e: ApiError) {
            reduce { state.copy(busy = false, error = e.message) }
        }
    }

    private companion object {
        const val MAX_NAME_LENGTH = 80 // the server's limit
    }
}
