package com.dukaansaathi.domain.cart

import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.model.Line
import com.dukaansaathi.core.model.Product
import com.dukaansaathi.core.model.Qty
import com.dukaansaathi.core.model.Totals
import java.text.NumberFormat
import java.util.Locale

/** Counts a cart ("productId" to peti and bundles) against the catalogue, lines in catalogue order. */
fun totalsOf(items: Map<String, Qty>, catalogue: List<Product>): Totals {
    val lines = items.filterValues { !it.isEmpty }.mapNotNull { (id, qty) ->
        catalogue.firstOrNull { it.id == id }?.let { Line(it, qty, it.pcs(qty)) }
    }.sortedBy { catalogue.indexOf(it.product) }
    return Totals(lines, lines.sumOf { it.pcs })
}

private val indian = NumberFormat.getIntegerInstance(Locale("en", "IN"))

fun pieces(n: Int): String = indian.format(n) + " " + tr("pcs", "पीस")
