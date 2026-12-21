package com.dukaansaathi.data.repository

import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.data.remote.toOrderDetail
import com.dukaansaathi.core.model.OrderDetail
import com.dukaansaathi.core.model.Distributor
import com.dukaansaathi.core.model.DistributorStatus
import com.dukaansaathi.core.model.FoundDistributor
import com.dukaansaathi.core.model.Order
import com.dukaansaathi.core.model.Product
import com.dukaansaathi.core.model.Qty
import com.dukaansaathi.core.model.Tone
import com.dukaansaathi.core.model.Totals
import com.dukaansaathi.data.local.SessionStore
import com.dukaansaathi.data.local.distributorColor
import com.dukaansaathi.data.remote.ApiClient
import com.dukaansaathi.data.remote.map
import com.dukaansaathi.data.remote.textOrNull
import com.dukaansaathi.data.remote.toItems
import com.dukaansaathi.data.remote.toOrder
import com.dukaansaathi.data.remote.toProduct
import com.dukaansaathi.domain.cart.totalsOf
import com.dukaansaathi.domain.repository.ApiError
import com.dukaansaathi.domain.repository.DukaanRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** The server owns distributors, catalogue and orders. The cart stays on the phone until placed. */
class ApiDukaanRepository(private val api: ApiClient, private val session: SessionStore) : DukaanRepository {
    @Volatile private var distributors = emptyList<Distributor>()
    @Volatile private var products = emptyList<Product>()
    @Volatile private var orders = emptyList<Order>()
    @Volatile private var lastItems = emptyMap<String, Qty>()
    private val syncing = Mutex()

    // Key is "distributorId/productId".
    private val cart = ConcurrentHashMap<String, Qty>()

    // One id per cart, reused when "Place order" is retried, so the server never makes two orders.
    private val requestIds = ConcurrentHashMap<String, String>()

    override val sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override suspend fun isRegistered(phone: String): Boolean =
        JSONObject(api.post("/api/auth/status", JSONObject().put("phone", phone))).getBoolean("registered")

    override suspend fun signIn(phone: String, pin: String, returning: Boolean, shopName: String, address: String) {
        forget()
        val path = if (returning) "/api/auth/login" else "/api/auth/register"
        val body = JSONObject().put("phone", phone).put("pin", pin)
        if (!returning && shopName.isNotEmpty()) body.put("shopName", shopName)
        if (!returning && address.isNotEmpty()) body.put("address", address)
        startSession(path, body, phone)
    }

    override suspend fun resetPin(phone: String, code: String, pin: String) {
        forget()
        startSession("/api/auth/reset-pin", JSONObject().put("phone", phone).put("code", code).put("pin", pin), phone)
    }

    private suspend fun startSession(path: String, body: JSONObject, phone: String) {
        val reply = JSONObject(api.post(path, body))
        val user = reply.getJSONObject("user")
        session.token = reply.getString("token")
        if (user.getString("role") != "SHOP") {
            signOut()
            throw ApiError("distributor", tr("Distributor screens are coming soon.", "वितरक की स्क्रीन जल्द आ रही हैं।"))
        }
        session.phone = phone
        session.shopName = user.textOrNull("shopName").orEmpty()
        session.address = user.textOrNull("address").orEmpty()
        session.lastPhone = phone
        session.lastShopName = session.shopName
    }

    override suspend fun signOut() {
        try {
            api.post("/api/auth/logout")
        } catch (e: ApiError) {
            // Logging out must work offline too; the token is dropped from the phone either way.
        }
        forget()
    }

    override suspend fun deleteAccount(pin: String) {
        signedIn { api.delete("/api/me", JSONObject().put("pin", pin)) }
        forget()
        session.forgetLastShop() // the account is gone, so there is nothing to offer next time
    }

    private fun forget() {
        session.clear()
        distributors = emptyList()
        products = emptyList()
        orders = emptyList()
        lastItems = emptyMap()
        cart.clear()
        requestIds.clear()
    }

    override fun isSignedIn() = session.token.isNotEmpty()
    override fun rememberedPhone() = session.lastPhone
    override fun rememberedShopName() = session.lastShopName
    override fun forgetRememberedShop() = session.forgetLastShop()
    override fun phone() = session.phone
    override fun shopName() = session.shopName
    override fun address() = session.address

    override suspend fun updateAddress(address: String) {
        val saved = JSONObject(api.put("/api/me/address", JSONObject().put("address", address.trim()))).textOrNull("address").orEmpty()
        session.address = saved
    }

    override suspend fun sync() = signedIn { syncing.withLock { load() } }

    private suspend fun load() {
        val fetchedOrders = JSONArray(api.get("/api/orders")).map { it.toOrder() }
        val fetched = JSONArray(api.get("/api/distributors")).map { json ->
            distributor(json, fetchedOrders)
        }
        val selected = pick(fetched)
        val catalogue = selected?.let { d ->
            JSONArray(api.get("/api/distributors/${d.id}/products")).map { it.toProduct(d.id) }
        }.orEmpty()
        val latest = fetchedOrders.firstOrNull { it.distributorId == selected?.id && !it.status.isDropped }
        val items = latest?.let { JSONObject(api.get("/api/orders/${it.id}")).toItems() }.orEmpty()

        orders = fetchedOrders
        distributors = fetched
        products = catalogue
        lastItems = items
    }

    private fun distributor(json: JSONObject, orders: List<Order>): Distributor {
        val id = json.getLong("id")
        val name = json.getString("name")
        val status = when (json.getString("status")) {
            "ACTIVE" -> DistributorStatus.Active
            "REJECTED" -> DistributorStatus.Rejected
            else -> DistributorStatus.Pending
        }
        val open = orders.count { it.distributorId == id.toString() && it.status.isOpen }
        val (note, tone) = when {
            status == DistributorStatus.Pending -> tr("Waiting for approval", "मंज़ूरी का इंतज़ार") to Tone.Wait
            status == DistributorStatus.Rejected -> tr("Not approved", "मंज़ूर नहीं हुआ") to Tone.Wait
            open == 1 -> tr("1 order in progress", "1 ऑर्डर चल रहा है") to Tone.Ok
            open > 1 -> tr("$open orders in progress", "$open ऑर्डर चल रहे हैं") to Tone.Ok
            else -> tr("Ready to order", "ऑर्डर के लिए तैयार") to Tone.Plain
        }
        return Distributor(id.toString(), name, name.take(1).uppercase(), distributorColor(id), status, note, tone, json.optString("phone"))
    }

    private fun pick(all: List<Distributor>): Distributor? {
        val active = all.filter { it.status == DistributorStatus.Active }
        return active.firstOrNull { it.id == session.distributorId } ?: active.firstOrNull()
    }

    override fun distributors() = distributors
    override fun selectedDistributor() = pick(distributors)

    override suspend fun selectDistributor(id: String) {
        session.distributorId = id
        products = emptyList()
        lastItems = emptyMap()
        sync()
    }

    override suspend fun searchDistributors(name: String): List<FoundDistributor> = signedIn {
        val query = URLEncoder.encode(name, "UTF-8")
        JSONArray(api.get("/api/distributors/search?name=$query")).map {
            val id = it.getLong("id")
            FoundDistributor(id.toString(), it.getString("name"), it.getString("phoneEnding"), it.getBoolean("added"), distributorColor(id))
        }
    }

    override suspend fun joinDistributor(id: String, pin: String) {
        signedIn { api.post("/api/distributors/$id/join", JSONObject().put("pin", pin)) }
        session.distributorId = id
        products = emptyList()
        lastItems = emptyMap()
    }

    override fun products() = products

    // Only what is still sold, so "Order again" never carries a removed product.
    override fun lastOrder(): Map<String, Qty> {
        val sold = products.filter { it.stock != com.dukaansaathi.core.model.Stock.Out }.map { it.id }.toSet()
        return lastItems.filterKeys { it in sold }
    }

    private fun key(productId: String) = "${selectedDistributor()?.id}/$productId"

    override fun qty(productId: String) = cart[key(productId)] ?: Qty()

    override fun setQty(productId: String, qty: Qty) {
        if (qty.isEmpty) cart.remove(key(productId)) else cart[key(productId)] = qty
        selectedDistributor()?.let { requestIds.remove(it.id) }
    }

    override fun replaceCart(items: Map<String, Qty>) {
        clearCart()
        items.forEach { (id, qty) -> setQty(id, qty) }
    }

    override fun clearCart() {
        val distributorId = selectedDistributor()?.id ?: return
        cart.keys.removeAll { it.startsWith("$distributorId/") }
        requestIds.remove(distributorId)
    }

    private fun cartItems(): Map<String, Qty> {
        val prefix = "${selectedDistributor()?.id}/"
        return cart.filterKeys { it.startsWith(prefix) }.mapKeys { it.key.removePrefix(prefix) }
    }

    override fun totals(): Totals = totalsOf(cartItems(), products)

    override fun orders() = orders
    override fun order(id: String) = orders.firstOrNull { it.id == id }

    override suspend fun orderDetail(id: String): OrderDetail = signedIn { JSONObject(api.get("/api/orders/$id")).toOrderDetail() }

    override suspend fun placeOrder(): Order? {
        val distributorId = selectedDistributor()?.id ?: return null
        val lines = totals().lines
        if (lines.isEmpty()) return null
        val body = JSONObject()
            .put("distributorId", distributorId.toLong())
            .put("requestId", requestIds.getOrPut(distributorId) { UUID.randomUUID().toString() })
            .put(
                "items",
                JSONArray(lines.map { JSONObject().put("productId", it.product.id.toLong()).put("peti", it.qty.peti).put("bundle", it.qty.bundle) }),
            )
        val reply = signedIn { JSONObject(api.post("/api/orders", body)) }
        val order = reply.toOrderDetail().let { it.order.copy(lines = it.lines) }
        orders = listOf(order) + orders.filter { it.id != order.id }
        lastItems = reply.toItems()
        clearCart()
        return order
    }

    /** Sends the shop back to login if the server has ended the session. */
    private suspend fun <T> signedIn(call: suspend () -> T): T = try {
        call()
    } catch (e: ApiError) {
        if (e.code == "signed_out") {
            forget()
            sessionExpired.tryEmit(Unit)
        }
        throw e
    }
}
