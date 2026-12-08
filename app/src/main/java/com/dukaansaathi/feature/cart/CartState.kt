package com.dukaansaathi.feature.cart

import com.dukaansaathi.core.model.Distributor
import com.dukaansaathi.core.model.Totals

data class CartState(
    val distributor: Distributor?,
    val totals: Totals,
    val placing: Boolean = false,
    val error: String = "",
)
