package com.dukaansaathi.feature.login

/**
 * [isNew] is set once the number is confirmed as a new shop; the name and address fields then appear.
 * [confirming] is the step between: the server said the number is unknown, and the shopkeeper is asked to check it.
 * [rememberedPhone] and [rememberedShop] are the shop last used on this phone, offered as a one-tap tile.
 */
data class PhoneState(
    val phone: String = "",
    val name: String = "",
    val address: String = "",
    val isNew: Boolean = false,
    val confirming: Boolean = false,
    val rememberedPhone: String = "",
    val rememberedShop: String = "",
    val busy: Boolean = false,
    val error: String = "",
) {
    val ready: Boolean get() = phone.length == 10 && !busy

    /** A new shop cannot go on without its name and address. */
    val canContinue: Boolean get() = ready && (!isNew || (name.isNotBlank() && address.isNotBlank()))
}
