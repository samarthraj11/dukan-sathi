package com.dukaansaathi.feature.login

import androidx.lifecycle.ViewModel
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class PhoneViewModel(private val repository: DukaanRepository) : ViewModel(), OrbitContainerHost<PhoneState, PhoneState, PhoneSideEffect> {
    override val container = orbitContainer<PhoneState, PhoneSideEffect>(
        PhoneState(rememberedPhone = repository.rememberedPhone(), rememberedShop = repository.rememberedShopName()),
    )

    fun setPhone(phone: String) = intent {
        // A changed number has to be checked again.
        reduce { state.copy(phone = phone, isNew = false, confirming = false, error = "") }
    }

    /** "No, change number": back to the number box with the digits still there to fix. */
    fun changeNumber() = intent { reduce { state.copy(confirming = false, isNew = false) } }

    /** "Yes, create new shop": the number is confirmed, so the name and address boxes open. */
    fun confirmNew() = intent { reduce { state.copy(confirming = false, isNew = true) } }

    /** "Use a different number": drops the remembered-shop tile so the number box shows. */
    fun useOtherNumber() = intent { reduce { state.copy(rememberedPhone = "", rememberedShop = "", phone = "", error = "") } }

    /** One tap on the remembered shop. */
    fun continueAsRemembered() = intent {
        reduce { state.copy(phone = state.rememberedPhone, isNew = false, confirming = false, error = "") }
        check()
    }

    fun setName(name: String) = intent { reduce { state.copy(name = name) } }

    fun setAddress(address: String) = intent { reduce { state.copy(address = address) } }

    /** A number with a PIN goes straight on. A new one is first offered the optional name and address. */
    fun continueToPin() = intent {
        if (!state.ready || state.confirming) return@intent
        if (state.isNew) {
            postSideEffect(PhoneSideEffect.OpenPin(state.phone, returning = false, name = state.name.trim(), address = state.address.trim()))
        } else {
            check()
        }
    }

    /** A number picked from the phone's own list needs no Continue tap: it is checked straight away. */
    fun pickPhone(phone: String) = intent {
        reduce { state.copy(phone = phone, isNew = false, confirming = false, error = "") }
        check()
    }

    private suspend fun org.orbitmvi.orbit.syntax.Syntax<PhoneState, PhoneSideEffect>.check() {
        val phone = state.phone
        if (!state.ready) return
        reduce { state.copy(busy = true, error = "") }
        try {
            val returning = repository.isRegistered(phone)
            // An unknown number is not accepted at once: it may be a slip of the finger on an existing shop's number.
            reduce { state.copy(busy = false, isNew = false, confirming = !returning) }
            if (!returning && phone == state.rememberedPhone) {
                // The remembered shop no longer exists on the server (for example it was deleted).
                repository.forgetRememberedShop()
                reduce { state.copy(rememberedPhone = "", rememberedShop = "") }
            }
            if (returning) postSideEffect(PhoneSideEffect.OpenPin(phone, returning = true, name = ""))
        } catch (e: ApiError) {
            reduce { state.copy(busy = false, error = e.message) }
        }
    }
}
