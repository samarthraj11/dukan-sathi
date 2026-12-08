package com.dukaansaathi.feature.login

import androidx.lifecycle.ViewModel
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class PhoneViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<PhoneState, PhoneState, PhoneSideEffect> {
    override val container = orbitContainer<PhoneState, PhoneSideEffect>(PhoneState())

    fun setPhone(phone: String) = intent { reduce { state.copy(phone = phone, error = "") } }

    /** Asks the server whether this number already has a PIN. */
    fun continueToPin() = intent {
        if (!state.ready) return@intent
        val phone = state.phone
        reduce { state.copy(busy = true, error = "") }
        try {
            val returning = repository.isRegistered(phone)
            reduce { state.copy(busy = false) }
            postSideEffect(PhoneSideEffect.OpenPin(phone, returning))
        } catch (e: ApiError) {
            reduce { state.copy(busy = false, error = e.message) }
        }
    }
}
