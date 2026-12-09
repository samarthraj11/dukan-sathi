package com.dukaansaathi.feature.resetpin

sealed interface ResetPinSideEffect {
    data object SignedIn : ResetPinSideEffect
}
