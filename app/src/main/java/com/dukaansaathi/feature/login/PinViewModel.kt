package com.dukaansaathi.feature.login

import com.dukaansaathi.core.i18n.tr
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
    private val address: String,
    private val repository: DukaanRepository,
) : ViewModel(), OrbitContainerHost<PinState, PinState, PinSideEffect> {
    override val container = orbitContainer<PinState, PinSideEffect>(PinState(phone, returning))

    fun setPin(pin: String) = intent {
        if (state.busy) return@intent
        reduce { state.copy(pin = pin, error = "") }
    }

    /** Back from the "confirm" step to choosing the PIN again. */
    fun backToFirst() = intent { reduce { state.copy(confirming = false, first = "", pin = "", error = "") } }

    fun submit() = intent {
        if (state.busy || state.pin.length < PIN_LENGTH) return@intent
        if (!state.returning && !state.confirming) {
            reduce { state.copy(confirming = true, first = state.pin, pin = "", error = "") }
            return@intent
        }
        if (!state.returning && state.pin != state.first) {
            reduce { state.copy(confirming = false, first = "", pin = "", error = tr("The two PINs were different. Choose your PIN again.", "दोनों पिन अलग थे। अपना पिन फिर से चुनें।")) }
            return@intent
        }
        reduce { state.copy(busy = true, error = "") }
        try {
            repository.signIn(phone, state.pin, state.returning, name, address)
            postSideEffect(PinSideEffect.SignedIn)
        } catch (e: ApiError) {
            val message = if (e.code == "wrong_pin") tr("Wrong PIN. Try again.", "गलत पिन। फिर कोशिश करें।") else e.message
            reduce { state.copy(busy = false, pin = "", error = message) }
        }
    }
}
