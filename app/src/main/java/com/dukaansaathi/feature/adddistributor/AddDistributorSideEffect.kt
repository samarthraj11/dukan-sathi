package com.dukaansaathi.feature.adddistributor

sealed interface AddDistributorSideEffect {
    data object Added : AddDistributorSideEffect
}
