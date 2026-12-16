package com.dukaansaathi.domain.repository

import com.dukaansaathi.core.model.OrderDetail
import com.dukaansaathi.core.model.Distributor
import com.dukaansaathi.core.model.FoundDistributor
import com.dukaansaathi.core.model.Order
import com.dukaansaathi.core.model.Product
import com.dukaansaathi.core.model.Qty
import com.dukaansaathi.core.model.Totals
import kotlinx.coroutines.flow.Flow

/** A failed server call. [message] is written for the shopkeeper. */
class ApiError(val code: String, override val message: String) : Exception(message)

/**
 * Everything the screens need. Plain functions read what was last loaded, so screens draw at once;
 * suspend functions talk to the server and throw [ApiError].
 */
interface DukaanRepository {
    // Session
    suspend fun isRegistered(phone: String): Boolean
    /** [shopName] and [address] are saved only when the account is new; either may be empty. */
    suspend fun signIn(phone: String, pin: String, returning: Boolean, shopName: String, address: String = "")
    suspend fun signOut()

    /** Sets a new PIN with the one-time [code] a distributor read out, and signs in. */
    suspend fun resetPin(phone: String, code: String, pin: String)

    /** Removes this shop's account for good, after checking its PIN. Open orders are cancelled. */
    suspend fun deleteAccount(pin: String)
    fun isSignedIn(): Boolean

    /** The number last signed in on this phone, kept after sign-out so the login can offer it in one tap. Empty if none. */
    fun rememberedPhone(): String
    fun rememberedShopName(): String
    fun forgetRememberedShop()
    fun phone(): String
    fun shopName(): String
    fun address(): String

    /** Saves the shop address; an empty one clears it. */
    suspend fun updateAddress(address: String)

    /** Emits when the server no longer accepts this login. */
    val sessionExpired: Flow<Unit>

    /** Loads distributors, orders and the selected distributor's catalogue. */
    suspend fun sync()

    // Distributors
    fun distributors(): List<Distributor>
    fun selectedDistributor(): Distributor?
    suspend fun selectDistributor(id: String)
    suspend fun searchDistributors(name: String): List<FoundDistributor>

    /** Adds the distributor with the PIN it gave the shop, and selects it. */
    suspend fun joinDistributor(id: String, pin: String)

    // Catalogue and cart, always for the selected distributor
    fun products(): List<Product>
    fun lastOrder(): Map<String, Qty>
    fun qty(productId: String): Qty
    fun setQty(productId: String, qty: Qty)
    fun replaceCart(items: Map<String, Qty>)
    fun clearCart()
    fun totals(): Totals

    // Orders from every distributor
    fun orders(): List<Order>
    fun order(id: String): Order?

    /** What is in an order and how far it has got. */
    suspend fun orderDetail(id: String): OrderDetail

    /** Returns null when the cart is empty. */
    suspend fun placeOrder(): Order?
}
