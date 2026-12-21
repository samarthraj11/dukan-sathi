package com.dukaansaathi.core.model

import com.dukaansaathi.core.i18n.dayText
import com.dukaansaathi.core.i18n.tr
import androidx.compose.ui.graphics.Color

enum class DistributorStatus { Active, Pending, Rejected }
enum class Tone { Ok, Plain, Wait }

data class Distributor(
    val id: String,
    val name: String,
    val initial: String,
    val color: Color,
    val status: DistributorStatus,
    val note: String,
    val tone: Tone,
    val phone: String = ""
)

/** A search result on the Add distributor screen. */
data class FoundDistributor(val id: String, val name: String, val phoneEnding: String, val added: Boolean, val color: Color)

enum class Stock { In, Low, Out }

enum class Taste { Sweet, Salty }

enum class Motif { Round, Square, Butter, Drop, Sandwich, TwoTone, Cake }

/** How a product's pack is drawn: wrapper colour,  band colour, the picture on it. */
data class Art(val pack: Color, val accent: Color, val motif: Motif, val accent2: Color = Color.White)

data class Product(
    val id: String,
    val distributorId: String,
    val name: String,
    val size: String, // pack weight, e.g. "35 g"
    val stock: Stock,
    val left: Int? = null,
    val offer: String? = null,
    val art: Art,
    /** Which of the catalogue's two shelves it sits on; null shows it only under All. */
    val taste: Taste? = null,
) {
    fun bundles(qty: Qty): Int = qty.peti * BUNDLES_PER_PETI + qty.bundle
    fun pcs(qty: Qty): Int = bundles(qty) * PCS_PER_BUNDLE
}

/** [step] is the position on the five-step progress line; 0 for orders that were dropped. */
enum class OrderStatus(private val english: String, private val hindi: String, val step: Int) {
    Placed("Placed", "ऑर्डर मिला", 1),
    Confirmed("Confirmed", "पक्का हुआ", 2),
    Packed("Packed", "पैक हुआ", 3),
    OnTheWay("On the way", "रास्ते में", 4),
    Delivered("Delivered", "पहुँच गया", 5),
    Rejected("Rejected", "अस्वीकार", 0),
    Cancelled("Cancelled", "रद्द", 0);

    val label: String get() = tr(english, hindi)

    val isDropped: Boolean get() = step == 0
    val isOpen: Boolean get() = step in 1..4
}

data class Order(
    val id: String,
    val distributorId: String,
    val number: String,
    val pcs: Int,
    val status: OrderStatus,
    val placedAt: Long,
    /** What is in it, when the order came from the list of orders. */
    val lines: List<OrderLine> = emptyList(),
) {
    val date: String get() = dayText(placedAt)

    /** For a sentence: "today", or the date. */
    val whenText: String get() = if (date == tr("Today", "आज")) tr("today", "आज") else date
}

/** One product line of an order, with the numbers as ordered. */
data class OrderLine(val name: String, val size: String, val qty: Qty, val pcs: Int, val art: Art)

/** When an order reached a status. */
data class OrderStepAt(val status: OrderStatus, val at: Long)

data class OrderDetail(val order: Order, val lines: List<OrderLine>, val history: List<OrderStepAt>)

/** Shops order only in whole petis and bundles, never single pieces. A bundle is 12 packets. */
data class Qty(val peti: Int = 0, val bundle: Int = 0) {
    val isEmpty: Boolean get() = peti == 0 && bundle == 0
    fun label(): String = listOfNotNull(
        peti.takeIf { it > 0 }?.let { "$it " + tr("peti", "पेटी") },
        bundle.takeIf { it > 0 }?.let { "$it " + tr("bundle", "बंडल") },
    ).joinToString(" + ")
}

data class Line(val product: Product, val qty: Qty, val pcs: Int)

data class Totals(val lines: List<Line>, val pcs: Int)

const val PCS_PER_BUNDLE = 12
const val BUNDLES_PER_PETI = 12
const val PCS_PER_PETI = BUNDLES_PER_PETI * PCS_PER_BUNDLE // 144
