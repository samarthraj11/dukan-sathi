package com.dukaansaathi.feature.account

import com.dukaansaathi.core.model.Distributor

data class AccountState(val shopName: String, val phone: String, val distributors: List<Distributor>)
