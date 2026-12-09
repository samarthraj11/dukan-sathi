package com.dukaansaathi.feature.resetpin

import androidx.lifecycle.ViewModel
import com.dukaansaathi.core.designsystem.PIN_LENGTH
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

/** Forgot PIN: type the code the distributor read out, then choose a new PIN. */
class ResetPinViewModel(phone: String, private val repository: DukaanRepository) :
    ViewModel(), OrbitContainerHost<ResetPinState, ResetPinState, ResetPinSideEffect> {
    override val container = orbitContainer<ResetPinState, ResetPinSideEffect>(ResetPinState(phone))

    fun setCode(code: String) = intent { reduce { state.copy(code = code, error = "") } }

    fun setPin(pin: String) = intent { if (!state.busy) reduce { state.copy(pin = pin, error = "") } }

    fun next() = intent {
        if (state.code.length == RESET_CODE_LENGTH) reduce { state.copy(step = ResetStep.NewPin, pin = "", error = "") }
    }

    fun backToCode() = intent { reduce { state.copy(step = ResetStep.Code, pin = "", error = "") } }

    fun submit() = intent {
        if (state.busy || state.pin.length < PIN_LENGTH) return@intent
        reduce { state.copy(busy = true, error = "") }
        try {
            repository.resetPin(state.phone, state.code, state.pin)
            postSideEffect(ResetPinSideEffect.SignedIn)
        } catch (e: ApiError) {
            // A wrong code is fixed on the first step; anything else (no internet) can be retried here.
            if (e.code == "wrong_reset_code") reduce { state.copy(busy = false, step = ResetStep.Code, code = "", pin = "", error = e.message) }
            else reduce { state.copy(busy = false, pin = "", error = e.message) }
        }
    }
}
