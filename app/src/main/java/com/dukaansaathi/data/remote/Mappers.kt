package com.dukaansaathi.data.remote

import com.dukaansaathi.core.model.OrderStepAt
import com.dukaansaathi.core.model.OrderLine
import com.dukaansaathi.core.model.OrderDetail
import com.dukaansaathi.core.model.Order
import com.dukaansaathi.core.model.OrderStatus
import com.dukaansaathi.core.model.Product
import com.dukaansaathi.core.model.Qty
import com.dukaansaathi.core.model.Stock
import com.dukaansaathi.data.local.artFor
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

fun <T> JSONArray.map(transform: (JSONObject) -> T): List<T> = List(length()) { transform(getJSONObject(it)) }

fun JSONObject.textOrNull(key: String): String? = if (isNull(key)) null else getString(key)

fun JSONObject.toProduct(distributorId: String) = Product(
    id = getLong("id").toString(),
    distributorId = distributorId,
    name = getString("name"),
    size = getString("size"),
    stock = when (getString("stock")) {
        "LOW" -> Stock.Low
        "OUT" -> Stock.Out
        else -> Stock.In
    },
    left = if (isNull("left")) null else getInt("left"),
    offer = textOrNull("offer"),
    art = artFor(getString("code")),
)

private fun statusOf(name: String) = when (name) {
    "CONFIRMED" -> OrderStatus.Confirmed
    "PACKED" -> OrderStatus.Packed
    "ON_THE_WAY" -> OrderStatus.OnTheWay
    "DELIVERED" -> OrderStatus.Delivered
    "REJECTED" -> OrderStatus.Rejected
    "CANCELLED" -> OrderStatus.Cancelled
    else -> OrderStatus.Placed
}

fun JSONObject.toOrder(): Order {
    val placedAt = parseInstant(getString("placedAt"))
    return Order(
        id = getLong("id").toString(),
        distributorId = getLong("distributorId").toString(),
        number = "#${getInt("number")}",
        date = dayLabel(placedAt),
        pcs = getInt("pcs"),
        status = statusOf(getString("status")),
        placedAt = placedAt,
    )
}

/** An order with what was in it and when each step happened (the reply of GET /api/orders/{id}). */
fun JSONObject.toOrderDetail() = OrderDetail(
    order = getJSONObject("order").toOrder(),
    lines = getJSONArray("items").map {
        val qty = Qty(it.getInt("peti"), it.getInt("bundle"))
        OrderLine(it.getString("name"), it.getString("size"), qty, it.getInt("pcs"), artFor(it.textOrNull("code").orEmpty()))
    },
    history = getJSONArray("history").map { OrderStepAt(statusOf(it.getString("status")), parseInstant(it.getString("at"))) },
)

/** Product id to quantity, from an order's detail. */
fun JSONObject.toItems(): Map<String, Qty> = getJSONArray("items")
    .map { it.getLong("productId").toString() to Qty(it.getInt("peti"), it.getInt("bundle")) }
    .toMap()

// "2026-12-08T10:42:37.918Z": whole seconds are enough here. java.time needs a newer Android.
private fun parseInstant(text: String): Long {
    val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.parse(text.take(19))!!.time
}

private fun dayLabel(time: Long): String {
    val then = Calendar.getInstance().apply { timeInMillis = time }
    val now = Calendar.getInstance()
    val today = then.get(Calendar.YEAR) == now.get(Calendar.YEAR) && then.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
    return if (today) "Today" else SimpleDateFormat("EEE d MMM", Locale.ENGLISH).format(then.time)
}
