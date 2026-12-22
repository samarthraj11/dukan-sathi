package com.dukaansaathi.feature.cart

import com.dukaansaathi.core.model.Distributor
import com.dukaansaathi.core.model.Totals

data class CartState(
    val distributor: Distributor?,
    val totals: Totals,
    val placing: Boolean = false,
    val error: String = "",
    val distributors: List<Distributor> = emptyList(),
    /** True while another distributor's cart and products are being fetched. */
    val switching: Boolean = false,
    val switchError: String = "",
)
