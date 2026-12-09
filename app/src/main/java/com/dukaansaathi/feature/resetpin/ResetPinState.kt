package com.dukaansaathi.feature.resetpin

const val RESET_CODE_LENGTH = 6

enum class ResetStep { Code, NewPin }

data class ResetPinState(
    val phone: String,
    val step: ResetStep = ResetStep.Code,
    val code: String = "",
    val pin: String = "",
    val error: String = "",
    val busy: Boolean = false,
)
