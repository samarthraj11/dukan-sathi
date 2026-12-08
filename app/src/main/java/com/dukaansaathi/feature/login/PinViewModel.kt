package com.dukaansaathi.feature.login

import androidx.lifecycle.ViewModel
import com.dukaansaathi.core.designsystem.PIN_LENGTH
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class PinViewModel(
    private val phone: String,
    returning: Boolean,
    private val name: String,
    private val repository: DukaanRepository,
) : ViewModel(), OrbitContainerHost<PinState, PinState, PinSideEffect> {
    override val container = orbitContainer<PinState, PinSideEffect>(PinState(phone, returning))

    fun onKey(key: String) = intent {
        if (state.busy) return@intent
        val pin = if (key == "del") state.pin.dropLast(1) else if (state.pin.length < PIN_LENGTH) state.pin + key else state.pin
        reduce { state.copy(pin = pin, error = "") }
    }

    fun submit() = intent {
        if (state.busy || state.pin.length < PIN_LENGTH) return@intent
        reduce { state.copy(busy = true, error = "") }
        try {
            repository.signIn(phone, state.pin, state.returning, name)
            postSideEffect(PinSideEffect.SignedIn)
        } catch (e: ApiError) {
            val message = if (e.code == "wrong_pin") "Wrong PIN. Try again." else e.message
            reduce { state.copy(busy = false, pin = "", error = message) }
        }
    }
}
